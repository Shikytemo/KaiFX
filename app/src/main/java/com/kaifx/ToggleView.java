package com.kaifx;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

public class ToggleView extends View {
    public interface Listener { void onChanged(boolean on); }
    private boolean checked;
    private float anim = 0f;
    private Listener listener;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ToggleView(Context c, boolean checked) {
        super(c);
        this.checked = checked;
        anim = checked ? 1f : 0f;
        setClickable(true);
        setOnClickListener(v -> setChecked(!this.checked, true));
    }
    public boolean isChecked() { return checked; }
    public void setListener(Listener l) { listener = l; }
    public void setChecked(boolean v, boolean notify) {
        if (checked == v) return;
        checked = v;
        ValueAnimator a = ValueAnimator.ofFloat(anim, v ? 1f : 0f);
        a.setDuration(180);
        a.addUpdateListener(an -> { anim = (float) an.getAnimatedValue(); invalidate(); });
        a.start();
        if (notify && listener != null) listener.onChanged(v);
    }

    @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(Ui.dp(getContext(), 48), Ui.dp(getContext(), 30));
    }

    @Override protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        VaultStore s = VaultStore.get(getContext());
        float r = h / 2f;
        // track
        p.setShader(null);
        if (anim > 0.01f) {
            int a = blend(Color.argb(30, 255, 255, 255), s.accentA(), anim);
            int b = blend(Color.argb(30, 255, 255, 255), s.accentB(), anim);
            p.setShader(new LinearGradient(0, 0, w, 0, a, b, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(0, 0, w, h, r, r, p);
        }
        if (anim < 0.99f) {
            p.setShader(null);
            p.setColor(Color.argb((int) (30 * (1 - anim)), 255, 255, 255));
            canvas.drawRoundRect(0, 0, w, h, r, r, p);
        }
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Ui.dpf(getContext(), 1f));
        p.setColor(0x33FFFFFF);
        canvas.drawRoundRect(0.5f, 0.5f, w - 0.5f, h - 0.5f, r, r, p);
        p.setStyle(Paint.Style.FILL);
        float knobR = h * 0.36f;
        float minX = r, maxX = w - r;
        float cx = minX + (maxX - minX) * anim;
        p.setColor(0xFFF8FAFC);
        canvas.drawCircle(cx, h / 2f, knobR, p);
    }

    private static int blend(int c1, int c2, float t) {
        return Color.argb(
                (int) (Color.alpha(c1) * (1 - t) + Color.alpha(c2) * t),
                (int) (Color.red(c1) * (1 - t) + Color.red(c2) * t),
                (int) (Color.green(c1) * (1 - t) + Color.green(c2) * t),
                (int) (Color.blue(c1) * (1 - t) + Color.blue(c2) * t));
    }
}
