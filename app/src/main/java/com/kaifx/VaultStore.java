package com.kaifx;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

public class VaultStore {
    private static VaultStore instance;
    private final SharedPreferences p;

    public static final String[] ACCENT_IDS = {"cyan-violet", "cyan", "violet", "teal", "blue"};
    public static final String[] ACCENT_NAMES = {"Cyan-Violet", "Cyan", "Violet", "Teal", "Blue"};
    public static final int[][] ACCENT_COLORS = {
            {0xFF22D3EE, 0xFFA78BFA},
            {0xFF22D3EE, 0xFF0EA5E9},
            {0xFFA78BFA, 0xFFC084FC},
            {0xFF2DD4BF, 0xFF14B8A6},
            {0xFF60A5FA, 0xFF3B82F6}
    };

    private VaultStore(Context c) {
        p = c.getSharedPreferences("kaifx_vault", Context.MODE_PRIVATE);
        if (!p.getBoolean("seeded", false)) {
            p.edit()
                    .putString("favorites", "|ling|kagura|granger|")
                    .putString("injected", "|wanwan|johnson|")
                    .putBoolean("seeded", true)
                    .apply();
        }
    }

    public static synchronized VaultStore get(Context c) {
        if (instance == null) instance = new VaultStore(c.getApplicationContext());
        return instance;
    }

    private Set<String> readSet(String key) {
        String raw = p.getString(key, "");
        Set<String> out = new LinkedHashSet<>();
        if (raw == null) return out;
        for (String s : raw.split("\\|")) if (!s.trim().isEmpty()) out.add(s.trim());
        return out;
    }

    private void writeSet(String key, Set<String> set) {
        StringBuilder sb = new StringBuilder("|");
        for (String s : set) sb.append(s).append('|');
        p.edit().putString(key, sb.toString()).apply();
    }

    public boolean isFavorite(String id) { return readSet("favorites").contains(id); }
    public boolean toggleFavorite(String id) {
        Set<String> s = readSet("favorites");
        boolean now;
        if (s.contains(id)) { s.remove(id); now = false; } else { s.add(id); now = true; }
        writeSet("favorites", s);
        return now;
    }

    public boolean isInjected(String id) { return readSet("injected").contains(id); }
    public boolean toggleInjected(String id) {
        Set<String> s = readSet("injected");
        boolean now;
        if (s.contains(id)) { s.remove(id); now = false; } else { s.add(id); now = true; }
        writeSet("injected", s);
        return now;
    }
    public void setInjected(String id, boolean on) {
        Set<String> s = readSet("injected");
        if (on) s.add(id); else s.remove(id);
        writeSet("injected", s);
    }
    public Set<String> favorites() { return readSet("favorites"); }
    public Set<String> injected() { return readSet("injected"); }
    public void clearInjected() { writeSet("injected", new LinkedHashSet<>()); }

    public int favoriteCount() { return readSet("favorites").size(); }
    public int injectedCount() { return readSet("injected").size(); }

    public String accentId() { return p.getString("accent", "cyan-violet"); }

    public int accentIndex() {
        String id = accentId();
        for (int i = 0; i < ACCENT_IDS.length; i++) if (ACCENT_IDS[i].equals(id)) return i;
        return 0;
    }
    public void setAccentId(String id) { p.edit().putString("accent", id).apply(); }
    public int accentA() { return ACCENT_COLORS[accentIndex()][0]; }
    public int accentB() { return ACCENT_COLORS[accentIndex()][1]; }
    public String accentName() { return ACCENT_NAMES[accentIndex()]; }

    public boolean overlayEnabled() { return p.getBoolean("overlay_enabled", false); }
    public void setOverlayEnabled(boolean v) { p.edit().putBoolean("overlay_enabled", v).apply(); }
    public int overlayOpacity() { return p.getInt("overlay_opacity", 85); }
    public void setOverlayOpacity(int v) { p.edit().putInt("overlay_opacity", Math.max(30, Math.min(100, v))).apply(); }
    public boolean draftScanEnabled() { return p.getBoolean("draft_scan", false); }
    public void setDraftScanEnabled(boolean v) { p.edit().putBoolean("draft_scan", v).apply(); }
    public boolean notificationsEnabled() { return p.getBoolean("notifications", true); }
    public void setNotificationsEnabled(boolean v) { p.edit().putBoolean("notifications", v).apply(); }
    public boolean onboardingDone() { return p.getBoolean("onboarding_done", false); }
    public void setOnboardingDone(boolean v) { p.edit().putBoolean("onboarding_done", v).apply(); }
    public long lastSync() { return p.getLong("last_sync", 0L); }
    public void setLastSync(long t) { p.edit().putLong("last_sync", t).apply(); }
    public String lastPatch() { return p.getString("last_patch", "1.9.42"); }
    public void setLastPatch(String s) { p.edit().putString("last_patch", s).apply(); }
    public String appliedBuild(String heroId) { return p.getString("build_" + heroId, ""); }
    public void setAppliedBuild(String heroId, String build) { p.edit().putString("build_" + heroId, build).apply(); }
    public String meta(String key, String def) { return p.getString(key, def); }
    public void setMeta(String key, String value) { p.edit().putString(key, value).apply(); }
    public boolean flag(String key, boolean def) { return p.getBoolean(key, def); }
    public void setFlag(String key, boolean value) { p.edit().putBoolean(key, value).apply(); }
    public void setSetMeta(String key, Set<String> set) { writeSet(key, set); }
    public Set<String> setMeta(String key) { return readSet(key); }
    public boolean toggleMeta(String key, String value) {
        Set<String> s = readSet(key);
        boolean now;
        if (s.contains(value)) { s.remove(value); now = false; } else { s.add(value); now = true; }
        writeSet(key, s);
        return now;
    }
    public boolean hasMeta(String key, String value) { return readSet(key).contains(value); }
    public String lastDetectedPicks() { return p.getString("last_picks", ""); }
    public void setLastDetectedPicks(String s) { p.edit().putString("last_picks", s).apply(); }

    public String lastSyncLabel() {
        long t = lastSync();
        if (t == 0) return "Not synced yet";
        long mins = Math.max(0, (System.currentTimeMillis() - t) / 60000L);
        if (mins < 1) return "Last synced just now";
        if (mins < 60) return "Last synced " + mins + " mins ago";
        long hrs = mins / 60;
        if (hrs < 24) return "Last synced " + hrs + "h ago";
        return "Last synced " + (hrs / 24) + "d ago";
    }
}
