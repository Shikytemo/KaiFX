package com.kaifx;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

public class LogoView extends View {
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path hex = new Path();

    public LogoView(Context c) {
        super(c);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTypeface(Typeface.create(Ui.head(c), Typeface.BOLD));
    }

    @Override protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        VaultStore s = VaultStore.get(getContext());
        float cx = w / 2f, cy = h / 2f;
        float r = Math.min(w, h) * 0.46f;
        hex.reset();
        for (int i = 0; i < 6; i++) {
            double ang = Math.toRadians(-90 + i * 60);
            float x = cx + (float) Math.cos(ang) * r;
            float y = cy + (float) Math.sin(ang) * r;
            if (i == 0) hex.moveTo(x, y); else hex.lineTo(x, y);
        }
        hex.close();
        int ca = s.accentA(), cb = s.accentB();
        Shader grad = new LinearGradient(0, 0, w, h, ca, cb, Shader.TileMode.CLAMP);
        fill.setShader(grad);
        fill.setAlpha(26);
        canvas.drawPath(hex, fill);
        stroke.setShader(grad);
        stroke.setStrokeWidth(Math.max(2f, w * 0.055f));
        canvas.drawPath(hex, stroke);
        fill.setAlpha(255);
        txt.setShader(grad);
        txt.setTextSize(h * 0.48f);
        Paint.FontMetrics fm = txt.getFontMetrics();
        float baseline = cy - (fm.ascent + fm.descent) / 2f;
        canvas.drawText("K", cx, baseline, txt);
        // prism highlight
        Paint hl = new Paint(Paint.ANTI_ALIAS_FLAG);
        hl.setColor(0x40FFFFFF);
        hl.setStrokeWidth(Math.max(1f, w * 0.012f));
        canvas.drawLine(cx - r * 0.6f, cy - r * 0.62f, cx + r * 0.3f, cy - r * 0.83f, hl);
    }
}
