package app.accorde.tuner;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.widget.FrameLayout;

import java.util.Random;

/** Fond de SONDe : noir bleuté, deux halos teintés (haut-droite, bas-gauche) et grain très fin. */
final class SonarBackground extends FrameLayout {
    private final Paint glowA = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowB = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint grain = new Paint();
    private int tint = Ui.ACCENT;

    SonarBackground(Context c) {
        super(c);
        setWillNotDraw(false);
        Bitmap noise = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
        Random r = new Random(7);
        int[] px = new int[128 * 128];
        for (int i = 0; i < px.length; i++) {
            int v = r.nextInt(256);
            px[i] = (r.nextInt(256) << 24) | (v << 16) | (v << 8) | v;
        }
        noise.setPixels(px, 0, 128, 0, 0, 128, 128);
        grain.setShader(new BitmapShader(noise, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        grain.setAlpha(12);
        applyTint();
    }

    void setTint(int color) {
        if (color == tint) return;
        tint = color;
        applyTint();
        invalidate();
    }

    private void applyTint() {
        glowA.setColorFilter(new PorterDuffColorFilter(Ui.alpha(tint, 0.13f), PorterDuff.Mode.SRC_IN));
        glowB.setColorFilter(new PorterDuffColorFilter(Ui.alpha(tint, 0.07f), PorterDuff.Mode.SRC_IN));
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        float ra = Math.max(w, h) * 0.75f;
        glowA.setShader(new RadialGradient(w * 0.88f, -h * 0.10f, ra,
                new int[]{0xFFFFFFFF, 0x00FFFFFF}, new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        glowB.setShader(new RadialGradient(-w * 0.12f, h * 1.10f, ra * 0.85f,
                new int[]{0xFFFFFFFF, 0x00FFFFFF}, new float[]{0f, 1f}, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas c) {
        c.drawColor(Ui.BG);
        c.drawRect(0, 0, getWidth(), getHeight(), glowA);
        c.drawRect(0, 0, getWidth(), getHeight(), glowB);
    }

    @Override
    protected void dispatchDraw(Canvas c) {
        super.dispatchDraw(c);
        c.drawRect(0, 0, getWidth(), getHeight(), grain);
    }
}
