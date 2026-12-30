package com.kaifx;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

public class AuroraBackgroundView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int w, h;

    public AuroraBackgroundView(Context c) {
        super(c);
        setWillNotDraw(false);
    }

    @Override protected void onSizeChanged(int width, int height, int oldw, int oldh) {
        w = width; h = height;
    }

    @Override protected void onDraw(Canvas canvas) {
        VaultStore s = VaultStore.get(getContext());
        int a = s.accentA(), b = s.accentB();
        paint.setShader(new LinearGradient(0, 0, 0, h, 0xFF09090B, 0xFF0B0B10, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);

        paint.setShader(new RadialGradient(w * 0.08f, h * 0.03f, w * 0.82f,
                new int[]{withAlpha(a, 44), withAlpha(a, 0)}, new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);

        paint.setShader(new RadialGradient(w * 0.98f, h * 0.28f, w * 0.9f,
                new int[]{withAlpha(b, 50), withAlpha(b, 0)}, new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);

        paint.setShader(new RadialGradient(w * 0.05f, h * 0.82f, w * 0.82f,
                new int[]{0x2A3B82F6, 0x003B82F6}, new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);

        // subtle top haze
        paint.setShader(new LinearGradient(0, 0, 0, Ui.dpf(getContext(), 180), 0x14FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, Ui.dpf(getContext(), 180), paint);
        paint.setShader(null);
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }
}
