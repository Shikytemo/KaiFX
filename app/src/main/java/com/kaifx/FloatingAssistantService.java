package com.kaifx;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

public class FloatingAssistantService extends Service {
    public static volatile boolean running = false;
    private WindowManager wm;
    private FrameLayout orbView;
    private WindowManager.LayoutParams orbLp;
    private FrameLayout panelRoot;
    private WindowManager.LayoutParams panelLp;
    private int orbX, orbY;
    private Hero overlayHero;
    private LinearLayout contentHolder;
    private String mode = "quick";
    private EditText searchField;

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return; }
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(NotificationHelper.ID_OVERLAY, NotificationHelper.overlayNotification(this),
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            } else {
                startForeground(NotificationHelper.ID_OVERLAY, NotificationHelper.overlayNotification(this));
            }
        } catch (Exception e) { stopSelf(); return; }
        overlayHero = DataRepository.get(this).byId("ling");
        if (overlayHero == null) overlayHero = DataRepository.get(this).all().get(0);
        orbX = Ui.dp(this, 12);
        orbY = Ui.dp(this, 180);
        showOrb();
        running = true;
    }

    private void showOrb() {
        if (orbView != null) return;
        orbView = new FrameLayout(this);
        VaultStore s = VaultStore.get(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(0xE615151A);
        bg.setStroke(Math.max(1, Ui.dp(this, 1)), s.accentA());
        orbView.setBackground(bg);
        orbView.setElevation(Ui.dp(this, 10));

        LogoView logo = new LogoView(this);
        FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(Ui.dp(this, 34), Ui.dp(this, 34));
        llp.gravity = Gravity.CENTER;
        orbView.addView(logo, llp);
        TextView spark = Ui.icon(this, "auto_awesome", 12f, s.accentB());
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(Ui.dp(this, 16), Ui.dp(this, 16));
        slp.gravity = Gravity.TOP | Gravity.END;
        slp.setMargins(0, Ui.dp(this, 7), Ui.dp(this, 7), 0);
        orbView.addView(spark, slp);

        orbLp = new WindowManager.LayoutParams(
                Ui.dp(this, 62), Ui.dp(this, 62),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        orbLp.gravity = Gravity.TOP | Gravity.START;
        orbLp.x = orbX; orbLp.y = orbY;

        final float[] down = new float[2];
        final int[] start = new int[2];
        final boolean[] moved = {false};
        final int slop = Ui.dp(this, 6);
        orbView.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                down[0] = e.getRawX(); down[1] = e.getRawY();
                start[0] = orbLp.x; start[1] = orbLp.y;
                moved[0] = false;
                return true;
            } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                float dx = e.getRawX() - down[0], dy = e.getRawY() - down[1];
                if (Math.abs(dx) > slop || Math.abs(dy) > slop) moved[0] = true;
                if (moved[0]) {
                    orbLp.x = start[0] + (int) dx;
                    orbLp.y = start[1] + (int) dy;
                    try { wm.updateViewLayout(orbView, orbLp); } catch (Exception ignored) {}
                }
                return true;
            } else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) {
                orbX = orbLp.x; orbY = orbLp.y;
                if (!moved[0]) showPanel();
                return true;
            }
            return false;
        });
        try { wm.addView(orbView, orbLp); } catch (Exception e) { stopSelf(); }
    }

    private void removeOrb() {
        if (orbView != null) {
            try { wm.removeView(orbView); } catch (Exception ignored) {}
            orbView = null;
        }
    }

    private void showPanel() {
        if (panelRoot != null) return;
        removeOrb();
        panelRoot = new FrameLayout(this);
        panelRoot.setBackgroundColor(0x66000000);
        panelRoot.setOnClickListener(v -> hidePanel());

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.gravity = Gravity.CENTER;
        slp.setMargins(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        panelRoot.addView(scroll, slp);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.glassOpacity(this, 28, VaultStore.get(this).overlayOpacity()));
        card.setElevation(Ui.dp(this, 12));
        card.setPadding(Ui.dp(this, 18), Ui.dp(this, 16), Ui.dp(this, 18), Ui.dp(this, 16));
        card.setOnClickListener(v -> {});
        scroll.addView(card, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout header = Ui.row(this);
        header.addView(Ui.icon(this, "auto_awesome", 18f, VaultStore.get(this).accentA()));
        TextView title = Ui.title(this, "KaiFX Orb", 18f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = Ui.dp(this, 8);
        header.addView(title, tlp);
        TextView auto = Ui.monoText(this, "AUTO", 9f, HeroScreenCaptureService.running ? Ui.C_SUCCESS : Ui.C_TEXT2);
        auto.setBackground(Ui.glass(this, 999));
        auto.setPadding(Ui.dp(this, 8), Ui.dp(this, 5), Ui.dp(this, 8), Ui.dp(this, 5));
        auto.setOnClickListener(v -> {
            startActivity(new Intent(FloatingAssistantService.this, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    .putExtra("screen", "capture"));
            hidePanel();
        });
        header.addView(auto);
        LinearLayout.LayoutParams autoLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        autoLp.rightMargin = Ui.dp(this, 6);
        auto.setLayoutParams(autoLp);
        TextView pill = Ui.monoText(this, "IN-GAME", 9f, Ui.C_TEXT2);
        pill.setBackground(Ui.glass(this, 999));
        pill.setPadding(Ui.dp(this, 8), Ui.dp(this, 5), Ui.dp(this, 8), Ui.dp(this, 5));
        header.addView(pill);
        FrameLayout collapse = new FrameLayout(this);
        collapse.setBackground(Ui.glass(this, 99));
        collapse.addView(Ui.icon(this, "close_fullscreen", 16f, Ui.C_TEXT), new FrameLayout.LayoutParams(Ui.dp(this, 32), Ui.dp(this, 32)));
        collapse.setOnClickListener(v -> hidePanel());
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(Ui.dp(this, 34), Ui.dp(this, 34));
        clp.leftMargin = Ui.dp(this, 8);
        header.addView(collapse, clp);
        card.addView(header, Ui.lpMatch());

        // search box
        LinearLayout searchBox = Ui.row(this);
        searchBox.setBackground(Ui.glass(this, 16));
        searchBox.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 10), 0);
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 46));
        sblp.topMargin = Ui.dp(this, 14);
        card.addView(searchBox, sblp);
        searchBox.addView(Ui.icon(this, "search", 18f, Ui.C_MUTED));
        searchField = new EditText(this);
        searchField.setHint("Quick lookup hero…");
        searchField.setHintTextColor(Ui.C_MUTED);
        searchField.setTextColor(Ui.C_TEXT);
        searchField.setTextSize(13f);
        searchField.setTypeface(Ui.body(this));
        searchField.setBackground(null);
        searchField.setSingleLine(true);
        searchField.setPadding(Ui.dp(this, 8), 0, 0, 0);
        searchBox.addView(searchField, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        searchField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                String q = s.toString().trim();
                if (q.isEmpty()) {
                    overlayHero = DataRepository.get(FloatingAssistantService.this).byId("ling");
                } else {
                    Hero found = DataRepository.get(FloatingAssistantService.this).byName(q);
                    if (found != null) overlayHero = found;
                    else {
                        for (Hero h : DataRepository.get(FloatingAssistantService.this).all()) {
                            if (h.name.toLowerCase().contains(q.toLowerCase())) { overlayHero = h; break; }
                        }
                    }
                }
                mode = "quick";
                refreshContent();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        contentHolder = new LinearLayout(this);
        contentHolder.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams chlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chlp.topMargin = Ui.dp(this, 14);
        card.addView(contentHolder, chlp);

        TextView footer = Ui.bodyText(this, "Tap outside to collapse back to KaiFX Orb", 10.5f, Ui.C_MUTED);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = Ui.dp(this, 12);
        card.addView(footer, flp);

        panelLp = new WindowManager.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        panelLp.gravity = Gravity.TOP | Gravity.START;
        panelLp.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
        try { wm.addView(panelRoot, panelLp); } catch (Exception e) { hidePanel(); }
        refreshContent();
    }

    private void refreshContent() {
        if (contentHolder == null) return;
        contentHolder.removeAllViews();
        if (overlayHero == null) {
            contentHolder.addView(Ui.bodyText(this, "No hero found.", 13f, Ui.C_TEXT2));
            return;
        }
        Hero h = overlayHero;
        VaultStore s = VaultStore.get(this);

        LinearLayout heroRow = Ui.row(this);
        HeroAvatarView avatar = new HeroAvatarView(this);
        avatar.setRadiusDp(14);
        avatar.setHero(h);
        heroRow.addView(avatar, new LinearLayout.LayoutParams(Ui.dp(this, 62), Ui.dp(this, 82)));
        LinearLayout info = Ui.column(this);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ilp.leftMargin = Ui.dp(this, 12);
        heroRow.addView(info, ilp);
        TextView name = Ui.title(this, h.name, 22f);
        info.addView(name);
        TextView sub = Ui.bodyText(this, h.role + " • " + h.lane, 12f, Ui.C_TEXT2);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(this, 4);
        info.addView(sub, slp);
        TextView wr = Ui.monoText(this, Ui.pct(h.wr) + " WR  •  " + h.tier + " TIER", 11f, s.accentA());
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.topMargin = Ui.dp(this, 8);
        info.addView(wr, wlp);
        contentHolder.addView(heroRow, Ui.lpMatch());

        String weak = joinNames(h.weak);
        TextView counter = Ui.bodyText(this, "Counter: " + (weak.isEmpty() ? "None listed" : weak), 12f, Ui.C_TEXT2);
        LinearLayout.LayoutParams ctlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ctlp.topMargin = Ui.dp(this, 12);
        contentHolder.addView(counter, ctlp);

        LinearLayout actions = Ui.row(this);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = Ui.dp(this, 12);
        contentHolder.addView(actions, alp);
        String[] ids = {"counters", "combos", "build", "emblem"};
        String[] icons = {"compare_arrows", "bolt", "shield", "workspace_premium"};
        String[] labels = {"Counters", "Combos", "Build", "Emblem"};
        for (int i = 0; i < ids.length; i++) {
            boolean active = ids[i].equals(mode);
            LinearLayout chip = Ui.row(this);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(Ui.dp(this, 8), Ui.dp(this, 9), Ui.dp(this, 8), Ui.dp(this, 9));
            chip.setBackground(active ? Ui.accentBg(this, 999) : Ui.glass(this, 999));
            int col = active ? Ui.C_GROUND : Ui.C_TEXT2;
            chip.addView(Ui.icon(this, icons[i], 14f, col));
            TextView lb = Ui.bodyText(this, labels[i], 11f, col);
            lb.setTypeface(Ui.body(this), Typeface.BOLD);
            LinearLayout.LayoutParams lbp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lbp.leftMargin = Ui.dp(this, 4);
            chip.addView(lb, lbp);
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) chipLp.leftMargin = Ui.dp(this, 6);
            actions.addView(chip, chipLp);
            final String m = ids[i];
            chip.setOnClickListener(v -> { mode = m; refreshContent(); });
        }

        LinearLayout body = Ui.card(this, 18, 14);
        body.setBackground(Ui.glass(this, 18));
        body.setElevation(0);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(this, 12);
        contentHolder.addView(body, blp);

        if ("counters".equals(mode)) {
            body.addView(sectionLabel("Strong Against"));
            body.addView(chipFlow(h.strong, Ui.C_SUCCESS));
            body.addView(sectionLabel("Countered By"));
            body.addView(chipFlow(h.weak, Ui.C_ERROR));
            List<Hero> counters = DataRepository.get(this).countersFor(h.name);
            body.addView(sectionLabel("Picks Into " + h.name));
            if (counters.isEmpty()) body.addView(Ui.bodyText(this, "No hard counters listed.", 12f, Ui.C_TEXT2));
            else {
                StringBuilder c = new StringBuilder();
                for (Hero x : counters) { if (c.length() > 0) c.append(" • "); c.append(x.name); }
                body.addView(Ui.bodyText(this, c.toString(), 12.5f, Ui.C_TEXT));
            }
        } else if ("combos".equals(mode)) {
            if (h.combos.isEmpty()) body.addView(Ui.bodyText(this, "No combo data.", 12f, Ui.C_TEXT2));
            for (Hero.Combo c : h.combos) {
                TextView t = Ui.bodyText(this, c.name, 13f, Ui.C_TEXT);
                t.setTypeface(Ui.body(this), Typeface.BOLD);
                body.addView(t);
                TextView seq = Ui.monoText(this, c.sequence, 11f, s.accentA());
                LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                sl.topMargin = Ui.dp(this, 4);
                body.addView(seq, sl);
                TextView note = Ui.bodyText(this, c.note, 11.5f, Ui.C_TEXT2);
                LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                nl.topMargin = Ui.dp(this, 4);
                nl.bottomMargin = Ui.dp(this, 10);
                body.addView(note, nl);
            }
        } else if ("build".equals(mode)) {
            java.util.List<Hero> enemies = new java.util.ArrayList<>();
            for (String eid : ExtraScreens.draftEnemies) {
                Hero eh = DataRepository.get(this).byId(eid);
                if (eh != null) enemies.add(eh);
            }
            if (enemies.isEmpty()) {
                for (String wn : h.weak) {
                    Hero eh = DataRepository.get(this).byName(wn);
                    if (eh != null) enemies.add(eh);
                }
            }
            GameData.CounterResult cr = GameData.counterBuild(enemies);
            body.addView(sectionLabel("Counter Items" + (enemies.isEmpty() ? "" : " vs " + joinHeroNames(enemies))));
            body.addView(Ui.bodyText(this, GameData.join(cr.items), 12.5f, Ui.C_TEXT), Ui.lpMatch());
            TextView reason = Ui.bodyText(this, cr.reason + " • Use " + cr.emblem + " emblem", 11.5f, s.accentA());
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = Ui.dp(this, 6);
            rlp.bottomMargin = Ui.dp(this, 10);
            body.addView(reason, rlp);
            body.addView(sectionLabel("Meta Builds"));
            int idx = 0;
            for (Hero.Build b : h.builds) {
                LinearLayout row = Ui.row(this);
                row.addView(Ui.title(this, b.name, 14f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(Ui.monoText(this, Ui.pct(b.wr) + " WR", 11f, s.accentA()));
                body.addView(row, Ui.lpMatch());
                TextView items = Ui.bodyText(this, joinItems(b.items), 11.5f, Ui.C_TEXT2);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.topMargin = Ui.dp(this, 4);
                lp.bottomMargin = Ui.dp(this, 10);
                body.addView(items, lp);
                idx++;
                if (idx >= 2) break;
            }
        } else if ("emblem".equals(mode)) {
            String active = s.meta("emblem_active", GameData.roleForEmblem(h.role));
            body.addView(sectionLabel("Recommended Emblem"));
            body.addView(Ui.title(this, active, 16f), Ui.lpMatch());
            GameData.Emblem selected = null;
            for (GameData.Emblem e : GameData.emblems()) if (e.name.equals(active)) selected = e;
            if (selected == null) selected = GameData.emblems().get(0);
            TextView focus = Ui.bodyText(this, selected.focus + " • " + selected.desc, 11.5f, Ui.C_TEXT2);
            LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.topMargin = Ui.dp(this, 4);
            flp.bottomMargin = Ui.dp(this, 8);
            body.addView(focus, flp);
            body.addView(sectionLabel("Universal Talents"));
            for (String t : selected.talents) {
                TextView tv = Ui.bodyText(this, "•  " + t, 12.5f, Ui.C_TEXT);
                tv.setPadding(0, Ui.dp(this, 3), 0, Ui.dp(this, 3));
                body.addView(tv);
            }
            TextView hint = Ui.bodyText(this, "Active talents: " + (s.setMeta("talent_active").isEmpty() ? "None selected" : GameData.join(new java.util.ArrayList<>(s.setMeta("talent_active")))), 10.5f, Ui.C_MUTED);
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hlp.topMargin = Ui.dp(this, 6);
            body.addView(hint, hlp);
        } else {
            TextView comboTitle = Ui.bodyText(this, "Core Burst Combo", 12f, Ui.C_MUTED);
            body.addView(comboTitle);
            TextView combo = Ui.monoText(this, h.coreBurstCombo(), 12f, s.accentA());
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cl.topMargin = Ui.dp(this, 5);
            body.addView(combo, cl);
            if (!h.combos.isEmpty()) {
                TextView note = Ui.bodyText(this, h.combos.get(0).note, 12f, Ui.C_TEXT2);
                LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                nl.topMargin = Ui.dp(this, 6);
                body.addView(note, nl);
            }
        }
    }

    private TextView sectionLabel(String s) {
        TextView t = Ui.bodyText(this, s.toUpperCase(), 9.5f, Ui.C_MUTED);
        t.setTypeface(Ui.body(this), Typeface.BOLD);
        t.setLetterSpacing(0.06f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 6);
        lp.bottomMargin = Ui.dp(this, 6);
        t.setLayoutParams(lp);
        return t;
    }

    private View chipFlow(List<String> names, int color) {
        LinearLayout col = Ui.column(this);
        LinearLayout row = Ui.row(this);
        for (int i = 0; i < names.size(); i++) {
            TextView chip = Ui.bodyText(this, names.get(i), 11f, color);
            chip.setTypeface(Ui.body(this), Typeface.BOLD);
            chip.setPadding(Ui.dp(this, 9), Ui.dp(this, 5), Ui.dp(this, 9), Ui.dp(this, 5));
            chip.setBackground(Ui.roundBg(this, Color.argb(30, Color.red(color), Color.green(color), Color.blue(color)), 999,
                    Color.argb(90, Color.red(color), Color.green(color), Color.blue(color)), 1));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = Ui.dp(this, 6);
            row.addView(chip, lp);
            if ((i + 1) % 3 == 0) { col.addView(row); row = Ui.row(this); }
        }
        if (row.getChildCount() > 0) col.addView(row);
        if (names.isEmpty()) col.addView(Ui.bodyText(this, "None", 12f, Ui.C_TEXT2));
        return col;
    }

    private static String joinHeroNames(List<Hero> heroes) {
        StringBuilder sb = new StringBuilder();
        for (Hero h : heroes) { if (sb.length() > 0) sb.append(", "); sb.append(h.name); }
        return sb.toString();
    }
    private static String joinNames(List<String> names) {
        StringBuilder sb = new StringBuilder();
        for (String s : names) { if (sb.length() > 0) sb.append(", "); sb.append(s); }
        return sb.toString();
    }
    private static String joinItems(List<String> items) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (String s : items) {
            if (i > 0) sb.append(" • ");
            sb.append(s);
            i++;
            if (i >= 6) break;
        }
        return sb.toString();
    }

    private void hidePanel() {
        if (panelRoot != null) {
            try { wm.removeView(panelRoot); } catch (Exception ignored) {}
            panelRoot = null;
            contentHolder = null;
            searchField = null;
        }
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(orbView == null ? new View(this).getWindowToken() : orbView.getWindowToken(), 0);
        showOrb();
    }

    @Override public void onDestroy() {
        running = false;
        removeOrb();
        if (panelRoot != null) { try { wm.removeView(panelRoot); } catch (Exception ignored) {} panelRoot = null; }
        super.onDestroy();
    }
}
