package app.sonde.tune;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.IntConsumer;

/** Palette « sonar noir » de SONDe, polices et petites briques d'interface. */
final class Ui {
    private Ui() {}

    // mêmes valeurs que les variables CSS de SONDe
    static final int BG = 0xFF05070B;
    static final int BG2 = 0xFF0A0E15;
    static final int GLASS = 0xB810151F;
    static final int GLASS2 = 0xA8181F2C;
    static final int SHEET = 0xF50A0E15;
    static final int WELL = 0xFF04060A;
    static final int HAIR = 0x1796AAC8;
    static final int HAIR2 = 0x2B96AAC8;
    static final int HAIR3 = 0x4796AAC8;
    static final int TEXT = 0xFFE9EEF6;
    static final int MUTED = 0xFF8994A8;
    static final int DIM = 0xFF535E72;
    static final int ACCENT = 0xFF3FF0CF;
    static final int ACCENT_INK = 0xFF022A23;
    static final int DANGER = 0xFFFF6B6B;
    static final int WARN = 0xFFFFC35C;
    static final int OK = 0xFF4FF59A;
    static final int TIP = 0xFFFF6FB8;   // --c-media, pour le cœur « Soutenir »

    /** Page Tipeee du créateur. */
    static final String TIPEEE_URL = "https://fr.tipeee.com/yanng";
    /** Page d'accueil du projet (GitHub Pages) : seul lien externe de la version Play Store. */
    static final String SITE_URL = "https://yannguyomard.github.io/sonde-tune/";

    static Typeface sans, sansBold, mono;
    private static float density, scaled;

    static void init(Context c) {
        density = c.getResources().getDisplayMetrics().density;
        scaled = c.getResources().getDisplayMetrics().scaledDensity;
        sans = font(c, "fonts/SpaceGrotesk.ttf", 420, Typeface.create("sans-serif", Typeface.NORMAL));
        sansBold = font(c, "fonts/SpaceGrotesk.ttf", 600, Typeface.create("sans-serif-medium", Typeface.NORMAL));
        mono = font(c, "fonts/JetBrainsMono.ttf", 420, Typeface.MONOSPACE);
    }

    private static Typeface font(Context c, String path, int weight, Typeface fallback) {
        try {
            Typeface t = new Typeface.Builder(c.getAssets(), path)
                    .setFontVariationSettings("'wght' " + weight)
                    .build();
            return t != null ? t : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }

    static int dp(float v) {
        return Math.round(v * density);
    }

    static float dpf(float v) {
        return v * density;
    }

    static float sp(float v) {
        return v * scaled;
    }

    static int alpha(int color, float a) {
        int al = Math.max(0, Math.min(255, Math.round(((color >>> 24) & 0xFF) * a)));
        return (al << 24) | (color & 0x00FFFFFF);
    }

    static int lerp(int a, int b, float t) {
        t = Math.max(0, Math.min(1, t));
        int aa = (a >>> 24) & 0xFF, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return (Math.round(aa + (ba - aa) * t) << 24) | (Math.round(ar + (br - ar) * t) << 16)
                | (Math.round(ag + (bg - ag) * t) << 8) | Math.round(ab + (bb - ab) * t);
    }

    static GradientDrawable round(int fill, int stroke, float radiusDp, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dpf(radiusDp));
        if (stroke != 0 && strokeDp > 0) g.setStroke(Math.max(1, Math.round(dpf(strokeDp))), stroke);
        return g;
    }

    /** Fond cliquable avec ondulation discrète. */
    static Drawable press(Drawable content, float radiusDp) {
        GradientDrawable mask = round(0xFFFFFFFF, 0, radiusDp, 0);
        return new RippleDrawable(ColorStateList.valueOf(HAIR3), content, mask);
    }

    static TextView text(Context c, String s, float sizeSp, int color, Typeface tf) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        t.setTextColor(color);
        t.setTypeface(tf);
        t.setIncludeFontPadding(false);
        return t;
    }

    /** Petit titre de section en chasse fixe, capitales espacées. */
    static TextView label(Context c, String s) {
        TextView t = text(c, s.toUpperCase(java.util.Locale.getDefault()), 10.5f, DIM, mono);
        t.setLetterSpacing(0.14f);
        return t;
    }

    /** Contrôle segmenté façon onglets SONDe. */
    static LinearLayout seg(Context c, String[] labels, int selected, IntConsumer onSelect) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setBackground(round(0x06FFFFFF, HAIR, 12, 1));
        int p = dp(3);
        l.setPadding(p, p, p, p);
        TextView[] tabs = new TextView[labels.length];
        for (int i = 0; i < labels.length; i++) {
            TextView t = text(c, labels[i], 13.5f, MUTED, sansBold);
            t.setGravity(Gravity.CENTER);
            t.setPadding(dp(10), dp(9), dp(10), dp(9));
            final int idx = i;
            t.setOnClickListener(v -> {
                applySeg(tabs, idx);
                onSelect.accept(idx);
            });
            l.addView(t, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            tabs[i] = t;
        }
        applySeg(tabs, selected);
        return l;
    }

    private static void applySeg(TextView[] tabs, int sel) {
        for (int i = 0; i < tabs.length; i++) {
            boolean on = i == sel;
            tabs[i].setTextColor(on ? TEXT : MUTED);
            tabs[i].setBackground(on ? round(0x17FFFFFF, HAIR2, 9, 1) : null);
        }
    }

    /** Bouton principal (accent plein) ou secondaire (verre). */
    static TextView button(Context c, String s, boolean primary, int color) {
        TextView t = text(c, s, 14.5f, primary ? ACCENT_INK : TEXT, sansBold);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(16), dp(13), dp(16), dp(13));
        t.setBackground(press(primary ? round(color, 0, 12, 0) : round(GLASS2, HAIR2, 12, 1), 12));
        return t;
    }
}
