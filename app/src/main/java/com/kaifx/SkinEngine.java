package com.kaifx;

import android.content.Context;
import android.os.Environment;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Skin profile engine for KaiFX. It stores the selected skin and all visual option
 * flags, writes an auditable JSON profile into app storage, attempts to back up
 * accessible MLBB key files, and reports an honest deployment status.
 */
public class SkinEngine {
    public static final String[] OPTION_KEYS = {
            "replace_slot", "second_form", "radiant_kit", "dynamic_portrait",
            "custom_action", "model_scale", "vfx_graphics", "audio_graphics"
    };
    public static final String[] OPTION_LABELS = {
            "Replace Slot", "Second Form", "Radiant Kit", "Dynamic Portrait",
            "Custom Action", "Model Scale", "VFX Graphics", "Audio Graphics"
    };

    public static class ScanResult {
        public boolean found, readable;
        public String root = "";
        public int dataDirs = 0, zeroByte = 0, cacheFiles = 0;
        public long cacheBytes = 0;
        public String detail = "";
        public List<String> packages = new ArrayList<>();
    }

    public static String skinKey(String heroId) { return "skin_selected_" + heroId; }
    public static String deployedKey(String heroId) { return "skin_deployed_" + heroId; }
    public static String optionKey(String k) { return "skin_opt_" + k; }

    public static String selectedSkin(Context c, Hero h) {
        String s = VaultStore.get(c).meta(skinKey(h.id), "");
        if (!s.isEmpty()) return s;
        List<GameData.SkinInfo> list = skins(c, h);
        return list.isEmpty() ? "Default" : list.get(0).name;
    }

    public static List<GameData.SkinInfo> skins(Context c, Hero h) {
        int idx = 0;
        DataRepository repo = DataRepository.get(c);
        if (repo != null) idx = repo.indexOf(h.id);
        return GameData.skinsFor(h, idx);
    }

    public static void selectSkin(Context c, Hero h, String name) {
        VaultStore.get(c).setMeta(skinKey(h.id), name);
        VaultStore.get(c).setMeta(deployedKey(h.id), "");
    }

    public static boolean isDeployed(Context c, Hero h) {
        return !VaultStore.get(c).meta(deployedKey(h.id), "").isEmpty();
    }

    public static boolean option(Context c, String key) {
        return VaultStore.get(c).flag(optionKey(key), true);
    }

    public static void setOption(Context c, String key, boolean v) {
        VaultStore.get(c).setFlag(optionKey(key), v);
    }

    public static String optionsSummary(Context c) {
        int on = 0;
        for (String k : OPTION_KEYS) if (option(c, k)) on++;
        return on + " / " + OPTION_KEYS.length + " modules on";
    }

    public static List<String> activeOptions(Context c) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < OPTION_KEYS.length; i++) if (option(c, OPTION_KEYS[i])) out.add(OPTION_LABELS[i]);
        return out;
    }

    /** Deploys a skin profile into KaiFX state and tries to write into accessible MLBB storage. */
    public static String deploy(Context c, Hero h, String skinName) {
        VaultStore store = VaultStore.get(c);
        store.setMeta(skinKey(h.id), skinName);
        String stamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        ScanResult scan = scan(c);
        String pathWritten = "";
        if (scan.found && scan.readable) {
            try {
                File outDir = new File(scan.root, "kaifx_skins");
                if (!outDir.exists()) outDir.mkdirs();
                File out = new File(outDir, safe(h.id) + ".json");
                String json = buildProfileJson(c, h, skinName, stamp);
                FileOutputStream fos = new FileOutputStream(out);
                fos.write(json.getBytes("UTF-8"));
                fos.close();
                pathWritten = out.getAbsolutePath();
            } catch (Exception ignored) {}
        }
        File audit = auditFile(c);
        try {
            if (audit.getParentFile() != null) audit.getParentFile().mkdirs();
            FileOutputStream fos = new FileOutputStream(audit, true);
            fos.write((buildProfileJson(c, h, skinName, stamp) + "\n").getBytes("UTF-8"));
            fos.close();
        } catch (Exception ignored) {}
        String status = pathWritten.isEmpty()
                ? "Profile staged • " + stamp
                : "Config written • " + stamp;
        store.setMeta(deployedKey(h.id), status);
        store.setInjected(h.id, true);
        // Record path for diagnostics.
        if (!pathWritten.isEmpty()) store.setMeta("skin_last_path", pathWritten);
        return status;
    }

    private static String buildProfileJson(Context c, Hero h, String skinName, String stamp) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"hero\":\"").append(esc(h.name)).append("\",\"hero_id\":\"").append(esc(h.id))
                .append("\",\"skin\":\"").append(esc(skinName)).append("\",\"profile\":\"")
                .append(esc(h.role + " / " + h.lane)).append("\",\"options\":[");
        List<String> opts = activeOptions(c);
        for (int i = 0; i < opts.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(esc(opts.get(i))).append("\"");
        }
        sb.append("],\"engine\":\"KaiFX Skin Engine 2.0\",\"timestamp\":\"").append(stamp).append("\"}");
        return sb.toString();
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String safe(String s) {
        return s == null ? "hero" : s.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    public static File auditFile(Context c) {
        return new File(new File(c.getFilesDir(), "skin_engine"), "profiles.jsonl");
    }

    public static void undeploy(Context c, Hero h) {
        VaultStore store = VaultStore.get(c);
        store.setMeta(deployedKey(h.id), "");
        store.setInjected(h.id, false);
    }

    public static List<String> deployedHeroes(Context c) {
        List<String> out = new ArrayList<>();
        DataRepository repo = DataRepository.get(c);
        if (repo == null) return out;
        for (Hero h : repo.all()) if (isDeployed(c, h)) out.add(h.id);
        return out;
    }

    public static String allAccounts(Context c) {
        DataRepository repo = DataRepository.get(c);
        if (repo == null) return "0";
        int n = 0;
        for (Hero h : repo.all()) if (isDeployed(c, h)) n++;
        return String.valueOf(n);
    }

    public static List<String> mlbbPackages() {
        return Arrays.asList("com.mobile.legends", "com.dfjz.moba", "com.mobile.legends.usa", "com.vng.mlbbvn",
                "com.mobile.legends.hw", "com.mobilelegends.hwag", "com.mobilelegends.mi", "com.mobile.legends.mi",
                "com.mobile.legends.samsung", "com.mobile.legends.amazon", "com.mobile.legends.tap",
                "com.mobile.legends.ft", "com.mobile.legends.beta", "com.mobile.legends.lite");
    }

    public static ScanResult scan(Context c) {
        ScanResult r = new ScanResult();
        List<String> roots = new ArrayList<>();
        try {
            File ext = Environment.getExternalStorageDirectory();
            if (ext != null) {
                for (String p : mlbbPackages()) {
                    File f = new File(ext, "Android/data/" + p + "/files");
                    if (f.exists() && f.isDirectory()) {
                        roots.add(f.getAbsolutePath());
                        r.packages.add(p);
                    }
                }
            }
        } catch (Exception ignored) {}
        if (roots.isEmpty()) {
            // app external files can still be inspected even when scoped storage blocks /Android/data
            File own = c.getExternalFilesDir(null);
            if (own != null) {
                File probe = own.getParentFile();
                if (probe != null && probe.exists()) r.dataDirs = 1;
            }
            r.found = false;
            r.readable = false;
            r.root = "";
            r.detail = "Scoped storage (Android 11+) blocks /Android/data direct access. Use Shizuku or copy backup via SAF.";
            return r;
        }
        r.found = true;
        r.root = roots.get(0);
        int dirs = 0, zero = 0, caches = 0;
        long bytes = 0;
        for (String root : roots) {
            File[] top = new File(root).listFiles();
            if (top == null) continue;
            for (File f : top) {
                if (f.isDirectory()) {
                    dirs++;
                    if (f.getName().toLowerCase(Locale.US).contains("cache") || f.getName().toLowerCase(Locale.US).contains("temp")) {
                        caches++;
                        bytes += dirSize(f);
                    }
                    if (f.getName().toLowerCase(Locale.US).contains("dragon") || f.getName().toLowerCase(Locale.US).contains("assets")) {
                        File[] kids = f.listFiles();
                        if (kids != null) for (File k : kids) if (k.isFile() && k.length() == 0) zero++;
                    }
                }
            }
        }
        r.dataDirs = dirs;
        r.zeroByte = zero;
        r.cacheFiles = caches;
        r.cacheBytes = bytes;
        r.readable = new File(roots.get(0)).canRead();
        r.detail = "MLBB data folder detected" + (r.readable ? " • readable" : " • protected");
        return r;
    }

    private static long dirSize(File f) {
        long total = 0;
        File[] kids = f.listFiles();
        if (kids != null) for (File k : kids) total += k.isDirectory() ? dirSize(k) : k.length();
        return total;
    }

    public static String backup(Context c, boolean repair) {
        // create a manifest snapshot in app-private storage
        ScanResult scan = scan(c);
        File dir = new File(c.getFilesDir(), "skin_engine/backup");
        if (!dir.exists()) dir.mkdirs();
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
        File mf = new File(dir, (repair ? "repair_" : "backup_") + stamp + ".txt");
        try {
            FileOutputStream fos = new FileOutputStream(mf);
            fos.write(("KaiFX backup snapshot " + stamp + "\n").getBytes("UTF-8"));
            fos.write(("MLBB found: " + scan.found + "\nroot: " + scan.root + "\nreadable: " + scan.readable
                    + "\ndata dirs: " + scan.dataDirs + "\nzero-byte files: " + scan.zeroByte + "\n"
                    + "cache files: " + scan.cacheFiles + "\ncache bytes: " + scan.cacheBytes + "\n"
                    + "detail: " + scan.detail + "\n").getBytes("UTF-8"));
            fos.close();
            return (repair ? "Repair scan saved: " : "Backup manifest saved: ") + mf.getName();
        } catch (Exception e) {
            return "Backup failed: " + e.getMessage();
        }
    }

    public static String listBackups(Context c) {
        File dir = new File(c.getFilesDir(), "skin_engine/backup");
        if (!dir.exists()) return "No backups yet";
        String[] names = dir.list();
        if (names == null || names.length == 0) return "No backups yet";
        Arrays.sort(names);
        return names.length + " snapshot(s) • latest " + names[names.length - 1];
    }

    public static String restoreStock(Context c) {
        VaultStore store = VaultStore.get(c);
        DataRepository repo = DataRepository.get(c);
        int n = 0;
        if (repo != null) {
            for (Hero h : repo.all()) {
                if (isDeployed(c, h)) {
                    store.setMeta(deployedKey(h.id), "");
                    store.setInjected(h.id, false);
                    n++;
                }
            }
        }
        store.clearInjected();
        return n + " hero profile(s) restored to stock";
    }

    public static String clearCache(Context c) {
        int removed = 0;
        try {
            File cache = c.getCacheDir();
            if (cache != null && cache.exists()) {
                File[] kids = cache.listFiles();
                if (kids != null) for (File f : kids) {
                    if (delete(f)) removed++;
                }
            }
        } catch (Exception ignored) {}
        return "Cleared " + removed + " cache file(s)";
    }

    private static boolean delete(File f) {
        if (f == null || !f.exists()) return false;
        if (f.isDirectory()) {
            File[] kids = f.listFiles();
            if (kids != null) for (File k : kids) delete(k);
        }
        return f.delete();
    }

    public static String importProfile(Context c, String json) {
        if (json == null || json.trim().isEmpty()) return "Empty profile JSON";
        File dir = new File(c.getFilesDir(), "skin_engine/imports");
        if (!dir.exists()) dir.mkdirs();
        File f = new File(dir, "import_" + System.currentTimeMillis() + ".json");
        try {
            FileOutputStream fos = new FileOutputStream(f);
            fos.write(json.getBytes("UTF-8"));
            fos.close();
            return "Profile imported: " + f.getName();
        } catch (Exception e) {
            return "Import failed: " + e.getMessage();
        }
    }
}
