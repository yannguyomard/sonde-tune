package app.accorde.tuner;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import java.util.Arrays;

/**
 * Rangée de cordes : touche pour verrouiller une corde (ou revenir en auto), appui long pour entendre la note.
 * Au-delà de 8 cordes, deux rangées.
 */
final class StringsBar extends View {
    interface Listener {
        void onTap(int index);

        void onLongPress(int index);
    }

    private int[] midi = new int[0];
    private boolean[] tuned = new boolean[0];
    private int locked = -1, active = -1;
    private RectF[] rects = new RectF[0];
    Listener listener;

    private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint name = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint oct = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cap = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final GestureDetector gestures;

    private static final float CAPTION = 24, CHIP_H = 58, GAP = 7;

    private final String txtAuto, txtListen;

    StringsBar(Context c) {
        super(c);
        txtAuto = c.getString(R.string.strings_auto);
        txtListen = c.getString(R.string.long_press_listen);
        stroke.setStyle(Paint.Style.STROKE);
        name.setTypeface(Ui.sansBold);
        name.setTextAlign(Paint.Align.CENTER);
        oct.setTypeface(Ui.mono);
        cap.setTypeface(Ui.mono);
        cap.setTextSize(Ui.sp(10));
        cap.setLetterSpacing(0.12f);
        gestures = new GestureDetector(c, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onSingleTapUp(MotionEvent e) {
                int i = hit(e.getX(), e.getY());
                if (i >= 0 && listener != null) listener.onTap(i);
                return i >= 0;
            }

            @Override
            public void onLongPress(MotionEvent e) {
                int i = hit(e.getX(), e.getY());
                if (i >= 0 && listener != null) {
                    performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                    listener.onLongPress(i);
                }
            }
        });
    }

    void setStrings(int[] m) {
        midi = m.clone();
        tuned = new boolean[m.length];
        locked = -1;
        active = -1;
        rects = new RectF[m.length];
        for (int i = 0; i < m.length; i++) rects[i] = new RectF();
        requestLayout();
        invalidate();
    }

    void setLocked(int i) {
        locked = i;
        invalidate();
    }

    int locked() {
        return locked;
    }

    void setActive(int i) {
        if (i != active) {
            active = i;
            invalidate();
        }
    }

    void setTuned(int i) {
        if (i >= 0 && i < tuned.length && !tuned[i]) {
            tuned[i] = true;
            invalidate();
        }
    }

    void resetTuned() {
        Arrays.fill(tuned, false);
        invalidate();
    }

    private int rows() {
        return midi.length > 8 ? 2 : 1;
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        int rows = rows();
        int h = Ui.dp(CAPTION + rows * CHIP_H + (rows - 1) * GAP) + getPaddingTop() + getPaddingBottom();
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        layoutChips();
    }

    private void layoutChips() {
        int n = midi.length;
        if (n == 0) return;
        int rows = rows();
        int perRow = (n + rows - 1) / rows;
        float left = getPaddingLeft(), width = getWidth() - getPaddingLeft() - getPaddingRight();
        float gap = Ui.dpf(GAP);
        float cw = Math.min(Ui.dpf(72), (width - gap * (perRow - 1)) / perRow);
        for (int row = 0; row < rows; row++) {
            int start = row * perRow, end = Math.min(n, start + perRow), cnt = end - start;
            float total = cnt * cw + (cnt - 1) * gap;
            float x = left + (width - total) / 2f;
            float y = getPaddingTop() + Ui.dpf(CAPTION) + row * (Ui.dpf(CHIP_H) + gap);
            for (int i = start; i < end; i++) {
                rects[i].set(x, y, x + cw, y + Ui.dpf(CHIP_H));
                x += cw + gap;
            }
        }
    }

    private int hit(float x, float y) {
        for (int i = 0; i < rects.length; i++) {
            RectF r = rects[i];
            if (x >= r.left - Ui.dpf(3) && x <= r.right + Ui.dpf(3) && y >= r.top - Ui.dpf(4) && y <= r.bottom + Ui.dpf(4)) return i;
        }
        return -1;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        return gestures.onTouchEvent(e) || super.onTouchEvent(e);
    }

    @Override
    protected void onDraw(Canvas c) {
        float top = getPaddingTop() + Ui.sp(10);
        cap.setTextAlign(Paint.Align.LEFT);
        cap.setColor(locked >= 0 ? Ui.ACCENT : Ui.DIM);
        String state = locked >= 0 ? getContext().getString(R.string.string_locked, midi.length - locked) : txtAuto;
        c.drawText(state, getPaddingLeft() + Ui.dpf(2), top, cap);
        cap.setTextAlign(Paint.Align.RIGHT);
        cap.setColor(Ui.DIM);
        // rappel « appui long » masqué s'il chevauche l'état (langues aux mots longs)
        float right = getWidth() - getPaddingRight() - Ui.dpf(2);
        if (getPaddingLeft() + Ui.dpf(2) + cap.measureText(state) + Ui.dpf(12) + cap.measureText(txtListen) <= right)
            c.drawText(txtListen, right, top, cap);

        float rad = Ui.dpf(12);
        for (int i = 0; i < midi.length; i++) {
            RectF r = rects[i];
            boolean isActive = i == active, isLocked = i == locked;
            bg.setColor(isActive ? Ui.alpha(Ui.ACCENT, 0.14f) : Ui.GLASS);
            c.drawRoundRect(r, rad, rad, bg);
            stroke.setStrokeWidth(Ui.dpf(isLocked ? 1.6f : 1f));
            stroke.setColor(isLocked ? Ui.ACCENT : (isActive ? Ui.alpha(Ui.ACCENT, 0.5f) : Ui.HAIR2));
            c.drawRoundRect(r, rad, rad, stroke);

            String n = Notes.name(midi[i]);
            float ts = Ui.sp(n.length() > 3 ? 13 : 16);
            if (r.width() < Ui.dpf(40)) ts *= 0.82f;
            name.setTextSize(ts);
            name.setColor(isActive || isLocked ? Ui.TEXT : Ui.alpha(Ui.TEXT, 0.82f));
            float cy = r.centerY() - Ui.dpf(3);
            c.drawText(n, r.centerX(), cy + ts * 0.35f, name);
            oct.setTextSize(Ui.sp(10));
            oct.setTextAlign(Paint.Align.CENTER);
            oct.setColor(Ui.DIM);
            c.drawText(String.valueOf(Notes.octave(midi[i])), r.centerX(), r.bottom - Ui.dpf(8), oct);

            if (tuned[i]) {
                bg.setColor(Ui.OK);
                c.drawCircle(r.right - Ui.dpf(8), r.top + Ui.dpf(8), Ui.dpf(3), bg);
            }
        }
    }
}
