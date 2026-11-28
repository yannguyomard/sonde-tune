package app.accorde.tuner;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ComposeShader;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.os.SystemClock;
import android.view.View;

import java.util.Locale;

/**
 * Cadran de l'accordeur : anneaux de sonar et balayage tournant (comme le fond de SONDe),
 * arc de ±50 cents, point lumineux avec traînée, grande note au centre.
 */
final class TunerView extends View {
    interface TintListener {
        void onTint(int color);
    }

    private static final int NONE = Integer.MIN_VALUE;

    // lecture courante
    private int note = NONE;
    private float targetCents, shownCents, velocity;
    private float hz, targetHz;
    private boolean active;
    private long lastActive;
    private boolean inTune;
    private long pingAt = -1;
    private int tolerance = 3;
    private String message;

    private final float[] trail = new float[16];
    private int trailHead, trailCount;
    private int tint = Ui.ACCENT;
    private long lastFrame;
    private float sweep;
    TintListener tintListener;

    private final Paint hair = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tick = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sweepPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint big = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mono = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final Matrix sweepMatrix = new Matrix();
    private SweepGradient sweepGradient;
    private RadialGradient sweepFade;
    private float cx, cy, radius;

    private final String txtPlay, txtInTune, txtLow, txtHigh;

    TunerView(Context c) {
        super(c);
        txtPlay = c.getString(R.string.play_note);
        txtInTune = c.getString(R.string.in_tune);
        txtLow = c.getString(R.string.too_low);
        txtHigh = c.getString(R.string.too_high);
        hair.setStyle(Paint.Style.STROKE);
        hair.setStrokeWidth(Ui.dpf(1));
        hair.setColor(Ui.HAIR);
        track.setStyle(Paint.Style.STROKE);
        track.setStrokeCap(Paint.Cap.ROUND);
        tick.setStyle(Paint.Style.STROKE);
        tick.setStrokeCap(Paint.Cap.ROUND);
        fill.setStyle(Paint.Style.FILL);
        big.setTypeface(Ui.sansBold);
        big.setTextAlign(Paint.Align.CENTER);
        small.setTypeface(Ui.sans);
        mono.setTypeface(Ui.mono);
        mono.setTextAlign(Paint.Align.CENTER);
        lastFrame = SystemClock.uptimeMillis();
    }

    void setTolerance(int cents) {
        tolerance = cents;
    }

    void setMessage(String m) {
        message = m;
        invalidate();
    }

    boolean hasMessage() {
        return message != null;
    }

    void setReading(int midi, float cents, float hz, float targetHz) {
        if (midi != note) {
            trailCount = 0;
            if (note == NONE || !active) shownCents = cents;
        }
        note = midi;
        targetCents = Math.max(-60, Math.min(60, cents));
        this.hz = hz;
        this.targetHz = targetHz;
        active = true;
        lastActive = SystemClock.uptimeMillis();
    }

    void setSilent() {
        active = false;
    }

    void setInTune(boolean b) {
        if (b && !inTune) pingAt = SystemClock.uptimeMillis();
        inTune = b;
    }

    void clear() {
        note = NONE;
        active = false;
        inTune = false;
        trailCount = 0;
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        cx = w / 2f;
        radius = Math.min(w * 0.40f, h * 0.40f);
        cy = h * 0.52f;
        sweepFade = new RadialGradient(cx, cy, radius * 1.7f,
                new int[]{0xFFFFFFFF, 0xFFFFFFFF, 0x00FFFFFF}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP);
        buildSweep();
    }

    private void buildSweep() {
        if (sweepFade == null) return;
        int t1 = Ui.alpha(tint, 0.0f), t2 = Ui.alpha(tint, 0.10f), t3 = Ui.alpha(tint, 0.24f);
        sweepGradient = new SweepGradient(cx, cy, new int[]{t1, t1, t2, t3}, new float[]{0f, 0.83f, 0.97f, 1f});
        sweepPaint.setShader(new ComposeShader(sweepGradient, sweepFade, PorterDuff.Mode.DST_IN));
    }

    private static float angle(float cents) {
        return 270f + cents / 50f * 120f;
    }

    private int stateColor(float cents) {
        float a = Math.abs(cents);
        if (a <= tolerance) return Ui.OK;
        if (a <= 10) return Ui.ACCENT;
        if (a <= 25) return Ui.WARN;
        return Ui.DANGER;
    }

    @Override
    protected void onDraw(Canvas c) {
        long now = SystemClock.uptimeMillis();
        float dt = Math.min(0.05f, (now - lastFrame) / 1000f);
        lastFrame = now;

        // aiguille : ressort presque critique
        float k = 140f, damp = 2f * (float) Math.sqrt(k) * 0.95f;
        float acc = k * (targetCents - shownCents) - damp * velocity;
        velocity += acc * dt;
        shownCents += velocity * dt;
        shownCents = Math.max(-58, Math.min(58, shownCents));

        float presence;
        if (note == NONE) presence = 0;
        else if (active) presence = 1;
        else presence = 1f - Math.max(0, Math.min(1, (now - lastActive - 400) / 1100f));
        if (presence <= 0 && note != NONE && !active) {
            note = NONE;
            inTune = false;
            trailCount = 0;
        }

        int want = presence > 0 ? stateColor(shownCents) : Ui.ACCENT;
        int newTint = Ui.lerp(tint, want, Math.min(1, dt * 7));
        if (newTint != tint) {
            tint = newTint;
            buildSweep();
            if (tintListener != null) tintListener.onTint(tint);
        }

        // balayage de sonar
        sweep = (sweep + dt * (inTune ? 90f : 45f)) % 360f;
        sweepMatrix.setRotate(sweep, cx, cy);
        if (sweepPaint.getShader() != null) {
            // rotation autour du centre : le dégradé radial (centré) n'est pas affecté
            sweepPaint.getShader().setLocalMatrix(sweepMatrix);
            c.drawCircle(cx, cy, radius * 1.7f, sweepPaint);
        }

        // anneaux
        hair.setColor(Ui.HAIR);
        for (int i = 1; i <= 6; i++) c.drawCircle(cx, cy, radius * (0.26f * i), hair);
        hair.setColor(Ui.HAIR2);
        c.drawLine(cx - radius * 1.5f, cy, cx - radius * 1.12f, cy, hair);
        c.drawLine(cx + radius * 1.12f, cy, cx + radius * 1.5f, cy, hair);

        // puits central
        fill.setColor(Ui.alpha(Ui.WELL, 0.75f));
        c.drawCircle(cx, cy, radius * 0.78f, fill);
        hair.setColor(Ui.HAIR2);
        c.drawCircle(cx, cy, radius * 0.78f, hair);

        // piste de l'arc
        oval.set(cx - radius, cy - radius, cx + radius, cy + radius);
        track.setStrokeWidth(Ui.dpf(2));
        track.setColor(Ui.HAIR2);
        c.drawArc(oval, angle(-50), 240, false, track);
        // zone « juste »
        track.setStrokeWidth(Ui.dpf(5));
        track.setColor(Ui.alpha(Ui.OK, 0.35f + 0.4f * (inTune ? 1 : 0)));
        float zone = Math.max(1.2f, tolerance / 50f * 120f);
        c.drawArc(oval, 270 - zone, zone * 2, false, track);

        // graduations
        mono.setTextSize(Ui.sp(10));
        for (int ct = -50; ct <= 50; ct += 5) {
            boolean major = ct % 25 == 0 || ct == -10 || ct == 10;
            double a = Math.toRadians(angle(ct));
            float r1 = radius + Ui.dpf(6), r2 = radius + Ui.dpf(major ? 16 : 10);
            tick.setStrokeWidth(Ui.dpf(major ? 1.6f : 1f));
            tick.setColor(ct == 0 ? Ui.OK : (major ? Ui.HAIR3 : Ui.HAIR2));
            float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
            c.drawLine(cx + ca * r1, cy + sa * r1, cx + ca * r2, cy + sa * r2, tick);
            if (ct % 25 == 0) {
                float rl = radius + Ui.dpf(30);
                mono.setColor(ct == 0 ? Ui.MUTED : Ui.DIM);
                String s = ct == 0 ? "0" : (ct > 0 ? "+" + ct : String.valueOf(ct));
                c.drawText(s, cx + ca * rl, cy + sa * rl + Ui.sp(3.5f), mono);
            }
        }
        mono.setColor(Ui.DIM);
        mono.setTextSize(Ui.sp(11));
        double al = Math.toRadians(angle(-50)), ar = Math.toRadians(angle(50));
        float rl = radius + Ui.dpf(18);
        c.drawText("♭", cx + (float) Math.cos(al) * rl - Ui.dpf(14), cy + (float) Math.sin(al) * rl + Ui.dpf(16), mono);
        c.drawText("♯", cx + (float) Math.cos(ar) * rl + Ui.dpf(14), cy + (float) Math.sin(ar) * rl + Ui.dpf(16), mono);

        if (presence > 0) {
            int col = Ui.alpha(tint, presence);
            // arc de 0 à la valeur
            track.setStrokeWidth(Ui.dpf(3));
            track.setColor(col);
            float a0 = angle(0), a1 = angle(shownCents);
            c.drawArc(oval, Math.min(a0, a1), Math.abs(a1 - a0), false, track);

            // traînée
            trail[trailHead] = shownCents;
            trailHead = (trailHead + 1) % trail.length;
            trailCount = Math.min(trail.length, trailCount + 1);
            for (int i = 0; i < trailCount; i++) {
                int idx = (trailHead - 1 - i + trail.length * 2) % trail.length;
                double a = Math.toRadians(angle(trail[idx]));
                float f = 1f - (float) i / trail.length;
                fill.setColor(Ui.alpha(tint, 0.18f * f * presence));
                c.drawCircle(cx + (float) Math.cos(a) * radius, cy + (float) Math.sin(a) * radius, Ui.dpf(5) * f, fill);
            }

            // aiguille fine depuis le puits
            double a = Math.toRadians(a1);
            float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
            tick.setStrokeWidth(Ui.dpf(1.2f));
            tick.setColor(Ui.alpha(tint, 0.45f * presence));
            c.drawLine(cx + ca * radius * 0.80f, cy + sa * radius * 0.80f, cx + ca * (radius - Ui.dpf(9)), cy + sa * (radius - Ui.dpf(9)), tick);

            // point lumineux (halo en couches)
            float px = cx + ca * radius, py = cy + sa * radius;
            fill.setColor(Ui.alpha(tint, 0.10f * presence));
            c.drawCircle(px, py, Ui.dpf(26), fill);
            fill.setColor(Ui.alpha(tint, 0.22f * presence));
            c.drawCircle(px, py, Ui.dpf(15), fill);
            fill.setColor(col);
            c.drawCircle(px, py, Ui.dpf(7.5f), fill);
            fill.setColor(Ui.alpha(0xFFFFFFFF, 0.85f * presence));
            c.drawCircle(px, py, Ui.dpf(2.6f), fill);
        }

        // onde « juste »
        if (pingAt > 0) {
            float t = (now - pingAt) / 1000f;
            if (t < 1) {
                hair.setColor(Ui.alpha(Ui.OK, (1 - t) * 0.8f));
                hair.setStrokeWidth(Ui.dpf(1.5f));
                c.drawCircle(cx, cy, radius * (0.78f + t * 0.8f), hair);
                hair.setStrokeWidth(Ui.dpf(1));
            } else {
                pingAt = -1;
            }
        }

        drawCenter(c, presence);
        postInvalidateOnAnimation();
    }

    private void drawCenter(Canvas c, float presence) {
        if (message != null) {
            mono.setColor(Ui.MUTED);
            mono.setTextSize(Ui.sp(13));
            String[] lines = message.split("\n");
            float y = cy - (lines.length - 1) * Ui.sp(10);
            for (String l : lines) {
                c.drawText(l, cx, y, mono);
                y += Ui.sp(20);
            }
            return;
        }
        if (note == NONE || presence <= 0) {
            big.setTextSize(radius * 0.5f);
            big.setColor(Ui.alpha(Ui.TEXT, 0.12f));
            c.drawText("–", cx, cy + radius * 0.17f, big);
            mono.setColor(Ui.DIM);
            mono.setTextSize(Ui.sp(12));
            c.drawText(txtPlay, cx, cy + radius * 0.48f, mono);
            return;
        }

        String letter = Notes.letter(note), accd = Notes.accidental(note);
        String oct = String.valueOf(Notes.octave(note));
        float size = radius * (letter.length() > 2 ? 0.44f : (letter.length() == 2 ? 0.52f : 0.62f));
        big.setTextSize(size);
        big.setColor(Ui.alpha(inTune ? Ui.OK : Ui.TEXT, presence));
        float base = cy + size * 0.30f;
        c.drawText(letter, cx, base, big);
        float half = big.measureText(letter) / 2f;
        if (!accd.isEmpty()) {
            Paint p = small;
            p.setTypeface(Ui.sansBold);
            p.setTextSize(size * 0.42f);
            p.setColor(Ui.alpha(Ui.TEXT, presence * 0.9f));
            c.drawText(accd, cx + half + Ui.dpf(3), base - size * 0.42f, p);
        }
        small.setTypeface(Ui.mono);
        small.setTextSize(size * 0.26f);
        small.setColor(Ui.alpha(Ui.MUTED, presence));
        c.drawText(oct, cx + half + Ui.dpf(4), base, small);

        // écart en cents
        mono.setTextSize(Ui.sp(17));
        mono.setColor(Ui.alpha(tint, presence));
        c.drawText(String.format(Locale.getDefault(), "%+.1f ¢", shownCents), cx, cy + radius * 0.47f, mono);

        // fréquences
        mono.setTextSize(Ui.sp(11.5f));
        mono.setColor(Ui.alpha(Ui.MUTED, presence));
        c.drawText(String.format(Locale.getDefault(), "%.2f Hz  →  %.2f Hz", hz, targetHz), cx, cy + radius * 0.64f, mono);

        // conseil
        String hint;
        float a = Math.abs(shownCents);
        if (inTune || a <= tolerance) hint = txtInTune;
        else if (shownCents < 0) hint = txtLow;
        else hint = txtHigh;
        mono.setTextSize(Ui.sp(11));
        mono.setLetterSpacing(0.12f);
        mono.setColor(Ui.alpha(tint, presence * 0.95f));
        c.drawText(hint, cx, cy + radius * 0.92f, mono);
        mono.setLetterSpacing(0f);
    }
}
