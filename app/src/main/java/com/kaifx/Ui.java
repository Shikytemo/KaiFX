package com.kaifx;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Map;

public class Ui {
    public static final int C_GROUND = 0xFF09090B;
    public static final int C_SURFACE = 0xFF111115;
    public static final int C_CONTAINER = 0xFF18181D;
    public static final int C_CONTAINER_HIGH = 0xFF222229;
    public static final int C_TEXT = 0xFFF8FAFC;
    public static final int C_TEXT2 = 0xFFCBD5E1;
    public static final int C_MUTED = 0xFF94A3B8;
    public static final int C_PRIMARY = 0xFFE4E4E7;
    public static final int C_SUCCESS = 0xFF34D399;
    public static final int C_WARN = 0xFFFBBF24;
    public static final int C_ERROR = 0xFFFB7185;
    public static final int C_OUTLINE = 0xFF475569;

    private static final Map<String, Typeface> FONTS = new HashMap<>();

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }
    public static float dpf(Context c, float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }
    public static int sp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, c.getResources().getDisplayMetrics()));
    }

    public static Typeface tf(Context c, String name) {
        String key = name;
        Typeface t = FONTS.get(key);
        if (t == null) {
            try { t = Typeface.createFromAsset(c.getApplicationContext().getAssets(), "fonts_ttf/" + name); }
            catch (Exception e) { t = Typeface.DEFAULT; }
            FONTS.put(key, t);
        }
        return t;
    }
    public static Typeface body(Context c) { return tf(c, "Inter.ttf"); }
    public static Typeface head(Context c) { return tf(c, "SpaceGrotesk.ttf"); }
    public static Typeface mono(Context c) { return tf(c, "SpaceMono.ttf"); }
    public static Typeface iconFont(Context c) { return tf(c, "MaterialSymbolsOutlined.ttf"); }

    public static TextView text(Context c, String s, float sizeSp, int color, Typeface tf) {
        TextView tv = new TextView(c);
        tv.setText(s);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        tv.setTypeface(tf);
        tv.setIncludeFontPadding(false);
        tv.setLineSpacing(0, 1.12f);
        return tv;
    }
    public static TextView title(Context c, String s, float sizeSp) {
        return text(c, s, sizeSp, C_TEXT, head(c));
    }
    public static TextView bodyText(Context c, String s, float sizeSp, int color) {
        return text(c, s, sizeSp, color, body(c));
    }
    public static TextView monoText(Context c, String s, float sizeSp, int color) {
        return text(c, s, sizeSp, color, mono(c));
    }
    public static TextView icon(Context c, String ligature, float sizeSp, int color) {
        TextView tv = new TextView(c);
        tv.setText(ligature);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        tv.setTypeface(iconFont(c));
        tv.setIncludeFontPadding(false);
        tv.setGravity(Gravity.CENTER);
        tv.setFontFeatureSettings("'liga' 1");
        tv.setPadding(0, 0, 0, 0);
        return tv;
    }
    public static FrameLayout iconBox(Context c, String ligature, float boxDp, float iconSp, int color) {
        FrameLayout box = new FrameLayout(c);
        box.setLayoutParams(new LinearLayout.LayoutParams(dp(c, boxDp), dp(c, boxDp)));
        box.setBackground(roundBg(0x12FFFFFF, boxDp * 0.32f, 0x30FFFFFF, 1));
        TextView iv = icon(c, ligature, iconSp, color);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(c, boxDp), dp(c, boxDp));
        lp.gravity = Gravity.CENTER;
        box.addView(iv, lp);
        return box;
    }

    public static GlassDrawable glass(Context c, float radiusDp) {
        return new GlassDrawable(dpf(c, radiusDp), 100);
    }
    public static GlassDrawable glassOpacity(Context c, float radiusDp, int opacityPercent) {
        return new GlassDrawable(dpf(c, radiusDp), opacityPercent);
    }

    public static GradientDrawable roundBg(int color, float radiusDp, int strokeColor, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dpfApp(radiusDp));
        if (strokeColor != 0) g.setStroke(Math.max(1, Math.round(strokeDp)), strokeColor);
        return g;
    }
    private static float dpfApp(float v) { return v * 3f; } // caller only uses this for corner radius via px below

    public static GradientDrawable roundBg(Context c, int color, float radiusDp, int strokeColor, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dpf(c, radiusDp));
        if (strokeColor != 0) g.setStroke(Math.max(1, dp(c, strokeDp)), strokeColor);
        return g;
    }

    public static GradientDrawable accentBg(Context c, float radiusDp) {
        VaultStore s = VaultStore.get(c);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{s.accentA(), s.accentB()});
        g.setCornerRadius(dpf(c, radiusDp));
        return g;
    }
    public static GradientDrawable accentSoftBg(Context c, float radiusDp, int alpha) {
        VaultStore s = VaultStore.get(c);
        int a = Color.argb(alpha, Color.red(s.accentA()), Color.green(s.accentA()), Color.blue(s.accentA()));
        int b = Color.argb(alpha, Color.red(s.accentB()), Color.green(s.accentB()), Color.blue(s.accentB()));
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{a, b});
        g.setCornerRadius(dpf(c, radiusDp));
        g.setStroke(Math.max(1, dp(c, 1)), 0x40FFFFFF);
        return g;
    }

    public static LinearLayout card(Context c) {
        LinearLayout ll = new LinearLayout(c);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setBackground(glass(c, 28));
        ll.setElevation(dp(c, 6));
        ll.setClipToPadding(false);
        int pad = dp(c, 18);
        ll.setPadding(pad, pad, pad, pad);
        return ll;
    }
    public static LinearLayout card(Context c, int radiusDp, int padDp) {
        LinearLayout ll = new LinearLayout(c);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setBackground(glass(c, radiusDp));
        ll.setElevation(dp(c, 5));
        ll.setClipToPadding(false);
        int pad = dp(c, padDp);
        ll.setPadding(pad, pad, pad, pad);
        return ll;
    }

    public static LinearLayout row(Context c) {
        LinearLayout ll = new LinearLayout(c);
        ll.setOrientation(LinearLayout.HORIZONTAL);
        ll.setGravity(Gravity.CENTER_VERTICAL);
        return ll;
    }
    public static LinearLayout column(Context c) {
        LinearLayout ll = new LinearLayout(c);
        ll.setOrientation(LinearLayout.VERTICAL);
        return ll;
    }

    public static LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }
    public static LinearLayout.LayoutParams lpW(int w) { return new LinearLayout.LayoutParams(w, ViewGroup.LayoutParams.WRAP_CONTENT); }
    public static LinearLayout.LayoutParams lpMatch() { return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); }
    public static LinearLayout.LayoutParams lpMatchWeight(float w) { return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, w); }
    public static LinearLayout.LayoutParams lpWeightF(float w) { return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, w); }
    public static LinearLayout.LayoutParams lpWrap() { return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT); }

    public static TextView badge(Context c, String s, int color, boolean accent) {
        TextView tv = text(c, s, 10.5f, accent ? C_GROUND : color, body(c));
        tv.setTypeface(body(c), Typeface.BOLD);
        tv.setLetterSpacing(0.06f);
        tv.setAllCaps(true);
        tv.setGravity(Gravity.CENTER);
        int ph = dp(c, 10), pv = dp(c, 5);
        tv.setPadding(ph, pv, ph, pv);
        if (accent) tv.setBackground(accentBg(c, 999));
        else tv.setBackground(roundBg(c, Color.argb(28, Color.red(color), Color.green(color), Color.blue(color)),
                999, Color.argb(90, Color.red(color), Color.green(color), Color.blue(color)), 1));
        return tv;
    }

    public static LinearLayout statBar(Context c, int value, int colorA, int colorB) {
        LinearLayout track = new LinearLayout(c);
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setBackground(roundBg(c, 0x1CFFFFFF, 999, 0, 0));
        int h = dp(c, 7);
        track.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h));
        track.setWeightSum(100f);
        View fill = new View(c);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{colorA, colorB});
        g.setCornerRadius(h / 2f);
        fill.setBackground(g);
        track.addView(fill, new LinearLayout.LayoutParams(0, h, Math.max(1, value)));
        View rest = new View(c);
        track.addView(rest, new LinearLayout.LayoutParams(0, h, Math.max(0, 100 - value)));
        return track;
    }

    public static void applyPress(View v) {
        v.setOnTouchListener((view, ev) -> {
            if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                view.animate().scaleX(0.975f).scaleY(0.975f).setDuration(90).start();
            } else if (ev.getAction() == MotionEvent.ACTION_UP || ev.getAction() == MotionEvent.ACTION_CANCEL) {
                view.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
            }
            return false;
        });
    }

    public static void setMargins(View v, int l, int t, int r, int b) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) lp).setMargins(l, t, r, b);
            v.setLayoutParams(lp);
        }
    }
    public static void setMarginTop(View v, int top) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) lp).topMargin = top;
            v.setLayoutParams(lp);
        }
    }
    public static void setMarginBottom(View v, int bottom) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) lp).bottomMargin = bottom;
            v.setLayoutParams(lp);
        }
    }

    public static String pct(double d) {
        return String.format(java.util.Locale.US, "%.1f%%", d);
    }
    public static String pad2(int v) { return String.format(java.util.Locale.US, "%02d", v); }

    public static void animateIn(View v) {
        v.setAlpha(0f);
        v.setTranslationY(dpf(v.getContext(), 10));
        v.animate().alpha(1f).translationY(0f).setDuration(260).start();
    }
}
