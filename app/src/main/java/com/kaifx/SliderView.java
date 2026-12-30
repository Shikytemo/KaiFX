package com.kaifx;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

public class SliderView extends View {
    public interface Listener { void onChanged(int value); }
    private int value = 85;
    private int min = 30, max = 100;
    private Listener listener;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public SliderView(Context c, int value) {
        super(c);
        this.value = value;
    }
    public void setListener(Listener l) { listener = l; }
    public void setValue(int v, boolean notify) {
        int nv = Math.max(min, Math.min(max, v));
        if (nv == value) return;
        value = nv;
        invalidate();
        if (notify && listener != null) listener.onChanged(value);
    }
    public int getValue() { return value; }
    public void setRange(int mn, int mx) { min = mn; max = mx; }

    @Override protected void onMeasure(int w, int h) {
        setMeasuredDimension(MeasureSpec.getSize(w), Ui.dp(getContext(), 44));
    }

    @Override protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        VaultStore s = VaultStore.get(getContext());
        float pad = Ui.dpf(getContext(), 9);
        float cy = h / 2f;
        float trackH = Ui.dpf(getContext(), 4);
        p.setShader(null);
        p.setColor(0x1FFFFFFF);
        canvas.drawRoundRect(pad, cy - trackH / 2, w - pad, cy + trackH / 2, trackH / 2, trackH / 2, p);
        float frac = (value - min) / (float) (max - min);
        float x = pad + (w - 2 * pad) * frac;
        p.setShader(new LinearGradient(pad, 0, w - pad, 0, s.accentA(), s.accentB(), Shader.TileMode.CLAMP));
        canvas.drawRoundRect(pad, cy - trackH / 2, x, cy + trackH / 2, trackH / 2, trackH / 2, p);
        p.setShader(null);
        p.setColor(0xFF0B0B10);
        canvas.drawCircle(x, cy, Ui.dpf(getContext(), 10), p);
        p.setColor(0xFFF8FAFC);
        canvas.drawCircle(x, cy, Ui.dpf(getContext(), 7), p);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE) {
            float pad = Ui.dpf(getContext(), 9);
            float frac = (e.getX() - pad) / Math.max(1f, getWidth() - 2 * pad);
            frac = Math.max(0f, Math.min(1f, frac));
            setValue(Math.round(min + (max - min) * frac), true);
            return true;
        }
        return true;
    }
}
