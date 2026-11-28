package app.sonde.tune;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;

/** Le logo animé (« SONDe Tune », même graphie que « SONDe Share ») et les icônes au trait, dessinés comme les SVG de SONDe (grille 24 ou 28). */
final class Glyphs {
    private Glyphs() {}

    static final class Brand extends View {
        private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint core = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ping = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF o = new RectF();
        private long pingAt = -1;
        private int color = Ui.ACCENT;

        Brand(Context c) {
            super(c);
            arc.setStyle(Paint.Style.STROKE);
            arc.setStrokeCap(Paint.Cap.ROUND);
            core.setStyle(Paint.Style.FILL);
            ping.setStyle(Paint.Style.STROKE);
            txt.setTypeface(Ui.sansBold);
            txt.setTextSize(Ui.sp(18));
            txt.setLetterSpacing(0.04f);
        }

        void ping(int c) {
            color = c;
            pingAt = SystemClock.uptimeMillis();
            invalidate();
        }

        @Override
        protected void onMeasure(int w, int h) {
            float tw = txt.measureText("SOND") + txt.measureText("e") + txt.measureText(" Tune");
            setMeasuredDimension((int) (Ui.dpf(28 + 10) + tw + Ui.dpf(4)), Ui.dp(32));
        }

        @Override
        protected void onDraw(Canvas c) {
            float s = Ui.dpf(28) / 28f;
            float top = (getHeight() - Ui.dpf(28)) / 2f;
            c.save();
            c.translate(0, top);
            c.scale(s, s);
            arc.setColor(Ui.ACCENT);
            arc.setStrokeWidth(1.6f);
            core.setColor(Ui.ACCENT);
            c.drawCircle(14, 14, 2.6f, core);
            o.set(14 - 6.4f, 14 - 6.4f, 14 + 6.4f, 14 + 6.4f);
            c.drawArc(o, 135, 90, false, arc);
            c.drawArc(o, -45, 90, false, arc);
            arc.setAlpha(140);
            o.set(14 - 11, 14 - 11, 14 + 11, 14 + 11);
            c.drawArc(o, 135, 90, false, arc);
            c.drawArc(o, -45, 90, false, arc);
            if (pingAt > 0) {
                float t = (SystemClock.uptimeMillis() - pingAt) / 900f;
                if (t < 1) {
                    ping.setColor(Ui.alpha(color, 1 - t));
                    ping.setStrokeWidth(1.5f);
                    c.drawCircle(14, 14, 3 + t * 16, ping);
                    postInvalidateOnAnimation();
                } else {
                    pingAt = -1;
                }
            }
            c.restore();
            float x = Ui.dpf(28 + 10);
            float y = getHeight() / 2f - (txt.descent() + txt.ascent()) / 2f;
            txt.setColor(Ui.TEXT);
            c.drawText("SOND", x, y, txt);
            x += txt.measureText("SOND");
            txt.setColor(Ui.ACCENT);
            c.drawText("e", x, y, txt);
            x += txt.measureText("e");
            txt.setColor(Ui.TEXT);
            c.drawText(" Tune", x, y, txt);
        }
    }

    static final int HEART = 0, SLIDERS = 1, CHEVRON = 2, GLOBE = 3;

    static final class Icon extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int kind;
        private final float size;

        Icon(Context c, int kind, int color, float sizeDp) {
            super(c);
            this.kind = kind;
            this.size = sizeDp;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStrokeWidth(1.7f);
            p.setColor(color);
            build();
        }

        private void build() {
            path.reset();
            switch (kind) {
                case HEART:
                    path.moveTo(12, 20);
                    path.cubicTo(12, 20, 4, 15, 4, 9.5f);
                    path.cubicTo(4, 7, 6, 5, 8.5f, 5);
                    path.cubicTo(10.2f, 5, 11.4f, 6, 12, 7.2f);
                    path.cubicTo(12.6f, 6, 13.8f, 5, 15.5f, 5);
                    path.cubicTo(18, 5, 20, 7, 20, 9.5f);
                    path.cubicTo(20, 15, 12, 20, 12, 20);
                    path.close();
                    break;
                case SLIDERS:
                    path.moveTo(4, 6); path.lineTo(14, 6);
                    path.moveTo(4, 12); path.lineTo(20, 12);
                    path.moveTo(4, 18); path.lineTo(11, 18);
                    path.addCircle(17, 6, 2, Path.Direction.CW);
                    path.addCircle(14, 18, 2, Path.Direction.CW);
                    break;
                case GLOBE:
                    path.addCircle(12, 12, 8, Path.Direction.CW);
                    path.addOval(new RectF(8.2f, 4, 15.8f, 20), Path.Direction.CW);
                    path.moveTo(4, 12); path.lineTo(20, 12);
                    break;
                default:
                    path.moveTo(7, 10); path.lineTo(12, 15); path.lineTo(17, 10);
                    break;
            }
        }

        @Override
        protected void onMeasure(int w, int h) {
            int s = Ui.dp(size);
            setMeasuredDimension(s + getPaddingLeft() + getPaddingRight(), s + getPaddingTop() + getPaddingBottom());
        }

        @Override
        protected void onDraw(Canvas c) {
            float s = Ui.dpf(size) / 24f;
            c.save();
            c.translate(getPaddingLeft(), getPaddingTop());
            c.scale(s, s);
            c.drawPath(path, p);
            c.restore();
        }
    }
}
