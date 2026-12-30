package com.kaifx;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.content.pm.PackageManager;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.net.wifi.WifiManager;
import android.provider.Settings;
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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class Screens {
    private static int dp(Context c, float v) { return Ui.dp(c, v); }

    private static ScrollView wrapScroll(Context c, LinearLayout child) {
        ScrollView sv = new ScrollView(c);
        sv.setFillViewport(true);
        sv.setVerticalScrollBarEnabled(false);
        sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        sv.setClipToPadding(false);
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

    private static View gap(Context c, float dp) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, dp)));
        return v;
    }

    private static void addGap(LinearLayout col, Context c, float d) { col.addView(gap(c, d)); }

    private static LinearLayout rowTitle(Context c, String title, String rightMono) {
        LinearLayout row = Ui.row(c);
        row.addView(Ui.title(c, title, 16f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (rightMono != null) row.addView(Ui.monoText(c, rightMono, 11.5f, VaultStore.get(c).accentA()));
        return row;
    }

    // ================= HEROES HOME =================
    public static View buildHeroes(MainActivity a) {
        LinearLayout col = contentColumn(a);
        ScrollView sv = wrapScroll(a, col);

        // Summary card
        LinearLayout summary = Ui.card(a, 28, 20);
        summary.setLayoutParams(Ui.lpMatch());
        LinearLayout sumTop = Ui.row(a);
        sumTop.addView(Ui.title(a, "Heroes ///", 24f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView totalBadge = Ui.monoText(a, a.repo.all().size() + " TOTAL", 11f, Ui.C_PRIMARY);
        totalBadge.setBackground(Ui.glass(a, 999));
        totalBadge.setPadding(dp(a, 12), dp(a, 6), dp(a, 12), dp(a, 6));
        sumTop.addView(totalBadge);
        summary.addView(sumTop);
        TextView sub = Ui.bodyText(a, "Cloud Vault roster with live meta win rates, skill combos, counters, and custom builds.", 13.5f, Ui.C_TEXT2);
        sub.setLineSpacing(dp(a, 2), 1.15f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(a, 10);
        summary.addView(sub, slp);
        TextView patch = Ui.bodyText(a, "Patch " + a.store.lastPatch() + " • Preview & inject", 11.5f, Ui.C_MUTED);
        patch.setPadding(0, dp(a, 10), 0, 0);
        summary.addView(patch);
        col.addView(summary);
        addGap(col, a, 12);

        // Search bar
        LinearLayout searchBox = Ui.row(a);
        searchBox.setBackground(Ui.glass(a, 16));
        searchBox.setPadding(dp(a, 14), dp(a, 4), dp(a, 10), dp(a, 4));
        searchBox.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 52)));
        searchBox.addView(Ui.icon(a, "search", 20f, Ui.C_MUTED));
        EditText search = new EditText(a);
        search.setHint("Search Ling, Kagura, Granger...");
        search.setHintTextColor(Ui.C_MUTED);
        search.setTextColor(Ui.C_TEXT);
        search.setTextSize(14f);
        search.setTypeface(Ui.body(a));
        search.setBackground(null);
        search.setSingleLine(true);
        search.setPadding(dp(a, 10), 0, dp(a, 8), 0);
        search.setText(a.heroQuery == null ? "" : a.heroQuery);
        searchBox.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        FrameLayout filterBtn = new FrameLayout(a);
        filterBtn.setBackground(Ui.glass(a, 99));
        filterBtn.addView(Ui.icon(a, "tune", 17f, Ui.C_TEXT2), new FrameLayout.LayoutParams(dp(a, 34), dp(a, 34)));
        filterBtn.setOnClickListener(v -> a.showFilterSheet());
        searchBox.addView(filterBtn, new LinearLayout.LayoutParams(dp(a, 34), dp(a, 34)));
        col.addView(searchBox);
        addGap(col, a, 10);

        // Role filter chips
        HorizontalScrollView hsv = new HorizontalScrollView(a);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout chips = Ui.row(a);
        hsv.addView(chips);
        String selectedChip;
        if (a.heroInjectOnly) selectedChip = "Injected";
        else if (a.heroFavOnly) selectedChip = "Favorites";
        else selectedChip = a.heroRole == null ? "All" : a.heroRole;
        String[] chipOpts = {"All", "Injected", "Favorites", "Assassin", "Fighter", "Mage", "Marksman", "Support", "Tank"};
        for (String opt : chipOpts) {
            boolean sel = opt.equalsIgnoreCase(selectedChip);
            TextView chip = Ui.bodyText(a, opt, 11f, sel ? Ui.C_GROUND : Ui.C_TEXT2);
            chip.setTypeface(Ui.body(a), Typeface.BOLD);
            chip.setAllCaps(true);
            chip.setLetterSpacing(0.06f);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(a, 15), dp(a, 8), dp(a, 15), dp(a, 8));
            chip.setBackground(sel ? Ui.accentBg(a, 999) : Ui.glass(a, 999));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = dp(a, 7);
            chips.addView(chip, clp);
            chip.setOnClickListener(v -> {
                if (opt.equals("Injected")) { a.heroInjectOnly = true; a.heroFavOnly = false; a.heroRole = "Injected"; }
                else if (opt.equals("Favorites")) { a.heroInjectOnly = false; a.heroFavOnly = true; a.heroRole = "Favorites"; }
                else { a.heroInjectOnly = false; a.heroFavOnly = false; a.heroRole = opt; }
                a.render();
            });
        }
        LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hl.topMargin = dp(a, 2);
        col.addView(hsv, hl);
        addGap(col, a, 8);

        // State switcher (design kit: Loaded / Skeleton / Empty / Offline)
        final String[] state = {"loaded"};
        LinearLayout stateRow = Ui.row(a);
        TextView sl = Ui.bodyText(a, "ROSTER STATE", 10.5f, Ui.C_MUTED);
        sl.setTypeface(Ui.body(a), Typeface.BOLD);
        sl.setLetterSpacing(0.07f);
        stateRow.addView(sl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        String[] stateIds = {"loaded", "loading", "empty", "offline"};
        String[] stateLabels = {"Loaded", "Skeleton", "Empty", "Offline"};
        final List<TextView> stateBtns = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            TextView b = Ui.bodyText(a, stateLabels[i], 10.5f, i == 0 ? Ui.C_PRIMARY : Ui.C_TEXT2);
            b.setTypeface(Ui.body(a), Typeface.BOLD);
            b.setPadding(dp(a, 10), dp(a, 5), dp(a, 10), dp(a, 5));
            b.setBackground(i == 0 ? Ui.accentSoftBg(a, 999, 46) : Ui.glass(a, 999));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) blp.leftMargin = dp(a, 5);
            stateRow.addView(b, blp);
            stateBtns.add(b);
            final int idx = i;
            b.setOnClickListener(v -> {
                state[0] = stateIds[idx];
                for (int j = 0; j < stateBtns.size(); j++) {
                    stateBtns.get(j).setTextColor(j == idx ? Ui.C_PRIMARY : Ui.C_TEXT2);
                    stateBtns.get(j).setBackground(j == idx ? Ui.accentSoftBg(a, 999, 46) : Ui.glass(a, 999));
                }
                // refresh grid below
                if (stateBtns.size() > 0) {
                    ViewGroup g = (ViewGroup) b.getRootView().findViewWithTag("kaifx_grid");
                    // tag is set below if available
                }
            });
        }
        col.addView(stateRow);
        addGap(col, a, 12);

        LinearLayout grid = new LinearLayout(a);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setLayoutParams(Ui.lpMatch());
        grid.setTag("kaifx_grid");
        col.addView(grid);

        final Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> renderHeroGrid(a, grid, state[0]);
        refresh[0].run();

        // wire state chips to refresh
        for (int i = 0; i < stateBtns.size(); i++) {
            final int idx = i;
            stateBtns.get(i).setOnClickListener(v -> {
                state[0] = stateIds[idx];
                for (int j = 0; j < stateBtns.size(); j++) {
                    stateBtns.get(j).setTextColor(j == idx ? Ui.C_PRIMARY : Ui.C_TEXT2);
                    stateBtns.get(j).setBackground(j == idx ? Ui.accentSoftBg(a, 999, 46) : Ui.glass(a, 999));
                }
                refresh[0].run();
            });
        }

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                a.heroQuery = s.toString();
                refresh[0].run();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        return sv;
    }

    private static void renderHeroGrid(MainActivity a, LinearLayout grid, String state) {
        grid.removeAllViews();
        if ("loading".equals(state)) {
            for (int r = 0; r < 3; r++) {
                LinearLayout row = Ui.row(a);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (r > 0) rlp.topMargin = dp(a, 12);
                grid.addView(row, rlp);
                for (int c = 0; c < 2; c++) {
                    LinearLayout card = Ui.card(a, 20, 12);
                    View media = new View(a);
                    media.setBackground(Ui.glass(a, 16));
                    card.addView(media, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 106)));
                    TextView sk = Ui.bodyText(a, "Loading roster…", 12f, Ui.C_MUTED);
                    sk.setPadding(0, dp(a, 10), 0, 0);
                    card.addView(sk);
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    if (c == 0) clp.rightMargin = dp(a, 6); else clp.leftMargin = dp(a, 6);
                    row.addView(card, clp);
                }
            }
            return;
        }
        if ("empty".equals(state)) {
            grid.addView(stateCard(a, "cloud_download", "Cloud Vault Sync Needed",
                    "No local hero database found yet. Sync with Cloud Vault to download all 134 heroes.",
                    "Sync Cloud Vault Now", () -> { a.openScreen("cloud"); a.syncCloud(true); }, Ui.C_PRIMARY));
            return;
        }
        if ("offline".equals(state)) {
            grid.addView(stateCard(a, "wifi_off", "Cloud Vault Offline",
                    "Unable to reach Cloud Vault servers. Check your connection and retry.",
                    "Retry", () -> a.syncCloud(true), Ui.C_WARN));
            return;
        }

        List<Hero> list = a.repo.filter(a.heroQuery, a.heroRole, a.heroFavOnly, a.heroInjectOnly, a.heroSort, a.store);
        if (list.isEmpty()) {
            grid.addView(stateCard(a, "search_off", "No Heroes Found",
                    "No hero matches your search or filters. Try clearing the search and filters.",
                    "Clear Filters", () -> {
                        a.heroQuery = ""; a.heroRole = "All"; a.heroFavOnly = false; a.heroInjectOnly = false;
                        a.render();
                    }, Ui.C_MUTED));
            return;
        }
        // section count row
        LinearLayout head = Ui.row(a);
        TextView count = Ui.bodyText(a, list.size() + " HEROES", 11f, Ui.C_TEXT2);
        count.setTypeface(Ui.body(a), Typeface.BOLD);
        count.setLetterSpacing(0.08f);
        head.addView(count, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        head.addView(Ui.monoText(a, "///", 12f, VaultStore.get(a).accentA()));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.bottomMargin = dp(a, 10);
        grid.addView(head, hlp);

        int rows = (list.size() + 1) / 2;
        for (int r = 0; r < rows; r++) {
            LinearLayout row = Ui.row(a);
            row.setGravity(Gravity.TOP);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (r > 0) rlp.topMargin = dp(a, 12);
            grid.addView(row, rlp);
            for (int c = 0; c < 2; c++) {
                int idx = r * 2 + c;
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c == 0) clp.rightMargin = dp(a, 6); else clp.leftMargin = dp(a, 6);
                if (idx < list.size()) {
                    View card = heroCard(a, list.get(idx));
                    row.addView(card, clp);
                } else {
                    View spacer = new View(a);
                    row.addView(spacer, clp);
                }
            }
        }
    }

    private static View stateCard(MainActivity a, String icon, String title, String body, String action, Runnable onClick, int tint) {
        LinearLayout card = Ui.card(a, 24, 22);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout ib = new FrameLayout(a);
        ib.setBackground(Ui.roundBg(a, Color.argb(30, Color.red(tint), Color.green(tint), Color.blue(tint)), 20,
                Color.argb(80, Color.red(tint), Color.green(tint), Color.blue(tint)), 1));
        ib.addView(Ui.icon(a, icon, 30f, tint), new FrameLayout.LayoutParams(dp(a, 60), dp(a, 60)));
        card.addView(ib, new LinearLayout.LayoutParams(dp(a, 60), dp(a, 60)));
        TextView t = Ui.title(a, title, 19f);
        t.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(a, 14);
        card.addView(t, tlp);
        TextView b = Ui.bodyText(a, body, 13f, Ui.C_TEXT2);
        b.setGravity(Gravity.CENTER);
        b.setLineSpacing(dp(a, 2), 1.15f);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(a, 8);
        card.addView(b, blp);
        TextView btn = Ui.bodyText(a, action, 13.5f, Ui.C_GROUND);
        btn.setTypeface(Ui.body(a), Typeface.BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(0, dp(a, 12), 0, dp(a, 12));
        btn.setBackground(Ui.accentBg(a, 999));
        btn.setOnClickListener(v -> onClick.run());
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.topMargin = dp(a, 18);
        card.addView(btn, btnLp);
        return card;
    }

    private static View heroCard(MainActivity a, Hero h) {
        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.glass(a, 20));
        card.setElevation(dp(a, 4));
        card.setClipToPadding(false);
        card.setOnClickListener(v -> a.openHero(h.id));
        Ui.applyPress(card);

        FrameLayout media = new FrameLayout(a);
        HeroAvatarView avatar = new HeroAvatarView(a);
        avatar.setRadiusDp(20);
        avatar.setHero(h);
        media.addView(avatar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 122)));

        int roleColor = HeroAvatarView.roleColor(h.role);
        TextView role = Ui.bodyText(a, h.role, 9.5f, Ui.C_TEXT);
        role.setTypeface(Ui.body(a), Typeface.BOLD);
        role.setAllCaps(true);
        role.setLetterSpacing(0.06f);
        role.setPadding(dp(a, 8), dp(a, 4), dp(a, 8), dp(a, 4));
        role.setBackground(Ui.roundBg(a, 0xB309090B, 999,
                Color.argb(110, Color.red(roleColor), Color.green(roleColor), Color.blue(roleColor)), 1));
        FrameLayout.LayoutParams rolelp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rolelp.gravity = Gravity.TOP | Gravity.START;
        rolelp.setMargins(dp(a, 8), dp(a, 8), 0, 0);
        media.addView(role, rolelp);

        TextView star = Ui.icon(a, "star", 17f, a.store.isFavorite(h.id) ? a.store.accentB() : Ui.C_MUTED);
        star.setGravity(Gravity.CENTER);
        GradientDrawable starBg = new GradientDrawable();
        starBg.setShape(GradientDrawable.OVAL);
        starBg.setColor(0xA609090B);
        starBg.setStroke(Math.max(1, dp(a, 1)), 0x33FFFFFF);
        star.setBackground(starBg);
        star.setOnClickListener(v -> {
            boolean fav = a.store.toggleFavorite(h.id);
            star.setTextColor(fav ? a.store.accentB() : Ui.C_MUTED);
            a.toast(h.name + (fav ? " added to Favorites" : " removed from Favorites"));
        });
        FrameLayout.LayoutParams stlp = new FrameLayout.LayoutParams(dp(a, 28), dp(a, 28));
        stlp.gravity = Gravity.TOP | Gravity.END;
        stlp.setMargins(0, dp(a, 8), dp(a, 8), 0);
        media.addView(star, stlp);

        if (a.store.isInjected(h.id)) {
            TextView inj = Ui.bodyText(a, "INJECTED", 8.5f, Ui.C_PRIMARY);
            inj.setTypeface(Ui.body(a), Typeface.BOLD);
            inj.setLetterSpacing(0.06f);
            inj.setPadding(dp(a, 7), dp(a, 3), dp(a, 7), dp(a, 3));
            inj.setBackground(Ui.accentSoftBg(a, 999, 55));
            FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ilp.gravity = Gravity.BOTTOM | Gravity.START;
            ilp.setMargins(dp(a, 8), 0, 0, dp(a, 8));
            media.addView(inj, ilp);
        }
        card.addView(media, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout info = new LinearLayout(a);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(a, 10), dp(a, 8), dp(a, 10), dp(a, 10));
        LinearLayout nameRow = Ui.row(a);
        nameRow.addView(Ui.title(a, h.name, 15.5f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        nameRow.addView(Ui.monoText(a, h.tier, 11f, "S+".equals(h.tier) ? a.store.accentA() : Ui.C_TEXT2));
        info.addView(nameRow, Ui.lpMatch());
        TextView stats = Ui.bodyText(a, Ui.pct(h.wr) + " WR • " + Ui.pct(h.pr) + " PR", 11f, Ui.C_TEXT2);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(a, 4);
        info.addView(stats, slp);
        card.addView(info, Ui.lpMatch());
        return card;
    }

    // ================= HERO DETAIL =================
    public static View buildHeroDetail(MainActivity a, Hero h, String tab) {
        FrameLayout root = new FrameLayout(a);
        LinearLayout col = contentColumn(a);
        col.setPadding(dp(a, 18), dp(a, 12), dp(a, 18), dp(a, 110));
        ScrollView sv = wrapScroll(a, col);
        root.addView(sv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Top row
        LinearLayout top = Ui.row(a);
        FrameLayout back = new FrameLayout(a);
        back.setBackground(Ui.glass(a, 99));
        back.addView(Ui.icon(a, "arrow_back", 20f, Ui.C_TEXT), new FrameLayout.LayoutParams(dp(a, 42), dp(a, 42)));
        back.setOnClickListener(v -> a.goBack());
        top.addView(back, new LinearLayout.LayoutParams(dp(a, 42), dp(a, 42)));
        LinearLayout bc = Ui.column(a);
        TextView crumb = Ui.bodyText(a, "HEROES / " + h.role.toUpperCase(Locale.US), 9.5f, Ui.C_MUTED);
        crumb.setLetterSpacing(0.08f);
        crumb.setTypeface(Ui.body(a), Typeface.BOLD);
        TextView nm = Ui.title(a, h.name, 16f);
        LinearLayout.LayoutParams bclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bclp.leftMargin = dp(a, 12);
        bc.addView(crumb);
        bc.addView(nm);
        top.addView(bc, bclp);
        FrameLayout fav = new FrameLayout(a);
        fav.setBackground(Ui.glass(a, 99));
        TextView favIcon = Ui.icon(a, "star", 19f, a.store.isFavorite(h.id) ? a.store.accentB() : Ui.C_TEXT2);
        fav.addView(favIcon, new FrameLayout.LayoutParams(dp(a, 42), dp(a, 42)));
        fav.setOnClickListener(v -> {
            boolean on = a.store.toggleFavorite(h.id);
            favIcon.setTextColor(on ? a.store.accentB() : Ui.C_TEXT2);
            a.toast(on ? h.name + " added to Favorites" : h.name + " removed from Favorites");
        });
        LinearLayout.LayoutParams fvlp = new LinearLayout.LayoutParams(dp(a, 42), dp(a, 42));
        fvlp.leftMargin = dp(a, 8);
        top.addView(fav, fvlp);
        FrameLayout share = new FrameLayout(a);
        share.setBackground(Ui.glass(a, 99));
        share.addView(Ui.icon(a, "share", 18f, Ui.C_TEXT2), new FrameLayout.LayoutParams(dp(a, 42), dp(a, 42)));
        share.setOnClickListener(v -> a.shareHero(h));
        LinearLayout.LayoutParams shlp = new LinearLayout.LayoutParams(dp(a, 42), dp(a, 42));
        shlp.leftMargin = dp(a, 8);
        top.addView(share, shlp);
        col.addView(top, Ui.lpMatch());
        addGap(col, a, 14);

        // Hero visual header
        LinearLayout heroCard = new LinearLayout(a);
        heroCard.setOrientation(LinearLayout.VERTICAL);
        heroCard.setBackground(Ui.glass(a, 28));
        heroCard.setElevation(dp(a, 6));
        heroCard.setClipToPadding(false);
        FrameLayout media = new FrameLayout(a);
        HeroAvatarView av = new HeroAvatarView(a);
        av.setDetail(true);
        av.setRadiusDp(28);
        av.setHero(h);
        media.addView(av, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 232)));
        TextView tier = Ui.badge(a, h.tier + " Tier", h.role.equals("Assassin") ? a.store.accentA() : Ui.C_PRIMARY, false);
        FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.gravity = Gravity.TOP | Gravity.START;
        tlp.setMargins(dp(a, 14), dp(a, 14), 0, 0);
        media.addView(tier, tlp);
        TextView metaChip = Ui.monoText(a, h.role.toUpperCase(Locale.US) + " • " + h.lane.toUpperCase(Locale.US), 10.5f, Ui.C_TEXT);
        metaChip.setPadding(dp(a, 12), dp(a, 7), dp(a, 12), dp(a, 7));
        metaChip.setBackground(Ui.roundBg(a, 0xB309090B, 999, 0x40FFFFFF, 1));
        FrameLayout.LayoutParams mlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.gravity = Gravity.BOTTOM | Gravity.START;
        mlp.setMargins(dp(a, 14), 0, 0, dp(a, 14));
        media.addView(metaChip, mlp);
        heroCard.addView(media, Ui.lpMatch());
        LinearLayout idBody = new LinearLayout(a);
        idBody.setOrientation(LinearLayout.VERTICAL);
        idBody.setPadding(dp(a, 16), dp(a, 12), dp(a, 16), dp(a, 14));
        idBody.addView(Ui.title(a, h.name, 27f), Ui.lpMatch());
        TextView title = Ui.bodyText(a, h.title == null ? h.role + " • " + h.lane : h.title, 13f, Ui.C_TEXT2);
        LinearLayout.LayoutParams titlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titlp.topMargin = dp(a, 4);
        idBody.addView(title, titlp);
        heroCard.addView(idBody, Ui.lpMatch());
        col.addView(heroCard, Ui.lpMatch());
        addGap(col, a, 12);

        // Stat tiles
        LinearLayout stats = Ui.row(a);
        String[][] statData = {{"WIN RATE", Ui.pct(h.wr)}, {"PICK RATE", Ui.pct(h.pr)}, {"BAN RATE", Ui.pct(h.br)}};
        for (int i = 0; i < 3; i++) {
            LinearLayout tile = Ui.card(a, 18, 12);
            TextView lb = Ui.bodyText(a, statData[i][0], 9.5f, Ui.C_MUTED);
            lb.setTypeface(Ui.body(a), Typeface.BOLD);
            lb.setLetterSpacing(0.07f);
            tile.addView(lb);
            TextView val = Ui.monoText(a, statData[i][1], 16f, i == 0 ? a.store.accentA() : Ui.C_TEXT);
            LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            vlp.topMargin = dp(a, 6);
            tile.addView(val, vlp);
            LinearLayout.LayoutParams tlp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) tlp2.leftMargin = dp(a, 8);
            stats.addView(tile, tlp2);
        }
        col.addView(stats, Ui.lpMatch());
        addGap(col, a, 14);

        // Tabs
        HorizontalScrollView thsv = new HorizontalScrollView(a);
        thsv.setHorizontalScrollBarEnabled(false);
        thsv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout tabs = Ui.row(a);
        thsv.addView(tabs);
        String[][] tabOpts = {{"overview", "Overview"}, {"attributes", "Attributes"}, {"skills", "Skills"},
                {"combos", "Combos"}, {"counters", "Counters"}, {"synergy", "Synergy"}, {"builds", "Builds"}, {"skins", "Skins"}};
        String activeTab = tab == null ? "overview" : tab;
        for (String[] opt : tabOpts) {
            boolean sel = opt[0].equals(activeTab);
            TextView t = Ui.bodyText(a, opt[1], 12.5f, sel ? Ui.C_GROUND : Ui.C_TEXT2);
            t.setTypeface(Ui.body(a), Typeface.BOLD);
            t.setGravity(Gravity.CENTER);
            t.setPadding(dp(a, 15), dp(a, 9), dp(a, 15), dp(a, 9));
            t.setBackground(sel ? Ui.accentBg(a, 999) : Ui.glass(a, 999));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(a, 7);
            tabs.addView(t, lp);
            final String id = opt[0];
            t.setOnClickListener(v -> a.setDetailTab(id));
        }
        col.addView(thsv, Ui.lpMatch());
        addGap(col, a, 12);

        // Tab body
        LinearLayout body = Ui.card(a, 24, 18);
        body.setLayoutParams(Ui.lpMatch());
        if ("attributes".equals(activeTab)) {
            addSectionHeader(a, body, "Combat Attributes", "LIVE META");
            int[][] attrs = {{h.offense, 100, 0}, {h.mobility, 100, 0}, {h.durability, 100, 0}, {h.difficulty, 100, 0}};
            String[] attrNames = {"Offense", "Mobility", "Durability", "Difficulty"};
            for (int i = 0; i < attrNames.length; i++) {
                addAttributeRow(a, body, attrNames[i], attrs[i][0], 100, a.store.accentA());
            }
        } else if ("skills".equals(activeTab)) {
            addSectionHeader(a, body, "Skills & Passives", "KIT");
            if (h.passiveName != null && !h.passiveName.isEmpty()) {
                addSkillCard(a, body, "PASSIVE", h.passiveName, "", h.passiveDesc, a.store.accentB());
            }
            if (h.skills.isEmpty()) body.addView(Ui.bodyText(a, "No skill data available.", 12.5f, Ui.C_TEXT2));
            for (int i = 0; i < h.skills.size(); i++) {
                Hero.Skill s = h.skills.get(i);
                addSkillCard(a, body, "SKILL " + (i + 1), s.name, s.cd == null ? "" : s.cd, s.desc, a.store.accentA());
            }
        } else if ("combos".equals(activeTab)) {
            addSectionHeader(a, body, "Skill Combos", "BURST");
            if (h.combos.isEmpty()) body.addView(Ui.bodyText(a, "No combo data available.", 12.5f, Ui.C_TEXT2));
            for (Hero.Combo c : h.combos) {
                LinearLayout cc = Ui.card(a, 16, 12);
                cc.setBackground(Ui.glass(a, 18));
                cc.setElevation(0);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.bottomMargin = dp(a, 8);
                body.addView(cc, clp);
                cc.addView(Ui.bodyText(a, c.name, 12f, Ui.C_MUTED));
                TextView seq = Ui.monoText(a, c.sequence, 12.5f, a.store.accentA());
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                slp.topMargin = dp(a, 6);
                cc.addView(seq, slp);
                TextView note = Ui.bodyText(a, c.note, 12f, Ui.C_TEXT2);
                LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                nlp.topMargin = dp(a, 6);
                cc.addView(note, nlp);
            }
        } else if ("counters".equals(activeTab)) {
            addSectionHeader(a, body, "Counter Matchups", "DRAFT");
            addNameSection(a, body, "Strong Against", h.strong, Ui.C_SUCCESS);
            addNameSection(a, body, "Countered By", h.weak, Ui.C_ERROR);
            List<Hero> counters = a.repo.countersFor(h.name);
            addNameSection(a, body, "Best Picks Into " + h.name, heroNames(counters), a.store.accentA());
        } else if ("synergy".equals(activeTab)) {
            addSectionHeader(a, body, "Team Synergy", "COMP");
            addNameSection(a, body, "Synergy", h.synergy == null ? Collections.emptyList() : splitNames(h.synergy), a.store.accentB());
            if (h.desc != null && !h.desc.isEmpty()) {
                TextView desc = Ui.bodyText(a, h.desc, 12.5f, Ui.C_TEXT2);
                desc.setLineSpacing(dp(a, 2), 1.2f);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                dlp.topMargin = dp(a, 8);
                body.addView(desc, dlp);
            }
        } else if ("builds".equals(activeTab)) {
            addSectionHeader(a, body, "Recommended Builds", "META");
            if (h.builds.isEmpty()) body.addView(Ui.bodyText(a, "No build data available.", 12.5f, Ui.C_TEXT2));
            for (Hero.Build b : h.builds) {
                LinearLayout bc2 = Ui.card(a, 18, 14);
                bc2.setBackground(Ui.glass(a, 18));
                bc2.setElevation(0);
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                blp.bottomMargin = dp(a, 8);
                body.addView(bc2, blp);
                LinearLayout hdr = Ui.row(a);
                LinearLayout hcol = Ui.column(a);
                hcol.addView(Ui.title(a, b.name, 14.5f));
                TextView wr = Ui.monoText(a, Ui.pct(b.wr) + " WIN RATE", 10.5f, a.store.accentA());
                LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                wlp.topMargin = dp(a, 3);
                hcol.addView(wr, wlp);
                hdr.addView(hcol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                if (a.store.appliedBuild(h.id).equals(b.name)) {
                    hdr.addView(Ui.badge(a, "Active", a.store.accentA(), true));
                }
                bc2.addView(hdr, Ui.lpMatch());
                TextView emblem = Ui.bodyText(a, "Emblem: " + b.emblem, 11.5f, Ui.C_TEXT2);
                LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                elp.topMargin = dp(a, 8);
                bc2.addView(emblem, elp);
                TextView items = Ui.bodyText(a, joinStrings(b.items, " • "), 11.5f, Ui.C_MUTED);
                LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ilp.topMargin = dp(a, 5);
                bc2.addView(items, ilp);
                TextView apply = Ui.bodyText(a, "Apply Build", 12f, Ui.C_GROUND);
                apply.setTypeface(Ui.body(a), Typeface.BOLD);
                apply.setGravity(Gravity.CENTER);
                apply.setPadding(0, dp(a, 9), 0, dp(a, 9));
                apply.setBackground(Ui.accentBg(a, 999));
                LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                alp.topMargin = dp(a, 10);
                bc2.addView(apply, alp);
                final Hero.Build fb = b;
                apply.setOnClickListener(v -> a.showApplyBuildDialog(h, fb));
            }
        } else if ("skins".equals(activeTab)) {
            ExtraScreens.addHeroSkinsInline(a, body, h);
        } else {
            addSectionHeader(a, body, "Overview", "META");
            TextView desc = Ui.bodyText(a, h.desc == null ? h.name + " is a " + h.role + " hero in Mobile Legends: Bang Bang." : h.desc, 13f, Ui.C_TEXT2);
            desc.setLineSpacing(dp(a, 2), 1.22f);
            body.addView(desc, Ui.lpMatch());
            TextView story = Ui.bodyText(a, "READ OFFICIAL MLBB HERO STORY", 10.5f, a.store.accentA());
            story.setTypeface(Ui.body(a), Typeface.BOLD);
            story.setLetterSpacing(0.05f);
            story.setPadding(0, dp(a, 10), 0, dp(a, 4));
            story.setOnClickListener(v -> {
                try {
                    a.startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://mobile-legends.fandom.com/wiki/" + android.net.Uri.encode(h.name))));
                } catch (Exception e) { a.toast("No browser available"); }
            });
            body.addView(story, Ui.lpMatch());
            addGap(body, a, 8);
            addAttributeRow(a, body, "Offense", h.offense, 100, a.store.accentA());
            addAttributeRow(a, body, "Mobility", h.mobility, 100, a.store.accentA());
            addAttributeRow(a, body, "Durability", h.durability, 100, a.store.accentA());
            addAttributeRow(a, body, "Difficulty", h.difficulty, 100, a.store.accentA());
            TextView comboHead = Ui.bodyText(a, "CORE BURST COMBO", 10f, Ui.C_MUTED);
            comboHead.setTypeface(Ui.body(a), Typeface.BOLD);
            comboHead.setLetterSpacing(0.07f);
            LinearLayout.LayoutParams chlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            chlp.topMargin = dp(a, 14);
            body.addView(comboHead, chlp);
            TextView combo = Ui.monoText(a, h.coreBurstCombo(), 12.5f, a.store.accentA());
            LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cblp.topMargin = dp(a, 5);
            body.addView(combo, cblp);
        }
        col.addView(body, Ui.lpMatch());

        // Bottom action bar
        LinearLayout bottom = Ui.row(a);
        GradientDrawable bbg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x0009090B, 0xF209090B});
        bottom.setBackground(bbg);
        bottom.setPadding(dp(a, 18), dp(a, 18), dp(a, 18), dp(a, 18) + a.navInset);
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.gravity = Gravity.BOTTOM;
        root.addView(bottom, blp);
        TextView preview = Ui.bodyText(a, "Live Preview", 13f, Ui.C_TEXT);
        preview.setTypeface(Ui.body(a), Typeface.BOLD);
        preview.setGravity(Gravity.CENTER);
        preview.setPadding(0, dp(a, 13), 0, dp(a, 13));
        preview.setBackground(Ui.glass(a, 999));
        preview.setOnClickListener(v -> a.showGlassDialog("auto_awesome", h.name + " Live Preview",
                h.name + " • " + h.role + "\nCore combo: " + h.coreBurstCombo() + "\nWR " + Ui.pct(h.wr) + " • Pick " + Ui.pct(h.pr),
                "Close", null, null, null, a.store.accentA()));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        plp.rightMargin = dp(a, 8);
        bottom.addView(preview, plp);
        boolean injected = a.store.isInjected(h.id);
        TextView inject = Ui.bodyText(a, injected ? "Injected" : "Inject Skin", 13f, Ui.C_GROUND);
        inject.setTypeface(Ui.body(a), Typeface.BOLD);
        inject.setGravity(Gravity.CENTER);
        inject.setPadding(0, dp(a, 13), 0, dp(a, 13));
        inject.setBackground(Ui.accentBg(a, 999));
        inject.setOnClickListener(v -> a.injectHero(h));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ilp.leftMargin = dp(a, 8);
        bottom.addView(inject, ilp);
        return root;
    }

    private static void addSectionHeader(MainActivity a, LinearLayout body, String title, String right) {
        LinearLayout row = Ui.row(a);
        row.addView(Ui.title(a, title, 17f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(Ui.monoText(a, right, 10f, a.store.accentA()));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(a, 12);
        body.addView(row, lp);
    }

    private static void addAttributeRow(MainActivity a, LinearLayout body, String name, int value, int max, int color) {
        LinearLayout row = Ui.row(a);
        TextView lb = Ui.bodyText(a, name, 12f, Ui.C_TEXT2);
        row.addView(lb, new LinearLayout.LayoutParams(dp(a, 92), ViewGroup.LayoutParams.WRAP_CONTENT));
        ProgressView pv = new ProgressView(a);
        pv.setProgress(100f * value / Math.max(1, max));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, dp(a, 8), 1f);
        row.addView(pv, plp);
        TextView val = Ui.monoText(a, String.valueOf(value), 11f, Ui.C_TEXT);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(dp(a, 34), ViewGroup.LayoutParams.WRAP_CONTENT);
        vlp.leftMargin = dp(a, 10);
        val.setGravity(Gravity.END);
        row.addView(val, vlp);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = dp(a, 12);
        body.addView(row, rlp);
    }

    private static void addSkillCard(MainActivity a, LinearLayout body, String tag, String name, String cd, String desc, int tint) {
        LinearLayout card = Ui.card(a, 16, 12);
        card.setBackground(Ui.glass(a, 18));
        card.setElevation(0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(a, 8);
        body.addView(card, lp);
        LinearLayout top = Ui.row(a);
        TextView tg = Ui.bodyText(a, tag, 9.5f, tint);
        tg.setTypeface(Ui.body(a), Typeface.BOLD);
        tg.setLetterSpacing(0.07f);
        tg.setPadding(dp(a, 8), dp(a, 4), dp(a, 8), dp(a, 4));
        tg.setBackground(Ui.roundBg(a, Color.argb(30, Color.red(tint), Color.green(tint), Color.blue(tint)), 999,
                Color.argb(90, Color.red(tint), Color.green(tint), Color.blue(tint)), 1));
        top.addView(tg);
        TextView nm = Ui.title(a, name == null ? "" : name, 14.5f);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        nlp.leftMargin = dp(a, 8);
        top.addView(nm, nlp);
        if (cd != null && !cd.isEmpty()) top.addView(Ui.monoText(a, cd, 10.5f, Ui.C_TEXT2));
        card.addView(top, Ui.lpMatch());
        if (desc != null && !desc.isEmpty()) {
            TextView d = Ui.bodyText(a, desc, 12f, Ui.C_TEXT2);
            d.setLineSpacing(dp(a, 2), 1.16f);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dlp.topMargin = dp(a, 7);
            card.addView(d, dlp);
        }
    }

    private static void addNameSection(MainActivity a, LinearLayout body, String title, List<String> names, int color) {
        TextView hd = Ui.bodyText(a, title.toUpperCase(Locale.US), 10f, Ui.C_MUTED);
        hd.setTypeface(Ui.body(a), Typeface.BOLD);
        hd.setLetterSpacing(0.07f);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(a, 6);
        hlp.bottomMargin = dp(a, 8);
        body.addView(hd, hlp);
        if (names == null || names.isEmpty()) {
            body.addView(Ui.bodyText(a, "None listed", 12f, Ui.C_TEXT2));
            addGap(body, a, 8);
            return;
        }
        LinearLayout wrap = new LinearLayout(a);
        wrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row = Ui.row(a);
        for (int i = 0; i < names.size(); i++) {
            TextView chip = Ui.bodyText(a, names.get(i), 11.5f, color);
            chip.setTypeface(Ui.body(a), Typeface.BOLD);
            chip.setPadding(dp(a, 11), dp(a, 6), dp(a, 11), dp(a, 6));
            chip.setBackground(Ui.roundBg(a, Color.argb(26, Color.red(color), Color.green(color), Color.blue(color)), 999,
                    Color.argb(90, Color.red(color), Color.green(color), Color.blue(color)), 1));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = dp(a, 6);
            clp.bottomMargin = dp(a, 6);
            row.addView(chip, clp);
            if (row.getChildCount() >= 3) { wrap.addView(row); row = Ui.row(a); }
        }
        if (row.getChildCount() > 0) wrap.addView(row);
        body.addView(wrap, Ui.lpMatch());
        addGap(body, a, 8);
    }

    private static List<String> heroNames(List<Hero> list) {
        List<String> out = new ArrayList<>();
        for (Hero h : list) out.add(h.name);
        return out;
    }
    private static List<String> splitNames(String csv) {
        List<String> out = new ArrayList<>();
        if (csv == null) return out;
        for (String s : csv.split(",")) if (!s.trim().isEmpty()) out.add(s.trim());
        return out;
    }
    private static String joinStrings(List<String> in, String sep) {
        StringBuilder sb = new StringBuilder();
        for (String s : in) { if (sb.length() > 0) sb.append(sep); sb.append(s); }
        return sb.toString();
    }

    // ================= MENU =================
    public static View buildMenu(MainActivity a) {
        LinearLayout col = contentColumn(a);
        ScrollView sv = wrapScroll(a, col);

        LinearLayout hero = Ui.card(a, 28, 20);
        hero.setLayoutParams(Ui.lpMatch());
        LinearLayout htop = Ui.row(a);
        htop.addView(Ui.title(a, "Command Center", 24f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        htop.addView(Ui.badge(a, "PRO", Ui.C_PRIMARY, false));
        hero.addView(htop);
        TextView sub = Ui.bodyText(a, "Every KaiFX Pro tool in one place. Cloud Vault, draft analysis, screen capture, and in-game assistant are unlocked by default.", 13f, Ui.C_TEXT2);
        sub.setLineSpacing(dp(a, 2), 1.18f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(a, 10);
        hero.addView(sub, slp);
        col.addView(hero);
        addGap(col, a, 14);

        // Quick stats
        LinearLayout statRow = Ui.row(a);
        String[][] qs = {{"HEROES", String.valueOf(a.repo.all().size())}, {"PATCH", a.store.lastPatch()}, {"FAVS", String.valueOf(a.store.favoriteCount())}};
        for (int i = 0; i < qs.length; i++) {
            LinearLayout tile = Ui.card(a, 18, 12);
            TextView lb = Ui.bodyText(a, qs[i][0], 9.5f, Ui.C_MUTED);
            lb.setTypeface(Ui.body(a), Typeface.BOLD);
            lb.setLetterSpacing(0.07f);
            tile.addView(lb);
            TextView val = Ui.monoText(a, qs[i][1], 15f, i == 1 ? a.store.accentA() : Ui.C_TEXT);
            LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            vlp.topMargin = dp(a, 6);
            tile.addView(val, vlp);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = dp(a, 8);
            statRow.addView(tile, lp);
        }
        col.addView(statRow);
        addGap(col, a, 14);

        LinearLayout toolsTitle = rowTitle(a, "All Tools", "20 MODULES");
        col.addView(toolsTitle);
        addGap(col, a, 10);

        String[][] tools = {
                {"cloud", "cloud_queue", "Cloud Vault", "Sync MLBB patch data & hero database", "SYNC"},
                {"counter", "compare_arrows", "Counter Analyzer", "Compare picks, win rates & best counters", "DRAFT"},
                {"draft", "groups", "Draft Analyzer", "Team profile, counter picks, bans & counter build", "DRAFT"},
                {"skins", "palette", "Skin Suite", "1,352 skins, injector, VFX options & backups", "SKIN"},
                {"skin_options", "tune", "Skin Engine Options", "Replace slot, forms, radiant kit & audio/VFX", "SKIN"},
                {"emotes", "mood", "Emote Collection", "671 battle emotes, emojis & 36 recalls", "COSMETIC"},
                {"custom_emote", "auto_awesome", "Custom Emote Creator", "Picture + audio custom emote editor", "COSMETIC"},
                {"recall", "cached", "Recall Effect FX", "36 recall effects ready to equip", "COSMETIC"},
                {"tower", "castle", "Tower Skins", "31 tower skins, LED turrets & statues", "COSMETIC"},
                {"equipment", "swords", "Equipment Directory", "105 items with tags & counter-build data", "GEAR"},
                {"emblem", "workspace_premium", "Emblem Builder", "7 emblem sets & 26 universal talents", "GEAR"},
                {"combos", "bolt", "Skill Combos", "Core burst and advanced skill sequences", "SKILL"},
                {"builds", "shield", "Builds", "Top meta item loadouts and emblem sets", "GEAR"},
                {"reports", "insights", "Match Reports", "Log matches, KDA and personal performance", "LOG"},
                {"bug_reports", "support_agent", "Bug Reports", "Report an issue & view My Reports", "SUPPORT"},
                {"capture", "screenshot_monitor", "Draft Scan", "Capture draft screen and auto-detect picks", "OCR"},
                {"database_stats", "database", "Database Stats", "Vault metrics and local data health check", "DATA"},
                {"adb", "adb", "ADB Pairing", "Wireless debugging pairing and port helper", "DEV"},
                {"notifications", "notifications_active", "Notifications", "Patch alerts and vault sync updates", "ALERT"},
                {"settings", "settings", "Settings", "Tune appearance, assistant, services & workflow", "APP"}
        };
        for (int i = 0; i < tools.length; i += 2) {
            LinearLayout row = Ui.row(a);
            row.setGravity(Gravity.TOP);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) rlp.topMargin = dp(a, 10);
            col.addView(row, rlp);
            for (int j = 0; j < 2; j++) {
                int idx = i + j;
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (j == 0) lp.rightMargin = dp(a, 5); else lp.leftMargin = dp(a, 5);
                if (idx >= tools.length) { row.addView(new View(a), lp); continue; }
                final String[] t = tools[idx];
                LinearLayout card = Ui.card(a, 22, 15);
                card.setOnClickListener(v -> a.openScreen(t[0]));
                Ui.applyPress(card);
                LinearLayout top = Ui.row(a);
                top.addView(Ui.iconBox(a, t[1], 42, 21, a.store.accentA()), new LinearLayout.LayoutParams(dp(a, 42), dp(a, 42)));
                TextView badge = Ui.monoText(a, t[4], 8.5f, Ui.C_TEXT2);
                badge.setBackground(Ui.glass(a, 999));
                badge.setPadding(dp(a, 7), dp(a, 4), dp(a, 7), dp(a, 4));
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                blp.leftMargin = dp(a, 8);
                LinearLayout badgeWrap = Ui.row(a);
                badgeWrap.setGravity(Gravity.END);
                badgeWrap.addView(badge);
                top.addView(badgeWrap, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                card.addView(top, Ui.lpMatch());
                TextView title = Ui.title(a, t[2], 15.5f);
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                tlp.topMargin = dp(a, 12);
                card.addView(title, tlp);
                TextView desc = Ui.bodyText(a, t[3], 11.5f, Ui.C_TEXT2);
                desc.setLineSpacing(dp(a, 1.5f), 1.15f);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                dlp.topMargin = dp(a, 5);
                card.addView(desc, dlp);
                row.addView(card, lp);
            }
        }
        addGap(col, a, 14);

        LinearLayout patchCard = Ui.card(a, 24, 18);
        patchCard.setLayoutParams(Ui.lpMatch());
        LinearLayout pt = Ui.row(a);
        pt.addView(Ui.badge(a, "LIVE", Ui.C_SUCCESS, false));
        LinearLayout.LayoutParams pblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pblp.leftMargin = dp(a, 8);
        pt.addView(Ui.monoText(a, "MLBB PATCH " + a.store.lastPatch(), 10.5f, Ui.C_MUTED), pblp);
        patchCard.addView(pt);
        TextView ptitle = Ui.title(a, "Cloud Vault synced", 18f);
        LinearLayout.LayoutParams ptlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ptlp.topMargin = dp(a, 10);
        patchCard.addView(ptitle, ptlp);
        TextView pbody = Ui.bodyText(a, "Win rates, pick rates, skill combos, counter data, and builds for " + a.repo.all().size() + " heroes are stored offline in KaiFX.", 12f, Ui.C_TEXT2);
        LinearLayout.LayoutParams pblp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pblp2.topMargin = dp(a, 6);
        patchCard.addView(pbody, pblp2);
        TextView manage = Ui.bodyText(a, "Open Cloud Vault", 12.5f, Ui.C_GROUND);
        manage.setTypeface(Ui.body(a), Typeface.BOLD);
        manage.setGravity(Gravity.CENTER);
        manage.setPadding(0, dp(a, 10), 0, dp(a, 10));
        manage.setBackground(Ui.accentBg(a, 999));
        manage.setOnClickListener(v -> a.openScreen("cloud"));
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = dp(a, 12);
        patchCard.addView(manage, mlp);
        col.addView(patchCard);
        return sv;
    }

    // ================= SETTINGS =================
    public static View buildSettings(MainActivity a) {
        LinearLayout col = contentColumn(a);
        ScrollView sv = wrapScroll(a, col);

        LinearLayout head = Ui.card(a, 28, 20);
        head.setLayoutParams(Ui.lpMatch());
        LinearLayout hrow = Ui.row(a);
        hrow.addView(Ui.title(a, "Settings", 24f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hrow.addView(Ui.monoText(a, "KaiFX v2.0.0", 10.5f, Ui.C_MUTED));
        head.addView(hrow);
        TextView hsub = Ui.bodyText(a, "Liquid Glass control room for appearance, overlay assistant, draft capture, and Cloud Vault behavior.", 12.5f, Ui.C_TEXT2);
        hsub.setLineSpacing(dp(a, 2), 1.16f);
        LinearLayout.LayoutParams hslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hslp.topMargin = dp(a, 8);
        head.addView(hsub, hslp);
        col.addView(head);
        addGap(col, a, 12);

        // Appearance & Accent
        addSettingsLabel(a, col, "APPEARANCE & ACCENT");
        LinearLayout appearance = Ui.card(a, 24, 16);
        appearance.setLayoutParams(Ui.lpMatch());
        LinearLayout at = Ui.row(a);
        at.addView(Ui.iconBox(a, "palette", 42, 21, a.store.accentA()));
        LinearLayout ac = Ui.column(a);
        TextView atitle = Ui.title(a, "Accent Color", 15f);
        ac.addView(atitle);
        TextView asub = Ui.bodyText(a, "Current: " + a.store.accentName(), 11.5f, Ui.C_TEXT2);
        asub.setPadding(0, dp(a, 3), 0, 0);
        ac.addView(asub);
        LinearLayout.LayoutParams aclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        aclp.leftMargin = dp(a, 12);
        at.addView(ac, aclp);
        appearance.addView(at, Ui.lpMatch());
        addGap(appearance, a, 12);
        LinearLayout swatches = Ui.row(a);
        int[] swatchColors = {0xFF22D3EE, 0xFFA78BFA, 0xFF2DD4BF, 0xFF60A5FA, 0xFFF472B6};
        String[] accentNames = VaultStore.ACCENT_NAMES;
        for (int i = 0; i < VaultStore.ACCENT_IDS.length; i++) {
            FrameLayout sw = new FrameLayout(a);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(swatchColors[i]);
            if (VaultStore.ACCENT_IDS[i].equals(a.store.accentId())) {
                g.setStroke(dp(a, 2), Color.WHITE);
            }
            sw.setBackground(g);
            if (VaultStore.ACCENT_IDS[i].equals(a.store.accentId())) {
                sw.addView(Ui.icon(a, "check", 18f, Ui.C_GROUND), new FrameLayout.LayoutParams(dp(a, 34), dp(a, 34)));
            }
            final String id = VaultStore.ACCENT_IDS[i];
            sw.setOnClickListener(v -> {
                a.store.setAccentId(id);
                a.toast("Accent applied: " + VaultStore.ACCENT_NAMES[java.util.Arrays.asList(VaultStore.ACCENT_IDS).indexOf(id)]);
                a.render();
            });
            LinearLayout.LayoutParams swlp = new LinearLayout.LayoutParams(dp(a, 34), dp(a, 34));
            swlp.rightMargin = dp(a, 10);
            swatches.addView(sw, swlp);
        }
        appearance.addView(swatches, Ui.lpMatch());
        col.addView(appearance);
        addGap(col, a, 12);

        // Floating Assistant
        addSettingsLabel(a, col, "FLOATING ASSISTANT");
        LinearLayout overlay = Ui.card(a, 24, 16);
        overlay.setLayoutParams(Ui.lpMatch());
        LinearLayout orow = Ui.row(a);
        orow.addView(Ui.iconBox(a, "auto_awesome", 42, 21, a.store.accentB()));
        LinearLayout oc = Ui.column(a);
        oc.addView(Ui.title(a, "Floating Overlay", 15f));
        TextView osub = Ui.bodyText(a, "Hero quick lookup orb, draggable in-game", 11.5f, Ui.C_TEXT2);
        osub.setPadding(0, dp(a, 3), 0, 0);
        oc.addView(osub);
        LinearLayout.LayoutParams oclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        oclp.leftMargin = dp(a, 12);
        orow.addView(oc, oclp);
        ToggleView overlayToggle = new ToggleView(a, a.store.overlayEnabled());
        overlayToggle.setListener(on -> {
            if (on != a.store.overlayEnabled()) a.toggleOverlay();
        });
        orow.addView(overlayToggle, new LinearLayout.LayoutParams(dp(a, 48), dp(a, 30)));
        overlay.addView(orow, Ui.lpMatch());
        addGap(overlay, a, 12);
        LinearLayout opacityRow = Ui.row(a);
        opacityRow.addView(Ui.bodyText(a, "Overlay Glass Opacity", 12.5f, Ui.C_TEXT2), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView opval = Ui.monoText(a, a.store.overlayOpacity() + "%", 11.5f, a.store.accentA());
        opacityRow.addView(opval);
        overlay.addView(opacityRow, Ui.lpMatch());
        SliderView opacitySlider = new SliderView(a, a.store.overlayOpacity());
        opacitySlider.setRange(30, 100);
        opacitySlider.setListener(v -> {
            a.store.setOverlayOpacity(v);
            opval.setText(v + "%");
        });
        overlay.addView(opacitySlider, Ui.lpMatch());
        TextView hint = Ui.bodyText(a, "Enable the orb, then open MLBB and tap the orb for counters, combos, and builds without leaving the match.", 11.5f, Ui.C_MUTED);
        hint.setLineSpacing(dp(a, 1.5f), 1.14f);
        overlay.addView(hint, Ui.lpMatch());
        col.addView(overlay);
        addGap(col, a, 12);

        // Draft Scan
        addSettingsLabel(a, col, "DRAFT SCAN");
        LinearLayout capture = Ui.card(a, 24, 16);
        capture.setLayoutParams(Ui.lpMatch());
        LinearLayout crow = Ui.row(a);
        crow.addView(Ui.iconBox(a, "screenshot_monitor", 42, 21, a.store.accentA()));
        LinearLayout cc = Ui.column(a);
        cc.addView(Ui.title(a, "Screen Capture Draft Scan", 15f));
        TextView csub = Ui.bodyText(a, HeroScreenCaptureService.running ? "Scanning draft screen on device" : "Off - requires screen capture permission", 11.5f, Ui.C_TEXT2);
        csub.setPadding(0, dp(a, 3), 0, 0);
        cc.addView(csub);
        LinearLayout.LayoutParams cclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cclp.leftMargin = dp(a, 12);
        crow.addView(cc, cclp);
        TextView cbtn = Ui.bodyText(a, HeroScreenCaptureService.running ? "Stop" : "Start", 11.5f, Ui.C_GROUND);
        cbtn.setTypeface(Ui.body(a), Typeface.BOLD);
        cbtn.setPadding(dp(a, 14), dp(a, 8), dp(a, 14), dp(a, 8));
        cbtn.setBackground(Ui.accentBg(a, 999));
        cbtn.setOnClickListener(v -> {
            if (HeroScreenCaptureService.running) a.stopScreenCapture();
            else a.requestScreenCapture();
        });
        crow.addView(cbtn);
        capture.addView(crow, Ui.lpMatch());
        col.addView(capture);
        addGap(col, a, 12);

        // Services
        addSettingsLabel(a, col, "INTEGRATIONS & SERVICES");
        LinearLayout services = Ui.card(a, 24, 8);
        services.setLayoutParams(Ui.lpMatch());
        addSettingsRow(a, services, "notifications_active", "Notifications", a.store.notificationsEnabled() ? "Enabled" : "Disabled", new Runnable() {
            @Override public void run() { a.openScreen("notifications"); }
        });
        addDivider(a, services);
        addSettingsRow(a, services, "cloud_sync", "Cloud Vault", a.store.lastSyncLabel(), new Runnable() {
            @Override public void run() { a.openScreen("cloud"); }
        });
        addDivider(a, services);
        addSettingsRow(a, services, "adb", "ADB Pairing Helper", a.hasMlbb() ? "MLBB detected" : "Wireless debugging tools", new Runnable() {
            @Override public void run() { a.openScreen("adb"); }
        });
        addDivider(a, services);
        addSettingsRow(a, services, "info", "About KaiFX", "v2.0.0 • Pro unlocked", () -> a.showGlassDialog("auto_awesome", "KaiFX",
                "KaiFX is a native Android companion for Mobile Legends: Bang Bang with Cloud Vault hero data, counter analyzer, skill combos, builds, draft scan, and floating assistant.\n\nAll Pro modules are unlocked.", "Close", null, null, null, a.store.accentA()));
        col.addView(services);
        addGap(col, a, 16);

        // Skin & Cosmetics
        addSettingsLabel(a, col, "SKIN & COSMETICS");
        LinearLayout cos = Ui.card(a, 24, 8);
        cos.setLayoutParams(Ui.lpMatch());
        addSettingsRow(a, cos, "palette", "Skin Suite", "1,352 skins ready • " + a.store.injectedCount() + " active", () -> a.openScreen("skins"));
        addDivider(a, cos);
        addSettingsRow(a, cos, "tune", "Skin Engine Options", SkinEngine.optionsSummary(a), () -> a.openScreen("skin_options"));
        addDivider(a, cos);
        addSettingsRow(a, cos, "mood", "Emote Collection", GameData.emoteCatalog().size() + " battle emotes & emojis", () -> a.openScreen("emotes"));
        addSettingsRow(a, cos, "auto_awesome", "Custom Emote Creator", "Picture + audio emote editor", () -> a.openScreen("custom_emote"));
        addSettingsRow(a, cos, "cached", "Recall Effect FX", GameData.recallCatalog().size() + " recall effects", () -> a.openScreen("recall"));
        addDivider(a, cos);
        addSettingsRow(a, cos, "castle", "Tower Skins & Statues", GameData.towerCatalog().size() + " skins ready", () -> a.openScreen("tower"));
        col.addView(cos);
        addGap(col, a, 16);

        // Draft, Gear & Data
        addSettingsLabel(a, col, "DRAFT, GEAR & DATA");
        LinearLayout data = Ui.card(a, 24, 8);
        data.setLayoutParams(Ui.lpMatch());
        addSettingsRow(a, data, "swords", "Equipment Directory", GameData.equipment().size() + " items • stats & tags", () -> a.openScreen("equipment"));
        addDivider(a, data);
        addSettingsRow(a, data, "workspace_premium", "Emblem Builder", GameData.emblems().size() + " sets • " + GameData.talents().size() + " talents", () -> a.openScreen("emblem"));
        addDivider(a, data);
        addSettingsRow(a, data, "groups", "Draft Analyzer", "Team profile, counters & bans", () -> a.openScreen("draft"));
        addDivider(a, data);
        addSettingsRow(a, data, "insights", "Match Reports", "Personal match log & performance", () -> a.openScreen("reports"));
        addSettingsRow(a, data, "support_agent", "Report a Bug / My Reports", "Issue reports & submitted history", () -> a.openScreen("bug_reports"));
        addDivider(a, data);
        addSettingsRow(a, data, "database", "Database Stats", "Offline vault metrics & health check", () -> a.openScreen("database_stats"));
        col.addView(data);
        addGap(col, a, 16);

        // Advanced workflow
        addSettingsLabel(a, col, "ADVANCED & WORKFLOW");
        LinearLayout adv = Ui.card(a, 24, 8);
        adv.setLayoutParams(Ui.lpMatch());
        addSettingsRow(a, adv, "adb", "ADB Pairing Service", "Background pairing helper", () -> a.startAdbPairingService());
        addDivider(a, adv);
        addSettingsRow(a, adv, "system_update", "OTA Update Checker", "Check Cloud Vault for new patches", () -> a.checkOtaUpdate());
        addDivider(a, adv);
        addSettingsRow(a, adv, "merge", "Merge Duplicate Profiles", "Deduplicate staged skin profiles", () -> a.mergeDuplicates());
        addDivider(a, adv);
        addSettingsRow(a, adv, "cleaning_services", "Clear Cache", "Remove temporary app cache files", () -> a.clearAppCache());
        addDivider(a, adv);
        addSettingsRow(a, adv, "layers", "Switch to Classic UI", a.store.flag("classic_ui", false) ? "Classic theme active" : "Glassmorphism theme active", () -> a.toggleClassicUi());
        col.addView(adv);
        addGap(col, a, 16);

        // Support & legal
        addSettingsLabel(a, col, "SUPPORT & LEGAL");
        LinearLayout legal = Ui.card(a, 24, 8);
        legal.setLayoutParams(Ui.lpMatch());
        addSettingsRow(a, legal, "support_agent", "Contact Support", "KaiFX help & troubleshooting", () -> a.showInfoDialog("support_agent", "Contact Support",
                "Need help?\n\n1. Keep KaiFX updated from Cloud Vault.\n2. For MLBB data access on Android 11+, use ADB Pairing or copy a SAF backup.\n3. Include the hero name, skin and device model when reporting an issue.\n\nSupport channel: GitHub KaiFX repo issues."));
        addDivider(a, legal);
        addSettingsRow(a, legal, "privacy_tip", "Privacy Policy", "Local-only data & cloud sync", () -> a.showInfoDialog("privacy_tip", "Privacy Policy",
                "KaiFX stores heroes, skins, reports and preferences locally on your device. Cloud Vault sync fetches public hero meta data. No personal account data is sold or shared. Skin profiles and backups remain in app-private storage."));
        addDivider(a, legal);
        addSettingsRow(a, legal, "description", "Terms of Service", "Fair use & MLBB disclaimer", () -> a.showInfoDialog("description", "Terms of Service",
                "KaiFX is an unofficial companion utility for Mobile Legends: Bang Bang. It is not affiliated with Moonton. Use only with your own account and comply with local law and game terms. Cosmetic profiles are staged locally."));
        addDivider(a, legal);
        addSettingsRow(a, legal, "security", "Data Safety & Security", "Scoped storage & local backups", () -> a.openScreen("database_stats"));
        addDivider(a, legal);
        addSettingsRow(a, legal, "accessibility_new", "Accessibility", "Touch targets & readable contrast", () -> a.showInfoDialog("accessibility_new", "Accessibility",
                "KaiFX uses large touch targets, high-contrast text, scalable layouts and no mandatory timers. Floating overlay can be disabled at any time in Settings."));
        addDivider(a, legal);
        addSettingsRow(a, legal, "info", "About MLBB Data", "Unofficial companion info", () -> a.showInfoDialog("info", "About MLBB Data",
                "Hero stats, skill descriptions and builds are cached from public community meta sources. Patch data can be refreshed from Cloud Vault. KaiFX is not affiliated with Moonton."));
        col.addView(legal);
        addGap(col, a, 16);

        TextView reset = Ui.bodyText(a, "Reset Onboarding", 12f, Ui.C_MUTED);
        reset.setGravity(Gravity.CENTER);
        reset.setPadding(0, dp(a, 10), 0, dp(a, 10));
        reset.setOnClickListener(v -> {
            a.store.setOnboardingDone(false);
            a.toast("Onboarding will show on next launch");
        });
        col.addView(reset, Ui.lpMatch());
        return sv;
    }

    private static void addSettingsLabel(MainActivity a, LinearLayout col, String label) {
        TextView l = Ui.bodyText(a, label, 10f, Ui.C_MUTED);
        l.setTypeface(Ui.body(a), Typeface.BOLD);
        l.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(a, 4);
        lp.bottomMargin = dp(a, 7);
        lp.topMargin = dp(a, 2);
        col.addView(l, lp);
    }

    private static void addSettingsRow(MainActivity a, LinearLayout parent, String icon, String title, String value, Runnable onClick) {
        LinearLayout row = Ui.row(a);
        row.setPadding(dp(a, 8), dp(a, 11), dp(a, 8), dp(a, 11));
        row.setOnClickListener(v -> onClick.run());
        Ui.applyPress(row);
        row.addView(Ui.iconBox(a, icon, 36, 18, a.store.accentA()));
        LinearLayout c = Ui.column(a);
        TextView t = Ui.bodyText(a, title, 14f, Ui.C_TEXT);
        t.setTypeface(Ui.body(a), Typeface.BOLD);
        c.addView(t);
        TextView v = Ui.bodyText(a, value, 11.5f, Ui.C_TEXT2);
        v.setPadding(0, dp(a, 3), 0, 0);
        c.addView(v);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.leftMargin = dp(a, 12);
        row.addView(c, clp);
        row.addView(Ui.icon(a, "chevron_right", 20f, Ui.C_MUTED));
        parent.addView(row, Ui.lpMatch());
    }

    private static void addDivider(MainActivity a, LinearLayout parent) {
        View v = new View(a);
        v.setBackgroundColor(0x14FFFFFF);
        parent.addView(v, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 1)));
    }

    // ================= CLOUD VAULT =================
    public static View buildCloudVault(MainActivity a) {
        LinearLayout col = contentColumn(a);
        ScrollView sv = wrapScroll(a, col);
        boolean online = NetworkUtil.isOnline(a);

        LinearLayout status = Ui.card(a, 28, 20);
        status.setLayoutParams(Ui.lpMatch());
        status.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout ib = new FrameLayout(a);
        int tint = online ? a.store.accentA() : Ui.C_ERROR;
        ib.setBackground(Ui.roundBg(a, Color.argb(28, Color.red(tint), Color.green(tint), Color.blue(tint)), 24,
                Color.argb(90, Color.red(tint), Color.green(tint), Color.blue(tint)), 1));
        ib.addView(Ui.icon(a, online ? "cloud_done" : "cloud_off", 34f, tint), new FrameLayout.LayoutParams(dp(a, 68), dp(a, 68)));
        status.addView(ib, new LinearLayout.LayoutParams(dp(a, 68), dp(a, 68)));
        TextView title = Ui.title(a, "Cloud Vault", 23f);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(a, 12);
        status.addView(title, tlp);
        TextView sub = Ui.bodyText(a, "Synced with MLBB patch " + a.store.lastPatch() + " • " + a.repo.all().size() + " heroes", 12.5f, Ui.C_TEXT2);
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(a, 6);
        status.addView(sub, slp);
        TextView pill = Ui.badge(a, a.syncing ? "Syncing…" : online ? "Connected" : "Offline", online ? Ui.C_SUCCESS : Ui.C_ERROR, false);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.topMargin = dp(a, 12);
        status.addView(pill, plp);
        col.addView(status);
        addGap(col, a, 12);

        TextView sync = Ui.bodyText(a, a.syncing ? "Syncing Cloud Vault…" : "Sync Now", 14f, Ui.C_GROUND);
        sync.setTypeface(Ui.body(a), Typeface.BOLD);
        sync.setGravity(Gravity.CENTER);
        sync.setPadding(0, dp(a, 13), 0, dp(a, 13));
        sync.setBackground(Ui.accentBg(a, 999));
        if (a.syncing) sync.setAlpha(0.6f);
        sync.setOnClickListener(v -> { if (!a.syncing) a.syncCloud(true); });
        col.addView(sync, Ui.lpMatch());
        addGap(col, a, 8);

        LinearLayout buttons = Ui.row(a);
        TextView test = Ui.bodyText(a, "Test Connection", 13f, Ui.C_TEXT);
        test.setTypeface(Ui.body(a), Typeface.BOLD);
        test.setGravity(Gravity.CENTER);
        test.setPadding(0, dp(a, 11), 0, dp(a, 11));
        test.setBackground(Ui.glass(a, 999));
        test.setOnClickListener(v -> a.cloudSyncTest());
        buttons.addView(test, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView retry = Ui.bodyText(a, "Retry", 13f, Ui.C_TEXT);
        retry.setTypeface(Ui.body(a), Typeface.BOLD);
        retry.setGravity(Gravity.CENTER);
        retry.setPadding(0, dp(a, 11), 0, dp(a, 11));
        retry.setBackground(Ui.glass(a, 999));
        retry.setOnClickListener(v -> a.syncCloud(true));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rlp.leftMargin = dp(a, 8);
        buttons.addView(retry, rlp);
        col.addView(buttons, Ui.lpMatch());
        addGap(col, a, 14);

        if (!a.lastSyncError.isEmpty() && !online) {
            TextView err = Ui.bodyText(a, a.lastSyncError, 11.5f, Ui.C_ERROR);
            err.setPadding(dp(a, 12), dp(a, 8), dp(a, 12), dp(a, 8));
            err.setBackground(Ui.roundBg(a, 0x22FB7185, 14, 0x55FB7185, 1));
            col.addView(err, Ui.lpMatch());
            addGap(col, a, 10);
        }

        // Sync info card
        LinearLayout info = Ui.card(a, 24, 16);
        info.setLayoutParams(Ui.lpMatch());
        info.addView(Ui.title(a, "Vault Sync Details", 16f));
        addGap(info, a, 10);
        addInfoRow(a, info, "Last synced", a.store.lastSyncLabel());
        addInfoRow(a, info, "MLBB patch", a.store.lastPatch());
        addInfoRow(a, info, "Heroes cached", String.valueOf(a.repo.all().size()));
        addInfoRow(a, info, "Storage", "Offline cached • " + a.repo.all().size() + " heroes");
        addInfoRow(a, info, "OTA endpoint", "Shikytemo/KaiFX-OTA");
        col.addView(info);
        addGap(col, a, 12);

        // Packages
        LinearLayout pkg = Ui.card(a, 24, 16);
        pkg.setLayoutParams(Ui.lpMatch());
        LinearLayout ph = Ui.row(a);
        ph.addView(Ui.title(a, "Data Packages", 16f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ph.addView(Ui.badge(a, "Auto", Ui.C_SUCCESS, false));
        pkg.addView(ph);
        addGap(pkg, a, 10);
        String[][] pkgs = {
                {"Hero Database", a.repo.all().size() + " heroes • roles, lanes, win rates"},
                {"Skill Combos", "Core burst & advanced sequences"},
                {"Counter Data", "Strong picks, weak picks & matchup teams"},
                {"Builds & Emblems", "Top meta item loadouts"}
        };
        for (int i = 0; i < pkgs.length; i++) {
            if (i > 0) addDivider(a, pkg);
            LinearLayout r = Ui.row(a);
            r.setPadding(0, dp(a, 10), 0, dp(a, 10));
            r.addView(Ui.iconBox(a, i == 0 ? "group" : i == 1 ? "bolt" : i == 2 ? "compare_arrows" : "shield", 36, 18, a.store.accentA()));
            LinearLayout c = Ui.column(a);
            TextView t = Ui.bodyText(a, pkgs[i][0], 13.5f, Ui.C_TEXT);
            t.setTypeface(Ui.body(a), Typeface.BOLD);
            c.addView(t);
            TextView d = Ui.bodyText(a, pkgs[i][1], 11f, Ui.C_TEXT2);
            d.setPadding(0, dp(a, 3), 0, 0);
            c.addView(d);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.leftMargin = dp(a, 12);
            r.addView(c, clp);
            r.addView(Ui.icon(a, "check_circle", 18f, Ui.C_SUCCESS));
            pkg.addView(r, Ui.lpMatch());
        }
        col.addView(pkg);
        return sv;
    }

    private static void addInfoRow(MainActivity a, LinearLayout parent, String label, String value) {
        LinearLayout r = Ui.row(a);
        r.setPadding(0, dp(a, 7), 0, dp(a, 7));
        TextView l = Ui.bodyText(a, label, 12f, Ui.C_MUTED);
        r.addView(l, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView v = Ui.bodyText(a, value, 12f, Ui.C_TEXT);
        v.setGravity(Gravity.END);
        r.addView(v);
        parent.addView(r, Ui.lpMatch());
    }

    // ================= VAULT COLLECTION =================
    public static View buildVaultCollection(MainActivity a) {
        LinearLayout col = contentColumn(a);
        ScrollView sv = wrapScroll(a, col);
        String tab = a.vaultCollectionTab == null ? "favorites" : a.vaultCollectionTab;

        LinearLayout sum = Ui.card(a, 28, 20);
        sum.setLayoutParams(Ui.lpMatch());
        LinearLayout srow = Ui.row(a);
        srow.addView(Ui.title(a, "Vault Collection", 23f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        srow.addView(Ui.icon(a, "inventory_2", 22f, a.store.accentA()));
        sum.addView(srow);
        TextView ssub = Ui.bodyText(a, "Two offline collections: pinned favorite heroes and injected custom skin configurations.", 12.5f, Ui.C_TEXT2);
        ssub.setLineSpacing(dp(a, 2), 1.16f);
        LinearLayout.LayoutParams sslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sslp.topMargin = dp(a, 8);
        sum.addView(ssub, sslp);
        addGap(sum, a, 14);

        LinearLayout tabs = Ui.row(a);
        String[][] tabDefs = {{"favorites", "Favorites", String.valueOf(a.store.favoriteCount())}, {"injected", "Injected", String.valueOf(a.store.injectedCount())}};
        for (int i = 0; i < tabDefs.length; i++) {
            final String id = tabDefs[i][0];
            boolean sel = id.equals(tab);
            LinearLayout t = Ui.row(a);
            t.setGravity(Gravity.CENTER);
            t.setPadding(dp(a, 10), dp(a, 10), dp(a, 10), dp(a, 10));
            t.setBackground(sel ? Ui.accentBg(a, 999) : Ui.glass(a, 999));
            t.addView(Ui.bodyText(a, tabDefs[i][1], 12.5f, sel ? Ui.C_GROUND : Ui.C_TEXT2));
            TextView cnt = Ui.monoText(a, tabDefs[i][2], 10.5f, sel ? Ui.C_GROUND : Ui.C_MUTED);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.leftMargin = dp(a, 6);
            t.addView(cnt, clp);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) tlp.leftMargin = dp(a, 8);
            tabs.addView(t, tlp);
            t.setOnClickListener(v -> a.openVaultCollection(id));
        }
        sum.addView(tabs, Ui.lpMatch());
        col.addView(sum);
        addGap(col, a, 14);

        List<Hero> heroes = new ArrayList<>();
        java.util.Set<String> ids = "injected".equals(tab) ? a.store.injected() : a.store.favorites();
        for (Hero h : a.repo.all()) if (ids.contains(h.id)) heroes.add(h);

        if (heroes.isEmpty()) {
            if ("injected".equals(tab)) {
                col.addView(stateCard(a, "auto_fix_high", "No Injected Skins",
                        "Use Inject Skin on any hero detail screen to create a custom FX and live preview configuration in the Vault.",
                        "Browse Heroes", () -> a.setTab("heroes"), a.store.accentA()));
            } else {
                col.addView(stateCard(a, "star_border", "No PinHeroes Yet",
                        "Tap the star icon on any hero card to pin your must-play heroes here for instant access before a match.",
                        "Browse Heroes", () -> a.setTab("heroes"), a.store.accentB()));
            }
            return sv;
        }

        LinearLayout head = Ui.row(a);
        TextView count = Ui.bodyText(a, heroes.size() + ("injected".equals(tab) ? " INJECTED HEROES" : " PINNED HEROES"), 10.5f, Ui.C_TEXT2);
        count.setTypeface(Ui.body(a), Typeface.BOLD);
        count.setLetterSpacing(0.08f);
        head.addView(count, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if ("injected".equals(tab)) {
            TextView clear = Ui.bodyText(a, "Clear all", 11f, Ui.C_ERROR);
            clear.setOnClickListener(v -> {
                a.store.clearInjected();
                a.toast("Injected collection cleared");
                a.render();
            });
            head.addView(clear);
        } else {
            head.addView(Ui.monoText(a, "///", 12f, a.store.accentA()));
        }
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.bottomMargin = dp(a, 10);
        col.addView(head, hlp);

        int rows = (heroes.size() + 1) / 2;
        for (int r = 0; r < rows; r++) {
            LinearLayout row = Ui.row(a);
            row.setGravity(Gravity.TOP);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (r > 0) rlp.topMargin = dp(a, 12);
            col.addView(row, rlp);
            for (int c = 0; c < 2; c++) {
                int idx = r * 2 + c;
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c == 0) clp.rightMargin = dp(a, 6); else clp.leftMargin = dp(a, 6);
                if (idx < heroes.size()) row.addView(heroCard(a, heroes.get(idx)), clp);
                else row.addView(new View(a), clp);
            }
        }
        return sv;
    }

    // ================= COUNTER ANALYZER =================
    public static View buildCounterAnalyzer(MainActivity a) {
        LinearLayout col = contentColumn(a);
        ScrollView sv = wrapScroll(a, col);
        Hero own = a.repo.byId(a.counterHeroId);
        if (own == null) own = a.repo.all().isEmpty() ? null : a.repo.all().get(0);
        Hero enemy = a.repo.byId(a.counterEnemyId);
        if (enemy != null && own != null && enemy.id.equals(own.id)) enemy = null;
        final Hero ownFinal = own;

        LinearLayout head = Ui.card(a, 28, 20);
        head.setLayoutParams(Ui.lpMatch());
        LinearLayout hrow = Ui.row(a);
        hrow.addView(Ui.title(a, "Draft Match Analyzer", 22f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hrow.addView(Ui.iconBox(a, "compare_arrows", 40, 20, a.store.accentA()));
        head.addView(hrow);
        TextView hsub = Ui.bodyText(a, "Compare your pick against the enemy draft. KaiFX checks win rate, matchup advantages, counters, and recommended build.", 12.5f, Ui.C_TEXT2);
        hsub.setLineSpacing(dp(a, 2), 1.16f);
        LinearLayout.LayoutParams hslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hslp.topMargin = dp(a, 8);
        head.addView(hsub, hslp);
        col.addView(head);
        addGap(col, a, 12);

        // Pickers
        LinearLayout picks = Ui.row(a);
        picks.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams pklp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        col.addView(picks, pklp);
        picks.addView(heroPickerCard(a, "YOUR HERO", own, a.store.accentA(), () -> pickHero(a, a.counterHeroId, "Select Your Hero", h -> {
            a.counterHeroId = h.id;
            if (h.id.equals(a.counterEnemyId)) a.counterEnemyId = "";
            a.render();
        })), pickerLp(a, 0));
        picks.addView(heroPickerCard(a, "ENEMY DRAFT", enemy, Ui.C_ERROR, () -> pickHero(a, a.counterEnemyId, "Select Enemy Hero", h -> {
            if (ownFinal != null && h.id.equals(ownFinal.id)) { a.toast("Choose a different enemy hero"); return; }
            a.counterEnemyId = h.id;
            a.render();
        })), pickerLp(a, 1));
        addGap(col, a, 12);

        if (own != null && enemy != null) {
            boolean strong = enemy.strong.contains(own.name) == false && own.strong.contains(enemy.name);
            boolean countered = enemy.strong.contains(own.name) || own.weak.contains(enemy.name);
            String verdict = strong ? "Strong Pick" : countered ? "Countered" : "Even Matchup";
            int vcolor = strong ? Ui.C_SUCCESS : countered ? Ui.C_ERROR : Ui.C_WARN;
            String reason;
            if (strong) reason = own.name + " has a direct advantage into " + enemy.name + ". Pick confirmed for draft.";
            else if (countered) reason = enemy.name + " has a matchup edge over " + own.name + ". Consider a safer pick or play around your combo.";
            else reason = "No hard counter in either direction. Matchup will be decided by draft execution and team composition.";

            LinearLayout result = Ui.card(a, 26, 18);
            result.setLayoutParams(Ui.lpMatch());
            LinearLayout rr = Ui.row(a);
            FrameLayout iBox = new FrameLayout(a);
            iBox.setBackground(Ui.roundBg(a, Color.argb(32, Color.red(vcolor), Color.green(vcolor), Color.blue(vcolor)), 18,
                    Color.argb(100, Color.red(vcolor), Color.green(vcolor), Color.blue(vcolor)), 1));
            iBox.addView(Ui.icon(a, strong ? "trending_up" : countered ? "warning" : "balance", 26f, vcolor), new FrameLayout.LayoutParams(dp(a, 52), dp(a, 52)));
            rr.addView(iBox, new LinearLayout.LayoutParams(dp(a, 52), dp(a, 52)));
            LinearLayout rc = Ui.column(a);
            LinearLayout.LayoutParams rclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            rclp.leftMargin = dp(a, 12);
            rc.addView(Ui.title(a, verdict, 20f));
            TextView rs = Ui.bodyText(a, own.name + "  vs  " + enemy.name, 12f, Ui.C_TEXT2);
            rs.setPadding(0, dp(a, 4), 0, 0);
            rc.addView(rs);
            rr.addView(rc, rclp);
            result.addView(rr, Ui.lpMatch());
            TextView rb = Ui.bodyText(a, reason, 12.5f, Ui.C_TEXT2);
            rb.setLineSpacing(dp(a, 2), 1.18f);
            LinearLayout.LayoutParams rblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rblp.topMargin = dp(a, 12);
            result.addView(rb, rblp);
            col.addView(result);
            addGap(col, a, 10);

            // matchup stats
            LinearLayout mstats = Ui.row(a);
            String[][] ms = {{own.name.toUpperCase(Locale.US), Ui.pct(own.wr)}, {enemy.name.toUpperCase(Locale.US), Ui.pct(enemy.wr)}};
            for (int i = 0; i < 2; i++) {
                LinearLayout mc = Ui.card(a, 18, 12);
                TextView l = Ui.bodyText(a, ms[i][0], 9.5f, Ui.C_MUTED);
                l.setTypeface(Ui.body(a), Typeface.BOLD);
                l.setLetterSpacing(0.06f);
                mc.addView(l);
                TextView v = Ui.monoText(a, ms[i][1] + " WR", 14f, i == 0 ? a.store.accentA() : Ui.C_ERROR);
                LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                vlp.topMargin = dp(a, 5);
                mc.addView(v, vlp);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (i > 0) lp.leftMargin = dp(a, 8);
                mstats.addView(mc, lp);
            }
            col.addView(mstats, Ui.lpMatch());
            addGap(col, a, 12);

            // Combo + build
            LinearLayout plan = Ui.card(a, 24, 16);
            plan.setLayoutParams(Ui.lpMatch());
            plan.addView(Ui.title(a, "Game Plan for " + own.name, 16f));
            addGap(plan, a, 10);
            TextView cl = Ui.bodyText(a, "CORE BURST COMBO", 9.5f, Ui.C_MUTED);
            cl.setTypeface(Ui.body(a), Typeface.BOLD);
            cl.setLetterSpacing(0.07f);
            plan.addView(cl);
            TextView combo = Ui.monoText(a, own.coreBurstCombo(), 12f, a.store.accentA());
            LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cblp.topMargin = dp(a, 5);
            plan.addView(combo, cblp);
            if (!own.builds.isEmpty()) {
                Hero.Build b = own.builds.get(0);
                addGap(plan, a, 12);
                LinearLayout br = Ui.row(a);
                br.addView(Ui.bodyText(a, "RECOMMENDED BUILD", 9.5f, Ui.C_MUTED), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                br.addView(Ui.monoText(a, Ui.pct(b.wr) + " WR", 10.5f, a.store.accentA()));
                plan.addView(br, Ui.lpMatch());
                TextView bn = Ui.bodyText(a, b.name, 13.5f, Ui.C_TEXT);
                bn.setTypeface(Ui.body(a), Typeface.BOLD);
                LinearLayout.LayoutParams bnlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                bnlp.topMargin = dp(a, 5);
                plan.addView(bn, bnlp);
                TextView bi = Ui.bodyText(a, joinStrings(b.items, " • "), 11.5f, Ui.C_TEXT2);
                LinearLayout.LayoutParams bilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                bilp.topMargin = dp(a, 4);
                plan.addView(bi, bilp);
                TextView apply = Ui.bodyText(a, "Apply Build", 12f, Ui.C_GROUND);
                apply.setTypeface(Ui.body(a), Typeface.BOLD);
                apply.setGravity(Gravity.CENTER);
                apply.setPadding(0, dp(a, 9), 0, dp(a, 9));
                apply.setBackground(Ui.accentBg(a, 999));
                final Hero.Build fb = b;
                apply.setOnClickListener(v -> a.showApplyBuildDialog(ownFinal, fb));
                LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                alp.topMargin = dp(a, 10);
                plan.addView(apply, alp);
            }
            col.addView(plan);
            addGap(col, a, 12);

            // Recommended picks vs enemy
            List<Hero> counters = a.repo.countersFor(enemy.name);
            LinearLayout rec = Ui.card(a, 24, 16);
            rec.setLayoutParams(Ui.lpMatch());
            LinearLayout rech = Ui.row(a);
            rech.addView(Ui.title(a, "Best Picks Into " + enemy.name, 16f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            rech.addView(Ui.monoText(a, counters.size() + " FOUND", 10f, Ui.C_TEXT2));
            rec.addView(rech, Ui.lpMatch());
            addGap(rec, a, 8);
            if (counters.isEmpty()) {
                rec.addView(Ui.bodyText(a, "No direct counter picks listed for " + enemy.name + ".", 12f, Ui.C_TEXT2));
            } else {
                int shown = 0;
                for (Hero c : counters) {
                    if (shown++ >= 4) break;
                    LinearLayout cr = Ui.row(a);
                    cr.setPadding(0, dp(a, 7), 0, dp(a, 7));
                    HeroAvatarView cav = new HeroAvatarView(a);
                    cav.setRadiusDp(10);
                    cav.setHero(c);
                    cr.addView(cav, new LinearLayout.LayoutParams(dp(a, 38), dp(a, 48)));
                    LinearLayout cc = Ui.column(a);
                    TextView cn = Ui.bodyText(a, c.name, 13f, Ui.C_TEXT);
                    cn.setTypeface(Ui.body(a), Typeface.BOLD);
                    cc.addView(cn);
                    TextView cs = Ui.bodyText(a, c.role + " • " + Ui.pct(c.wr) + " WR", 11f, Ui.C_TEXT2);
                    cs.setPadding(0, dp(a, 3), 0, 0);
                    cc.addView(cs);
                    LinearLayout.LayoutParams cclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    cclp.leftMargin = dp(a, 10);
                    cr.addView(cc, cclp);
                    TextView choose = Ui.bodyText(a, "Use", 11f, a.store.accentA());
                    choose.setTypeface(Ui.body(a), Typeface.BOLD);
                    choose.setPadding(dp(a, 10), dp(a, 6), dp(a, 10), dp(a, 6));
                    choose.setBackground(Ui.accentSoftBg(a, 999, 40));
                    cr.addView(choose);
                    cr.setOnClickListener(v -> { a.counterHeroId = c.id; a.render(); });
                    rec.addView(cr, Ui.lpMatch());
                }
            }
            col.addView(rec);
            addGap(col, a, 12);
        } else if (own != null) {
            LinearLayout info = Ui.card(a, 24, 16);
            info.setLayoutParams(Ui.lpMatch());
            info.addView(Ui.title(a, own.name + " • Matchup Prep", 17f));
            addGap(info, a, 8);
            TextView sub = Ui.bodyText(a, "Choose an enemy hero to analyze the matchup, or review your current strengths and counters below.", 12.5f, Ui.C_TEXT2);
            sub.setLineSpacing(dp(a, 2), 1.16f);
            info.addView(sub, Ui.lpMatch());
            addGap(info, a, 10);
            addNameSection(a, info, "Strong Against", own.strong, Ui.C_SUCCESS);
            addNameSection(a, info, "Countered By", own.weak, Ui.C_ERROR);
            TextView chooseEnemy = Ui.bodyText(a, "Choose Enemy Hero", 13f, Ui.C_GROUND);
            chooseEnemy.setTypeface(Ui.body(a), Typeface.BOLD);
            chooseEnemy.setGravity(Gravity.CENTER);
            chooseEnemy.setPadding(0, dp(a, 11), 0, dp(a, 11));
            chooseEnemy.setBackground(Ui.accentBg(a, 999));
            chooseEnemy.setOnClickListener(v -> pickHero(a, a.counterEnemyId, "Select Enemy Hero", h -> {
                if (ownFinal != null && h.id.equals(ownFinal.id)) { a.toast("Choose a different enemy hero"); return; }
                a.counterEnemyId = h.id;
                a.render();
            }));
            info.addView(chooseEnemy, Ui.lpMatch());
            col.addView(info);
            addGap(col, a, 12);
        }

        // Pick by role
        LinearLayout roleCard = Ui.card(a, 24, 16);
        roleCard.setLayoutParams(Ui.lpMatch());
        LinearLayout rh = Ui.row(a);
        rh.addView(Ui.title(a, "Pick by Role", 16f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        rh.addView(Ui.bodyText(a, "TOP WIN RATE", 9.5f, Ui.C_MUTED));
        roleCard.addView(rh, Ui.lpMatch());
        addGap(roleCard, a, 10);
        HorizontalScrollView rsv = new HorizontalScrollView(a);
        rsv.setHorizontalScrollBarEnabled(false);
        LinearLayout rchips = Ui.row(a);
        rsv.addView(rchips);
        String[] roles = {"Assassin", "Fighter", "Mage", "Marksman", "Support", "Tank"};
        for (String role : roles) {
            boolean sel = role.equals(a.counterRole);
            TextView chip = Ui.bodyText(a, role, 11f, sel ? Ui.C_GROUND : Ui.C_TEXT2);
            chip.setTypeface(Ui.body(a), Typeface.BOLD);
            chip.setPadding(dp(a, 13), dp(a, 7), dp(a, 13), dp(a, 7));
            chip.setBackground(sel ? Ui.accentBg(a, 999) : Ui.glass(a, 999));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = dp(a, 7);
            rchips.addView(chip, clp);
            chip.setOnClickListener(v -> { a.counterRole = role; a.render(); });
        }
        roleCard.addView(rsv, Ui.lpMatch());
        addGap(roleCard, a, 10);
        List<Hero> roleHeroes = new ArrayList<>();
        for (Hero h : a.repo.all()) if (h.role.equalsIgnoreCase(a.counterRole)) roleHeroes.add(h);
        roleHeroes.sort((x, y) -> Double.compare(y.wr, x.wr));
        int shown = 0;
        for (Hero h : roleHeroes) {
            if (shown++ >= 5) break;
            LinearLayout rr = Ui.row(a);
            rr.setPadding(0, dp(a, 7), 0, dp(a, 7));
            HeroAvatarView rav = new HeroAvatarView(a);
            rav.setRadiusDp(9);
            rav.setHero(h);
            rr.addView(rav, new LinearLayout.LayoutParams(dp(a, 34), dp(a, 44)));
            LinearLayout rc = Ui.column(a);
            TextView rn = Ui.bodyText(a, h.name, 13f, Ui.C_TEXT);
            rn.setTypeface(Ui.body(a), Typeface.BOLD);
            rc.addView(rn);
            TextView rsub = Ui.bodyText(a, h.lane + " • " + h.tier + " Tier", 11f, Ui.C_TEXT2);
            rsub.setPadding(0, dp(a, 3), 0, 0);
            rc.addView(rsub);
            LinearLayout.LayoutParams rclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            rclp.leftMargin = dp(a, 10);
            rr.addView(rc, rclp);
            rr.addView(Ui.monoText(a, Ui.pct(h.wr), 11.5f, a.store.accentA()));
            rr.setOnClickListener(v -> {
                a.counterEnemyId = h.id;
                if (a.counterHeroId.equals(h.id)) a.counterHeroId = "";
                a.render();
            });
            roleCard.addView(rr, Ui.lpMatch());
        }
        col.addView(roleCard);
        return sv;
    }

    private static LinearLayout.LayoutParams pickerLp(MainActivity a, int idx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        if (idx == 0) lp.rightMargin = dp(a, 5); else lp.leftMargin = dp(a, 5);
        return lp;
    }

    private static View heroPickerCard(MainActivity a, String label, Hero h, int tint, Runnable onClick) {
        LinearLayout card = Ui.card(a, 22, 14);
        card.setOnClickListener(v -> onClick.run());
        Ui.applyPress(card);
        TextView l = Ui.bodyText(a, label, 9.5f, Ui.C_MUTED);
        l.setTypeface(Ui.body(a), Typeface.BOLD);
        l.setLetterSpacing(0.07f);
        card.addView(l);
        addGap(card, a, 9);
        if (h != null) {
            HeroAvatarView av = new HeroAvatarView(a);
            av.setRadiusDp(14);
            av.setHero(h);
            LinearLayout.LayoutParams avlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 92));
            card.addView(av, avlp);
            TextView nm = Ui.title(a, h.name, 15.5f);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = dp(a, 8);
            card.addView(nm, nlp);
            TextView sub = Ui.bodyText(a, h.role + " • " + Ui.pct(h.wr) + " WR", 11f, Ui.C_TEXT2);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = dp(a, 3);
            card.addView(sub, slp);
        } else {
            FrameLayout ph = new FrameLayout(a);
            ph.setBackground(Ui.roundBg(a, 0x0FFFFFFF, 14, 0x33FFFFFF, 1));
            LinearLayout.LayoutParams phlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 92));
            card.addView(ph, phlp);
            FrameLayout.LayoutParams iclp = new FrameLayout.LayoutParams(dp(a, 34), dp(a, 34));
            iclp.gravity = Gravity.CENTER;
            ph.addView(Ui.icon(a, "add", 28f, Ui.C_MUTED), iclp);
            TextView nm = Ui.title(a, "Select Hero", 15f);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = dp(a, 8);
            card.addView(nm, nlp);
            TextView sub = Ui.bodyText(a, "Tap to open the hero list", 11f, Ui.C_TEXT2);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = dp(a, 3);
            card.addView(sub, slp);
        }
        return card;
    }

    private static void pickHero(MainActivity a, String currentId, String title, Consumer<Hero> cb) {
        final Dialog dialog = new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout outer = new LinearLayout(a);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPadding(dp(a, 12), dp(a, 12), dp(a, 12), dp(a, 12));
        LinearLayout panel = Ui.card(a, 28, 16);
        panel.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        outer.addView(panel);

        LinearLayout head = Ui.row(a);
        head.addView(Ui.title(a, title, 19f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout close = new FrameLayout(a);
        close.setBackground(Ui.glass(a, 99));
        close.addView(Ui.icon(a, "close", 18f, Ui.C_TEXT), new FrameLayout.LayoutParams(dp(a, 36), dp(a, 36)));
        close.setOnClickListener(v -> dialog.dismiss());
        head.addView(close, new LinearLayout.LayoutParams(dp(a, 36), dp(a, 36)));
        panel.addView(head, Ui.lpMatch());

        LinearLayout searchBox = Ui.row(a);
        searchBox.setBackground(Ui.glass(a, 16));
        searchBox.setPadding(dp(a, 12), 0, dp(a, 10), 0);
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 46));
        sblp.topMargin = dp(a, 12);
        panel.addView(searchBox, sblp);
        searchBox.addView(Ui.icon(a, "search", 18f, Ui.C_MUTED));
        EditText search = new EditText(a);
        search.setHint("Search hero…");
        search.setHintTextColor(Ui.C_MUTED);
        search.setTextColor(Ui.C_TEXT);
        search.setTextSize(13.5f);
        search.setBackground(null);
        search.setSingleLine(true);
        search.setPadding(dp(a, 8), 0, 0, 0);
        searchBox.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        ScrollView listScroll = new ScrollView(a);
        listScroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = Ui.column(a);
        listScroll.addView(list, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams lslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 350));
        lslp.topMargin = dp(a, 10);
        panel.addView(listScroll, lslp);

        final Runnable[] fill = new Runnable[1];
        fill[0] = () -> {
            list.removeAllViews();
            String q = search.getText().toString().trim().toLowerCase(Locale.US);
            int shown = 0;
            for (Hero h : a.repo.all()) {
                if (!q.isEmpty() && !h.name.toLowerCase(Locale.US).contains(q) && !h.role.toLowerCase(Locale.US).contains(q)) continue;
                if (shown++ >= 80) break;
                LinearLayout row = Ui.row(a);
                row.setPadding(dp(a, 6), dp(a, 7), dp(a, 6), dp(a, 7));
                row.setBackground(Ui.glass(a, 14));
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = dp(a, 5);
                list.addView(row, rlp);
                HeroAvatarView av = new HeroAvatarView(a);
                av.setRadiusDp(8);
                av.setHero(h);
                row.addView(av, new LinearLayout.LayoutParams(dp(a, 34), dp(a, 44)));
                LinearLayout c = Ui.column(a);
                row.addView(c, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                TextView n = Ui.bodyText(a, h.name, 13f, Ui.C_TEXT);
                n.setTypeface(Ui.body(a), Typeface.BOLD);
                c.addView(n);
                TextView s = Ui.bodyText(a, h.role + " • " + h.tier + " • " + Ui.pct(h.wr) + " WR", 10.5f, Ui.C_TEXT2);
                s.setPadding(0, dp(a, 3), 0, 0);
                c.addView(s);
                if (h.id.equals(currentId)) row.addView(Ui.icon(a, "check_circle", 18f, a.store.accentA()));
                row.setOnClickListener(v -> { dialog.dismiss(); cb.accept(h); });
            }
            if (shown == 0) list.addView(Ui.bodyText(a, "No hero found", 12.5f, Ui.C_TEXT2));
        };
        fill[0].run();
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { fill[0].run(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        dialog.setContentView(outer);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM);
            w.setDimAmount(0.6f);
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
        if (w != null) {
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            lp.gravity = Gravity.BOTTOM;
            w.setAttributes(lp);
        }
    }

    // ================= SKILL COMBOS =================
    public static View buildSkillCombos(MainActivity a) {
        LinearLayout col = contentColumn(a);
        ScrollView sv = wrapScroll(a, col);

        LinearLayout head = Ui.card(a, 28, 20);
        head.setLayoutParams(Ui.lpMatch());
        LinearLayout hr = Ui.row(a);
        hr.addView(Ui.title(a, "Skill Combos", 22f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hr.addView(Ui.iconBox(a, "bolt", 40, 20, a.store.accentA()));
        head.addView(hr);
        TextView hs = Ui.bodyText(a, "Core burst combos and advanced skill sequences across every hero in Cloud Vault. Tap any card to open the full hero combo page.", 12.5f, Ui.C_TEXT2);
        hs.setLineSpacing(dp(a, 2), 1.16f);
        LinearLayout.LayoutParams hslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hslp.topMargin = dp(a, 8);
        head.addView(hs, hslp);
        col.addView(head);
        addGap(col, a, 12);

        LinearLayout searchBox = Ui.row(a);
        searchBox.setBackground(Ui.glass(a, 16));
        searchBox.setPadding(dp(a, 14), dp(a, 4), dp(a, 10), dp(a, 4));
        searchBox.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 50)));
        searchBox.addView(Ui.icon(a, "search", 19f, Ui.C_MUTED));
        EditText search = new EditText(a);
        search.setHint("Search hero, combo name or sequence…");
        search.setHintTextColor(Ui.C_MUTED);
        search.setTextColor(Ui.C_TEXT);
        search.setTextSize(13.5f);
        search.setBackground(null);
        search.setSingleLine(true);
        search.setPadding(dp(a, 9), 0, dp(a, 8), 0);
        search.setText(a.comboQuery == null ? "" : a.comboQuery);
        searchBox.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        col.addView(searchBox);
        addGap(col, a, 12);

        LinearLayout listHolder = Ui.column(a);
        col.addView(listHolder, Ui.lpMatch());

        final Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            listHolder.removeAllViews();
            String q = a.comboQuery == null ? "" : a.comboQuery.trim().toLowerCase(Locale.US);
            List<Object[]> matches = new ArrayList<>();
            for (Hero h : a.repo.all()) {
                for (Hero.Combo c : h.combos) {
                    String hay = (h.name + " " + h.role + " " + (c.name == null ? "" : c.name) + " " + (c.sequence == null ? "" : c.sequence) + " " + (c.note == null ? "" : c.note)).toLowerCase(Locale.US);
                    if (q.isEmpty() || hay.contains(q)) matches.add(new Object[]{h, c});
                }
            }
            if (matches.isEmpty()) {
                listHolder.addView(stateCard(a, "bolt", "No Combos Found",
                        "No skill combo matches your search. Try another hero name or clear the search field.",
                        "Clear Search", () -> { a.comboQuery = ""; a.comboLimit = 40; a.render(); }, Ui.C_MUTED));
                return;
            }
            int limit = Math.min(a.comboLimit, matches.size());
            for (int i = 0; i < limit; i++) {
                Hero h = (Hero) matches.get(i)[0];
                Hero.Combo c = (Hero.Combo) matches.get(i)[1];
                LinearLayout card = Ui.card(a, 20, 14);
                card.setBackground(Ui.glass(a, 20));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.bottomMargin = dp(a, 9);
                listHolder.addView(card, clp);
                LinearLayout top = Ui.row(a);
                HeroAvatarView av = new HeroAvatarView(a);
                av.setRadiusDp(9);
                av.setHero(h);
                top.addView(av, new LinearLayout.LayoutParams(dp(a, 30), dp(a, 38)));
                LinearLayout hc = Ui.column(a);
                TextView hn = Ui.bodyText(a, h.name, 13f, Ui.C_TEXT);
                hn.setTypeface(Ui.body(a), Typeface.BOLD);
                hc.addView(hn);
                TextView hsub = Ui.bodyText(a, h.role + " • " + h.lane, 10.5f, Ui.C_TEXT2);
                hsub.setPadding(0, dp(a, 3), 0, 0);
                hc.addView(hsub);
                LinearLayout.LayoutParams hclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                hclp.leftMargin = dp(a, 10);
                top.addView(hc, hclp);
                top.addView(Ui.monoText(a, h.tier + " TIER", 10f, "S+".equals(h.tier) ? a.store.accentA() : Ui.C_TEXT2));
                card.addView(top, Ui.lpMatch());
                TextView cname = Ui.title(a, c.name == null ? "Combo" : c.name, 15f);
                LinearLayout.LayoutParams cnlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cnlp.topMargin = dp(a, 10);
                card.addView(cname, cnlp);
                TextView seq = Ui.monoText(a, c.sequence == null ? "" : c.sequence, 12f, a.store.accentA());
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                slp.topMargin = dp(a, 6);
                card.addView(seq, slp);
                if (c.note != null && !c.note.isEmpty()) {
                    TextView note = Ui.bodyText(a, c.note, 11.5f, Ui.C_TEXT2);
                    note.setLineSpacing(dp(a, 1.5f), 1.14f);
                    LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    nlp.topMargin = dp(a, 6);
                    card.addView(note, nlp);
                }
                card.setOnClickListener(v -> { a.openHero(h.id); a.setDetailTab("combos"); });
                Ui.applyPress(card);
            }
            TextView count = Ui.bodyText(a, "Showing " + limit + " of " + matches.size() + " combos", 11f, Ui.C_MUTED);
            count.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams cntlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cntlp.topMargin = dp(a, 4);
            listHolder.addView(count, cntlp);
            if (limit < matches.size()) {
                TextView more = Ui.bodyText(a, "Load More Combos", 12.5f, Ui.C_TEXT);
                more.setTypeface(Ui.body(a), Typeface.BOLD);
                more.setGravity(Gravity.CENTER);
                more.setPadding(0, dp(a, 11), 0, dp(a, 11));
                more.setBackground(Ui.glass(a, 999));
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                mlp.topMargin = dp(a, 10);
                listHolder.addView(more, mlp);
                more.setOnClickListener(v -> { a.comboLimit += 40; refresh[0].run(); });
            }
        };
        refresh[0].run();
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                a.comboQuery = s.toString();
                a.comboLimit = 40;
                refresh[0].run();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        return sv;
    }

    // ================= BUILDS =================
    public static View buildBuilds(MainActivity a) {
        LinearLayout col = contentColumn(a);
        ScrollView sv = wrapScroll(a, col);

        LinearLayout head = Ui.card(a, 28, 20);
        head.setLayoutParams(Ui.lpMatch());
        LinearLayout hr = Ui.row(a);
        hr.addView(Ui.title(a, "Meta Builds", 22f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hr.addView(Ui.iconBox(a, "shield", 40, 20, a.store.accentA()));
        head.addView(hr);
        TextView hs = Ui.bodyText(a, "Top item loadouts and emblem sets ranked by win rate. Apply a build to any hero and it is stored offline in your KaiFX Vault.", 12.5f, Ui.C_TEXT2);
        hs.setLineSpacing(dp(a, 2), 1.16f);
        LinearLayout.LayoutParams hslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hslp.topMargin = dp(a, 8);
        head.addView(hs, hslp);
        col.addView(head);
        addGap(col, a, 12);

        LinearLayout searchBox = Ui.row(a);
        searchBox.setBackground(Ui.glass(a, 16));
        searchBox.setPadding(dp(a, 14), dp(a, 4), dp(a, 10), dp(a, 4));
        searchBox.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 50)));
        searchBox.addView(Ui.icon(a, "search", 19f, Ui.C_MUTED));
        EditText search = new EditText(a);
        search.setHint("Search hero, build or item…");
        search.setHintTextColor(Ui.C_MUTED);
        search.setTextColor(Ui.C_TEXT);
        search.setTextSize(13.5f);
        search.setBackground(null);
        search.setSingleLine(true);
        search.setPadding(dp(a, 9), 0, dp(a, 8), 0);
        search.setText(a.buildsQuery == null ? "" : a.buildsQuery);
        searchBox.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        col.addView(searchBox);
        addGap(col, a, 12);

        LinearLayout listHolder = Ui.column(a);
        col.addView(listHolder, Ui.lpMatch());

        List<Object[]> allBuilds = new ArrayList<>();
        for (Hero h : a.repo.all()) for (Hero.Build b : h.builds) allBuilds.add(new Object[]{h, b});
        Collections.sort(allBuilds, (x, y) -> Double.compare(((Hero.Build) y[1]).wr, ((Hero.Build) x[1]).wr));

        final Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            listHolder.removeAllViews();
            String q = a.buildsQuery == null ? "" : a.buildsQuery.trim().toLowerCase(Locale.US);
            List<Object[]> matches = new ArrayList<>();
            for (Object[] o : allBuilds) {
                Hero h = (Hero) o[0];
                Hero.Build b = (Hero.Build) o[1];
                String hay = (h.name + " " + h.role + " " + b.name + " " + (b.emblem == null ? "" : b.emblem) + " " + joinStrings(b.items, " ")).toLowerCase(Locale.US);
                if (q.isEmpty() || hay.contains(q)) matches.add(o);
            }
            if (matches.isEmpty()) {
                listHolder.addView(stateCard(a, "shield", "No Builds Found",
                        "No build matches your search. Try another hero or item name.",
                        "Clear Search", () -> { a.buildsQuery = ""; a.buildsLimit = 30; a.render(); }, Ui.C_MUTED));
                return;
            }
            int limit = Math.min(a.buildsLimit, matches.size());
            for (int i = 0; i < limit; i++) {
                Hero h = (Hero) matches.get(i)[0];
                Hero.Build b = (Hero.Build) matches.get(i)[1];
                LinearLayout card = Ui.card(a, 22, 15);
                card.setBackground(Ui.glass(a, 20));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.bottomMargin = dp(a, 10);
                listHolder.addView(card, clp);
                LinearLayout top = Ui.row(a);
                HeroAvatarView av = new HeroAvatarView(a);
                av.setRadiusDp(11);
                av.setHero(h);
                top.addView(av, new LinearLayout.LayoutParams(dp(a, 42), dp(a, 54)));
                LinearLayout hc = Ui.column(a);
                TextView hn = Ui.title(a, h.name, 15.5f);
                hc.addView(hn);
                TextView hsub = Ui.bodyText(a, h.role + " • " + h.lane + " • " + h.tier + " Tier", 11f, Ui.C_TEXT2);
                hsub.setPadding(0, dp(a, 4), 0, 0);
                hc.addView(hsub);
                LinearLayout.LayoutParams hclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                hclp.leftMargin = dp(a, 11);
                top.addView(hc, hclp);
                LinearLayout wr = Ui.column(a);
                wr.setGravity(Gravity.END);
                wr.addView(Ui.monoText(a, Ui.pct(b.wr), 13f, a.store.accentA()));
                TextView wrl = Ui.bodyText(a, "WIN RATE", 8.5f, Ui.C_MUTED);
                wrl.setPadding(0, dp(a, 3), 0, 0);
                wr.addView(wrl);
                top.addView(wr);
                card.addView(top, Ui.lpMatch());
                TextView bname = Ui.title(a, b.name, 15f);
                LinearLayout.LayoutParams bnlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                bnlp.topMargin = dp(a, 11);
                card.addView(bname, bnlp);
                if (a.store.appliedBuild(h.id).equals(b.name)) {
                    TextView active = Ui.badge(a, "Applied", a.store.accentA(), false);
                    LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    al.topMargin = dp(a, 6);
                    card.addView(active, al);
                }
                TextView emblem = Ui.bodyText(a, "Emblem: " + (b.emblem == null ? "-" : b.emblem), 11.5f, Ui.C_TEXT2);
                LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                elp.topMargin = dp(a, 7);
                card.addView(emblem, elp);
                TextView items = Ui.bodyText(a, joinStrings(b.items, " • "), 11.5f, Ui.C_MUTED);
                items.setLineSpacing(dp(a, 1.5f), 1.14f);
                LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ilp.topMargin = dp(a, 4);
                card.addView(items, ilp);
                LinearLayout acts = Ui.row(a);
                LinearLayout.LayoutParams actlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                actlp.topMargin = dp(a, 11);
                card.addView(acts, actlp);
                TextView apply = Ui.bodyText(a, "Apply Build", 12f, Ui.C_GROUND);
                apply.setTypeface(Ui.body(a), Typeface.BOLD);
                apply.setGravity(Gravity.CENTER);
                apply.setPadding(0, dp(a, 9), 0, dp(a, 9));
                apply.setBackground(Ui.accentBg(a, 999));
                apply.setOnClickListener(v -> a.showApplyBuildDialog(h, b));
                acts.addView(apply, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                TextView open = Ui.bodyText(a, "Open Hero", 12f, Ui.C_TEXT);
                open.setTypeface(Ui.body(a), Typeface.BOLD);
                open.setGravity(Gravity.CENTER);
                open.setPadding(0, dp(a, 9), 0, dp(a, 9));
                open.setBackground(Ui.glass(a, 999));
                open.setOnClickListener(v -> { a.openHero(h.id); a.setDetailTab("builds"); });
                LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                olp.leftMargin = dp(a, 8);
                acts.addView(open, olp);
            }
            TextView count = Ui.bodyText(a, "Showing " + limit + " of " + matches.size() + " builds", 11f, Ui.C_MUTED);
            count.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams cntlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cntlp.topMargin = dp(a, 4);
            listHolder.addView(count, cntlp);
            if (limit < matches.size()) {
                TextView more = Ui.bodyText(a, "Load More Builds", 12.5f, Ui.C_TEXT);
                more.setTypeface(Ui.body(a), Typeface.BOLD);
                more.setGravity(Gravity.CENTER);
                more.setPadding(0, dp(a, 11), 0, dp(a, 11));
                more.setBackground(Ui.glass(a, 999));
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                mlp.topMargin = dp(a, 10);
                listHolder.addView(more, mlp);
                more.setOnClickListener(v -> { a.buildsLimit += 30; refresh[0].run(); });
            }
        };
        refresh[0].run();
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                a.buildsQuery = s.toString();
                a.buildsLimit = 30;
                refresh[0].run();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        return sv;
    }

    // ================= DRAFT SCAN / CAPTURE =================
    public static View buildCapture(MainActivity a) {
        LinearLayout col = contentColumn(a);
        ScrollView sv = wrapScroll(a, col);
        boolean running = HeroScreenCaptureService.running;

        LinearLayout head = Ui.card(a, 28, 20);
        head.setLayoutParams(Ui.lpMatch());
        LinearLayout hr = Ui.row(a);
        FrameLayout ib = new FrameLayout(a);
        ib.setBackground(Ui.roundBg(a, running ? 0x2222D3EE : 0x18FFFFFF, 18, running ? 0x6622D3EE : 0x33FFFFFF, 1));
        ib.addView(Ui.icon(a, "screenshot_monitor", 26f, running ? a.store.accentA() : Ui.C_TEXT2), new FrameLayout.LayoutParams(dp(a, 52), dp(a, 52)));
        hr.addView(ib, new LinearLayout.LayoutParams(dp(a, 52), dp(a, 52)));
        LinearLayout hc = Ui.column(a);
        TextView ht = Ui.title(a, "Draft Scan", 21f);
        hc.addView(ht);
        TextView hs = Ui.bodyText(a, "On-device OCR detects draft picks and suggests counters", 11.5f, Ui.C_TEXT2);
        hs.setPadding(0, dp(a, 4), 0, 0);
        hc.addView(hs);
        LinearLayout.LayoutParams hclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        hclp.leftMargin = dp(a, 12);
        hr.addView(hc, hclp);
        TextView pill = Ui.badge(a, running ? "Active" : "Inactive", running ? Ui.C_SUCCESS : Ui.C_ERROR, false);
        hr.addView(pill);
        head.addView(hr, Ui.lpMatch());
        TextView desc = Ui.bodyText(a, "Capture the MLBB draft screen and KaiFX reads visible hero names on-device using ML Kit OCR. Detected picks are saved to your Vault and matched with counter suggestions.", 12.5f, Ui.C_TEXT2);
        desc.setLineSpacing(dp(a, 2), 1.16f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(a, 12);
        head.addView(desc, dlp);
        TextView toggleBtn = Ui.bodyText(a, running ? "Stop Scan" : "Start Auto-Detect", 13.5f, running ? Ui.C_ERROR : Ui.C_GROUND);
        toggleBtn.setTypeface(Ui.body(a), Typeface.BOLD);
        toggleBtn.setGravity(Gravity.CENTER);
        toggleBtn.setPadding(0, dp(a, 12), 0, dp(a, 12));
        if (running) toggleBtn.setBackground(Ui.roundBg(a, 0x1AFB7185, 999, 0x66FB7185, 1));
        else toggleBtn.setBackground(Ui.accentBg(a, 999));
        toggleBtn.setOnClickListener(v -> {
            if (HeroScreenCaptureService.running) a.stopScreenCapture();
            else a.requestScreenCapture();
        });
        LinearLayout.LayoutParams tblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tblp.topMargin = dp(a, 14);
        head.addView(toggleBtn, tblp);
        if (HeroScreenCaptureService.lastError != null && !HeroScreenCaptureService.lastError.isEmpty()) {
            TextView err = Ui.bodyText(a, HeroScreenCaptureService.lastError, 11.5f, Ui.C_ERROR);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            elp.topMargin = dp(a, 10);
            head.addView(err, elp);
        }
        col.addView(head);
        addGap(col, a, 12);

        // Preview
        LinearLayout previewCard = Ui.card(a, 24, 16);
        previewCard.setLayoutParams(Ui.lpMatch());
        LinearLayout ph = Ui.row(a);
        ph.addView(Ui.title(a, "Live Screen Preview", 16f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ph.addView(Ui.monoText(a, running ? "MIRRORING" : "IDLE", 10f, running ? Ui.C_SUCCESS : Ui.C_MUTED));
        previewCard.addView(ph, Ui.lpMatch());
        addGap(previewCard, a, 10);
        FrameLayout frame = new FrameLayout(a);
        frame.setBackground(Ui.roundBg(a, 0x0FFFFFFF, 16, 0x33FFFFFF, 1));
        Bitmap preview = HeroScreenCaptureService.lastFrame;
        if (preview != null) {
            ImageView iv = new ImageView(a);
            iv.setImageBitmap(preview);
            iv.setAdjustViewBounds(true);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            FrameLayout.LayoutParams ivlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 210));
            frame.addView(iv, ivlp);
        } else {
            LinearLayout empty = Ui.column(a);
            empty.setGravity(Gravity.CENTER);
            empty.addView(Ui.icon(a, "screenshot_monitor", 34f, Ui.C_MUTED), new LinearLayout.LayoutParams(dp(a, 46), dp(a, 46)));
            TextView el = Ui.bodyText(a, running ? "Waiting for screen frame…" : "Capture preview appears here after you start Draft Scan", 11.5f, Ui.C_MUTED);
            el.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams ellp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ellp.topMargin = dp(a, 8);
            empty.addView(el, ellp);
            frame.addView(empty, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 150)));
        }
        previewCard.addView(frame, Ui.lpMatch());
        col.addView(previewCard);
        addGap(col, a, 12);

        // Recent detection
        String detected = a.store.lastDetectedPicks();
        List<String> picks = new ArrayList<>();
        if (detected != null && !detected.trim().isEmpty()) {
            for (String s : detected.split(",")) if (!s.trim().isEmpty() && !picks.contains(s.trim())) picks.add(s.trim());
        }
        LinearLayout rec = Ui.card(a, 24, 16);
        rec.setLayoutParams(Ui.lpMatch());
        LinearLayout rech = Ui.row(a);
        rech.addView(Ui.title(a, "Recent Detection", 16f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        rech.addView(Ui.monoText(a, picks.size() + " HEROES", 10f, picks.isEmpty() ? Ui.C_MUTED : a.store.accentA()));
        rec.addView(rech, Ui.lpMatch());
        addGap(rec, a, 10);
        if (picks.isEmpty()) {
            TextView empty = Ui.bodyText(a, "No picks detected yet. Open the MLBB draft screen, start Draft Scan, and visible hero names will appear here automatically.", 12f, Ui.C_TEXT2);
            empty.setLineSpacing(dp(a, 2), 1.15f);
            rec.addView(empty, Ui.lpMatch());
        } else {
            for (String name : picks) {
                Hero dh = a.repo.byName(name);
                if (dh == null) continue;
                LinearLayout dr = Ui.row(a);
                dr.setPadding(0, dp(a, 6), 0, dp(a, 6));
                HeroAvatarView dav = new HeroAvatarView(a);
                dav.setRadiusDp(9);
                dav.setHero(dh);
                dr.addView(dav, new LinearLayout.LayoutParams(dp(a, 34), dp(a, 44)));
                LinearLayout dc = Ui.column(a);
                TextView dn = Ui.bodyText(a, dh.name, 13.5f, Ui.C_TEXT);
                dn.setTypeface(Ui.body(a), Typeface.BOLD);
                dc.addView(dn);
                List<Hero> counters = a.repo.countersFor(dh.name);
                String cs = counters.isEmpty() ? "No counters listed" : "Counter with: " + joinStrings(heroNames(counters), ", ");
                TextView dsub = Ui.bodyText(a, cs, 11f, Ui.C_TEXT2);
                dsub.setPadding(0, dp(a, 3), 0, 0);
                dc.addView(dsub);
                LinearLayout.LayoutParams dclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                dclp.leftMargin = dp(a, 10);
                dr.addView(dc, dclp);
                TextView open = Ui.bodyText(a, "Open", 11f, a.store.accentA());
                open.setTypeface(Ui.body(a), Typeface.BOLD);
                dr.addView(open);
                dr.setOnClickListener(v -> a.openHero(dh.id));
                rec.addView(dr, Ui.lpMatch());
            }
        }
        col.addView(rec);
        addGap(col, a, 12);

        // How it works
        LinearLayout how = Ui.card(a, 24, 16);
        how.setLayoutParams(Ui.lpMatch());
        how.addView(Ui.title(a, "How Draft Scan Works", 16f));
        addGap(how, a, 10);
        String[][] steps = {
                {"1", "Grant screen capture", "Android asks for permission to mirror the current display. Nothing leaves your device."},
                {"2", "Open MLBB draft", "Start a draft pick or ranked match and keep the draft screen visible."},
                {"3", "Automatic OCR detection", "KaiFX scans every 1.4 seconds on-device and detects hero names in the draft."},
                {"4", "Counter suggestions", "Detected picks are matched with counter candidates and saved to the Vault."}
        };
        for (String[] st : steps) {
            LinearLayout r = Ui.row(a);
            r.setGravity(Gravity.TOP);
            TextView num = Ui.monoText(a, st[0], 11f, Ui.C_GROUND);
            num.setGravity(Gravity.CENTER);
            num.setBackground(Ui.accentBg(a, 999));
            num.setLayoutParams(new LinearLayout.LayoutParams(dp(a, 24), dp(a, 24)));
            r.addView(num, new LinearLayout.LayoutParams(dp(a, 24), dp(a, 24)));
            LinearLayout c = Ui.column(a);
            TextView t = Ui.bodyText(a, st[1], 12.5f, Ui.C_TEXT);
            t.setTypeface(Ui.body(a), Typeface.BOLD);
            c.addView(t);
            TextView d = Ui.bodyText(a, st[2], 11.5f, Ui.C_TEXT2);
            d.setLineSpacing(dp(a, 1.5f), 1.14f);
            d.setPadding(0, dp(a, 3), 0, 0);
            c.addView(d);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.leftMargin = dp(a, 11);
            r.addView(c, clp);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(a, 12);
            how.addView(r, rlp);
        }
        col.addView(how);
        addGap(col, a, 12);

        if (!a.hasMlbb()) {
            LinearLayout ml = Ui.card(a, 22, 14);
            ml.setLayoutParams(Ui.lpMatch());
            ml.addView(Ui.bodyText(a, "MLBB was not detected on this device. Draft Scan still works for any screen, but counter suggestions are tuned for Mobile Legends: Bang Bang.", 12f, Ui.C_TEXT2));
            col.addView(ml);
        }
        return sv;
    }

    // ================= ADB HELPER =================
    public static View buildAdbHelper(MainActivity a) {
        LinearLayout col = contentColumn(a);
        ScrollView sv = wrapScroll(a, col);
        final String ip = localIp();
        final int[] connectPort = {0};
        final int[] pairPort = {0};

        LinearLayout head = Ui.card(a, 28, 20);
        head.setLayoutParams(Ui.lpMatch());
        LinearLayout hr = Ui.row(a);
        hr.addView(Ui.title(a, "Wireless Debugging", 22f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hr.addView(Ui.iconBox(a, "adb", 40, 20, a.store.accentA()));
        head.addView(hr);
        TextView hs = Ui.bodyText(a, "Pair this phone with ADB over Wi-Fi. Keep Developer Options open while pairing. Your local IP is detected automatically.", 12.5f, Ui.C_TEXT2);
        hs.setLineSpacing(dp(a, 2), 1.16f);
        LinearLayout.LayoutParams hslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hslp.topMargin = dp(a, 8);
        head.addView(hs, hslp);
        addGap(head, a, 12);
        LinearLayout ipRow = Ui.row(a);
        ipRow.setBackground(Ui.glass(a, 16));
        ipRow.setPadding(dp(a, 12), dp(a, 10), dp(a, 12), dp(a, 10));
        ipRow.addView(Ui.icon(a, "wifi", 18f, a.store.accentA()));
        TextView ipt = Ui.monoText(a, ip, 12.5f, Ui.C_TEXT);
        LinearLayout.LayoutParams iplp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        iplp.leftMargin = dp(a, 8);
        ipRow.addView(ipt, iplp);
        TextView copyIp = Ui.bodyText(a, "Copy IP", 11f, a.store.accentA());
        copyIp.setTypeface(Ui.body(a), Typeface.BOLD);
        copyIp.setOnClickListener(v -> copyToClipboard(a, "IP", ip));
        ipRow.addView(copyIp);
        head.addView(ipRow, Ui.lpMatch());
        col.addView(head);
        addGap(col, a, 12);

        // Discovered services
        LinearLayout disc = Ui.card(a, 24, 16);
        disc.setLayoutParams(Ui.lpMatch());
        LinearLayout dh = Ui.row(a);
        dh.addView(Ui.title(a, "Wireless Debugging Ports", 16f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        dh.addView(Ui.monoText(a, "NSD", 10f, Ui.C_MUTED));
        disc.addView(dh, Ui.lpMatch());
        addGap(disc, a, 8);
        TextView portStatus = Ui.bodyText(a, "Scanning for _adb-tls-connect / _adb-tls-pairing services…", 12f, Ui.C_TEXT2);
        portStatus.setLineSpacing(dp(a, 2), 1.15f);
        disc.addView(portStatus, Ui.lpMatch());
        addGap(disc, a, 10);
        LinearLayout dbtns = Ui.row(a);
        TextView openDev = Ui.bodyText(a, "Open Developer Options", 12f, Ui.C_TEXT);
        openDev.setTypeface(Ui.body(a), Typeface.BOLD);
        openDev.setGravity(Gravity.CENTER);
        openDev.setPadding(0, dp(a, 10), 0, dp(a, 10));
        openDev.setBackground(Ui.glass(a, 999));
        openDev.setOnClickListener(v -> a.openAdbSettings());
        dbtns.addView(openDev, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView notifyBtn = Ui.bodyText(a, "Post Helper Notification", 12f, Ui.C_TEXT);
        notifyBtn.setTypeface(Ui.body(a), Typeface.BOLD);
        notifyBtn.setGravity(Gravity.CENTER);
        notifyBtn.setPadding(0, dp(a, 10), 0, dp(a, 10));
        notifyBtn.setBackground(Ui.glass(a, 999));
        notifyBtn.setOnClickListener(v -> {
            NotificationHelper.notifyHelper(a, "KaiFX ADB Pairing", "Device IP " + ip + (connectPort[0] > 0 ? " • Debug port " + connectPort[0] : "") + "\nUse the wireless debugging pairing code in Developer Options, then copy the ADB commands from KaiFX.");
            a.toast("Pairing helper notification posted");
        });
        LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        nl.leftMargin = dp(a, 8);
        dbtns.addView(notifyBtn, nl);
        disc.addView(dbtns, Ui.lpMatch());
        col.addView(disc);
        addGap(col, a, 12);

        // Pairing code + port
        LinearLayout pair = Ui.card(a, 24, 16);
        pair.setLayoutParams(Ui.lpMatch());
        pair.addView(Ui.title(a, "Pair with Code", 16f));
        addGap(pair, a, 10);
        LinearLayout fields = Ui.row(a);
        LinearLayout codeBox = Ui.row(a);
        codeBox.setBackground(Ui.glass(a, 14));
        codeBox.setPadding(dp(a, 10), 0, dp(a, 8), 0);
        codeBox.addView(Ui.icon(a, "pin", 17f, Ui.C_MUTED));
        EditText code = new EditText(a);
        code.setHint("6-digit code");
        code.setHintTextColor(Ui.C_MUTED);
        code.setTextColor(Ui.C_TEXT);
        code.setTextSize(13f);
        code.setBackground(null);
        code.setSingleLine(true);
        code.setInputType(InputType.TYPE_CLASS_NUMBER);
        code.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(6)});
        code.setPadding(dp(a, 8), 0, 0, 0);
        codeBox.addView(code, new LinearLayout.LayoutParams(0, dp(a, 44), 1f));
        fields.addView(codeBox, new LinearLayout.LayoutParams(0, dp(a, 44), 1.2f));
        LinearLayout portBox = Ui.row(a);
        portBox.setBackground(Ui.glass(a, 14));
        portBox.setPadding(dp(a, 10), 0, dp(a, 8), 0);
        portBox.addView(Ui.icon(a, "tag", 17f, Ui.C_MUTED));
        EditText pairPortField = new EditText(a);
        pairPortField.setHint("Pair port");
        pairPortField.setHintTextColor(Ui.C_MUTED);
        pairPortField.setTextColor(Ui.C_TEXT);
        pairPortField.setTextSize(13f);
        pairPortField.setBackground(null);
        pairPortField.setSingleLine(true);
        pairPortField.setInputType(InputType.TYPE_CLASS_NUMBER);
        pairPortField.setPadding(dp(a, 8), 0, 0, 0);
        portBox.addView(pairPortField, new LinearLayout.LayoutParams(0, dp(a, 44), 1f));
        LinearLayout.LayoutParams pplp = new LinearLayout.LayoutParams(0, dp(a, 44), 0.8f);
        pplp.leftMargin = dp(a, 8);
        fields.addView(portBox, pplp);
        pair.addView(fields, Ui.lpMatch());
        addGap(pair, a, 10);
        TextView pairCmd = Ui.bodyText(a, "Copy Pair Command", 12.5f, Ui.C_GROUND);
        pairCmd.setTypeface(Ui.body(a), Typeface.BOLD);
        pairCmd.setGravity(Gravity.CENTER);
        pairCmd.setPadding(0, dp(a, 11), 0, dp(a, 11));
        pairCmd.setBackground(Ui.accentBg(a, 999));
        pairCmd.setOnClickListener(v -> {
            String c = code.getText().toString().trim();
            String p = pairPortField.getText().toString().trim();
            if (p.isEmpty() && pairPort[0] > 0) p = String.valueOf(pairPort[0]);
            if (c.isEmpty() || p.isEmpty()) { a.toast("Enter the pairing code and pair port"); return; }
            copyToClipboard(a, "ADB pair", "adb pair " + ip + ":" + p + " " + c);
        });
        pair.addView(pairCmd, Ui.lpMatch());
        addGap(pair, a, 6);
        TextView hint = Ui.bodyText(a, "Run the pair command on your PC, then use the connect port from Wireless Debugging (not the pair port).", 11f, Ui.C_MUTED);
        hint.setLineSpacing(dp(a, 1.5f), 1.14f);
        pair.addView(hint, Ui.lpMatch());
        col.addView(pair);
        addGap(col, a, 12);

        // Connect
        LinearLayout conn = Ui.card(a, 24, 16);
        conn.setLayoutParams(Ui.lpMatch());
        conn.addView(Ui.title(a, "Connect ADB", 16f));
        addGap(conn, a, 10);
        LinearLayout connBox = Ui.row(a);
        connBox.setBackground(Ui.glass(a, 14));
        connBox.setPadding(dp(a, 12), 0, dp(a, 8), 0);
        connBox.addView(Ui.icon(a, "lan", 17f, Ui.C_MUTED));
        EditText connPortField = new EditText(a);
        connPortField.setHint("Connect port (e.g. 44835)");
        connPortField.setHintTextColor(Ui.C_MUTED);
        connPortField.setTextColor(Ui.C_TEXT);
        connPortField.setTextSize(13f);
        connBox.addView(connPortField, new LinearLayout.LayoutParams(0, dp(a, 44), 1f));
        connBox.setBackground(Ui.glass(a, 14));
        connPortField.setBackground(null);
        connPortField.setSingleLine(true);
        connPortField.setInputType(InputType.TYPE_CLASS_NUMBER);
        connPortField.setPadding(dp(a, 8), 0, 0, 0);
        conn.addView(connBox, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 44)));
        addGap(conn, a, 10);
        TextView connCmd = Ui.bodyText(a, "Copy Connect Command", 12.5f, Ui.C_TEXT);
        connCmd.setTypeface(Ui.body(a), Typeface.BOLD);
        connCmd.setGravity(Gravity.CENTER);
        connCmd.setPadding(0, dp(a, 11), 0, dp(a, 11));
        connCmd.setBackground(Ui.glass(a, 999));
        connCmd.setOnClickListener(v -> {
            String p = connPortField.getText().toString().trim();
            if (p.isEmpty() && connectPort[0] > 0) p = String.valueOf(connectPort[0]);
            if (p.isEmpty()) { a.toast("Enter the connect port"); return; }
            copyToClipboard(a, "ADB connect", "adb connect " + ip + ":" + p);
        });
        conn.addView(connCmd, Ui.lpMatch());
        addGap(conn, a, 6);
        TextView openMl = Ui.bodyText(a, a.hasMlbb() ? "Open MLBB" : "MLBB not installed", 12f, a.hasMlbb() ? a.store.accentA() : Ui.C_MUTED);
        openMl.setTypeface(Ui.body(a), Typeface.BOLD);
        openMl.setGravity(Gravity.CENTER);
        openMl.setPadding(0, dp(a, 10), 0, dp(a, 10));
        openMl.setOnClickListener(v -> a.openMlbb());
        conn.addView(openMl, Ui.lpMatch());
        col.addView(conn);
        addGap(col, a, 12);

        // Steps
        LinearLayout stepsCard = Ui.card(a, 24, 16);
        stepsCard.setLayoutParams(Ui.lpMatch());
        stepsCard.addView(Ui.title(a, "Pairing Steps", 16f));
        addGap(stepsCard, a, 10);
        String[] steps = {
                "Enable Developer Options: Settings → About phone → tap Build number 7 times.",
                "Open Wireless debugging and tap Pair device with pairing code.",
                "Enter the 6-digit code and pairing port above, then copy the pair command.",
                "Run the pair command in terminal, then copy the connect command using the main Wireless debugging port."
        };
        for (int i = 0; i < steps.length; i++) {
            LinearLayout r = Ui.row(a);
            r.setGravity(Gravity.TOP);
            TextView num = Ui.monoText(a, String.valueOf(i + 1), 10.5f, a.store.accentA());
            num.setGravity(Gravity.CENTER);
            r.addView(num, new LinearLayout.LayoutParams(dp(a, 22), dp(a, 22)));
            TextView txt = Ui.bodyText(a, steps[i], 12f, Ui.C_TEXT2);
            txt.setLineSpacing(dp(a, 2), 1.15f);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tlp.leftMargin = dp(a, 6);
            r.addView(txt, tlp);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(a, 10);
            stepsCard.addView(r, rlp);
        }
        col.addView(stepsCard);

        // NSD discovery lifecycle
        final List<NsdManager.DiscoveryListener> listeners = new ArrayList<>();
        final List<String> found = new ArrayList<>();
        sv.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {
                NsdManager nsd = (NsdManager) a.getSystemService(Context.NSD_SERVICE);
                if (nsd == null) { portStatus.setText("Network service discovery unavailable. Enter ports manually."); return; }
                String[] types = {"_adb-tls-connect._tcp", "_adb-tls-pairing._tcp"};
                for (String type : types) {
                    NsdManager.DiscoveryListener dl = new NsdManager.DiscoveryListener() {
                        @Override public void onDiscoveryStarted(String regType) {}
                        @Override public void onServiceFound(NsdServiceInfo info) {
                            try {
                                nsd.resolveService(info, new NsdManager.ResolveListener() {
                                    @Override public void onResolveFailed(NsdServiceInfo serviceInfo, int errorCode) {}
                                    @Override public void onServiceResolved(NsdServiceInfo resolved) {
                                        String host = resolved.getHost() == null ? ip : resolved.getHost().getHostAddress();
                                        int port = resolved.getPort();
                                        boolean pairing = type.contains("pairing");
                                        if (pairing) pairPort[0] = port; else connectPort[0] = port;
                                        String line = (pairing ? "Pairing" : "Connect") + ": " + host + ":" + port;
                                        if (!found.contains(line)) found.add(line);
                                        if (portStatus.isAttachedToWindow()) {
                                            StringBuilder sb = new StringBuilder("Discovered wireless debugging services:\n");
                                            for (String f : found) sb.append("• ").append(f).append("\n");
                                            portStatus.setText(sb.toString().trim());
                                            portStatus.setTextColor(Ui.C_SUCCESS);
                                        }
                                    }
                                });
                            } catch (Exception ignored) {}
                        }
                        @Override public void onServiceLost(NsdServiceInfo serviceInfo) {}
                        @Override public void onDiscoveryStopped(String serviceType) {}
                        @Override public void onStartDiscoveryFailed(String serviceType, int errorCode) {
                            try { nsd.stopServiceDiscovery(this); } catch (Exception ignored) {}
                        }
                        @Override public void onStopDiscoveryFailed(String serviceType, int errorCode) {}
                    };
                    listeners.add(dl);
                    try { nsd.discoverServices(type, 1, dl); } catch (Exception ignored) {}
                }
            }
            @Override public void onViewDetachedFromWindow(View v) {
                NsdManager nsd = (NsdManager) a.getSystemService(Context.NSD_SERVICE);
                if (nsd == null) return;
                for (NsdManager.DiscoveryListener dl : listeners) {
                    try { nsd.stopServiceDiscovery(dl); } catch (Exception ignored) {}
                }
                listeners.clear();
            }
        });
        return sv;
    }

    private static String localIp() {
        try {
            Enumeration<NetworkInterface> ifaces = NetworkInterface.getNetworkInterfaces();
            while (ifaces != null && ifaces.hasMoreElements()) {
                NetworkInterface ni = ifaces.nextElement();
                if (!ni.isUp() || ni.isLoopback()) continue;
                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (addr instanceof Inet4Address && addr.isSiteLocalAddress()) return addr.getHostAddress();
                }
            }
        } catch (Exception ignored) {}
        return "192.168.1.1";
    }

    private static void copyToClipboard(Context c, String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText(label, text));
            android.widget.Toast.makeText(c, "Copied: " + text, android.widget.Toast.LENGTH_SHORT).show();
        } catch (Exception ignored) {}
    }

    // ================= NOTIFICATIONS =================
    public static View buildNotifications(MainActivity a) {
        LinearLayout col = contentColumn(a);
        ScrollView sv = wrapScroll(a, col);
        boolean permission = Build.VERSION.SDK_INT < 33 || a.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED;
        boolean enabled = a.store.notificationsEnabled();

        LinearLayout head = Ui.card(a, 28, 20);
        head.setLayoutParams(Ui.lpMatch());
        LinearLayout hr = Ui.row(a);
        head.addView(hr, Ui.lpMatch());
        hr.addView(Ui.iconBox(a, "notifications_active", 42, 21, a.store.accentA()), new LinearLayout.LayoutParams(dp(a, 42), dp(a, 42)));
        LinearLayout hc = Ui.column(a);
        hc.addView(Ui.title(a, "Notifications", 21f));
        TextView hs = Ui.bodyText(a, enabled && permission ? "Enabled • ready for patch alerts" : "Disabled or permission needed", 11.5f, Ui.C_TEXT2);
        hs.setPadding(0, dp(a, 4), 0, 0);
        hc.addView(hs);
        LinearLayout.LayoutParams hclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        hclp.leftMargin = dp(a, 12);
        hr.addView(hc, hclp);
        ToggleView toggle = new ToggleView(a, enabled);
        toggle.setListener(on -> {
            a.store.setNotificationsEnabled(on);
            if (on && !permission && Build.VERSION.SDK_INT >= 33) {
                a.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, MainActivity.REQ_NOTIFICATIONS);
            }
            a.toast(on ? "Notifications enabled" : "Notifications muted");
            a.render();
        });
        hr.addView(toggle, new LinearLayout.LayoutParams(dp(a, 48), dp(a, 30)));
        TextView hdesc = Ui.bodyText(a, "KaiFX sends local notifications for new MLBB patch data, Cloud Vault sync results, Floating Assistant status, and Draft Scan capture.", 12.5f, Ui.C_TEXT2);
        hdesc.setLineSpacing(dp(a, 2), 1.16f);
        LinearLayout.LayoutParams hdlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hdlp.topMargin = dp(a, 12);
        head.addView(hdesc, hdlp);
        if (!permission && Build.VERSION.SDK_INT >= 33) {
            TextView grant = Ui.bodyText(a, "Grant Notification Permission", 13f, Ui.C_GROUND);
            grant.setTypeface(Ui.body(a), Typeface.BOLD);
            grant.setGravity(Gravity.CENTER);
            grant.setPadding(0, dp(a, 11), 0, dp(a, 11));
            grant.setBackground(Ui.accentBg(a, 999));
            grant.setOnClickListener(v -> a.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, MainActivity.REQ_NOTIFICATIONS));
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            glp.topMargin = dp(a, 12);
            head.addView(grant, glp);
        }
        col.addView(head);
        addGap(col, a, 12);

        // Preview alerts
        LinearLayout prev = Ui.card(a, 24, 16);
        prev.setLayoutParams(Ui.lpMatch());
        LinearLayout ph = Ui.row(a);
        ph.addView(Ui.title(a, "Notification Previews", 16f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ph.addView(Ui.badge(a, "Local", Ui.C_TEXT2, false));
        prev.addView(ph, Ui.lpMatch());
        addGap(prev, a, 12);
        addPreviewAlert(a, prev, "system_update", "MLBB Patch " + a.store.lastPatch() + " Live",
                "Win rates, combos, and builds are ready in Cloud Vault.", "Send Test Notification", () -> a.testNotification());
        addGap(prev, a, 10);
        addPreviewAlert(a, prev, "cloud_sync", "Cloud Vault Synced",
                "Patch " + a.store.lastPatch() + " • " + a.repo.all().size() + " heroes ready offline.", "Send Sync Notification", () -> {
                    NotificationHelper.notifyVaultSynced(a, a.store.lastPatch());
                    a.toast("Sync notification sent");
                });
        col.addView(prev);
        addGap(col, a, 12);

        // Channels
        LinearLayout ch = Ui.card(a, 24, 16);
        ch.setLayoutParams(Ui.lpMatch());
        ch.addView(Ui.title(a, "Notification Channels", 16f));
        addGap(ch, a, 10);
        String[][] channels = {
                {"system_update", "Patch Alerts", "New MLBB patch announcements"},
                {"cloud_sync", "Cloud Vault Sync", "Vault sync completion updates"},
                {"auto_awesome", "Floating Assistant", "Ongoing overlay service status"},
                {"screenshot_monitor", "Draft Scan", "Ongoing screen capture status"}
        };
        for (int i = 0; i < channels.length; i++) {
            if (i > 0) addDivider(a, ch);
            LinearLayout r = Ui.row(a);
            r.setPadding(0, dp(a, 10), 0, dp(a, 10));
            r.addView(Ui.iconBox(a, channels[i][0], 36, 18, a.store.accentA()));
            LinearLayout c = Ui.column(a);
            TextView t = Ui.bodyText(a, channels[i][1], 13.5f, Ui.C_TEXT);
            t.setTypeface(Ui.body(a), Typeface.BOLD);
            c.addView(t);
            TextView d = Ui.bodyText(a, channels[i][2], 11.5f, Ui.C_TEXT2);
            d.setPadding(0, dp(a, 3), 0, 0);
            c.addView(d);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.leftMargin = dp(a, 12);
            r.addView(c, clp);
            r.addView(Ui.badge(a, enabled && permission ? "Active" : "Muted", enabled && permission ? Ui.C_SUCCESS : Ui.C_MUTED, false));
            ch.addView(r, Ui.lpMatch());
        }
        addGap(ch, a, 10);
        TextView openSettings = Ui.bodyText(a, "Open System Notification Settings", 12.5f, Ui.C_TEXT);
        openSettings.setTypeface(Ui.body(a), Typeface.BOLD);
        openSettings.setGravity(Gravity.CENTER);
        openSettings.setPadding(0, dp(a, 11), 0, dp(a, 11));
        openSettings.setBackground(Ui.glass(a, 999));
        openSettings.setOnClickListener(v -> a.openNotificationsSettings());
        ch.addView(openSettings, Ui.lpMatch());
        col.addView(ch);
        return sv;
    }

    private static void addPreviewAlert(MainActivity a, LinearLayout parent, String icon, String title, String body, String action, Runnable onClick) {
        LinearLayout card = Ui.card(a, 18, 14);
        card.setBackground(Ui.glass(a, 18));
        card.setElevation(0);
        card.setLayoutParams(Ui.lpMatch());
        LinearLayout top = Ui.row(a);
        top.addView(Ui.iconBox(a, icon, 36, 18, a.store.accentA()));
        LinearLayout c = Ui.column(a);
        TextView t = Ui.bodyText(a, title, 13.5f, Ui.C_TEXT);
        t.setTypeface(Ui.body(a), Typeface.BOLD);
        c.addView(t);
        TextView d = Ui.bodyText(a, body, 11.5f, Ui.C_TEXT2);
        d.setPadding(0, dp(a, 3), 0, 0);
        c.addView(d);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.leftMargin = dp(a, 12);
        top.addView(c, clp);
        top.addView(Ui.monoText(a, "now", 10f, Ui.C_MUTED));
        card.addView(top, Ui.lpMatch());
        TextView btn = Ui.bodyText(a, action, 11.5f, a.store.accentA());
        btn.setTypeface(Ui.body(a), Typeface.BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(0, dp(a, 9), 0, dp(a, 9));
        btn.setBackground(Ui.accentSoftBg(a, 999, 38));
        btn.setOnClickListener(v -> onClick.run());
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(a, 10);
        card.addView(btn, blp);
        parent.addView(card);
    }
}
