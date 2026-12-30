package com.kaifx;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class MainActivity extends Activity {
    public static final int REQ_CAPTURE = 2001;
    public static final int REQ_NOTIFICATIONS = 2002;
    public static final int REQ_PICK_MEDIA = 2003;
    public interface UriCallback { void onUri(Uri uri); }
    public static UriCallback pendingUriCallback;

    public DataRepository repo;
    public VaultStore store;
    public FrameLayout root;
    public LinearLayout shell;
    public FrameLayout topBarHost;
    public FrameLayout contentHost;
    public FrameLayout dockWrap;
    public int topInset = 0, navInset = 0;
    public boolean syncing = false;
    public String lastSyncError = "";
    public String heroQuery = "";
    public String heroRole = "All";
    public String heroSort = "wr";
    public boolean heroFavOnly = false, heroInjectOnly = false;
    public String vaultCollectionTab = "favorites";
    public String detailTab = "overview";
    public String currentScreen = "heroes";
    public String currentHeroId = null;
    public String extraHeroId = "ling";
    public String pendingScreen = null;
    public TextView cloudStatusIcon = null;
    public boolean splashShowing = true;
    public int onboardingStep = 1;
    public View onboardingView = null;
    public String counterHeroId = "ling";
    public String counterEnemyId = "";
    public String counterRole = "Assassin";
    public String comboQuery = "";
    public int comboLimit = 40;
    public String buildsQuery = "";
    public int buildsLimit = 30;
    private android.content.BroadcastReceiver scanReceiver;

    private static class NavEntry {
        String screen, heroId, detailTab;
        NavEntry(String s, String h, String t) { screen = s; heroId = h; detailTab = t; }
    }
    private final Deque<NavEntry> navStack = new ArrayDeque<>();

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        repo = DataRepository.get(this);
        store = VaultStore.get(this);
        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        try {
            if (getWindow().getInsetsController() != null) {
                getWindow().getInsetsController().setSystemBarsAppearance(
                        android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS, 0);
            }
        } catch (Exception ignored) {}
        pendingScreen = getIntent() == null ? null : getIntent().getStringExtra("screen");
        buildShell();
        showSplash();
        NotificationHelper.ensureChannels(this);
        KaiPushCheckService.schedule(this);
    }

    private void buildShell() {
        root = new FrameLayout(this);
        root.setBackgroundColor(Ui.C_GROUND);
        AuroraBackgroundView bg = new AuroraBackgroundView(this);
        root.addView(bg, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setVisibility(View.GONE);
        root.addView(shell, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        topBarHost = new FrameLayout(this);
        shell.addView(topBarHost, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        contentHost = new FrameLayout(this);
        shell.addView(contentHost, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        dockWrap = new FrameLayout(this);
        FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.gravity = Gravity.BOTTOM;
        root.addView(dockWrap, dlp);

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets ins = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            topInset = ins.top;
            navInset = ins.bottom;
            applyInsets();
            return insets;
        });

        setContentView(root);
    }

    public void applyInsets() {
        if (shell != null) shell.setPadding(0, topInset, 0, 0);
        if (dockWrap != null) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) dockWrap.getLayoutParams();
            if (mlp != null) {
                mlp.bottomMargin = navInset + Ui.dp(this, 12);
                dockWrap.setLayoutParams(mlp);
            }
        }
    }

    // ---------------- Splash ----------------
    private void showSplash() {
        splashShowing = true;
        final FrameLayout splash = new FrameLayout(this);
        splash.setBackgroundColor(0x00000000);
        root.addView(splash, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        splash.addView(col, clp);

        LinearLayout topSpace = new LinearLayout(this);
        col.addView(topSpace, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        FrameLayout logoBox = new FrameLayout(this);
        logoBox.setBackground(Ui.glass(this, 32));
        logoBox.setElevation(Ui.dp(this, 10));
        LogoView logo = new LogoView(this);
        FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(Ui.dp(this, 86), Ui.dp(this, 86));
        llp.gravity = Gravity.CENTER;
        logoBox.addView(logo, llp);
        col.addView(logoBox, new LinearLayout.LayoutParams(Ui.dp(this, 112), Ui.dp(this, 112)));

        TextView title = Ui.title(this, "KaiFX", 34f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(this, 22);
        col.addView(title, tlp);

        TextView sub = Ui.bodyText(this, "MLBB Hero Companion & Tactical Vault", 14f, Ui.C_TEXT2);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(this, 8);
        col.addView(sub, slp);

        TextView pro = Ui.badge(this, "verified  PRO ACTIVE", Ui.C_PRIMARY, false);
        pro.setCompoundDrawables(null, null, null, null);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.topMargin = Ui.dp(this, 18);
        col.addView(pro, plp);

        View space = new View(this);
        col.addView(space, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout card = Ui.card(this, 28, 20);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(Ui.dp(this, 20), 0, Ui.dp(this, 20), Ui.dp(this, 26));
        col.addView(card, cardLp);

        LinearLayout row = Ui.row(this);
        row.setLayoutParams(Ui.lpMatch());
        TextView syncIcon = Ui.icon(this, "cloud_sync", 22f, store.accentA());
        row.addView(syncIcon);
        TextView syncText = Ui.bodyText(this, "Syncing Cloud Vault…", 14f, Ui.C_TEXT);
        syncText.setTypeface(Ui.body(this), Typeface.BOLD);
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        stlp.leftMargin = Ui.dp(this, 10);
        row.addView(syncText, stlp);
        TextView pct = Ui.monoText(this, "0%", 13f, Ui.C_PRIMARY);
        row.addView(pct);
        card.addView(row);

        ProgressView pv = new ProgressView(this);
        LinearLayout.LayoutParams pvlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pvlp.topMargin = Ui.dp(this, 16);
        card.addView(pv, pvlp);

        LinearLayout row2 = Ui.row(this);
        LinearLayout.LayoutParams r2lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2lp.topMargin = Ui.dp(this, 10);
        row2.setLayoutParams(r2lp);
        TextView patch = Ui.bodyText(this, "Patch 1.9.42 • " + repo.all().size() + " Heroes", 12f, Ui.C_TEXT2);
        row2.addView(patch, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView count = Ui.monoText(this, "0 / " + repo.all().size(), 12f, Ui.C_TEXT2);
        row2.addView(count);
        card.addView(row2);

        // progress animation
        final android.os.Handler h = new android.os.Handler(getMainLooper());
        final int total = Math.max(1, repo.all().size());
        Runnable anim = new Runnable() {
            int progress = 0;
            @Override public void run() {
                progress += 4;
                if (progress > 100) progress = 100;
                pv.setProgress(progress);
                pct.setText(progress + "%");
                count.setText((int) (total * progress / 100f) + " / " + total);
                if (progress < 100) h.postDelayed(this, 42);
                else h.postDelayed(() -> finishSplash(splash), 260);
            }
        };
        h.post(anim);
        splash.setOnClickListener(v -> finishSplash(splash));
    }

    private void finishSplash(FrameLayout splash) {
        if (!splashShowing) return;
        splashShowing = false;
        ViewGroup parent = (ViewGroup) splash.getParent();
        if (parent != null) parent.removeView(splash);
        if (!store.onboardingDone()) {
            showOnboarding();
        } else {
            shell.setVisibility(View.VISIBLE);
            render();
            if (pendingScreen != null && !pendingScreen.isEmpty()) {
                String target = pendingScreen;
                pendingScreen = null;
                openScreen(target);
            }
            maybeAutoSync();
        }
    }

    private void maybeAutoSync() {
        long last = store.lastSync();
        if (NetworkUtil.isOnline(this) && (last == 0 || System.currentTimeMillis() - last > 12L * 3600_000L)) {
            syncCloud(false);
        }
    }

    // ---------------- Onboarding ----------------
    private void showOnboarding() {
        onboardingStep = 1;
        if (onboardingView != null) root.removeView(onboardingView);
        onboardingView = buildOnboardingStep();
        root.addView(onboardingView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private View buildOnboardingStep() {
        FrameLayout wrap = new FrameLayout(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(Ui.dp(this, 20), topInset + Ui.dp(this, 16), Ui.dp(this, 20), navInset + Ui.dp(this, 18));
        wrap.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout top = Ui.row(this);
        top.setLayoutParams(Ui.lpMatch());
        LinearLayout dots = Ui.row(this);
        for (int i = 1; i <= 4; i++) {
            View dot = new View(this);
            int w = i == onboardingStep ? 28 : 10;
            GradientDrawable gd = new GradientDrawable();
            gd.setCornerRadius(Ui.dpf(this, 99));
            if (i == onboardingStep) gd.setColors(new int[]{store.accentA(), store.accentB()});
            else gd.setColor(0x33FFFFFF);
            dot.setBackground(gd);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(this, w), Ui.dp(this, 8));
            if (i > 1) lp.leftMargin = Ui.dp(this, 6);
            dots.addView(dot, lp);
            final int step = i;
            dot.setOnClickListener(v -> { onboardingStep = step; refreshOnboarding(); });
        }
        top.addView(dots, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView skip = Ui.bodyText(this, "Skip", 14f, Ui.C_TEXT2);
        skip.setTypeface(Ui.body(this), Typeface.BOLD);
        skip.setPadding(Ui.dp(this, 12), Ui.dp(this, 8), 0, Ui.dp(this, 8));
        skip.setOnClickListener(v -> finishOnboarding());
        top.addView(skip);
        col.addView(top);

        View midSpace1 = new View(this);
        col.addView(midSpace1, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout card = Ui.card(this, 28, 24);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setLayoutParams(Ui.lpMatch());
        col.addView(card);

        int[] icons = {0, 0};
        String iconName, title, desc, stepColor;
        switch (onboardingStep) {
            case 2:
                iconName = "layers"; title = "Display Over Apps";
                desc = "Required for the KaiFX Floating Assistant orb to hover cleanly above your game during hero draft.";
                stepColor = "Step 2 of 4"; break;
            case 3:
                iconName = "screenshot_monitor"; title = "Screen Capture";
                desc = "Optional draft-screen recognition to surface instant counter picks and synergy heroes automatically.";
                stepColor = "Step 3 of 4"; break;
            case 4:
                iconName = "developer_mode"; title = "ADB Pairing Helper";
                desc = "Pair Wireless Debugging on Android 11+ using your 6-digit pairing code and port.";
                stepColor = "Step 4 of 4"; break;
            default:
                iconName = "notifications_active"; title = "Patch & Vault Alerts";
                desc = "Allow notifications so KaiFX can alert you when Cloud Vault finishes syncing new MLBB meta patches.";
                stepColor = "Step 1 of 4"; break;
        }
        FrameLayout iconBox = new FrameLayout(this);
        iconBox.setBackground(Ui.accentSoftBg(this, 22, 42));
        FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(Ui.dp(this, 84), Ui.dp(this, 84));
        iconBox.addView(Ui.icon(this, iconName, 40f, store.accentA()), ilp);
        card.addView(iconBox, new LinearLayout.LayoutParams(Ui.dp(this, 84), Ui.dp(this, 84)));

        TextView stepTv = Ui.monoText(this, stepColor.toUpperCase(), 12f, store.accentA());
        stepTv.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stlp.topMargin = Ui.dp(this, 22);
        card.addView(stepTv, stlp);

        TextView titleTv = Ui.title(this, title, 24f);
        titleTv.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams ttlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ttlp.topMargin = Ui.dp(this, 10);
        card.addView(titleTv, ttlp);

        TextView descTv = Ui.bodyText(this, desc, 14f, Ui.C_TEXT2);
        descTv.setGravity(Gravity.CENTER);
        descTv.setLineSpacing(Ui.dpf(this, 3), 1.15f);
        LinearLayout.LayoutParams dslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dslp.topMargin = Ui.dp(this, 12);
        card.addView(descTv, dslp);

        if (onboardingStep == 4) {
            LinearLayout adbRow = Ui.row(this);
            adbRow.setBackground(Ui.glass(this, 16));
            adbRow.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
            LinearLayout.LayoutParams arlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            arlp.topMargin = Ui.dp(this, 18);
            adbRow.setLayoutParams(arlp);
            adbRow.addView(Ui.monoText(this, "PORT 37845", 12f, Ui.C_MUTED), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            adbRow.addView(Ui.monoText(this, "CODE 492-810", 12f, Ui.C_PRIMARY));
            card.addView(adbRow);
        }

        col.addView(new View(this), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView primary = Ui.bodyText(this, onboardingStep == 4 ? "Finish Setup" : "Allow & Continue", 14f, Ui.C_GROUND);
        primary.setTypeface(Ui.body(this), Typeface.BOLD);
        primary.setGravity(Gravity.CENTER);
        primary.setPadding(0, Ui.dp(this, 15), 0, Ui.dp(this, 15));
        primary.setBackground(Ui.accentBg(this, 999));
        primary.setElevation(Ui.dp(this, 4));
        Ui.applyPress(primary);
        primary.setOnClickListener(v -> onboardingAction());
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(this, 16);
        col.addView(primary, blp);

        LinearLayout stepRow = Ui.row(this);
        stepRow.setLayoutParams(Ui.lpMatch());
        stepRow.setPadding(0, Ui.dp(this, 12), 0, 0);
        String[] labels = {"Notify", "Overlay", "Capture", "ADB"};
        for (int i = 0; i < 4; i++) {
            TextView chip = Ui.bodyText(this, labels[i], 11.5f, store.accentA());
            chip.setTypeface(Ui.body(this), Typeface.BOLD);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
            if (onboardingStep == i + 1) chip.setBackground(Ui.accentSoftBg(this, 999, 45));
            else chip.setBackground(Ui.glass(this, 999));
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) cl.leftMargin = Ui.dp(this, 7);
            stepRow.addView(chip, cl);
            final int s = i + 1;
            chip.setOnClickListener(v -> { onboardingStep = s; refreshOnboarding(); });
        }
        col.addView(stepRow);
        return wrap;
    }

    private void refreshOnboarding() {
        if (onboardingView == null) return;
        int idx = root.indexOfChild(onboardingView);
        if (idx >= 0) {
            root.removeView(onboardingView);
            onboardingView = buildOnboardingStep();
            root.addView(onboardingView, idx, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
    }

    private void onboardingAction() {
        if (onboardingStep == 1) {
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, REQ_NOTIFICATIONS);
            }
            onboardingStep = 2;
        } else if (onboardingStep == 2) {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:" + getPackageName()));
                try { startActivity(i); } catch (Exception e) { openAppSettings(); }
            }
            onboardingStep = 3;
        } else if (onboardingStep == 3) {
            requestScreenCapture();
            onboardingStep = 4;
        } else {
            finishOnboarding();
        }
        refreshOnboarding();
    }

    private void finishOnboarding() {
        store.setOnboardingDone(true);
        if (onboardingView != null && onboardingView.getParent() != null) ((ViewGroup) onboardingView.getParent()).removeView(onboardingView);
        onboardingView = null;
        shell.setVisibility(View.VISIBLE);
        render();
        maybeAutoSync();
    }

    private void openAppSettings() {
        try { startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:" + getPackageName()))); } catch (Exception ignored) {}
    }

    // ---------------- Navigation ----------------
    public void setTab(String tab) {
        if (currentScreen.equals("heroes") || currentScreen.equals("menu") || currentScreen.equals("settings")) {
            // switching bottom tab resets stack
        }
        navStack.clear();
        currentScreen = tab;
        currentHeroId = null;
        render();
    }

    public void openSkinHero(String heroId) {
        extraHeroId = heroId;
        navStack.push(new NavEntry(currentScreen, currentHeroId, detailTab));
        currentScreen = "skin_detail";
        render();
    }

    public void openHero(String heroId) {
        navStack.push(new NavEntry(currentScreen, currentHeroId, detailTab));
        currentScreen = "hero";
        currentHeroId = heroId;
        detailTab = "overview";
        render();
    }

    public void openScreen(String screen) {
        navStack.push(new NavEntry(currentScreen, currentHeroId, detailTab));
        if ("recall".equals(screen)) ExtraScreens.emoteTab = "Recall Effects";
        currentScreen = screen;
        currentHeroId = null;
        render();
    }

    public void openVaultCollection(String tab) {
        vaultCollectionTab = tab;
        navStack.push(new NavEntry(currentScreen, currentHeroId, detailTab));
        currentScreen = "vault";
        currentHeroId = null;
        render();
    }

    public void goBack() {
        if (!navStack.isEmpty()) {
            NavEntry e = navStack.pop();
            currentScreen = e.screen;
            currentHeroId = e.heroId;
            detailTab = e.detailTab;
            render();
            return;
        }
        if (!currentScreen.equals("heroes")) {
            currentScreen = "heroes";
            currentHeroId = null;
            render();
        } else {
            finish();
        }
    }

    @Override protected void onResume() {
        super.onResume();
        scanReceiver = new android.content.BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                if ("capture".equals(currentScreen)) render();
                else updateCloudIcon();
            }
        };
        android.content.IntentFilter f = new android.content.IntentFilter(HeroScreenCaptureService.ACTION_DRAFT_SCAN);
        registerReceiver(scanReceiver, f, Context.RECEIVER_NOT_EXPORTED);
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null && intent.getStringExtra("screen") != null) {
            String target = intent.getStringExtra("screen");
            currentScreen = target;
            currentHeroId = null;
            render();
        }
    }

    @Override protected void onPause() {
        super.onPause();
        if (scanReceiver != null) {
            try { unregisterReceiver(scanReceiver); } catch (Exception ignored) {}
            scanReceiver = null;
        }
    }

    @Override public void onBackPressed() {
        if (!splashShowing && onboardingView == null) goBack();
    }

    public void setDetailTab(String tab) {
        detailTab = tab;
        render();
    }

    public void refreshScreen() {
        render();
    }

    // ---------------- Render ----------------
    public void render() {
        if (shell.getVisibility() != View.VISIBLE) return;
        topBarHost.removeAllViews();
        contentHost.removeAllViews();
        dockWrap.removeAllViews();
        dockWrap.setVisibility(View.GONE);
        contentHost.setPadding(0, 0, 0, 0);
        cloudStatusIcon = null;

        String screen = currentScreen;
        if (screen.equals("hero")) {
            Hero h = repo.byId(currentHeroId);
            if (h == null) { currentScreen = "heroes"; screen = "heroes"; }
            else {
                contentHost.addView(Screens.buildHeroDetail(this, h, detailTab));
                Ui.animateIn(contentHost.getChildAt(0));
                return;
            }
        }
        if (screen.equals("skin_detail")) {
            topBarHost.addView(buildSubTopBar("Skin Injector", false));
            View sc = ExtraScreens.buildSkinDetail(this);
            contentHost.addView(sc);
            Ui.animateIn(sc);
            return;
        }
        if (screen.equals("heroes") || screen.equals("menu") || screen.equals("settings")
                || screen.equals("vault")) {
            String title = screen.equals("heroes") ? "KaiFX" : screen.equals("menu") ? "KaiFX"
                    : screen.equals("settings") ? "KaiFX" : "Vault Collection";
            topBarHost.addView(buildGlobalTopBar(title));
            View content;
            if (screen.equals("heroes")) content = Screens.buildHeroes(this);
            else if (screen.equals("menu")) content = Screens.buildMenu(this);
            else if (screen.equals("settings")) content = Screens.buildSettings(this);
            else content = Screens.buildVaultCollection(this);
            contentHost.addView(content);
            contentHost.setPadding(0, 0, 0, Ui.dp(this, 94));
            buildDock(screen);
            dockWrap.setVisibility(View.VISIBLE);
            Ui.animateIn(content);
            return;
        }

        String title;
        switch (screen) {
            case "cloud": title = "Cloud Vault"; break;
            case "counter": title = "Counter Analyzer"; break;
            case "combos": title = "Skill Combos"; break;
            case "builds": title = "Builds"; break;
            case "capture": title = "Draft Scan"; break;
            case "adb": title = "ADB Pairing"; break;
            case "notifications": title = "Notifications"; break;
            case "skins": title = "Skin Suite"; break;
            case "skin_options": title = "Skin Engine Options"; break;
            case "emotes": title = "Emote Collection"; break;
            case "tower": title = "Tower Skins & Statues"; break;
            case "equipment": title = "Equipment Directory"; break;
            case "emblem": title = "Emblem Builder"; break;
            case "draft": title = "Draft Analyzer"; break;
            case "reports": title = "Match Reports"; break;
            case "database_stats": title = "Database Stats"; break;
            case "custom_emote": title = "Custom Emote Creator"; break;
            case "recall": title = "Recall Effect FX"; break;
            case "bug_reports": title = "Bug Reports"; break;
            default: title = "KaiFX";
        }
        topBarHost.addView(buildSubTopBar(title, screen.equals("cloud")));
        View content;
        switch (screen) {
            case "cloud": content = Screens.buildCloudVault(this); break;
            case "counter": content = Screens.buildCounterAnalyzer(this); break;
            case "combos": content = Screens.buildSkillCombos(this); break;
            case "builds": content = Screens.buildBuilds(this); break;
            case "capture": content = Screens.buildCapture(this); break;
            case "adb": content = Screens.buildAdbHelper(this); break;
            case "notifications": content = Screens.buildNotifications(this); break;
            case "skins": content = ExtraScreens.buildSkinsHome(this); break;
            case "skin_options": content = ExtraScreens.buildSkinOptions(this); break;
            case "emotes": content = ExtraScreens.buildEmotes(this); break;
            case "tower": content = ExtraScreens.buildTower(this); break;
            case "equipment": content = ExtraScreens.buildEquipment(this); break;
            case "emblem": content = ExtraScreens.buildEmblem(this); break;
            case "draft": content = ExtraScreens.buildDraft(this); break;
            case "reports": content = ExtraScreens.buildReports(this); break;
            case "database_stats": content = ExtraScreens.buildDatabaseStats(this); break;
            case "custom_emote": content = ExtraScreens.buildCustomEmote(this); break;
            case "recall": content = ExtraScreens.buildEmotes(this); break;
            case "bug_reports": content = ExtraScreens.buildBugReports(this); break;
            default: content = new View(this);
        }
        contentHost.addView(content);
        Ui.animateIn(content);
    }

    private View buildGlobalTopBar(String title) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setBackgroundColor(0xC009090B);

        LinearLayout bar = Ui.row(this);
        bar.setPadding(Ui.dp(this, 20), Ui.dp(this, 10), Ui.dp(this, 20), Ui.dp(this, 10));
        wrap.addView(bar, Ui.lpMatch());

        FrameLayout logoBox = new FrameLayout(this);
        logoBox.setBackground(Ui.glass(this, 12));
        logoBox.setElevation(Ui.dp(this, 3));
        LogoView logo = new LogoView(this);
        FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(Ui.dp(this, 26), Ui.dp(this, 26));
        llp.gravity = Gravity.CENTER;
        logoBox.addView(logo, llp);
        bar.addView(logoBox, new LinearLayout.LayoutParams(Ui.dp(this, 38), Ui.dp(this, 38)));

        TextView titleTv = Ui.title(this, title, 20f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = Ui.dp(this, 10);
        bar.addView(titleTv, tlp);

        LinearLayout right = Ui.row(this);
        TextView pro = Ui.badge(this, "PRO", Ui.C_PRIMARY, false);
        pro.setPadding(Ui.dp(this, 10), Ui.dp(this, 5), Ui.dp(this, 10), Ui.dp(this, 5));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        right.addView(pro, plp);

        FrameLayout cloudBtn = new FrameLayout(this);
        cloudBtn.setBackground(Ui.glass(this, 99));
        cloudStatusIcon = Ui.icon(this, cloudIconName(), 18f, cloudIconColor());
        FrameLayout.LayoutParams cilp = new FrameLayout.LayoutParams(Ui.dp(this, 22), Ui.dp(this, 22));
        cilp.gravity = Gravity.CENTER;
        cloudBtn.addView(cloudStatusIcon, cilp);
        LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(Ui.dp(this, 38), Ui.dp(this, 38));
        cblp.leftMargin = Ui.dp(this, 8);
        cloudBtn.setOnClickListener(v -> openScreen("cloud"));
        Ui.applyPress(cloudBtn);
        right.addView(cloudBtn, cblp);
        bar.addView(right);

        View divider = new View(this);
        divider.setBackgroundColor(0x1AFFFFFF);
        wrap.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 1)));
        return wrap;
    }

    private View buildSubTopBar(String title, boolean proOnly) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setBackgroundColor(0xC009090B);
        LinearLayout bar = Ui.row(this);
        bar.setPadding(Ui.dp(this, 20), Ui.dp(this, 10), Ui.dp(this, 20), Ui.dp(this, 10));
        wrap.addView(bar, Ui.lpMatch());

        FrameLayout back = new FrameLayout(this);
        back.setBackground(Ui.glass(this, 99));
        TextView backIcon = Ui.icon(this, "arrow_back", 20f, Ui.C_TEXT);
        FrameLayout.LayoutParams bilp = new FrameLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 40));
        backIcon.setLayoutParams(bilp);
        back.addView(backIcon);
        back.setOnClickListener(v -> goBack());
        Ui.applyPress(back);
        bar.addView(back, new LinearLayout.LayoutParams(Ui.dp(this, 42), Ui.dp(this, 42)));

        TextView titleTv = Ui.title(this, title, 20f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = Ui.dp(this, 12);
        bar.addView(titleTv, tlp);
        if (!proOnly) {
            bar.addView(Ui.badge(this, "PRO", Ui.C_PRIMARY, false));
        } else {
            TextView pro = Ui.badge(this, "PRO", Ui.C_PRIMARY, false);
            bar.addView(pro);
        }
        View divider = new View(this);
        divider.setBackgroundColor(0x1AFFFFFF);
        wrap.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 1)));
        return wrap;
    }

    public String cloudIconName() {
        if (!NetworkUtil.isOnline(this)) return "cloud_off";
        if (syncing) return "cloud_sync";
        if (store.lastSync() > 0) return "cloud_done";
        return "cloud_queue";
    }
    public int cloudIconColor() {
        if (!NetworkUtil.isOnline(this)) return Ui.C_MUTED;
        if (store.lastSync() > 0) return Ui.C_SUCCESS;
        return Ui.C_WARN;
    }
    public void updateCloudIcon() {
        if (cloudStatusIcon != null) {
            cloudStatusIcon.setText(cloudIconName());
            cloudStatusIcon.setTextColor(cloudIconColor());
        }
    }

    private void buildDock(String selected) {
        FrameLayout wrap = new FrameLayout(this);
        LinearLayout dock = Ui.row(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xE818181D);
        bg.setCornerRadius(Ui.dpf(this, 999));
        bg.setStroke(Math.max(1, Ui.dp(this, 1)), 0x33FFFFFF);
        dock.setBackground(bg);
        dock.setElevation(Ui.dp(this, 12));
        dock.setPadding(Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6));
        FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.setMargins(Ui.dp(this, 20), 0, Ui.dp(this, 20), 0);
        wrap.addView(dock, dlp);

        String[] ids = {"heroes", "menu", "settings"};
        String[] icons = {"swords", "grid_view", "tune"};
        String[] labels = {"HEROES", "MENU", "SETTINGS"};
        for (int i = 0; i < 3; i++) {
            boolean sel = ids[i].equals(selected);
            LinearLayout item = Ui.row(this);
            item.setGravity(Gravity.CENTER);
            item.setPadding(Ui.dp(this, 8), Ui.dp(this, 11), Ui.dp(this, 8), Ui.dp(this, 11));
            if (sel) item.setBackground(Ui.accentBg(this, 999));
            TextView ic = Ui.icon(this, icons[i], 18f, sel ? Ui.C_GROUND : Ui.C_TEXT2);
            item.addView(ic);
            TextView lb = Ui.bodyText(this, labels[i], 11f, sel ? Ui.C_GROUND : Ui.C_TEXT2);
            lb.setTypeface(Ui.body(this), Typeface.BOLD);
            lb.setLetterSpacing(0.07f);
            LinearLayout.LayoutParams lbp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lbp.leftMargin = Ui.dp(this, 6);
            item.addView(lb, lbp);
            LinearLayout.LayoutParams itlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) itlp.leftMargin = Ui.dp(this, 4);
            final String tab = ids[i];
            item.setOnClickListener(v -> setTab(tab));
            Ui.applyPress(item);
            dock.addView(item, itlp);
        }
    }

    // ---------------- Cloud Sync ----------------
    public void syncCloud(boolean userInitiated) {
        if (syncing) return;
        syncing = true;
        lastSyncError = "";
        updateCloudIcon();
        if ("cloud".equals(currentScreen)) render();
        repo.sync((ok, msg) -> runOnUiThread(() -> {
            syncing = false;
            if (ok) {
                if (store.notificationsEnabled()) NotificationHelper.notifyVaultSynced(this, repo.patchVersion);
            } else {
                lastSyncError = msg;
            }
            updateCloudIcon();
            if ("cloud".equals(currentScreen)) render();
            if (userInitiated) {
                if (ok) showGlassDialog("cloud_done", "Cloud Vault synced!", "Patch " + repo.patchVersion + " • " + repo.all().size() + " heroes are now available offline.", "Done", null, null, null, Ui.C_SUCCESS);
                else showGlassDialog("cloud_off", "Connection Lost", "KaiFX could not reach Cloud Vault. " + (msg == null ? "" : msg) + " Your cached heroes remain available offline.", "Retry", "Close", () -> syncCloud(true), null, Ui.C_ERROR);
            }
        }));
    }

    public void cloudSyncTest() {
        syncCloud(true);
    }

    // ---------------- Dialogs ----------------
    public void showGlassDialog(String iconName, String title, String message,
                                String primaryLabel, String secondaryLabel,
                                Runnable onPrimary, Runnable onSecondary, int iconColor) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        FrameLayout rootView = new FrameLayout(this);
        rootView.setBackgroundColor(0x99000000);
        LinearLayout card = Ui.card(this, 28, 22);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.setMargins(Ui.dp(this, 24), 0, Ui.dp(this, 24), 0);
        card.setLayoutParams(clp);
        card.setMinimumWidth(Ui.dp(this, 310));
        card.setGravity(Gravity.CENTER_HORIZONTAL);

        FrameLayout iconBox = new FrameLayout(this);
        iconBox.setBackground(Ui.roundBg(this, Color.argb(34, Color.red(iconColor), Color.green(iconColor), Color.blue(iconColor)),
                18, Color.argb(90, Color.red(iconColor), Color.green(iconColor), Color.blue(iconColor)), 1));
        iconBox.addView(Ui.icon(this, iconName, 25f, iconColor), new FrameLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        card.addView(iconBox, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));

        TextView titleTv = Ui.title(this, title, 20f);
        titleTv.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(this, 14);
        card.addView(titleTv, tlp);

        TextView msgTv = Ui.bodyText(this, message, 14f, Ui.C_TEXT2);
        msgTv.setGravity(Gravity.CENTER);
        msgTv.setLineSpacing(Ui.dpf(this, 2), 1.15f);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = Ui.dp(this, 10);
        card.addView(msgTv, mlp);

        LinearLayout buttons = Ui.row(this);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(this, 20);
        buttons.setLayoutParams(blp);
        if (secondaryLabel != null) {
            TextView sec = Ui.bodyText(this, secondaryLabel, 14f, Ui.C_TEXT);
            sec.setTypeface(Ui.body(this), Typeface.BOLD);
            sec.setGravity(Gravity.CENTER);
            sec.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
            sec.setBackground(Ui.glass(this, 999));
            sec.setOnClickListener(v -> { dialog.dismiss(); if (onSecondary != null) onSecondary.run(); });
            LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (primaryLabel != null) secLp.rightMargin = Ui.dp(this, 8);
            buttons.addView(sec, secLp);
        }
        if (primaryLabel != null) {
            TextView pri = Ui.bodyText(this, primaryLabel, 14f, Ui.C_GROUND);
            pri.setTypeface(Ui.body(this), Typeface.BOLD);
            pri.setGravity(Gravity.CENTER);
            pri.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
            pri.setBackground(Ui.accentBg(this, 999));
            pri.setOnClickListener(v -> { dialog.dismiss(); if (onPrimary != null) onPrimary.run(); });
            LinearLayout.LayoutParams priLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (secondaryLabel != null) priLp.leftMargin = Ui.dp(this, 8);
            buttons.addView(pri, priLp);
        }
        card.addView(buttons);

        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = Gravity.CENTER;
        rootView.addView(card, cardLp);
        dialog.setContentView(rootView);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setDimAmount(0f);
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }
        dialog.show();
        w = dialog.getWindow();
        if (w != null) {
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        rootView.setOnClickListener(v -> dialog.dismiss());
        card.setOnClickListener(v -> {});
    }

    public void showFilterSheet() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        final String[] role = {heroRole.equals("Injected") ? "All" : heroRole};
        final boolean[] fav = {heroFavOnly};
        final boolean[] inj = {heroInjectOnly};
        final String[] sort = {heroSort};
        final String[] query = {heroQuery};

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        LinearLayout panel = Ui.card(this, 28, 18);
        int pad = Ui.dp(this, 18);
        panel.setPadding(pad, pad, pad, pad + navInset);
        scroll.addView(panel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout header = Ui.row(this);
        LinearLayout col = Ui.column(this);
        col.addView(Ui.title(this, "Search & Filter", 20f));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(this, 4);
        TextView sub = Ui.bodyText(this, repo.all().size() + " heroes available in Cloud Vault", 12f, Ui.C_TEXT2);
        col.addView(sub, slp);
        panel.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout close = new FrameLayout(this);
        close.setBackground(Ui.glass(this, 99));
        close.addView(Ui.icon(this, "close", 20f, Ui.C_TEXT), new LinearLayout.LayoutParams(Ui.dp(this, 38), Ui.dp(this, 38)));
        close.setOnClickListener(v -> dialog.dismiss());
        panel.addView(close, new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 40)));

        // Search field
        LinearLayout searchBox = Ui.row(this);
        searchBox.setBackground(Ui.glass(this, 16));
        searchBox.setPadding(Ui.dp(this, 14), Ui.dp(this, 4), Ui.dp(this, 10), Ui.dp(this, 4));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 52));
        searchLp.topMargin = Ui.dp(this, 16);
        panel.addView(searchBox, searchLp);
        searchBox.addView(Ui.icon(this, "search", 20f, Ui.C_MUTED));
        EditText search = new EditText(this);
        search.setTextSize(14f);
        search.setTextColor(Ui.C_TEXT);
        search.setHintTextColor(Ui.C_MUTED);
        search.setHint("Search hero name...");
        search.setBackground(null);
        search.setTypeface(Ui.body(this));
        search.setSingleLine(true);
        search.setText(query[0] == null ? "" : query[0]);
        search.setPadding(Ui.dp(this, 10), 0, Ui.dp(this, 8), 0);
        search.setInputType(InputType.TYPE_CLASS_TEXT);
        searchBox.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        TextView cancel = Ui.bodyText(this, "cancel", 12f, Ui.C_MUTED);
        cancel.setOnClickListener(v -> { search.setText(""); query[0] = ""; });
        searchBox.addView(cancel);

        // Role & Vault
        LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        secLp.topMargin = Ui.dp(this, 18);
        TextView sec1 = Ui.bodyText(this, "HERO ROLE & VAULT", 11f, Ui.C_MUTED);
        sec1.setTypeface(Ui.body(this), Typeface.BOLD);
        sec1.setLetterSpacing(0.07f);
        panel.addView(sec1, secLp);

        final List<TextView> roleChips = new ArrayList<>();
        LinearLayout roles = Ui.row(this);
        roles.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = Ui.dp(this, 10);
        panel.addView(hsv, hlp);
        hsv.addView(roles);
        String[] options = {"All", "Injected", "Favorites", "Assassin", "Fighter", "Mage", "Marksman", "Support", "Tank"};
        for (String opt : options) {
            TextView chip = Ui.bodyText(this, opt, 11f, Ui.C_TEXT2);
            chip.setTypeface(Ui.body(this), Typeface.BOLD);
            chip.setAllCaps(true);
            chip.setLetterSpacing(0.06f);
            chip.setPadding(Ui.dp(this, 14), Ui.dp(this, 7), Ui.dp(this, 14), Ui.dp(this, 7));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = Ui.dp(this, 7);
            roles.addView(chip, clp);
            roleChips.add(chip);
            chip.setOnClickListener(v -> {
                role[0] = (opt.equals("Injected") || opt.equals("Favorites")) ? "All" : opt;
                fav[0] = opt.equals("Favorites");
                inj[0] = opt.equals("Injected");
                for (TextView c : roleChips) {
                    boolean selected = c.getText().toString().equalsIgnoreCase(opt);
                    c.setTextColor(selected ? Ui.C_GROUND : Ui.C_TEXT2);
                    c.setBackground(selected ? Ui.accentBg(MainActivity.this, 999) : Ui.glass(MainActivity.this, 999));
                }
            });
        }
        // initialize chip styles
        String currentOpt = inj[0] ? "Injected" : fav[0] ? "Favorites" : role[0];
        for (TextView c : roleChips) {
            boolean selected = c.getText().toString().equalsIgnoreCase(currentOpt);
            c.setTextColor(selected ? Ui.C_GROUND : Ui.C_TEXT2);
            c.setBackground(selected ? Ui.accentBg(this, 999) : Ui.glass(this, 999));
        }

        // Sort
        LinearLayout.LayoutParams sec2Lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sec2Lp.topMargin = Ui.dp(this, 20);
        TextView sec2 = Ui.bodyText(this, "SORT BY", 11f, Ui.C_MUTED);
        sec2.setTypeface(Ui.body(this), Typeface.BOLD);
        sec2.setLetterSpacing(0.07f);
        panel.addView(sec2, sec2Lp);
        String[][] sorts = {{"wr", "Win Rate"}, {"pr", "Pick Rate"}, {"br", "Ban Rate"}, {"az", "A – Z Name"}};
        final List<LinearLayout> sortRows = new ArrayList<>();
        for (String[] s : sorts) {
            LinearLayout row = Ui.row(this);
            row.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
            row.setBackground(Ui.glass(this, 16));
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = Ui.dp(this, 8);
            panel.addView(row, rlp);
            TextView t = Ui.bodyText(this, s[1], 14f, Ui.C_TEXT);
            row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView chk = Ui.icon(this, sort[0].equals(s[0]) ? "check_circle" : "radio_button_unchecked", 20f,
                    sort[0].equals(s[0]) ? store.accentA() : Ui.C_MUTED);
            row.addView(chk);
            sortRows.add(row);
            final String sortId = s[0];
            final TextView check = chk;
            row.setOnClickListener(v -> {
                sort[0] = sortId;
                for (int i = 0; i < sortRows.size(); i++) {
                    TextView cc = (TextView) sortRows.get(i).getChildAt(1);
                    boolean sel = sorts[i][0].equals(sortId);
                    cc.setText(sel ? "check_circle" : "radio_button_unchecked");
                    cc.setTextColor(sel ? store.accentA() : Ui.C_MUTED);
                }
            });
        }

        TextView apply = Ui.bodyText(this, "Apply Filters", 14f, Ui.C_GROUND);
        apply.setTypeface(Ui.body(this), Typeface.BOLD);
        apply.setGravity(Gravity.CENTER);
        apply.setPadding(0, Ui.dp(this, 13), 0, Ui.dp(this, 13));
        apply.setBackground(Ui.accentBg(this, 999));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = Ui.dp(this, 20);
        panel.addView(apply, alp);
        apply.setOnClickListener(v -> {
            heroQuery = search.getText().toString();
            heroFavOnly = fav[0];
            heroInjectOnly = inj[0];
            heroRole = role[0];
            if (heroFavOnly) heroRole = "Favorites";
            else if (heroInjectOnly) heroRole = "Injected";
            heroSort = sort[0];
            dialog.dismiss();
            render();
        });

        dialog.setContentView(scroll);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM);
            w.setDimAmount(0.55f);
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
        if (w != null) w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scroll.setOnClickListener(v -> dialog.dismiss());
    }

    public void showApplyBuildDialog(Hero hero, Hero.Build build) {
        showGlassDialog("shield", "Apply Build to " + hero.name + "?",
                "Replace your current " + hero.role + " loadout with the " + build.name + " preset?",
                "Apply Build", "Cancel",
                () -> {
                    store.setAppliedBuild(hero.id, build.name);
                    showGlassDialog("check_circle", "Success", hero.name + " build set to " + build.name + " in KaiFX Vault.", "Done", null, null, null, Ui.C_SUCCESS);
                }, null, store.accentA());
    }

    public void injectHero(Hero hero) {
        if (SkinEngine.isDeployed(this, hero)) {
            SkinEngine.undeploy(this, hero);
            toast(hero.name + " removed from Injected Vault");
            render();
            return;
        }
        String skinName = SkinEngine.selectedSkin(this, hero);
        showGlassDialog("progress_activity", "Injecting " + hero.name + "…", "Preparing " + skinName + " and FX options for " + hero.name + ".", null, null, null, null, store.accentA());
        new android.os.Handler(getMainLooper()).postDelayed(() -> {
            String status = SkinEngine.deploy(this, hero, skinName);
            showGlassDialog("check_circle", "Success", hero.name + " • " + skinName + "\n" + status, "Done", null, () -> render(), null, Ui.C_SUCCESS);
        }, 700);
    }

    // ---------------- Extra Pro tools ----------------
    public void startAdbPairingService() {
        try {
            Intent i = new Intent(this, AdbPairingService.class);
            startForegroundService(i);
            showGlassDialog("adb", "ADB Pairing Service", "Background pairing helper started. Open ADB Pairing for pairing code, port discovery and wireless connect tools.", "Open ADB Tools", "Close", () -> openScreen("adb"), null, store.accentA());
        } catch (Exception e) {
            showGlassDialog("error", "ADB Pairing Service", "Unable to start the background service: " + e.getMessage(), "Close", null, null, null, Ui.C_ERROR);
        }
    }

    public void checkOtaUpdate() {
        if (!NetworkUtil.isOnline(this)) {
            showGlassDialog("cloud_off", "OTA Update Checker", "No internet connection. Cached heroes and tools remain available offline.", "Close", null, null, null, Ui.C_WARN);
            return;
        }
        syncCloud(true);
    }

    public void mergeDuplicates() {
        int removed = 0;
        java.util.List<Hero> all = repo.all();
        java.util.Set<String> seen = new java.util.LinkedHashSet<>();
        for (Hero h : all) {
            String key = h.id;
            if (!seen.add(key)) {
                if (SkinEngine.isDeployed(this, h)) { SkinEngine.undeploy(this, h); removed++; }
            }
        }
        android.content.SharedPreferences prefs = getSharedPreferences("kaifx_vault", MODE_PRIVATE);
        java.util.Set<String> injected = store.injected();
        int before = injected.size();
        java.util.Set<String> valid = new java.util.LinkedHashSet<>();
        for (String id : injected) if (repo.byId(id) != null) valid.add(id);
        store.setSetMeta("injected", valid);
        removed += (before - valid.size());
        String msg = removed == 0 ? "No duplicate profiles found. Vault is clean." : removed + " duplicate profile(s) merged and removed.";
        showGlassDialog("merge", "Merge Duplicate Profiles", msg + "\nInjected profiles: " + valid.size(), "Close", null, () -> render(), null, Ui.C_SUCCESS);
    }

    public void clearAppCache() {
        String msg = SkinEngine.clearCache(this);
        showGlassDialog("cleaning_services", "Cache Cleared", msg + "\nHero data and skin profiles are preserved.", "Close", null, null, null, Ui.C_SUCCESS);
    }

    public void toggleClassicUi() {
        boolean now = !store.flag("classic_ui", false);
        if (now) {
            store.setMeta("accent_before_classic", store.accentId());
            store.setAccentId("cyan");
        } else {
            String prev = store.meta("accent_before_classic", "cyan-violet");
            boolean ok = false;
            for (String id : VaultStore.ACCENT_IDS) if (id.equals(prev)) ok = true;
            store.setAccentId(ok ? prev : "cyan-violet");
        }
        store.setFlag("classic_ui", now);
        toast(now ? "Classic UI theme enabled" : "Glassmorphism theme restored");
        render();
    }

    public void showInfoDialog(String icon, String title, String message) {
        showGlassDialog(icon, title, message, "Close", null, null, null, store.accentA());
    }

    public void shareHero(Hero h) {
        StringBuilder sb = new StringBuilder();
        sb.append(h.name).append(" • ").append(h.role).append(" • ").append(h.tier).append(" Tier\n");
        sb.append("WR ").append(Ui.pct(h.wr)).append(" • Pick ").append(Ui.pct(h.pr)).append(" • Ban ").append(Ui.pct(h.br)).append("\n\n");
        sb.append("Core Combo: ").append(h.coreBurstCombo()).append("\n");
        if (!h.builds.isEmpty()) {
            Hero.Build b = h.builds.get(0);
            sb.append("Build: ").append(b.name).append(" (").append(Ui.pct(b.wr)).append(" WR)\n");
            for (String it : b.items) sb.append("• ").append(it).append("\n");
        }
        sb.append("\nShared from KaiFX");
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(i, "Share " + h.name));
    }

    // ---------------- Permissions / services ----------------
    public void toggleOverlay() {
        if (!store.overlayEnabled()) {
            if (!Settings.canDrawOverlays(this)) {
                toast("Allow Display over other apps to enable the Floating Assistant");
                try { startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:" + getPackageName()))); }
                catch (Exception e) { openAppSettings(); }
                return;
            }
            startForegroundService(new Intent(this, FloatingAssistantService.class));
            store.setOverlayEnabled(true);
            toast("Floating Assistant enabled");
        } else {
            stopService(new Intent(this, FloatingAssistantService.class));
            store.setOverlayEnabled(false);
            toast("Floating Assistant disabled");
        }
        if ("settings".equals(currentScreen)) render();
    }

    public void requestScreenCapture() {
        if (!NetworkUtil.isOnline(this)) { /* offline still works */ }
        MediaProjectionManager mpm = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        if (mpm == null) { toast("Screen capture unavailable"); return; }
        try { startActivityForResult(mpm.createScreenCaptureIntent(), REQ_CAPTURE); }
        catch (Exception e) {
            showGlassDialog("error", "Error", "Screen capture permission is unavailable on this device.", "OK", null, null, null, Ui.C_ERROR);
        }
    }

    public void stopScreenCapture() {
        stopService(new Intent(this, HeroScreenCaptureService.class));
        store.setDraftScanEnabled(false);
        toast("Draft scan stopped");
        if ("capture".equals(currentScreen)) render();
    }

    private Uri copyPickedMedia(Uri src) {
        try {
            String mime = getContentResolver().getType(src);
            String ext = (mime != null && mime.startsWith("audio")) ? ".audio" : ".media";
            File dir = new File(getFilesDir(), "custom_media");
            if (!dir.exists()) dir.mkdirs();
            File dst = new File(dir, "media_" + System.currentTimeMillis() + ext);
            InputStream in = getContentResolver().openInputStream(src);
            if (in == null) return src;
            FileOutputStream out = new FileOutputStream(dst);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            out.close();
            return Uri.fromFile(dst);
        } catch (Exception e) {
            return src;
        }
    }

    public void pickMedia(String mime, UriCallback cb) {
        pendingUriCallback = cb;
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType(mime);
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
            startActivityForResult(i, REQ_PICK_MEDIA);
        } catch (Exception e) {
            try {
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.setType(mime);
                startActivityForResult(Intent.createChooser(i, "Choose file"), REQ_PICK_MEDIA);
            } catch (Exception e2) {
                pendingUriCallback = null;
                toast("No file picker available");
            }
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_MEDIA) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                Uri uri = copyPickedMedia(data.getData());
                try {
                    grantUriPermission(getPackageName(), uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (Exception ignored) {}
                if (pendingUriCallback != null) pendingUriCallback.onUri(uri);
            }
            pendingUriCallback = null;
            render();
            return;
        }
        if (requestCode == REQ_CAPTURE) {
            if (resultCode == RESULT_OK && data != null) {
                Intent svc = new Intent(this, HeroScreenCaptureService.class);
                svc.putExtra("resultCode", resultCode);
                svc.putExtra("data", data);
                startForegroundService(svc);
                store.setDraftScanEnabled(true);
                toast("Draft scan started");
                if (onboardingView == null && !"capture".equals(currentScreen)) openScreen("capture");
                else if ("capture".equals(currentScreen) || "settings".equals(currentScreen)) render();
            } else {
                toast("Screen capture permission cancelled");
                if ("settings".equals(currentScreen) || "capture".equals(currentScreen)) render();
            }
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_NOTIFICATIONS) {
            boolean granted = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if ("settings".equals(currentScreen)) render();
        }
    }

    public void openAdbSettings() {
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS);
            startActivity(i);
        } catch (Exception e) {
            try { startActivity(new Intent(Settings.ACTION_SETTINGS)); } catch (Exception ignored) {}
        }
    }

    public boolean hasMlbb() {
        return mlbbPackage() != null;
    }

    public String mlbbPackage() {
        String[] pkgs = {"com.mobile.legends", "com.dfjz.moba", "com.mobile.legends.usa", "com.vng.mlbbvn",
                "com.mobile.legends.hw", "com.mobilelegends.hwag", "com.mobilelegends.mi", "com.mobile.legends.mi",
                "com.mobile.legends.samsung", "com.mobile.legends.amazon", "com.mobile.legends.tap",
                "com.mobile.legends.ft", "com.mobile.legends.beta", "com.mobile.legends.lite"};
        PackageManager pm = getPackageManager();
        for (String p : pkgs) {
            try { pm.getPackageInfo(p, 0); return p; } catch (Exception ignored) {}
        }
        return null;
    }

    public void openMlbb() {
        String p = mlbbPackage();
        if (p == null) {
            showGlassDialog("info", "MLBB not found", "Mobile Legends: Bang Bang was not detected on this device. Install MLBB from your app store, then return to KaiFX.", "OK", null, null, null, Ui.C_PRIMARY);
            return;
        }
        Intent launch = getPackageManager().getLaunchIntentForPackage(p);
        if (launch != null) startActivity(launch);
        else toast("Unable to open MLBB");
    }

    public void testNotification() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, REQ_NOTIFICATIONS);
        }
        NotificationHelper.notifyPatchAlert(this, repo.patchVersion, "Patch " + repo.patchVersion + " is live in Cloud Vault. Win rates, combos, and builds are ready.");
        toast("Notification sent");
    }

    public void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    public void openNotificationsSettings() {
        try { startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName())); }
        catch (Exception ignored) {}
    }
}
