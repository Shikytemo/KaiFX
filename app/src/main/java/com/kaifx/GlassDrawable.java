package com.kaifx;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

public class GlassDrawable extends Drawable {
    private final float radius;
    private final int alphaFactor; // 0-255
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint highlight = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();

    public GlassDrawable(float radiusPx, int opacityPercent) {
        this.radius = radiusPx;
        this.alphaFactor = Math.max(0, Math.min(255, (int) (255 * opacityPercent / 100f)));
        stroke.setStyle(Paint.Style.STROKE);
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        r.set(bounds);
        int topA = (int) (255 * 0.14f * alphaFactor / 255f);
        int bottomA = (int) (255 * 0.065f * alphaFactor / 255f);
        int cTop = Color.argb(topA, 255, 255, 255);
        int cBottom = Color.argb(bottomA, 255, 255, 255);
        fill.setShader(new LinearGradient(0, bounds.top, 0, bounds.bottom, cTop, cBottom, Shader.TileMode.CLAMP));
        int sa = (int) (255 * 0.19f * alphaFactor / 255f);
        stroke.setColor(Color.argb(sa, 255, 255, 255));
        stroke.setStrokeWidth(Math.max(1f, bounds.width() * 0.0026f));
        highlight.setShader(new LinearGradient(bounds.left, 0, bounds.right, 0,
                new int[]{Color.TRANSPARENT, Color.argb((int) (255 * 0.22f * alphaFactor / 255f), 255, 255, 255), Color.TRANSPARENT},
                new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
    }

    @Override
    public void draw(Canvas canvas) {
        float inset = stroke.getStrokeWidth() / 2f;
        RectF rr = new RectF(r.left + inset, r.top + inset, r.right - inset, r.bottom - inset);
        canvas.drawRoundRect(rr, radius, radius, fill);
        canvas.drawRoundRect(rr, radius, radius, stroke);
        float y = r.top + Math.max(2f, stroke.getStrokeWidth());
        canvas.drawLine(r.left + radius * 0.5f, y, r.right - radius * 0.5f, y, highlight);
    }

    @Override
    public void getOutline(Outline outline) {
        outline.setRoundRect(new Rect((int) r.left, (int) r.top, (int) r.right, (int) r.bottom), radius);
    }

    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter cf) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
