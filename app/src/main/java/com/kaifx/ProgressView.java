package com.kaifx;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

public class ProgressView extends View {
    private float progress; // 0..100
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ProgressView(Context c) { super(c); }
    public void setProgress(float v) { progress = Math.max(0, Math.min(100, v)); invalidate(); }
    public float getProgress() { return progress; }

    @Override protected void onMeasure(int w, int h) {
        setMeasuredDimension(MeasureSpec.getSize(w), Ui.dp(getContext(), 10));
    }

    @Override protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        VaultStore s = VaultStore.get(getContext());
        float r = h / 2f;
        p.setShader(null);
        p.setColor(0x1FFFFFFF);
        canvas.drawRoundRect(0, 0, w, h, r, r, p);
        float fw = Math.max(h, w * progress / 100f);
        if (progress > 0) {
            p.setShader(new LinearGradient(0, 0, w, 0, s.accentA(), s.accentB(), Shader.TileMode.CLAMP));
            canvas.drawRoundRect(0, 0, Math.min(w, fw), h, r, r, p);
        }
    }
}
