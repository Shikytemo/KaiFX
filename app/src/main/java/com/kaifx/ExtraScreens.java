package com.kaifx;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Additional KaiFX Pro screens: Skin Suite, Emotes, Tower, Equipment, Emblems, Draft, Reports. */
public class ExtraScreens {
    public static String emoteTab = "Battle Emotes";
    public static String towerTab = "All";
    public static String equipGroup = "All";
    public static String emblemTab = "Emblem Sets";
    public static String draftAlly = "ling";
    public static final List<String> draftEnemies = new ArrayList<>();
    public static String skinFilter = "All";
    public static String ceName = "", ceImageUri = "", ceAudioUri = "";
    public static String bugType = "Bug", bugTitle = "", bugDesc = "", bugImageUri = "";

    final static String[] ACCENT_FALLBACK = {"#22D3EE", "#A78BFA", "#34D399", "#FBBF24", "#F472B6"};

    private static int dp(Context c, float v) { return Ui.dp(c, v); }

    private static ScrollView wrapScroll(Context c, LinearLayout child) {
        ScrollView sv = new ScrollView(c);
        sv.setFillViewport(true);
        sv.setVerticalScrollBarEnabled(false);
        sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        sv.addView(child, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return sv;
    }

    private static LinearLayout contentColumn(Context c) {
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        int px = dp(c, 20);
        col.setPadding(px, dp(c, 8), px, dp(c, 28));
        return col;
    }

    private static void gap(LinearLayout col, Context c, float d) {
        View v = new View(c);
        col.addView(v, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, d)));
    }

    private static LinearLayout sectionTitle(MainActivity a, String title, String right) {
        LinearLayout row = Ui.row(a);
        row.addView(Ui.title(a, title, 16f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (right != null) row.addView(Ui.monoText(a, right, 10.5f, a.store.accentA()));
        return row;
    }

    private static LinearLayout summaryCard(MainActivity a, String icon, String title, String big, String sub) {
        LinearLayout card = Ui.card(a, 24, 18);
        card.setLayoutParams(Ui.lpMatch());
        LinearLayout top = Ui.row(a);
        top.addView(Ui.iconBox(a, icon, 48, 24, a.store.accentA()), new LinearLayout.LayoutParams(dp(a, 48), dp(a, 48)));
        LinearLayout col = Ui.column(a);
        col.addView(Ui.title(a, title, 18f));
        TextView s = Ui.bodyText(a, sub, 11.5f, Ui.C_TEXT2);
        s.setPadding(0, dp(a, 3), 0, 0);
        col.addView(s);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(a, 12);
        top.addView(col, lp);
        card.addView(top, Ui.lpMatch());
        if (big != null) {
            TextView b = Ui.title(a, big, 26f);
            b.setTextColor(a.store.accentA());
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = dp(a, 12);
            card.addView(b, blp);
        }
        return card;
    }

    private static TextView pill(MainActivity a, String text, boolean selected, Runnable onClick) {
        TextView tv = Ui.bodyText(a, text, 11f, selected ? Ui.C_GROUND : Ui.C_TEXT2);
        tv.setTypeface(Ui.body(a), Typeface.BOLD);
        tv.setPadding(dp(a, 13), dp(a, 7), dp(a, 13), dp(a, 7));
        tv.setBackground(selected ? Ui.accentBg(a, 999) : Ui.glass(a, 999));
        if (onClick != null) {
            tv.setOnClickListener(v -> onClick.run());
            Ui.applyPress(tv);
        }
        return tv;
    }

    private static LinearLayout chipsRow(MainActivity a, String[] labels, String selected) {
        LinearLayout row = Ui.row(a);
        HorizontalScrollView hsv = new HorizontalScrollView(a);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.addView(row);
        return row;
    }

    private static EditText searchField(MainActivity a, String hint) {
        EditText e = new EditText(a);
        e.setHint(hint);
        e.setTextSize(13f);
        e.setTextColor(Ui.C_TEXT);
        e.setHintTextColor(Ui.C_MUTED);
        e.setBackground(Ui.glass(a, 16));
        e.setPadding(dp(a, 14), dp(a, 12), dp(a, 14), dp(a, 12));
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT);
        e.setTypeface(Ui.body(a));
        return e;
    }

    private static void filterCards(EditText search, List<View> cards, List<String> haystacks) {
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                String q = s.toString().trim().toLowerCase(Locale.US);
                for (int i = 0; i < cards.size(); i++) {
                    cards.get(i).setVisibility(q.isEmpty() || haystacks.get(i).contains(q) ? View.VISIBLE : View.GONE);
                }
            }
        });
    }

    private static TextView actionButton(MainActivity a, String label, boolean filled) {
        return actionButton(a, label, filled, () -> {});
    }

    private static TextView actionButton(MainActivity a, String label, boolean filled, Runnable onClick) {
        TextView b = Ui.bodyText(a, label, 12f, filled ? Ui.C_GROUND : Ui.C_TEXT);
        b.setTypeface(Ui.body(a), Typeface.BOLD);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(a, 12), dp(a, 9), dp(a, 12), dp(a, 9));
        b.setBackground(filled ? Ui.accentBg(a, 999) : Ui.glass(a, 999));
        b.setOnClickListener(v -> onClick.run());
        Ui.applyPress(b);
        return b;
    }

    // ================= SKIN SUITE HOME =================
    public static View buildSkinsHome(MainActivity a) {
        LinearLayout col = contentColumn(a);
        List<Hero> heroes = a.repo.all();
        int totalSkins = GameData.estimatedTotalSkins(heroes);
        int deployed = SkinEngine.deployedHeroes(a).size();
        col.addView(summaryCard(a, "palette", "Skin Suite", null,
                "1,352 hero skins ready • " + heroes.size() + " heroes • full VFX & voice profiles"));
        gap(col, a, 12);

        LinearLayout stats = Ui.row(a);
        String[][] st = {{"SKINS", String.valueOf(totalSkins)}, {"DEPLOYED", String.valueOf(deployed)}, {"ENGINE", SkinEngine.optionsSummary(a)}};
        for (int i = 0; i < st.length; i++) {
            LinearLayout c = Ui.card(a, 16, 11);
            TextView lb = Ui.bodyText(a, st[i][0], 9f, Ui.C_MUTED);
            lb.setTypeface(Ui.body(a), Typeface.BOLD);
            c.addView(lb);
            TextView v = Ui.monoText(a, st[i][1], i == 2 ? 10f : 14f, Ui.C_TEXT);
            v.setPadding(0, dp(a, 5), 0, 0);
            c.addView(v);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = dp(a, 8);
            stats.addView(c, lp);
        }
        col.addView(stats);
        gap(col, a, 12);

        // Active Injected Skins (original AetherFX vault shortcut)
        if (deployed > 0) {
            col.addView(sectionTitle(a, "Active Injected Skins", deployed + " ACTIVE"));
            gap(col, a, 8);
            LinearLayout activeCard = Ui.card(a, 20, 12);
            activeCard.setLayoutParams(Ui.lpMatch());
            for (Hero h : heroes) {
                if (!SkinEngine.isDeployed(a, h)) continue;
                LinearLayout ar = Ui.row(a);
                ar.setPadding(dp(a, 4), dp(a, 6), dp(a, 4), dp(a, 6));
                LinearLayout ac = Ui.column(a);
                ac.addView(Ui.bodyText(a, h.name, 12.5f, Ui.C_TEXT));
                ac.addView(Ui.bodyText(a, SkinEngine.selectedSkin(a, h), 10f, Ui.C_MUTED));
                ar.addView(ac, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                TextView rm = actionButton(a, "Remove", false);
                rm.setOnClickListener(v -> {
                    SkinEngine.undeploy(a, h);
                    a.toast(h.name + " restored to stock");
                    a.render();
                });
                ar.addView(rm);
                activeCard.addView(ar, Ui.lpMatch());
            }
            col.addView(activeCard);
            gap(col, a, 8);
            col.addView(actionButton(a, "Reset All to Stock", false, () -> a.showGlassDialog("restore", "Reset to Stock",
                    "Remove all active skin profiles and restore every hero to stock?", "Restore", "Cancel",
                    () -> { String r = SkinEngine.restoreStock(a); a.toast(r); a.render(); }, null, a.store.accentA())), Ui.lpMatch());
            gap(col, a, 12);
        }

        LinearLayout quick = Ui.row(a);
        quick.addView(actionButton(a, "Skin Options", false, () -> a.openScreen("skin_options")), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        qlp.leftMargin = dp(a, 8);
        quick.addView(actionButton(a, "Injector", true, () -> {
            if (!a.repo.all().isEmpty()) a.openSkinHero(a.repo.all().get(0).id);
        }), qlp);
        col.addView(quick);
        gap(col, a, 14);

        col.addView(sectionTitle(a, "Hero Skin Library", heroes.size() + " HEROES"));
        gap(col, a, 8);
        EditText search = searchField(a, "Search hero for skin management...");
        col.addView(search, Ui.lpMatch());
        gap(col, a, 10);

        List<View> cards = new ArrayList<>();
        List<String> hay = new ArrayList<>();
        for (Hero h : heroes) {
            int idx = a.repo.indexOf(h.id);
            int count = GameData.quotaForIndex(idx);
            LinearLayout card = Ui.card(a, 18, 12);
            card.setLayoutParams(Ui.lpMatch());
            LinearLayout row = Ui.row(a);
            row.addView(avatar(a, h, 44), new LinearLayout.LayoutParams(dp(a, 44), dp(a, 44)));
            LinearLayout mid = Ui.column(a);
            mid.addView(Ui.title(a, h.name, 14.5f));
            TextView sub = Ui.bodyText(a, h.role + " • " + h.lane + " • " + count + " skins", 11f, Ui.C_TEXT2);
            sub.setPadding(0, dp(a, 3), 0, 0);
            mid.addView(sub);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            mlp.leftMargin = dp(a, 10);
            row.addView(mid, mlp);
            if (SkinEngine.isDeployed(a, h)) row.addView(Ui.badge(a, "ACTIVE", Ui.C_SUCCESS, false));
            else row.addView(Ui.icon(a, "chevron_right", 20f, Ui.C_MUTED));
            card.addView(row, Ui.lpMatch());
            card.setOnClickListener(v -> a.openSkinHero(h.id));
            Ui.applyPress(card);
            col.addView(card);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = dp(a, 8);
            card.setLayoutParams(clp);
            cards.add(card);
            hay.add(h.name.toLowerCase(Locale.US) + " " + h.role.toLowerCase(Locale.US));
        }
        filterCards(search, cards, hay);
        return wrapScroll(a, col);
    }

    private static FrameLayout avatar(MainActivity a, Hero h, int sizeDp) {
        FrameLayout fr = new FrameLayout(a);
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Ui.accentSoftBg(a, 16, 80).getColor() == null ? a.store.accentA() : 0x3322D3EE, 0x3394A3B8});
        fr.setBackground(Ui.accentSoftBg(a, 14, 40));
        TextView initials = Ui.title(a, initials(h.name), 11f);
        initials.setGravity(Gravity.CENTER);
        initials.setTextColor(a.store.accentA());
        fr.addView(initials, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return fr;
    }

    private static String initials(String n) {
        if (n == null || n.isEmpty()) return "?";
        String[] p = n.trim().split("\\s+");
        if (p.length == 1) return p[0].substring(0, Math.min(2, p[0].length())).toUpperCase(Locale.US);
        return (p[0].charAt(0) + "" + p[1].charAt(0)).toUpperCase(Locale.US);
    }

    // ================= SKIN HERO DETAIL =================
    public static View buildSkinDetail(MainActivity a) {
        Hero h = a.repo.byId(a.extraHeroId);
        if (h == null) { a.toast("Hero not found"); a.goBack(); return new View(a); }
        LinearLayout col = contentColumn(a);
        col.addView(skinHeroHeader(a, h));
        gap(col, a, 12);
        addSkinBlocks(a, col, h);
        return wrapScroll(a, col);
    }

    private static View skinHeroHeader(MainActivity a, Hero h) {
        LinearLayout card = Ui.card(a, 24, 18);
        card.setLayoutParams(Ui.lpMatch());
        LinearLayout top = Ui.row(a);
        top.addView(avatar(a, h, 52), new LinearLayout.LayoutParams(dp(a, 52), dp(a, 52)));
        LinearLayout c = Ui.column(a);
        c.addView(Ui.title(a, h.name, 20f));
        TextView sub = Ui.bodyText(a, h.role + " • " + h.lane + " • " + GameData.skinsFor(h, a.repo.indexOf(h.id)).size() + " skins", 11.5f, Ui.C_TEXT2);
        sub.setPadding(0, dp(a, 3), 0, 0);
        c.addView(sub);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(a, 12);
        top.addView(c, lp);
        card.addView(top, Ui.lpMatch());
        TextView sel = Ui.bodyText(a, "Selected: " + SkinEngine.selectedSkin(a, h), 12f, a.store.accentA());
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(a, 10);
        card.addView(sel, slp);
        String dep = a.store.meta(SkinEngine.deployedKey(h.id), "");
        TextView status = Ui.bodyText(a, dep.isEmpty() ? "Not deployed • profile staged in KaiFX" : dep, 11f, dep.isEmpty() ? Ui.C_MUTED : Ui.C_SUCCESS);
        status.setPadding(0, dp(a, 4), 0, 0);
        card.addView(status, Ui.lpMatch());
        return card;
    }

    /** Called from Screens.buildHeroDetail for the Skins tab. */
    public static void addHeroSkinsInline(MainActivity a, LinearLayout body, Hero h) {
        addSkinBlocks(a, body, h);
    }

    private static void addSkinBlocks(MainActivity a, LinearLayout col, Hero h) {
        // Engine scan + quick actions
        SkinEngine.ScanResult scan = SkinEngine.scan(a);
        LinearLayout scanCard = Ui.card(a, 20, 14);
        scanCard.setLayoutParams(Ui.lpMatch());
        LinearLayout sr = Ui.row(a);
        sr.addView(Ui.iconBox(a, scan.found ? "verified" : "folder_off", 38, 19, scan.found ? Ui.C_SUCCESS : Ui.C_WARN));
        LinearLayout sc = Ui.column(a);
        sc.addView(Ui.bodyText(a, scan.found ? "MLBB data access" : "MLBB data protected", 13f, Ui.C_TEXT));
        TextView det = Ui.bodyText(a, scan.detail, 10.5f, Ui.C_TEXT2);
        det.setLineSpacing(dp(a, 1.5f), 1.12f);
        sc.addView(det);
        LinearLayout.LayoutParams sclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        sclp.leftMargin = dp(a, 10);
        sr.addView(sc, sclp);
        scanCard.addView(sr, Ui.lpMatch());
        gap(col, a, 10);

        LinearLayout actions = Ui.row(a);
        actions.addView(actionButton(a, "Skin Options", false, () -> a.openScreen("skin_options")), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        alp.leftMargin = dp(a, 8);
        actions.addView(actionButton(a, "Scan / Backup", false, () -> {
            a.toast(SkinEngine.backup(a, false));
            a.render();
        }), alp);
        col.addView(actions);
        gap(col, a, 12);

        // Model scale + WALK FX per hero (original AetherFX skin detail controls)
        LinearLayout tuning = Ui.card(a, 20, 14);
        tuning.setLayoutParams(Ui.lpMatch());
        LinearLayout tuneTop = Ui.row(a);
        LinearLayout tuneCol = Ui.column(a);
        tuneCol.addView(Ui.bodyText(a, "Model Scale", 13f, Ui.C_TEXT));
        tuneCol.addView(Ui.bodyText(a, "Adjust hero size for the selected skin profile", 10f, Ui.C_TEXT2));
        tuneTop.addView(tuneCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.leftMargin = dp(a, 8);
        TextView walkLabel = Ui.bodyText(a, "WALK FX", 9.5f, Ui.C_MUTED);
        walkLabel.setTypeface(Ui.body(a), Typeface.BOLD);
        LinearLayout walkWrap = Ui.row(a);
        walkWrap.addView(walkLabel);
        ToggleView walkT = new ToggleView(a, a.store.flag("skin_walk_" + h.id, false));
        walkT.setListener(on -> { a.store.setFlag("skin_walk_" + h.id, on); a.toast("WALK FX " + (on ? "ON" : "OFF")); });
        LinearLayout.LayoutParams wtlp = new LinearLayout.LayoutParams(dp(a, 44), dp(a, 26));
        wtlp.leftMargin = dp(a, 6);
        walkWrap.addView(walkT, wtlp);
        tuneTop.addView(walkWrap, wlp);
        tuning.addView(tuneTop, Ui.lpMatch());
        gap(tuning, a, 8);
        String curScale = a.store.meta("skin_scale_" + h.id, "1.0x");
        LinearLayout scaleRow = Ui.row(a);
        String[] scales = {"0.8x", "1.0x", "1.2x", "1.4x"};
        for (String scaleOpt : scales) {
            boolean sel = scaleOpt.equals(curScale);
            TextView chip = Ui.bodyText(a, scaleOpt, 10.5f, sel ? Ui.C_GROUND : Ui.C_TEXT2);
            chip.setTypeface(Ui.body(a), Typeface.BOLD);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(a, 12), dp(a, 6), dp(a, 12), dp(a, 6));
            chip.setBackground(sel ? Ui.accentBg(a, 999) : Ui.glass(a, 999));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (!scaleOpt.equals(scales[0])) clp.leftMargin = dp(a, 6);
            chip.setOnClickListener(v -> { a.store.setMeta("skin_scale_" + h.id, scaleOpt); a.toast("Model scale " + scaleOpt); a.render(); });
            scaleRow.addView(chip, clp);
        }
        tuning.addView(scaleRow, Ui.lpMatch());
        col.addView(tuning);
        gap(col, a, 14);

        col.addView(sectionTitle(a, "Skins & Cosmetics", "FULL VFX"));
        gap(col, a, 8);
        String[] skinFilters = {"All", "Legend / Epic", "Special / Star", "Basic"};
        LinearLayout filterRow = Ui.row(a);
        HorizontalScrollView filterHsv = new HorizontalScrollView(a);
        filterHsv.setHorizontalScrollBarEnabled(false);
        for (String f : skinFilters) {
            LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.rightMargin = dp(a, 6);
            filterRow.addView(pill(a, f, f.equals(skinFilter), () -> { skinFilter = f; a.render(); }), flp);
        }
        filterHsv.addView(filterRow);
        col.addView(filterHsv, Ui.lpMatch());
        gap(col, a, 8);
        List<GameData.SkinInfo> allSkins = GameData.skinsFor(h, a.repo.indexOf(h.id));
        List<GameData.SkinInfo> skins = new ArrayList<>();
        for (GameData.SkinInfo sk : allSkins) {
            String rar = sk.rarity == null ? "" : sk.rarity.toLowerCase(Locale.US);
            if ("All".equals(skinFilter)
                    || ("Legend / Epic".equals(skinFilter) && (rar.contains("legend") || rar.contains("epic") || rar.contains("mythic")))
                    || ("Special / Star".equals(skinFilter) && (rar.contains("special") || rar.contains("star") || rar.contains("collector") || rar.contains("starlight")))
                    || ("Basic".equals(skinFilter) && (rar.contains("basic") || rar.contains("starter") || rar.contains("elite") || rar.contains("normal")))) {
                skins.add(sk);
            }
        }
        if (skins.isEmpty()) {
            col.addView(Ui.bodyText(a, "No skins in this filter for " + h.name + ".", 12f, Ui.C_TEXT2));
            gap(col, a, 8);
        }
        String selected = SkinEngine.selectedSkin(a, h);
        for (int i = 0; i < skins.size(); i++) {
            GameData.SkinInfo sk = skins.get(i);
            boolean active = sk.name.equals(selected);
            boolean deployed = active && SkinEngine.isDeployed(a, h);
            LinearLayout card = Ui.card(a, 18, 12);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = dp(a, 8);
            col.addView(card, clp);
            LinearLayout row = Ui.row(a);
            FrameLayout tile = new FrameLayout(a);
            tile.setBackground(Ui.accentSoftBg(a, 12, active ? 55 : 25));
            TextView ini = Ui.title(a, initials(sk.name), 10f);
            ini.setGravity(Gravity.CENTER);
            ini.setTextColor(active ? a.store.accentA() : Ui.C_TEXT2);
            tile.addView(ini, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            row.addView(tile, new LinearLayout.LayoutParams(dp(a, 40), dp(a, 40)));
            LinearLayout mid = Ui.column(a);
            mid.addView(Ui.bodyText(a, sk.name, 12.5f, Ui.C_TEXT));
            TextView meta = Ui.bodyText(a, sk.rarity + " • " + GameData.join(sk.tags), 10f, Ui.C_MUTED);
            meta.setPadding(0, dp(a, 2), 0, 0);
            mid.addView(meta);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            mlp.leftMargin = dp(a, 10);
            row.addView(mid, mlp);
            TextView btn = actionButton(a, deployed ? "Deployed" : (active ? "Deploy" : "Select"), deployed || active);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.leftMargin = dp(a, 8);
            row.addView(btn, blp);
            card.addView(row, Ui.lpMatch());
            card.setOnClickListener(v -> {
                SkinEngine.selectSkin(a, h, sk.name);
                a.toast("Selected " + sk.name);
                a.render();
            });
            btn.setOnClickListener(v -> {
                SkinEngine.deploy(a, h, sk.name);
                a.showGlassDialog("check_circle", "Skin Profile Deployed",
                        sk.name + " for " + h.name + " is active in KaiFX.\nOptions: " + GameData.join(SkinEngine.activeOptions(a).toArray(new String[0]))
                                + "\n" + (SkinEngine.scan(a).readable ? "Config written to MLBB data folder." : "MLBB data folder is protected by scoped storage; profile is staged and ready for SAF/Shizuku write."),
                        "Done", null, () -> a.render(), null, Ui.C_SUCCESS);
            });
        }
        gap(col, a, 6);
        LinearLayout bottom = Ui.row(a);
        bottom.addView(actionButton(a, "Live Preview", false, () -> a.showGlassDialog("auto_awesome", h.name + " Live Preview",
                SkinEngine.selectedSkin(a, h) + "\n" + h.role + " • " + h.lane + "\nCore combo: " + h.coreBurstCombo()
                        + "\nEngine: " + SkinEngine.optionsSummary(a), "Close", null, null, null, a.store.accentA())),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ulp.leftMargin = dp(a, 8);
        bottom.addView(actionButton(a, SkinEngine.isDeployed(a, h) ? "Remove Skin" : "Inject Skin", true, () -> {
            if (SkinEngine.isDeployed(a, h)) {
                SkinEngine.undeploy(a, h);
                a.toast(h.name + " restored to stock");
                a.render();
            } else {
                String st = SkinEngine.deploy(a, h, SkinEngine.selectedSkin(a, h));
                a.showGlassDialog("check_circle", "Success", h.name + " • " + st, "Done", null, () -> a.render(), null, Ui.C_SUCCESS);
            }
        }), ulp);
        col.addView(bottom, Ui.lpMatch());
    }

    // ================= SKIN OPTIONS =================
    public static View buildSkinOptions(MainActivity a) {
        LinearLayout col = contentColumn(a);
        col.addView(summaryCard(a, "tune", "Skin Engine Options", null,
                "8 visual modules included by default • replace slot, second form, radiant kit, dynamic portrait, custom action, model scale, VFX & audio."));
        gap(col, a, 12);

        // Skin VFX Graphics Quality (original AetherFX selector)
        LinearLayout quality = Ui.card(a, 22, 14);
        quality.setLayoutParams(Ui.lpMatch());
        LinearLayout qTop = Ui.row(a);
        qTop.addView(Ui.iconBox(a, "high_quality", 40, 20, a.store.accentA()), new LinearLayout.LayoutParams(dp(a, 40), dp(a, 40)));
        LinearLayout qc = Ui.column(a);
        qc.addView(Ui.bodyText(a, "Skin VFX Graphics Quality", 14f, Ui.C_TEXT));
        qc.addView(Ui.bodyText(a, "Choose VFX detail level when injecting hero skins", 10.5f, Ui.C_TEXT2));
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        qlp.leftMargin = dp(a, 10);
        qTop.addView(qc, qlp);
        quality.addView(qTop, Ui.lpMatch());
        gap(quality, a, 10);
        String curQ = a.store.meta("skin_vfx_quality", "RICH FX");
        String[] qOpts = {"FPS BOOST", "BALANCED", "RICH FX", "MAX ULTRA"};
        String[] qDesc = {"Base n/ only · Trimmed particles & filters for max FPS", "Balanced mid-tier VFX without heavy layers", "Full skill VFX & particle graphics", "Max layers, full effects & highest detail"};
        LinearLayout qGrid1 = Ui.row(a);
        LinearLayout qGrid2 = Ui.row(a);
        for (int qi = 0; qi < qOpts.length; qi++) {
            final String q = qOpts[qi];
            boolean sel = q.equals(curQ);
            LinearLayout tile = Ui.card(a, 14, 10);
            tile.setBackground(sel ? Ui.accentSoftBg(a, 14, 70) : Ui.glass(a, 14));
            TextView qt = Ui.bodyText(a, q, 11f, sel ? a.store.accentA() : Ui.C_TEXT);
            qt.setTypeface(Ui.body(a), Typeface.BOLD);
            tile.addView(qt);
            TextView qd = Ui.bodyText(a, qDesc[qi], 9f, Ui.C_TEXT2);
            qd.setPadding(0, dp(a, 3), 0, 0);
            tile.addView(qd);
            tile.setOnClickListener(v -> { a.store.setMeta("skin_vfx_quality", q); a.toast("Skin VFX: " + q); a.render(); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (qi % 2 == 1) lp.leftMargin = dp(a, 6); else lp.rightMargin = dp(a, 3);
            if (qi >= 2) { LinearLayout.LayoutParams lp2 = lp; lp2.topMargin = dp(a, 6); qGrid2.addView(tile, lp2); }
            else qGrid1.addView(tile, lp);
        }
        quality.addView(qGrid1, Ui.lpMatch());
        quality.addView(qGrid2, Ui.lpMatch());
        col.addView(quality);
        gap(col, a, 12);

        LinearLayout opts = Ui.card(a, 22, 8);
        opts.setLayoutParams(Ui.lpMatch());
        String[] desc = {
                "Replace the stock skin slot with the selected skin profile.",
                "Enable alternate form / transformation models where available.",
                "Include Radiant / upgraded VFX variants for supported skins.",
                "Use dynamic hero portrait and animated skin card art in catalog.",
                "Include unique skin entrance / custom action animation metadata.",
                "Enable model scale tuning in the staged profile.",
                "Include skill VFX and particle graphics package.",
                "Include voice-over and sound effect package."
        };
        for (int i = 0; i < SkinEngine.OPTION_KEYS.length; i++) {
            final String key = SkinEngine.OPTION_KEYS[i];
            LinearLayout row = Ui.row(a);
            row.setPadding(dp(a, 8), dp(a, 10), dp(a, 8), dp(a, 10));
            LinearLayout c = Ui.column(a);
            TextView t = Ui.bodyText(a, SkinEngine.OPTION_LABELS[i], 13.5f, Ui.C_TEXT);
            t.setTypeface(Ui.body(a), Typeface.BOLD);
            c.addView(t);
            TextView d = Ui.bodyText(a, desc[i], 10.5f, Ui.C_TEXT2);
            d.setPadding(0, dp(a, 2), 0, 0);
            c.addView(d);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            c.setLayoutParams(clp);
            row.addView(c);
            ToggleView tv = new ToggleView(a, SkinEngine.option(a, key));
            tv.setListener(on -> {
                SkinEngine.setOption(a, key, on);
                a.toast(SkinEngine.OPTION_LABELS[Arrays.asList(SkinEngine.OPTION_KEYS).indexOf(key)] + ": " + (on ? "ON" : "OFF"));
            });
            row.addView(tv, new LinearLayout.LayoutParams(dp(a, 48), dp(a, 30)));
            opts.addView(row, Ui.lpMatch());
            if (i < SkinEngine.OPTION_KEYS.length - 1) {
                View line = new View(a);
                line.setBackgroundColor(0x14FFFFFF);
                opts.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 1)));
            }
        }
        col.addView(opts);
        gap(col, a, 12);

        LinearLayout engine = Ui.card(a, 22, 16);
        engine.setLayoutParams(Ui.lpMatch());
        engine.addView(Ui.title(a, "Engine Maintenance", 15f));
        gap(engine, a, 8);
        SkinEngine.ScanResult scan = SkinEngine.scan(a);
        engine.addView(Ui.bodyText(a, scan.detail, 11.5f, Ui.C_TEXT2), Ui.lpMatch());
        gap(engine, a, 8);
        engine.addView(Ui.bodyText(a, "Backups: " + SkinEngine.listBackups(a) + "\nProfiles deployed: " + SkinEngine.deployedHeroes(a).size(), 11f, Ui.C_MUTED), Ui.lpMatch());
        gap(engine, a, 12);
        LinearLayout row = Ui.row(a);
        row.addView(actionButton(a, "Backup Now", true, () -> {
            String r = SkinEngine.backup(a, false);
            a.showGlassDialog("backup", "Backup", r, "Close", null, () -> a.render(), null, a.store.accentA());
        }), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp2.leftMargin = dp(a, 8);
        row.addView(actionButton(a, "Repair & Re-Seal", false, () -> {
            String r = SkinEngine.backup(a, true);
            a.showGlassDialog("build_circle", "Repair & Re-Seal", r + "\nZero-byte scan: " + SkinEngine.scan(a).zeroByte + " file(s) detected.", "Close", null, () -> a.render(), null, a.store.accentA());
        }), lp2);
        engine.addView(row, Ui.lpMatch());
        gap(engine, a, 8);
        LinearLayout row2 = Ui.row(a);
        row2.addView(actionButton(a, "Restore Stock", false, () -> a.showGlassDialog("restore", "Restore Stock",
                "Remove all staged skin profiles and restore every hero to the default stock profile?", "Restore", "Cancel",
                () -> { String r = SkinEngine.restoreStock(a); a.toast(r); a.render(); }, null, a.store.accentA())),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp3.leftMargin = dp(a, 8);
        row2.addView(actionButton(a, "Import Profile", false, () -> showImportDialog(a)), lp3);
        engine.addView(row2, Ui.lpMatch());
        col.addView(engine);
        gap(col, a, 12);

        // Mini-Patch Shield + quick nav
        LinearLayout shield = Ui.card(a, 20, 16);
        shield.setLayoutParams(Ui.lpMatch());
        LinearLayout srow = Ui.row(a);
        LinearLayout scol = Ui.column(a);
        scol.addView(Ui.bodyText(a, "Mini-Patch Shield", 14f, Ui.C_TEXT));
        TextView ssub = Ui.bodyText(a, "Preserve staged KaiFX profiles across MLBB mini-patches.", 10.5f, Ui.C_TEXT2);
        ssub.setPadding(0, dp(a, 2), 0, 0);
        scol.addView(ssub);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        srow.addView(scol, slp);
        ToggleView shieldT = new ToggleView(a, a.store.flag("mini_patch_shield", true));
        shieldT.setListener(on -> {
            a.store.setFlag("mini_patch_shield", on);
            a.toast("Mini-Patch Shield " + (on ? "ON" : "OFF"));
        });
        srow.addView(shieldT, new LinearLayout.LayoutParams(dp(a, 48), dp(a, 30)));
        shield.addView(srow, Ui.lpMatch());
        col.addView(shield);
        gap(col, a, 12);
        col.addView(actionButton(a, "Open Skin Library", false, () -> a.openScreen("skins")), Ui.lpMatch());
        return wrapScroll(a, col);
    }

    private static void showImportDialog(MainActivity a) {
        showInputDialog(a, "Import Skin Profile", "Paste profile JSON from a backup or another KaiFX vault", "Import", text -> {
            String r = SkinEngine.importProfile(a, text);
            a.showGlassDialog("download_done", "Import", r, "Close", null, () -> a.render(), null, a.store.accentA());
        });
    }

    // ================= EMOTES =================
    public static View buildEmotes(MainActivity a) {
        LinearLayout col = contentColumn(a);
        List<String[]> all = GameData.emoteCatalog();
        List<String[]> recalls = GameData.recallCatalog();
        col.addView(summaryCard(a, "mood", "Emote Collection", null,
                all.size() + " battle emotes & emojis • " + recalls.size() + " recall effects • all Pro unlocked"));
        gap(col, a, 10);
        col.addView(actionButton(a, "Custom Emote Creator", true, () -> a.openScreen("custom_emote")), Ui.lpMatch());
        gap(col, a, 12);
        String[] tabs = {"Battle Emotes", "Emojis", "Recall Effects"};
        LinearLayout tr = Ui.row(a);
        HorizontalScrollView thsv = new HorizontalScrollView(a);
        thsv.setHorizontalScrollBarEnabled(false);
        for (String t : tabs) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(a, 7);
            tr.addView(pill(a, t, t.equals(emoteTab), () -> { emoteTab = t; a.render(); }), lp);
        }
        thsv.addView(tr);
        col.addView(thsv, Ui.lpMatch());
        gap(col, a, 10);

        EditText search = searchField(a, "Search emotes, emojis, recall effects...");
        col.addView(search, Ui.lpMatch());
        gap(col, a, 10);

        List<View> cards = new ArrayList<>();
        List<String> hay = new ArrayList<>();
        if (emoteTab.equals("Recall Effects")) {
            for (String[] r : recalls) {
                cards.add(selectableCosmeticCard(a, col, "recall_" + r[0], r[0], r[1] + " • " + r[2], "Recall", "emote_active"));
                hay.add((r[0] + " " + r[1] + " " + r[2]).toLowerCase(Locale.US));
            }
        } else {
            String want = emoteTab.equals("Emojis") ? "Emoji" : "Emote";
            int shown = 0;
            for (String[] e : all) {
                boolean isEmoji = e[1].equals("Emoji");
                if (want.equals("Emote") && isEmoji) continue;
                if (want.equals("Emoji") && !isEmoji) continue;
                cards.add(selectableCosmeticCard(a, col, "emote_" + e[0], e[0], e[1] + " • " + e[2], "Emote", "emote_active"));
                hay.add((e[0] + " " + e[1] + " " + e[2]).toLowerCase(Locale.US));
                shown++;
            }
        }
        filterCards(search, cards, hay);
        int active = countActive(a, "emote_active");
        col.addView(sectionTitle(a, emoteTab, active + " EQUIPPED"));
        gap(col, a, 8);
        if (cards.isEmpty()) col.addView(Ui.bodyText(a, "No entries in this category.", 12f, Ui.C_TEXT2));
        gap(col, a, 12);
        col.addView(actionButton(a, "Clear Equipped Emotes", false, () -> {
            a.store.setSetMeta("emote_active", new LinkedHashSet<>());
            a.toast("Equipped cosmetics cleared");
            a.render();
        }), Ui.lpMatch());
        return wrapScroll(a, col);
    }

    private static int countActive(MainActivity a, String key) {
        Set<String> s = a.store.setMeta(key);
        return s.size();
    }

    private static View selectableCosmeticCard(MainActivity a, LinearLayout parent, String id, String name, String sub, String tag, String storeKey) {
        LinearLayout card = Ui.card(a, 18, 12);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = dp(a, 8);
        parent.addView(card, clp);
        LinearLayout row = Ui.row(a);
        FrameLayout tile = new FrameLayout(a);
        tile.setBackground(Ui.accentSoftBg(a, 12, 35));
        TextView ic = Ui.icon(a, "auto_awesome", 18f, a.store.accentA());
        ic.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        tile.addView(ic);
        row.addView(tile, new LinearLayout.LayoutParams(dp(a, 40), dp(a, 40)));
        LinearLayout mid = Ui.column(a);
        mid.addView(Ui.bodyText(a, name, 12.5f, Ui.C_TEXT));
        mid.addView(Ui.bodyText(a, sub, 10f, Ui.C_MUTED));
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        mlp.leftMargin = dp(a, 10);
        row.addView(mid, mlp);
        boolean on = a.store.hasMeta(storeKey, id);
        TextView act = actionButton(a, on ? "Equipped" : "Equip", on);
        row.addView(act);
        card.addView(row, Ui.lpMatch());
        Runnable toggle = () -> {
            boolean now = a.store.toggleMeta(storeKey, id);
            a.toast(name + (now ? " equipped" : " unequipped"));
            a.render();
        };
        card.setOnClickListener(v -> toggle.run());
        act.setOnClickListener(v -> toggle.run());
        return card;
    }

    // ================= TOWER SKINS =================
    public static View buildTower(MainActivity a) {
        LinearLayout col = contentColumn(a);
        List<String[]> all = GameData.towerCatalog();
        col.addView(summaryCard(a, "castle", "Tower Skins & Statues", null,
                all.size() + " base turrets, LED turrets, statues and spawn effects ready to equip"));
        gap(col, a, 12);
        String[] tabs = {"All", "Blue Base", "Red Base", "Statue"};
        LinearLayout tr = Ui.row(a);
        HorizontalScrollView thsv = new HorizontalScrollView(a);
        thsv.setHorizontalScrollBarEnabled(false);
        for (String t : tabs) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(a, 7);
            tr.addView(pill(a, t, t.equals(towerTab), () -> { towerTab = t; a.render(); }), lp);
        }
        thsv.addView(tr);
        col.addView(thsv, Ui.lpMatch());
        gap(col, a, 10);
        EditText search = searchField(a, "Search tower skin or statue...");
        col.addView(search, Ui.lpMatch());
        gap(col, a, 10);
        col.addView(sectionTitle(a, "Tower Cosmetics", countActive(a, "tower_active") + " EQUIPPED"));
        gap(col, a, 8);
        List<View> cards = new ArrayList<>();
        List<String> hay = new ArrayList<>();
        for (String[] t : all) {
            if (!towerTab.equals("All") && !t[1].equals(towerTab)) continue;
            cards.add(selectableCosmeticCard(a, col, "tower_" + t[0], t[0], t[1] + " • " + t[2] + " • " + t[3], "Tower", "tower_active"));
            hay.add((t[0] + " " + t[1] + " " + t[2] + " " + t[3]).toLowerCase(Locale.US));
        }
        filterCards(search, cards, hay);
        gap(col, a, 8);
        col.addView(actionButton(a, "Reset Tower Cosmetics", false, () -> {
            a.store.setSetMeta("tower_active", new LinkedHashSet<>());
            a.toast("Tower cosmetics reset");
            a.render();
        }), Ui.lpMatch());
        return wrapScroll(a, col);
    }

    // ================= EQUIPMENT =================
    public static View buildEquipment(MainActivity a) {
        LinearLayout col = contentColumn(a);
        List<GameData.Item> items = GameData.equipment();
        col.addView(summaryCard(a, "swords", "Equipment Directory", null,
                items.size() + " equipment items • stats, tags and counter-build database ready for draft studio"));
        gap(col, a, 12);
        String[] groups = GameData.equipmentGroups();
        LinearLayout gr = Ui.row(a);
        HorizontalScrollView ghsv = new HorizontalScrollView(a);
        ghsv.setHorizontalScrollBarEnabled(false);
        for (String g : groups) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(a, 7);
            gr.addView(pill(a, g, g.equals(equipGroup), () -> { equipGroup = g; a.render(); }), lp);
        }
        ghsv.addView(gr);
        col.addView(ghsv, Ui.lpMatch());
        gap(col, a, 10);
        EditText search = searchField(a, "Search item name (e.g. Sea Halberd, Athena, Dominance)...");
        col.addView(search, Ui.lpMatch());
        gap(col, a, 10);
        col.addView(sectionTitle(a, "Items", countActive(a, "equip_active") + " IN LOADOUT"));
        gap(col, a, 8);
        List<View> cards = new ArrayList<>();
        List<String> hay = new ArrayList<>();
        for (GameData.Item it : items) {
            if (!equipGroup.equals("All") && !it.group.equals(equipGroup)) continue;
            LinearLayout card = Ui.card(a, 18, 12);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = dp(a, 8);
            col.addView(card, clp);
            LinearLayout row = Ui.row(a);
            row.addView(Ui.iconBox(a, it.group.equals("Magic") ? "auto_awesome" : it.group.equals("Defense") ? "shield" : it.group.equals("Roam") ? "explore" : "swords", 40, 20, a.store.accentA()));
            LinearLayout mid = Ui.column(a);
            mid.addView(Ui.bodyText(a, it.name, 12.5f, Ui.C_TEXT));
            TextView meta = Ui.bodyText(a, it.group + " • " + GameData.join(it.tags), 10f, a.store.accentA());
            meta.setPadding(0, dp(a, 2), 0, 0);
            mid.addView(meta);
            TextView desc = Ui.bodyText(a, it.desc, 10.5f, Ui.C_TEXT2);
            desc.setLineSpacing(dp(a, 1.5f), 1.1f);
            desc.setPadding(0, dp(a, 4), 0, 0);
            mid.addView(desc);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            mlp.leftMargin = dp(a, 10);
            row.addView(mid, mlp);
            boolean on = a.store.hasMeta("equip_active", it.name);
            TextView act = actionButton(a, on ? "Added" : "Add", on);
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp.leftMargin = dp(a, 8);
            row.addView(act, alp);
            card.addView(row, Ui.lpMatch());
            Runnable toggle = () -> {
                boolean now = a.store.toggleMeta("equip_active", it.name);
                a.toast(it.name + (now ? " added to loadout" : " removed"));
                a.render();
            };
            card.setOnClickListener(v -> toggle.run());
            act.setOnClickListener(v -> toggle.run());
            cards.add(card);
            hay.add((it.name + " " + it.group + " " + GameData.join(it.tags) + " " + it.desc).toLowerCase(Locale.US));
        }
        filterCards(search, cards, hay);
        gap(col, a, 8);
        col.addView(actionButton(a, "Clear Equipment Loadout", false, () -> {
            a.store.setSetMeta("equip_active", new LinkedHashSet<>());
            a.toast("Equipment loadout cleared");
            a.render();
        }), Ui.lpMatch());
        return wrapScroll(a, col);
    }

    // ================= EMBLEM =================
    public static View buildEmblem(MainActivity a) {
        LinearLayout col = contentColumn(a);
        List<GameData.Emblem> emblems = GameData.emblems();
        List<GameData.Talent> talents = GameData.talents();
        col.addView(summaryCard(a, "workspace_premium", "Emblem Builder", null,
                emblems.size() + " revamped emblem sets • " + talents.size() + " universal talents • apply per hero or draft"));
        gap(col, a, 12);
        String[] tabs = {"Emblem Sets", "Talents"};
        LinearLayout tr = Ui.row(a);
        for (String t : tabs) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(a, 7);
            tr.addView(pill(a, t, t.equals(emblemTab), () -> { emblemTab = t; a.render(); }), lp);
        }
        col.addView(tr, Ui.lpMatch());
        gap(col, a, 10);
        EditText search = searchField(a, emblemTab.equals("Talents") ? "Search universal talent..." : "Search emblem set...");
        col.addView(search, Ui.lpMatch());
        gap(col, a, 10);
        List<View> cards = new ArrayList<>();
        List<String> hay = new ArrayList<>();
        String activeEmblem = a.store.meta("emblem_active", "Assassin");
        Set<String> selectedTalents = a.store.setMeta("talent_active");
        if (emblemTab.equals("Talents")) {
            for (GameData.Talent t : talents) {
                boolean on = selectedTalents.contains(t.name);
                LinearLayout card = Ui.card(a, 18, 12);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.bottomMargin = dp(a, 8);
                col.addView(card, clp);
                LinearLayout row = Ui.row(a);
                LinearLayout mid = Ui.column(a);
                mid.addView(Ui.bodyText(a, t.name, 12.5f, Ui.C_TEXT));
                TextView meta = Ui.bodyText(a, t.tier, 10f, a.store.accentA());
                meta.setPadding(0, dp(a, 2), 0, 0);
                mid.addView(meta);
                TextView d = Ui.bodyText(a, t.desc, 10.5f, Ui.C_TEXT2);
                d.setPadding(0, dp(a, 4), 0, 0);
                mid.addView(d);
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                row.addView(mid, mlp);
                TextView act = actionButton(a, on ? "Selected" : "Select", on);
                row.addView(act);
                card.addView(row, Ui.lpMatch());
                Runnable toggle = () -> {
                    Set<String> now = a.store.setMeta("talent_active");
                    if (now.contains(t.name)) now.remove(t.name);
                    else if (now.size() < 3) now.add(t.name);
                    else { a.toast("Maximum 3 talents selected"); return; }
                    a.store.setSetMeta("talent_active", now);
                    a.toast(t.name + " updated");
                    a.render();
                };
                card.setOnClickListener(v -> toggle.run());
                act.setOnClickListener(v -> toggle.run());
                cards.add(card);
                hay.add((t.name + " " + t.tier + " " + t.desc).toLowerCase(Locale.US));
            }
        } else {
            for (GameData.Emblem e : emblems) {
                boolean on = e.name.equals(activeEmblem);
                LinearLayout card = Ui.card(a, 20, 14);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.bottomMargin = dp(a, 9);
                col.addView(card, clp);
                LinearLayout top = Ui.row(a);
                top.addView(Ui.iconBox(a, "workspace_premium", 40, 20, on ? a.store.accentA() : Ui.C_MUTED));
                LinearLayout mid = Ui.column(a);
                mid.addView(Ui.title(a, e.name, 15f));
                TextView focus = Ui.bodyText(a, e.focus, 10.5f, a.store.accentA());
                focus.setPadding(0, dp(a, 2), 0, 0);
                mid.addView(focus);
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                mlp.leftMargin = dp(a, 10);
                top.addView(mid, mlp);
                top.addView(Ui.badge(a, on ? "ACTIVE" : "SET", on ? Ui.C_SUCCESS : Ui.C_MUTED, false));
                card.addView(top, Ui.lpMatch());
                TextView desc = Ui.bodyText(a, e.desc, 11f, Ui.C_TEXT2);
                desc.setPadding(0, dp(a, 8), 0, 0);
                card.addView(desc, Ui.lpMatch());
                TextView tal = Ui.bodyText(a, "Talents: " + GameData.join(e.talents), 10.5f, Ui.C_MUTED);
                tal.setPadding(0, dp(a, 5), 0, 0);
                card.addView(tal, Ui.lpMatch());
                gap(card, a, 8);
                card.addView(actionButton(a, on ? "Applied" : "Apply Emblem", true, () -> {
                    a.store.setMeta("emblem_active", e.name);
                    Set<String> ts = new LinkedHashSet<>(Arrays.asList(e.talents));
                    a.store.setSetMeta("talent_active", ts);
                    a.toast(e.name + " emblem applied");
                    a.render();
                }), Ui.lpMatch());
                card.setOnClickListener(v -> {
                    a.store.setMeta("emblem_active", e.name);
                    a.render();
                });
                cards.add(card);
                hay.add((e.name + " " + e.focus + " " + e.desc + " " + GameData.join(e.talents)).toLowerCase(Locale.US));
            }
        }
        filterCards(search, cards, hay);
        gap(col, a, 8);
        col.addView(Ui.bodyText(a, "Selected talents: " + (selectedTalents.isEmpty() ? "None" : GameData.join(selectedTalents.toArray(new String[0]))), 11f, Ui.C_MUTED), Ui.lpMatch());
        return wrapScroll(a, col);
    }

    // ================= DRAFT ANALYZER =================
    public static View buildDraft(MainActivity a) {
        LinearLayout col = contentColumn(a);
        col.addView(summaryCard(a, "groups", "Draft Analyzer", null,
                "Pick your hero and up to 5 enemies for real-time team damage profile, counter picks, bans and item suggestions."));
        gap(col, a, 12);

        Hero allyFound = a.repo.byId(draftAlly);
        if (allyFound == null && !a.repo.all().isEmpty()) allyFound = a.repo.all().get(0);
        final Hero ally = allyFound;

        LinearLayout allyCard = Ui.card(a, 22, 16);
        allyCard.setLayoutParams(Ui.lpMatch());
        LinearLayout ar = Ui.row(a);
        ar.addView(Ui.iconBox(a, "person", 42, 21, a.store.accentA()));
        LinearLayout ac = Ui.column(a);
        ac.addView(Ui.bodyText(a, "YOUR HERO", 9.5f, Ui.C_MUTED));
        ac.addView(Ui.title(a, ally == null ? "Select hero" : ally.name + " • " + ally.role, 15f));
        LinearLayout.LayoutParams aclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        aclp.leftMargin = dp(a, 10);
        ar.addView(ac, aclp);
        ar.addView(actionButton(a, "Change", false, () -> pickHero(a, "Select your hero", true)));
        allyCard.addView(ar, Ui.lpMatch());
        col.addView(allyCard);
        gap(col, a, 12);

        LinearLayout enemyCard = Ui.card(a, 22, 16);
        enemyCard.setLayoutParams(Ui.lpMatch());
        enemyCard.addView(sectionTitle(a, "Enemy Draft", draftEnemies.size() + " / 5"), Ui.lpMatch());
        gap(enemyCard, a, 8);
        for (final String eid : new ArrayList<>(draftEnemies)) {
            Hero e = a.repo.byId(eid);
            if (e == null) continue;
            LinearLayout er = Ui.row(a);
            er.setBackground(Ui.glass(a, 14));
            er.setPadding(dp(a, 10), dp(a, 9), dp(a, 10), dp(a, 9));
            LinearLayout.LayoutParams erlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            erlp.bottomMargin = dp(a, 6);
            enemyCard.addView(er, erlp);
            er.addView(Ui.bodyText(a, e.name + " • " + e.role, 12f, Ui.C_TEXT), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView removeEnemy = Ui.icon(a, "close", 18f, Ui.C_MUTED);
            removeEnemy.setOnClickListener(v -> {
                draftEnemies.remove(eid);
                a.render();
            });
            er.addView(removeEnemy);
        }
        if (draftEnemies.size() < 5) {
            enemyCard.addView(actionButton(a, draftEnemies.isEmpty() ? "Add Enemy Hero" : "Add Another Enemy", false, () -> pickHero(a, "Add enemy hero", false)), Ui.lpMatch());
        }
        if (!draftEnemies.isEmpty()) {
            gap(enemyCard, a, 8);
            enemyCard.addView(actionButton(a, "Clear Enemies", false, () -> { draftEnemies.clear(); a.render(); }), Ui.lpMatch());
        }
        col.addView(enemyCard);
        gap(col, a, 12);
        col.addView(actionButton(a, "Analyze Draft", true, () -> a.render()), Ui.lpMatch());
        gap(col, a, 12);

        List<Hero> enemies = new ArrayList<>();
        for (String id : draftEnemies) { Hero e = a.repo.byId(id); if (e != null) enemies.add(e); }
        GameData.CounterResult cr = GameData.counterBuild(enemies);
        int tank = 0, mage = 0, phy = 0, support = 0;
        for (Hero e : enemies) {
            String r = e.role.toLowerCase(Locale.US);
            if (r.contains("tank")) tank++;
            if (r.contains("mage")) mage++;
            if (r.contains("support")) support++;
            if (r.contains("assassin") || r.contains("marksman") || r.contains("fighter")) phy++;
        }
        LinearLayout report = Ui.card(a, 22, 16);
        report.setLayoutParams(Ui.lpMatch());
        report.addView(Ui.title(a, "Draft Report", 16f));
        gap(report, a, 8);
        String profile = "Physical threats: " + phy + "\nMagic threats: " + mage + "\nFrontline / Tank: " + tank + "\nSupport / Sustain: " + support;
        report.addView(Ui.bodyText(a, profile, 12f, Ui.C_TEXT2), Ui.lpMatch());
        gap(report, a, 10);
        TextView recHead = Ui.bodyText(a, "RECOMMENDED COUNTER BUILD", 10f, Ui.C_MUTED);
        recHead.setTypeface(Ui.body(a), Typeface.BOLD);
        recHead.setLetterSpacing(0.07f);
        report.addView(recHead);
        TextView items = Ui.bodyText(a, GameData.join(cr.items), 12.5f, Ui.C_TEXT);
        items.setPadding(0, dp(a, 5), 0, 0);
        report.addView(items, Ui.lpMatch());
        TextView emblem = Ui.bodyText(a, "Recommended emblem: " + cr.emblem + " • " + cr.reason, 11.5f, a.store.accentA());
        emblem.setPadding(0, dp(a, 6), 0, 0);
        report.addView(emblem, Ui.lpMatch());
        gap(report, a, 10);

        // counter picks based on enemy weak lists and hero strengths
        List<String> counters = new ArrayList<>();
        for (Hero e : enemies) {
            if (e.weak != null) {
                for (String w : e.weak) if (!counters.contains(w) && a.repo.byName(w) != null) counters.add(w);
            }
        }
        if (counters.isEmpty() && !enemies.isEmpty()) {
            for (Hero h : a.repo.all()) {
                if (h.strong == null) continue;
                for (Hero e : enemies) if (h.strong.contains(e.name) && !counters.contains(h.name)) { counters.add(h.name); break; }
                if (counters.size() >= 5) break;
            }
        }
        if (counters.isEmpty()) counters.addAll(Arrays.asList("Ling", "Kagura", "Granger", "Chou", "Estes"));
        if (counters.size() > 5) counters = new ArrayList<>(counters.subList(0, 5));
        TextView cHead = Ui.bodyText(a, "COUNTER PICKS", 10f, Ui.C_MUTED);
        cHead.setTypeface(Ui.body(a), Typeface.BOLD);
        cHead.setLetterSpacing(0.07f);
        report.addView(cHead);
        TextView ctv = Ui.bodyText(a, GameData.join(counters.toArray(new String[0])), 12.5f, Ui.C_TEXT);
        ctv.setPadding(0, dp(a, 5), 0, 0);
        report.addView(ctv, Ui.lpMatch());
        gap(report, a, 10);

        List<Hero> sorted = new ArrayList<>(a.repo.all());
        Collections.sort(sorted, (x, y) -> Double.compare(y.wr, x.wr));
        List<String> bans = new ArrayList<>();
        for (Hero h : sorted) {
            if (bans.size() >= 3) break;
            if (ally != null && h.id.equals(ally.id)) continue;
            bans.add(h.name + " (" + Ui.pct(h.wr) + ")");
        }
        TextView bHead = Ui.bodyText(a, "PRIORITY BANS", 10f, Ui.C_MUTED);
        bHead.setTypeface(Ui.body(a), Typeface.BOLD);
        bHead.setLetterSpacing(0.07f);
        report.addView(bHead);
        TextView btv = Ui.bodyText(a, GameData.join(bans.toArray(new String[0])), 12.5f, Ui.C_TEXT);
        btv.setPadding(0, dp(a, 5), 0, 0);
        report.addView(btv, Ui.lpMatch());
        gap(report, a, 10);

        if (ally != null) {
            Hero.Build b = ally.builds.isEmpty() ? null : ally.builds.get(0);
            if (b != null) {
                TextView plan = Ui.bodyText(a, "Suggested plan for " + ally.name + ": " + b.name + "\n" + GameData.join(b.items) + "\nEmblem: " + b.emblem, 11.5f, Ui.C_TEXT2);
                plan.setLineSpacing(dp(a, 2), 1.15f);
                report.addView(plan, Ui.lpMatch());
                gap(report, a, 10);
            }
        }
        report.addView(actionButton(a, "Save Draft Result", false, () -> {
            ReportStore.add(a, ally == null ? "Draft" : ally.name, "DRAFT", "0/0/0",
                    cr.reason + " | " + GameData.join(cr.items));
            a.showGlassDialog("check_circle", "Draft Saved", "Draft analysis added to Match Reports.", "Done", null, null, null, Ui.C_SUCCESS);
        }), Ui.lpMatch());
        col.addView(report);
        return wrapScroll(a, col);
    }

    private static void pickHero(MainActivity a, String title, boolean ally) {
        final Dialog dialog = new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout panel = Ui.card(a, 24, 16);
        panel.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout head = Ui.row(a);
        head.addView(Ui.title(a, title, 18f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView closeX = Ui.icon(a, "close", 20f, Ui.C_MUTED);
        closeX.setOnClickListener(v -> dialog.dismiss());
        head.addView(closeX);
        panel.addView(head, Ui.lpMatch());
        gap(panel, a, 10);
        EditText search = searchField(a, "Search hero...");
        panel.addView(search, Ui.lpMatch());
        gap(panel, a, 10);
        ScrollView listScroll = new ScrollView(a);
        LinearLayout list = Ui.column(a);
        listScroll.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams lslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 400));
        panel.addView(listScroll, lslp);
        List<View> cards = new ArrayList<>();
        List<String> hay = new ArrayList<>();
        for (Hero h : a.repo.all()) {
            if (!ally && draftEnemies.contains(h.id)) continue;
            LinearLayout row = Ui.row(a);
            row.setPadding(dp(a, 8), dp(a, 9), dp(a, 8), dp(a, 9));
            row.setBackground(Ui.glass(a, 14));
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(a, 6);
            list.addView(row, rlp);
            row.addView(avatar(a, h, 34), new LinearLayout.LayoutParams(dp(a, 34), dp(a, 34)));
            TextView n = Ui.bodyText(a, h.name + " • " + h.role + " • " + Ui.pct(h.wr), 12f, Ui.C_TEXT);
            n.setPadding(dp(a, 10), 0, 0, 0);
            row.addView(n, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.setOnClickListener(v -> {
                if (ally) draftAlly = h.id; else if (draftEnemies.size() < 5) draftEnemies.add(h.id);
                dialog.dismiss();
                a.render();
            });
            cards.add(row);
            hay.add((h.name + " " + h.role).toLowerCase(Locale.US));
        }
        filterCards(search, cards, hay);
        dialog.setContentView(panel);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.CENTER);
            w.setDimAmount(0.65f);
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
        if (w != null) w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    // ================= MATCH REPORTS =================
    public static View buildReports(MainActivity a) {
        LinearLayout col = contentColumn(a);
        List<String[]> reports = ReportStore.all(a);
        int wins = 0;
        for (String[] r : reports) if ("VICTORY".equals(r[1])) wins++;
        col.addView(summaryCard(a, "insights", "Match Reports", null,
                reports.size() + " saved report(s) • " + wins + " win(s) • personal performance log stored on this device"));
        gap(col, a, 12);
        col.addView(actionButton(a, "Add Match Report", true, () -> showReportDialog(a)), Ui.lpMatch());
        gap(col, a, 12);
        col.addView(sectionTitle(a, "Saved Reports", reports.size() + " ENTRIES"));
        gap(col, a, 8);
        if (reports.isEmpty()) {
            col.addView(Ui.bodyText(a, "No match reports yet. Add one after a match to track hero performance and notes.", 12f, Ui.C_TEXT2), Ui.lpMatch());
            return wrapScroll(a, col);
        }
        int idx = 0;
        for (String[] r : new ArrayList<>(reports)) {
            final int reportIndex = idx;
            LinearLayout card = Ui.card(a, 18, 12);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = dp(a, 8);
            col.addView(card, clp);
            LinearLayout row = Ui.row(a);
            LinearLayout mid = Ui.column(a);
            mid.addView(Ui.bodyText(a, r[0] + " • " + r[1], 13f, Ui.C_TEXT));
            TextView meta = Ui.bodyText(a, r[2] + " • " + r[3], 10.5f, "VICTORY".equals(r[1]) ? Ui.C_SUCCESS : Ui.C_WARN);
            meta.setPadding(0, dp(a, 3), 0, 0);
            mid.addView(meta);
            if (!r[4].isEmpty()) {
                TextView note = Ui.bodyText(a, r[4], 10.5f, Ui.C_TEXT2);
                note.setPadding(0, dp(a, 4), 0, 0);
                mid.addView(note);
            }
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            row.addView(mid, mlp);
            TextView del = Ui.icon(a, "delete", 18f, Ui.C_MUTED);
            del.setPadding(dp(a, 8), dp(a, 4), dp(a, 4), dp(a, 4));
            del.setOnClickListener(v -> {
                ReportStore.remove(a, reportIndex);
                a.toast("Report deleted");
                a.render();
            });
            row.addView(del);
            card.addView(row, Ui.lpMatch());
            idx++;
        }
        return wrapScroll(a, col);
    }

    private static void showReportDialog(MainActivity a) {
        final Dialog dialog = new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout panel = Ui.card(a, 24, 18);
        panel.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(Ui.title(a, "Add Match Report", 18f), Ui.lpMatch());
        gap(panel, a, 10);
        EditText hero = searchField(a, "Hero name");
        panel.addView(hero, Ui.lpMatch());
        gap(panel, a, 8);
        EditText kda = searchField(a, "K / D / A e.g. 8 / 2 / 11");
        panel.addView(kda, Ui.lpMatch());
        gap(panel, a, 8);
        EditText note = searchField(a, "Match note (optional)");
        panel.addView(note, Ui.lpMatch());
        gap(panel, a, 8);
        final String[] result = {"VICTORY"};
        TextView resultBtn = actionButton(a, "Result: " + result[0], false, null);
        resultBtn.setOnClickListener(v -> {
            result[0] = result[0].equals("VICTORY") ? "DEFEAT" : "VICTORY";
            resultBtn.setText("Result: " + result[0]);
        });
        panel.addView(resultBtn, Ui.lpMatch());
        gap(panel, a, 12);
        LinearLayout row = Ui.row(a);
        row.addView(actionButton(a, "Cancel", false, dialog::dismiss), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rlp.leftMargin = dp(a, 8);
        row.addView(actionButton(a, "Save Report", true, () -> {
            String hn = hero.getText().toString().trim();
            if (hn.isEmpty()) { a.toast("Enter a hero name"); return; }
            ReportStore.add(a, hn, result[0], kda.getText().toString().trim(), note.getText().toString().trim());
            dialog.dismiss();
            a.toast("Match report saved");
            a.render();
        }), rlp);
        panel.addView(row, Ui.lpMatch());
        dialog.setContentView(panel);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.CENTER);
            w.setDimAmount(0.65f);
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
        if (w != null) w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    // ================= DATABASE STATS =================
    public static View buildDatabaseStats(MainActivity a) {
        LinearLayout col = contentColumn(a);
        List<Hero> heroes = a.repo.all();
        col.addView(summaryCard(a, "database", "Database Stats", null,
                "KaiFX offline vault metrics • " + heroes.size() + " heroes • " + GameData.TOTAL_SKINS + " skins • 7 emblem sets"));
        gap(col, a, 12);
        SkinEngine.ScanResult scan = SkinEngine.scan(a);
        int activeMods = SkinEngine.deployedHeroes(a).size() + countActive(a, "emote_active") + countActive(a, "tower_active");
        String[][] stats = {
                {"Heroes", String.valueOf(heroes.size())},
                {"Skins", String.valueOf(GameData.TOTAL_SKINS)},
                {"Battle Emotes & Emojis", String.valueOf(GameData.emoteCatalog().size())},
                {"Recall Effects", String.valueOf(GameData.recallCatalog().size())},
                {"Tower Skins & Statues", String.valueOf(GameData.towerCatalog().size())},
                {"Equipment Items", String.valueOf(GameData.equipment().size())},
                {"Emblem Sets", String.valueOf(GameData.emblems().size())},
                {"Universal Talents", String.valueOf(GameData.talents().size())},
                {"Active Mods", String.valueOf(activeMods)},
                {"Backup Vault", SkinEngine.listBackups(a)},
                {"Corrupt / 0-Byte Files", String.valueOf(scan.zeroByte)},
                {"Duplicate / Temp Files", String.valueOf(scan.cacheFiles)},
                {"Last Cloud Sync", a.store.lastSyncLabel()},
                {"Cached Patch", a.store.lastPatch()},
                {"App Version", "KaiFX v2.0.0 (Pro)"}
        };
        LinearLayout card = Ui.card(a, 22, 8);
        card.setLayoutParams(Ui.lpMatch());
        for (int i = 0; i < stats.length; i++) {
            LinearLayout r = Ui.row(a);
            r.setPadding(dp(a, 8), dp(a, 10), dp(a, 8), dp(a, 10));
            r.addView(Ui.bodyText(a, stats[i][0], 12.5f, Ui.C_TEXT2), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            r.addView(Ui.monoText(a, stats[i][1], 11f, a.store.accentA()));
            card.addView(r, Ui.lpMatch());
            if (i < stats.length - 1) {
                View line = new View(a);
                line.setBackgroundColor(0x14FFFFFF);
                card.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 1)));
            }
        }
        col.addView(card);
        gap(col, a, 12);
        col.addView(actionButton(a, "Validate & Repair Data", false, () -> {
            String msg = "Heroes loaded: " + heroes.size() + "\nMissing names: " + countMissing(heroes)
                    + "\nSkin profiles: " + SkinEngine.deployedHeroes(a).size() + " deployed"
                    + "\nEmote catalog: " + GameData.emoteCatalog().size()
                    + "\nEquipment items: " + GameData.equipment().size();
            a.showGlassDialog("verified", "Database Check", msg, "Close", null, null, null, Ui.C_SUCCESS);
        }), Ui.lpMatch());
        gap(col, a, 10);
        col.addView(actionButton(a, "Re-Scan MLBB Files", false, () -> {
            SkinEngine.ScanResult sc = SkinEngine.scan(a);
            String msg = sc.detail + "\nData directories: " + sc.dataDirs
                    + "\nZero-byte files: " + sc.zeroByte
                    + "\nCache / temp files: " + sc.cacheFiles
                    + "\nCache size: " + sc.cacheBytes + " bytes"
                    + (sc.packages.isEmpty() ? "" : "\nDetected packages: " + GameData.join(sc.packages.toArray(new String[0])));
            a.showGlassDialog("folder_open", "MLBB Scan", msg, "Close", null, () -> a.render(), null, a.store.accentA());
        }), Ui.lpMatch());
        return wrapScroll(a, col);
    }

    private static int countMissing(List<Hero> heroes) {
        int n = 0;
        for (Hero h : heroes) if (h.name == null || h.name.isEmpty() || h.role == null) n++;
        return n;
    }

    // ================= CUSTOM EMOTE CREATOR =================
    public static View buildCustomEmote(MainActivity a) {
        LinearLayout col = contentColumn(a);
        col.addView(summaryCard(a, "auto_awesome", "Custom Emote Creator", null,
                "Sariling Picture + Audio • Built-in Editor • create a custom emote and equip it in KaiFX."));
        gap(col, a, 12);

        LinearLayout form = Ui.card(a, 22, 14);
        form.setLayoutParams(Ui.lpMatch());
        form.addView(Ui.bodyText(a, "EMOTE NAME", 9.5f, Ui.C_MUTED));
        EditText name = searchField(a, "e.g. Ling Victory Dance");
        name.setText(ceName);
        name.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { ceName = s.toString(); }
        });
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = dp(a, 6);
        form.addView(name, nlp);
        gap(form, a, 12);

        LinearLayout imgRow = Ui.row(a);
        LinearLayout imgCol = Ui.column(a);
        imgCol.addView(Ui.bodyText(a, "PICTURE / ANIMATION FRAME", 9.5f, Ui.C_MUTED));
        imgCol.addView(Ui.bodyText(a, ceImageUri.isEmpty() ? "No picture selected" : "Selected: " + shortUri(ceImageUri), 11.5f, ceImageUri.isEmpty() ? Ui.C_TEXT2 : a.store.accentA()));
        imgRow.addView(imgCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView pickImg = actionButton(a, "Choose Picture", false);
        pickImg.setOnClickListener(v -> a.pickMedia("image/*", uri -> ceImageUri = uri.toString()));
        imgRow.addView(pickImg);
        form.addView(imgRow, Ui.lpMatch());
        gap(form, a, 10);

        LinearLayout audRow = Ui.row(a);
        LinearLayout audCol = Ui.column(a);
        audCol.addView(Ui.bodyText(a, "AUDIO / SOUND EFFECT", 9.5f, Ui.C_MUTED));
        audCol.addView(Ui.bodyText(a, ceAudioUri.isEmpty() ? "No audio selected" : "Selected: " + shortUri(ceAudioUri), 11.5f, ceAudioUri.isEmpty() ? Ui.C_TEXT2 : a.store.accentA()));
        audRow.addView(audCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView pickAud = actionButton(a, "Choose Audio", false);
        pickAud.setOnClickListener(v -> a.pickMedia("audio/*", uri -> ceAudioUri = uri.toString()));
        audRow.addView(pickAud);
        form.addView(audRow, Ui.lpMatch());
        gap(form, a, 12);

        TextView save = actionButton(a, "Save & Equip Custom Emote", true, () -> {
            if (ceName.trim().isEmpty()) { a.toast("Enter an emote name first"); return; }
            if (ceImageUri.isEmpty()) { a.toast("Choose a picture for the emote"); return; }
            String id = "ce_" + System.currentTimeMillis();
            a.store.setMeta("ce_name_" + id, ceName.trim());
            a.store.setMeta("ce_image_" + id, ceImageUri);
            a.store.setMeta("ce_audio_" + id, ceAudioUri);
            Set<String> ids = new LinkedHashSet<>(a.store.setMeta("custom_emotes"));
            ids.add(id);
            a.store.setSetMeta("custom_emotes", ids);
            Set<String> active = new LinkedHashSet<>(a.store.setMeta("emote_active"));
            active.add(id);
            a.store.setSetMeta("emote_active", active);
            a.store.setMeta("emote_active_custom", id);
            ceName = ""; ceImageUri = ""; ceAudioUri = "";
            a.toast("Custom emote saved & equipped");
            a.render();
        });
        form.addView(save, Ui.lpMatch());
        col.addView(form);
        gap(col, a, 14);

        Set<String> ids = new LinkedHashSet<>(a.store.setMeta("custom_emotes"));
        col.addView(sectionTitle(a, "My Custom Emotes", ids.size() + " SAVED"));
        gap(col, a, 8);
        if (ids.isEmpty()) {
            col.addView(Ui.bodyText(a, "No custom emotes yet. Pick a picture and optional audio above.", 12f, Ui.C_TEXT2));
        }
        String activeCustom = a.store.meta("emote_active_custom", "");
        for (String id : new ArrayList<>(ids)) {
            String nm = a.store.meta("ce_name_" + id, "Custom Emote");
            String img = a.store.meta("ce_image_" + id, "");
            String aud = a.store.meta("ce_audio_" + id, "");
            boolean on = id.equals(activeCustom);
            LinearLayout card = Ui.card(a, 18, 12);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = dp(a, 8);
            col.addView(card, clp);
            LinearLayout row = Ui.row(a);
            row.addView(Ui.iconBox(a, "mood", 38, 19, a.store.accentA()), new LinearLayout.LayoutParams(dp(a, 38), dp(a, 38)));
            LinearLayout mid = Ui.column(a);
            mid.addView(Ui.bodyText(a, nm, 12.5f, Ui.C_TEXT));
            mid.addView(Ui.bodyText(a, "Picture " + (img.isEmpty() ? "—" : "✓") + " • Audio " + (aud.isEmpty() ? "—" : "✓"), 10f, Ui.C_MUTED));
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            mlp.leftMargin = dp(a, 10);
            row.addView(mid, mlp);
            TextView eq = actionButton(a, on ? "Equipped" : "Equip", on);
            eq.setOnClickListener(v -> {
                Set<String> active = new LinkedHashSet<>(a.store.setMeta("emote_active"));
                active.add(id);
                a.store.setSetMeta("emote_active", active);
                a.store.setMeta("emote_active_custom", id);
                a.toast(nm + " equipped");
                a.render();
            });
            row.addView(eq);
            TextView del = Ui.icon(a, "delete", 18f, Ui.C_MUTED);
            del.setPadding(dp(a, 8), dp(a, 4), dp(a, 2), dp(a, 4));
            del.setOnClickListener(v -> {
                Set<String> next = new LinkedHashSet<>(a.store.setMeta("custom_emotes"));
                next.remove(id);
                a.store.setSetMeta("custom_emotes", next);
                Set<String> active = new LinkedHashSet<>(a.store.setMeta("emote_active"));
                active.remove(id);
                a.store.setSetMeta("emote_active", active);
                a.store.setMeta("ce_name_" + id, "");
                a.store.setMeta("ce_image_" + id, "");
                a.store.setMeta("ce_audio_" + id, "");
                if (id.equals(a.store.meta("emote_active_custom", ""))) a.store.setMeta("emote_active_custom", "");
                a.toast("Custom emote deleted");
                a.render();
            });
            row.addView(del);
            card.addView(row, Ui.lpMatch());
        }
        return wrapScroll(a, col);
    }

    private static String shortUri(String uri) {
        if (uri == null) return "";
        String s = uri;
        int idx = s.lastIndexOf('/');
        if (idx >= 0 && idx < s.length() - 1) s = s.substring(idx + 1);
        return s.length() > 36 ? s.substring(0, 36) + "…" : s;
    }

    // ================= BUG REPORTS =================
    public static View buildBugReports(MainActivity a) {
        LinearLayout col = contentColumn(a);
        col.addView(summaryCard(a, "support_agent", "Report an Issue", null,
                "Report a Bug / Problem • My Reports • submitted from this device."));
        gap(col, a, 12);

        LinearLayout form = Ui.card(a, 22, 14);
        form.setLayoutParams(Ui.lpMatch());
        form.addView(Ui.bodyText(a, "SELECT ISSUE TYPE", 9.5f, Ui.C_MUTED));
        gap(form, a, 6);
        String[] types = {"Bug", "Crash", "UI", "Data", "Injection"};
        LinearLayout typeRow = Ui.row(a);
        HorizontalScrollView typeHsv = new HorizontalScrollView(a);
        typeHsv.setHorizontalScrollBarEnabled(false);
        for (String t : types) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(a, 6);
            typeRow.addView(pill(a, t, t.equals(bugType), () -> { bugType = t; a.render(); }), lp);
        }
        typeHsv.addView(typeRow);
        form.addView(typeHsv, Ui.lpMatch());
        gap(form, a, 10);

        form.addView(Ui.bodyText(a, "SHORT ISSUE HEADLINE", 9.5f, Ui.C_MUTED));
        EditText title = searchField(a, "Add a short headline (at least 3 characters).");
        title.setText(bugTitle);
        title.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { bugTitle = s.toString(); }
        });
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(a, 6);
        form.addView(title, tlp);
        gap(form, a, 10);

        form.addView(Ui.bodyText(a, "DESCRIPTION", 9.5f, Ui.C_MUTED));
        EditText desc = new EditText(a);
        desc.setHint("Add a brief description of the issue.");
        desc.setTextSize(13f);
        desc.setTextColor(Ui.C_TEXT);
        desc.setHintTextColor(Ui.C_MUTED);
        desc.setBackground(Ui.glass(a, 16));
        desc.setPadding(dp(a, 14), dp(a, 12), dp(a, 14), dp(a, 12));
        desc.setMinLines(3);
        desc.setGravity(Gravity.TOP);
        desc.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        desc.setTypeface(Ui.body(a));
        desc.setText(bugDesc);
        desc.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { bugDesc = s.toString(); }
        });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(a, 6);
        form.addView(desc, dlp);
        gap(form, a, 10);

        LinearLayout proof = Ui.row(a);
        LinearLayout pc = Ui.column(a);
        pc.addView(Ui.bodyText(a, "VISUAL PROOF (OPTIONAL)", 9.5f, Ui.C_MUTED));
        pc.addView(Ui.bodyText(a, bugImageUri.isEmpty() ? "No screenshot attached" : "Attached: " + shortUri(bugImageUri), 11f, bugImageUri.isEmpty() ? Ui.C_TEXT2 : a.store.accentA()));
        proof.addView(pc, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView pick = actionButton(a, "Attach Screenshot", false);
        pick.setOnClickListener(v -> a.pickMedia("image/*", uri -> bugImageUri = uri.toString()));
        proof.addView(pick);
        form.addView(proof, Ui.lpMatch());
        gap(form, a, 12);

        form.addView(actionButton(a, "Send Report", true, () -> {
            if (bugTitle.trim().length() < 3) { a.toast("Headline must be at least 3 characters"); return; }
            if (bugDesc.trim().isEmpty()) { a.toast("Add a brief description of the issue"); return; }
            BugReportStore.add(a, bugType, bugTitle.trim(), bugDesc.trim(), bugImageUri);
            bugTitle = ""; bugDesc = ""; bugImageUri = ""; bugType = "Bug";
            a.toast("Report submitted! Saved to My Reports.");
            a.render();
        }), Ui.lpMatch());
        col.addView(form);
        gap(col, a, 14);

        List<String[]> reports = BugReportStore.all(a);
        col.addView(sectionTitle(a, "My Reports", reports.size() + " SUBMITTED"));
        gap(col, a, 8);
        if (reports.isEmpty()) {
            col.addView(Ui.bodyText(a, "No reports yet. Submitted reports appear here.", 12f, Ui.C_TEXT2));
        }
        for (int i = 0; i < reports.size(); i++) {
            final int idx = i;
            String[] r = reports.get(i);
            LinearLayout card = Ui.card(a, 18, 12);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = dp(a, 8);
            col.addView(card, clp);
            LinearLayout row = Ui.row(a);
            LinearLayout mid = Ui.column(a);
            LinearLayout topRow = Ui.row(a);
            TextView badge = Ui.monoText(a, r[0].toUpperCase(Locale.US), 8.5f, a.store.accentA());
            badge.setBackground(Ui.glass(a, 999));
            badge.setPadding(dp(a, 7), dp(a, 3), dp(a, 7), dp(a, 3));
            topRow.addView(badge);
            TextView tt = Ui.bodyText(a, " " + r[1], 12.5f, Ui.C_TEXT);
            tt.setTypeface(Ui.body(a), Typeface.BOLD);
            topRow.addView(tt);
            mid.addView(topRow);
            TextView dd = Ui.bodyText(a, r[2], 11f, Ui.C_TEXT2);
            dd.setPadding(0, dp(a, 4), 0, 0);
            mid.addView(dd);
            String meta = r[3] + " • Submitted from this device" + (r[4].isEmpty() ? "" : " • Screenshot attached");
            TextView mm = Ui.bodyText(a, meta, 9.5f, Ui.C_MUTED);
            mm.setPadding(0, dp(a, 4), 0, 0);
            mid.addView(mm);
            row.addView(mid, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView del = Ui.icon(a, "delete", 18f, Ui.C_MUTED);
            del.setPadding(dp(a, 8), dp(a, 4), dp(a, 2), dp(a, 4));
            del.setOnClickListener(v -> { BugReportStore.remove(a, idx); a.toast("Report deleted"); a.render(); });
            row.addView(del);
            card.addView(row, Ui.lpMatch());
        }
        return wrapScroll(a, col);
    }

    public static class BugReportStore {
        static final String KEY = "bug_reports_v1";
        public static void add(MainActivity a, String type, String title, String desc, String image) {
            String stamp = new SimpleDateFormat("MMM d, yyyy HH:mm", Locale.US).format(new Date());
            String rec = type + "\u001F" + title.replace("\u001F", " ").replace("\u001E", " ")
                    + "\u001F" + desc.replace("\u001F", " ").replace("\u001E", " ")
                    + "\u001F" + stamp + "\u001F" + (image == null ? "" : image.replace("\u001E", " "));
            String all = a.store.meta(KEY, "");
            a.store.setMeta(KEY, rec + (all.isEmpty() ? "" : "\u001E" + all));
        }
        public static List<String[]> all(MainActivity a) {
            List<String[]> out = new ArrayList<>();
            String all = a.store.meta(KEY, "");
            if (all.isEmpty()) return out;
            for (String rec : all.split("\u001E")) {
                String[] p = rec.split("\u001F", -1);
                if (p.length >= 4) out.add(new String[]{p[0], p[1], p[2], p[3], p.length > 4 ? p[4] : ""});
            }
            return out;
        }
        public static void remove(MainActivity a, int index) {
            List<String[]> list = all(a);
            if (index < 0 || index >= list.size()) return;
            list.remove(index);
            StringBuilder sb = new StringBuilder();
            for (String[] p : list) {
                String rec = p[0] + "\u001F" + p[1] + "\u001F" + p[2] + "\u001F" + p[3] + "\u001F" + p[4];
                if (sb.length() > 0) sb.append("\u001E");
                sb.append(rec);
            }
            a.store.setMeta(KEY, sb.toString());
        }
    }

    // ================= Generic input dialog =================
    public interface TextCallback { void onText(String text); }

    public static void showInputDialog(MainActivity a, String title, String hint, String action, TextCallback cb) {
        final Dialog dialog = new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout panel = Ui.card(a, 24, 18);
        panel.addView(Ui.title(a, title, 18f), Ui.lpMatch());
        gap(panel, a, 8);
        EditText input = new EditText(a);
        input.setHint(hint);
        input.setTextSize(12.5f);
        input.setTextColor(Ui.C_TEXT);
        input.setHintTextColor(Ui.C_MUTED);
        input.setBackground(Ui.glass(a, 14));
        input.setPadding(dp(a, 12), dp(a, 22), dp(a, 12), dp(a, 22));
        input.setTypeface(Ui.body(a));
        panel.addView(input, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 110)));
        gap(panel, a, 10);
        LinearLayout row = Ui.row(a);
        row.addView(actionButton(a, "Cancel", false, dialog::dismiss), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rlp.leftMargin = dp(a, 8);
        row.addView(actionButton(a, action, true, () -> {
            String t = input.getText().toString().trim();
            if (t.isEmpty()) return;
            dialog.dismiss();
            cb.onText(t);
        }), rlp);
        panel.addView(row, Ui.lpMatch());
        dialog.setContentView(panel);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.CENTER);
            w.setDimAmount(0.65f);
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
        if (w != null) w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    // ================= Report storage =================
    public static class ReportStore {
        private static final String KEY = "match_reports";
        public static void add(MainActivity a, String hero, String result, String kda, String note) {
            String stamp = new java.text.SimpleDateFormat("dd MMM yyyy HH:mm", Locale.US).format(new java.util.Date());
            String rec = hero + "\u001F" + result + "\u001F" + (kda.isEmpty() ? "0/0/0" : kda) + "\u001F" + stamp + "\u001F" + note.replace("\u001E", " ").replace("\u001F", " ");
            String all = a.store.meta(KEY, "");
            a.store.setMeta(KEY, rec + (all.isEmpty() ? "" : "\u001E" + all));
        }
        public static List<String[]> all(MainActivity a) {
            List<String[]> out = new ArrayList<>();
            String all = a.store.meta(KEY, "");
            if (all.isEmpty()) return out;
            for (String rec : all.split("\u001E")) {
                String[] p = rec.split("\u001F", -1);
                if (p.length >= 4) out.add(new String[]{p[0], p[1], p[2], p[3], p.length > 4 ? p[4] : ""});
            }
            return out;
        }
        public static void remove(MainActivity a, int index) {
            List<String[]> list = all(a);
            if (index < 0 || index >= list.size()) return;
            list.remove(index);
            StringBuilder sb = new StringBuilder();
            for (String[] p : list) {
                String rec = p[0] + "\u001F" + p[1] + "\u001F" + p[2] + "\u001F" + p[3] + "\u001F" + p[4];
                if (sb.length() > 0) sb.append("\u001E");
                sb.append(rec);
            }
            a.store.setMeta(KEY, sb.toString());
        }
    }
}
