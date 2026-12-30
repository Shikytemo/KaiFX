package com.kaifx;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class HeroAvatarView extends View {
    private static final Map<String, Bitmap> CACHE = new ConcurrentHashMap<>();
    private Hero hero;
    private Bitmap bitmap;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean detail = false;
    private float radiusDp = 20f;

    public HeroAvatarView(Context c) {
        super(c);
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTypeface(Typeface.create(Ui.head(c), Typeface.BOLD));
    }

    public void setDetail(boolean d) { detail = d; }
    public void setRadiusDp(float r) { radiusDp = r; invalidate(); }
    public void setHero(Hero h) {
        hero = h;
        bitmap = null;
        if (h != null && h.img != null && !h.img.isEmpty()) {
            bitmap = CACHE.get(h.img);
            if (bitmap == null) {
                try (InputStream is = getContext().getAssets().open(h.img)) {
                    bitmap = BitmapFactory.decodeStream(is);
                    if (bitmap != null) CACHE.put(h.img, bitmap);
                } catch (Exception ignored) {}
            }
        }
        invalidate();
    }

    public static int roleColor(String role) {
        if (role == null) return 0xFFA1A1AA;
        switch (role.toLowerCase()) {
            case "assassin": return 0xFFA78BFA;
            case "fighter": return 0xFF2DD4BF;
            case "mage": return 0xFF60A5FA;
            case "marksman": return 0xFFE879F9;
            case "support": return 0xFF34D399;
            case "tank": return 0xFFFBBF24;
            default: return 0xFFA1A1AA;
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float r = Ui.dpf(getContext(), radiusDp);
        Path clip = new Path();
        clip.addRoundRect(new RectF(0, 0, w, h), r, r, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clip);

        int rc = roleColor(hero == null ? "" : hero.role);
        if (bitmap != null) {
            float scale = Math.max(w / (float) bitmap.getWidth(), h / (float) bitmap.getHeight());
            float dw = bitmap.getWidth() * scale, dh = bitmap.getHeight() * scale;
            float dx = (w - dw) / 2f, dy = (h - dh) / 2f;
            canvas.drawBitmap(bitmap, null, new RectF(dx, dy, dx + dw, dy + dh), p);
        } else {
            p.setShader(new LinearGradient(0, 0, w, h,
                    blend(rc, 0xFF151519, 0.55f), 0xFF121216, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, p);
            p.setShader(null);
            // decorative rings / hex
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Ui.dpf(getContext(), 1.2f));
            p.setColor(withAlpha(rc, 90));
            float rr = Math.min(w, h) * 0.42f;
            canvas.drawCircle(w * 0.78f, h * 0.2f, rr, p);
            canvas.drawCircle(w * 0.78f, h * 0.2f, rr * 0.7f, p);
            p.setStyle(Paint.Style.FILL);
            txt.setColor(withAlpha(rc, 210));
            txt.setTextSize(Math.min(w, h) * 0.48f);
            String initial = hero == null || hero.name.isEmpty() ? "?" : hero.name.substring(0, 1).toUpperCase();
            Paint.FontMetrics fm = txt.getFontMetrics();
            canvas.drawText(initial, w / 2f, h / 2f - (fm.ascent + fm.descent) / 2f, txt);
        }

        // scrim bottom
        int scrimTop = detail ? (int) (h * 0.42f) : (int) (h * 0.55f);
        p.setShader(new LinearGradient(0, scrimTop, 0, h,
                new int[]{0x0009090B, detail ? 0xE609090B : 0x9909090B},
                new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, scrimTop, w, h, p);
        // top scrim for detail top buttons
        if (detail) {
            p.setShader(new LinearGradient(0, 0, 0, h * 0.35f, 0x8809090B, 0x0009090B, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h * 0.35f, p);
        }
        p.setShader(null);
        canvas.restore();
    }

    private static int blend(int c1, int c2, float t) {
        return Color.rgb(
                (int) (Color.red(c1) * t + Color.red(c2) * (1 - t)),
                (int) (Color.green(c1) * t + Color.green(c2) * (1 - t)),
                (int) (Color.blue(c1) * t + Color.blue(c2) * (1 - t)));
    }
    private static int withAlpha(int c, int a) { return Color.argb(a, Color.red(c), Color.green(c), Color.blue(c)); }
}
