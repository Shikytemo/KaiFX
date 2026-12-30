package com.kaifx;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DataRepository {
    private static final String TAG = "KaiFX";
    private static DataRepository instance;
    private final Context context;
    private final List<Hero> heroes = new ArrayList<>();
    private final Map<String, Hero> byId = new LinkedHashMap<>();
    private final Map<String, Hero> byName = new LinkedHashMap<>();
    public String otaUrl = "https://raw.githubusercontent.com/Shikytemo/KaiFX-OTA/main/ota.json";
    public String patchVersion = "1.9.42";
    public String remoteMessage = "";
    public boolean loaded = false;

    public interface SyncCallback {
        void onDone(boolean ok, String message);
    }

    private DataRepository(Context c) {
        context = c.getApplicationContext();
        load();
    }

    public static synchronized DataRepository get(Context c) {
        if (instance == null) instance = new DataRepository(c);
        return instance;
    }

    public synchronized void load() {
        heroes.clear(); byId.clear(); byName.clear();
        File cache = new File(context.getFilesDir(), "vault_heroes.json");
        boolean ok = false;
        if (cache.exists()) ok = parseStream(cache, false);
        if (!ok || heroes.size() < 134) {
            try {
                InputStream is = context.getAssets().open("heroes.json");
                parseStream(is, true);
            } catch (Exception e) {
                Log.e(TAG, "asset load failed", e);
            }
        }
        loaded = !heroes.isEmpty();
    }

    private boolean parseStream(File f, boolean asset) {
        try { return parseStream(new java.io.FileInputStream(f), asset); }
        catch (Exception e) { Log.e(TAG, "cache parse failed", e); return false; }
    }

    private boolean parseStream(InputStream is, boolean bundled) {
        try (InputStream in = is) {
            BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            JSONObject root = new JSONObject(sb.toString());
            JSONObject info = root.optJSONObject("APP_INFO");
            if (info != null) {
                otaUrl = info.optString("otaUrl", otaUrl);
                patchVersion = info.optString("patch", "1.9.42");
            }
            JSONArray arr = root.optJSONArray("HEROES");
            if (arr == null) return false;
            List<Hero> parsed = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                Hero h = parseHero(arr.getJSONObject(i));
                if (h != null) parsed.add(h);
            }
            if (parsed.isEmpty()) return false;
            heroes.clear(); byId.clear(); byName.clear();
            for (Hero h : parsed) {
                heroes.add(h);
                byId.put(h.id, h);
                byName.put(h.name.toLowerCase(Locale.ROOT), h);
            }
            return true;
        } catch (Exception e) {
            Log.e(TAG, "parse stream failed", e);
            return false;
        }
    }

    private Hero parseHero(JSONObject o) {
        try {
            Hero h = new Hero();
            h.id = o.optString("id", "");
            h.name = o.optString("name", "Unknown");
            h.role = o.optString("role", "Fighter");
            h.lane = o.optString("lane", "Roam");
            h.title = o.optString("title", "Hero");
            h.tier = o.optString("tier", "A");
            h.wr = o.optDouble("wr", 50.0);
            h.pr = o.optDouble("pr", 5.0);
            h.br = o.optDouble("br", 5.0);
            h.img = o.optString("img", "");
            h.offense = o.optInt("offense", 60);
            h.mobility = o.optInt("mobility", 60);
            h.difficulty = o.optInt("difficulty", 60);
            h.durability = o.optInt("durability", 60);
            h.desc = o.optString("desc", "");
            h.synergy = o.optString("synergy", "");
            JSONArray passive = o.optJSONArray("passive");
            if (passive != null && passive.length() > 0) {
                h.passiveName = passive.optString(0, "");
                if (passive.length() > 1) h.passiveDesc = passive.optString(1, "");
            }
            JSONArray skills = o.optJSONArray("skills");
            if (skills != null) for (int i = 0; i < skills.length(); i++) {
                JSONArray s = skills.optJSONArray(i);
                if (s != null && s.length() >= 3)
                    h.skills.add(new Hero.Skill(s.optString(0), s.optString(1), s.optString(2)));
            }
            JSONArray combos = o.optJSONArray("combo");
            if (combos != null) for (int i = 0; i < combos.length(); i++) {
                JSONArray s = combos.optJSONArray(i);
                if (s != null && s.length() >= 3)
                    h.combos.add(new Hero.Combo(s.optString(0), s.optString(1), s.optString(2)));
            }
            JSONArray strong = o.optJSONArray("strong");
            if (strong != null) for (int i = 0; i < strong.length(); i++) h.strong.add(strong.optString(i));
            JSONArray weak = o.optJSONArray("weak");
            if (weak != null) for (int i = 0; i < weak.length(); i++) h.weak.add(weak.optString(i));
            JSONArray builds = o.optJSONArray("builds");
            if (builds != null) for (int i = 0; i < builds.length(); i++) {
                JSONObject b = builds.optJSONObject(i);
                if (b == null) continue;
                List<String> items = new ArrayList<>();
                JSONArray ia = b.optJSONArray("items");
                if (ia != null) for (int j = 0; j < ia.length(); j++) items.add(ia.optString(j));
                h.builds.add(new Hero.Build(b.optString("name", "Build"), b.optDouble("wr", 55.0),
                        b.optString("emblem", ""), items));
            }
            JSONArray skins = o.optJSONArray("skins");
            if (skins != null) for (int i = 0; i < skins.length(); i++) {
                JSONArray s = skins.optJSONArray(i);
                if (s != null && s.length() >= 3)
                    h.skins.add(new Hero.Skin(s.optString(0), s.optString(1), s.optInt(2)));
            }
            return h;
        } catch (Exception e) {
            return null;
        }
    }

    public List<Hero> all() { return Collections.unmodifiableList(heroes); }
    public Hero byId(String id) { return byId.get(id); }
    public int indexOf(String id) {
        for (int i = 0; i < heroes.size(); i++) if (heroes.get(i).id.equals(id)) return i;
        return 0;
    }
    public Hero byName(String name) {
        if (name == null) return null;
        Hero h = byName.get(name.toLowerCase(Locale.ROOT));
        if (h != null) return h;
        near = name.toLowerCase(Locale.ROOT);
        for (Hero x : heroes) if (x.name.toLowerCase(Locale.ROOT).startsWith(near)) return x;
        return null;
    }
    private String near;

    public List<Hero> filter(String query, String roleVault, boolean favoritesOnly, boolean injectedOnly,
                             String sort, VaultStore store) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Hero> out = new ArrayList<>();
        for (Hero h : heroes) {
            if (q.length() > 0 && !h.name.toLowerCase(Locale.ROOT).contains(q)
                    && !h.role.toLowerCase(Locale.ROOT).contains(q)
                    && !h.lane.toLowerCase(Locale.ROOT).contains(q)) continue;
            if (favoritesOnly && !store.isFavorite(h.id)) continue;
            if (injectedOnly && !store.isInjected(h.id)) continue;
            if (roleVault != null && !roleVault.equals("All") && !roleVault.equals("Favorites")
                    && !roleVault.equals("Injected") && !roleVault.equalsIgnoreCase(h.role)) continue;
            out.add(h);
        }
        if ("az".equals(sort)) out.sort((a, b) -> a.name.compareToIgnoreCase(b.name));
        else if ("pr".equals(sort)) out.sort((a, b) -> Double.compare(b.pr, a.pr));
        else if ("br".equals(sort)) out.sort((a, b) -> Double.compare(b.br, a.br));
        else out.sort((a, b) -> Double.compare(b.wr, a.wr));
        return out;
    }

    public List<Hero> countersFor(String heroName) {
        List<Hero> out = new ArrayList<>();
        if (heroName == null) return out;
        String key = heroName.toLowerCase(Locale.ROOT);
        for (Hero h : heroes) {
            boolean hit = false;
            for (String s : h.strong) if (s.equalsIgnoreCase(key)) { hit = true; break; }
            if (hit) out.add(h);
        }
        if (out.size() > 8) out = new ArrayList<>(out.subList(0, 8));
        return out;
    }

    public String detectHeroes(String text) {
        if (text == null) return "";
        String lower = text.toLowerCase(Locale.ROOT);
        List<String> hits = new ArrayList<>();
        for (Hero h : heroes) {
            if (h.name.length() >= 3 && lower.contains(h.name.toLowerCase(Locale.ROOT))) {
                hits.add(h.name);
                if (hits.size() >= 5) break;
            }
        }
        if (hits.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (String s : hits) { if (sb.length() > 0) sb.append(", "); sb.append(s); }
        return sb.toString();
    }

    public void sync(SyncCallback cb) {
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                if (!NetworkUtil.isOnline(context)) { cb.onDone(false, "Offline"); return; }
                URL url = new URL(otaUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty("Accept", "application/json");
                int code = conn.getResponseCode();
                if (code != 200) {
                    cb.onDone(false, code == 404 ? "Vault endpoint not published yet" : "Unable to reach Cloud Vault");
                    return;
                }
                String body = readAll(conn.getInputStream());
                JSONObject root = new JSONObject(body);
                patchVersion = root.optString("version", root.optString("patch", patchVersion));
                remoteMessage = root.optString("message", "");
                String heroesUrl = root.optString("heroesUrl", "");
                boolean updated = false;
                if (heroesUrl.startsWith("https://")) {
                    HttpURLConnection hc = (HttpURLConnection) new URL(heroesUrl).openConnection();
                    hc.setConnectTimeout(8000); hc.setReadTimeout(10000);
                    if (hc.getResponseCode() == 200) {
                        String hb = readAll(hc.getInputStream());
                        JSONObject hroot = new JSONObject(hb);
                        if (hroot.has("HEROES")) {
                            File cache = new File(context.getFilesDir(), "vault_heroes.json");
                            try (FileOutputStream fos = new FileOutputStream(cache)) {
                                fos.write(hb.getBytes(StandardCharsets.UTF_8));
                            }
                            parseStream(new java.io.ByteArrayInputStream(hb.getBytes(StandardCharsets.UTF_8)), false);
                            updated = true;
                        }
                    }
                }
                VaultStore.get(context).setLastSync(System.currentTimeMillis());
                VaultStore.get(context).setLastPatch(patchVersion);
                cb.onDone(true, patchVersion + " synced" + (updated ? "" : " • metadata"));
            } catch (Exception e) {
                Log.e(TAG, "sync failed", e);
                cb.onDone(false, "Unable to reach Cloud Vault");
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private static String readAll(InputStream in) throws Exception {
        try (InputStream i = in) {
            BufferedReader br = new BufferedReader(new InputStreamReader(i, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
            return sb.toString();
        }
    }
}
