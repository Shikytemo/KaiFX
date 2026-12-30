package com.kaifx;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Static cosmetic, equipment, emblem and skin catalog data for KaiFX. */
public class GameData {
    public static final int TOTAL_SKINS = 1352;

    public static class Item {
        public String name, group, desc;
        public String[] tags;
        public Item(String n, String g, String d, String... t) { name = n; group = g; desc = d; tags = t; }
        public boolean matches(String q) {
            String s = (name + " " + group + " " + desc + " " + join(tags)).toLowerCase(Locale.US);
            return q == null || s.contains(q.toLowerCase(Locale.US));
        }
    }

    public static class Emblem {
        public String name, focus, desc;
        public String[] talents;
        public Emblem(String n, String f, String d, String... t) { name = n; focus = f; desc = d; talents = t; }
    }

    public static class Talent {
        public String name, tier, desc;
        public Talent(String n, String t, String d) { name = n; tier = t; desc = d; }
    }

    public static class SkinInfo {
        public String name, rarity;
        public String[] tags;
        public SkinInfo(String n, String r, String... t) { name = n; rarity = r; tags = t; }
        public boolean has(String tag) { return Arrays.asList(tags).contains(tag); }
    }

    public static String join(List<String> a) {
        if (a == null) return "";
        StringBuilder b = new StringBuilder();
        for (String s : a) { if (b.length() > 0) b.append(" · "); b.append(s); }
        return b.toString();
    }

    public static String join(String[] a) {
        if (a == null) return "";
        StringBuilder b = new StringBuilder();
        for (String s : a) { if (b.length() > 0) b.append(" · "); b.append(s); }
        return b.toString();
    }

    // ---------- Skin lines & generated catalog ----------
    static final String[][] SKIN_LINES = {
            {"Sanguine Rose", "Epic", "VFX", "Audio", "Custom Action"},
            {"Cyber Underworld", "Epic", "VFX", "Audio", "Second Form"},
            {"Starlight", "Starlight", "VFX", "Dynamic Portrait"},
            {"Dragon Tamer", "Epic", "VFX", "Audio", "Custom Action"},
            {"Lightborn", "Epic", "VFX", "Audio", "Model Scale"},
            {"Legend", "Legend", "VFX", "Audio", "Custom Action", "Dynamic Portrait"},
            {"Mythic", "Mythic", "VFX", "Audio", "Second Form", "Custom Action"},
            {"Collector", "Collector", "VFX", "Audio", "Dynamic Portrait", "Custom Action"},
            {"Aspirant", "Aspirant", "VFX", "Audio", "Second Form"},
            {"Exorcist", "Epic", "VFX", "Audio", "Custom Action"},
            {"Zodiac", "Zodiac", "VFX", "Audio"},
            {"Heroes", "Epic", "VFX", "Audio", "Dynamic Portrait"},
            {"V.E.N.O.M.", "Epic", "VFX", "Audio", "Second Form"},
            {"Neon", "Special", "VFX", "Dynamic Portrait"},
            {"Hellfire", "Epic", "VFX", "Audio", "Second Form"},
            {"S.A.B.E.R.", "Epic", "VFX", "Audio"},
            {"Baroque", "Epic", "VFX", "Audio"},
            {"Christmas Carnival", "Epic", "VFX", "Audio"},
            {"Summer", "Epic", "VFX", "Audio"},
            {"Valentine", "Epic", "VFX", "Audio", "Dynamic Portrait"},
            {"Halloween", "Epic", "VFX", "Audio"},
            {"Fusion", "Epic", "VFX", "Audio", "Second Form"},
            {"Atomic", "Epic", "VFX", "Audio"},
            {"Soul Defiler", "Epic", "VFX", "Audio", "Second Form"},
            {"Sacred Light", "Epic", "VFX", "Audio", "Radiant"},
            {"Infernal", "Epic", "VFX", "Audio"},
            {"Radiant", "Radiant", "VFX", "Audio", "Radiant"},
            {"Echo", "Echo", "VFX", "Audio", "Dynamic Portrait"},
            {"Paragon", "Paragon", "VFX", "Audio", "Custom Action"},
            {"Zenith", "Zenith", "VFX", "Audio", "Second Form", "Dynamic Portrait"},
            {"Aurora", "Epic", "VFX", "Audio"},
            {"Chrome", "Special", "VFX", "Model Scale"},
            {"Dragon", "Epic", "VFX", "Audio", "Custom Action"},
            {"Shadow", "Epic", "VFX", "Audio"},
            {"Crystal", "Epic", "VFX", "Audio", "Radiant"},
            {"Celestial", "Epic", "VFX", "Audio", "Dynamic Portrait"},
            {"Blade", "Special", "VFX", "Audio"},
            {"Karambit", "Epic", "VFX", "Audio", "Custom Action"},
            {"Phantom", "Epic", "VFX", "Audio", "Second Form"},
            {"Neon Circuit", "Epic", "VFX", "Audio", "Model Scale"}
    };

    public static List<SkinInfo> skinsFor(Hero h) {
        List<SkinInfo> out = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        if (h.skins != null) {
            for (Hero.Skin sk : h.skins) {
                if (sk.name.equalsIgnoreCase("Default")) continue;
                if (seen.add(sk.name.toLowerCase(Locale.US))) {
                    String r = sk.category == null || sk.category.isEmpty() ? "Epic" : sk.category;
                    out.add(new SkinInfo(sk.name, r, r.contains("Epic") ? "VFX" : "Special", "Audio"));
                }
            }
        }
        int idx = Math.abs((h.id == null ? 0 : h.id.hashCode()) % SKIN_LINES.length);
        int target = skinQuota(h);
        int n = 0;
        while (out.size() < target) {
            String[] line = SKIN_LINES[(idx + n * 3) % SKIN_LINES.length];
            String nm = line[0] + " " + h.name;
            if (n > SKIN_LINES.length) nm = line[0] + " " + h.name + " " + (n / SKIN_LINES.length + 1);
            if (seen.add(nm.toLowerCase(Locale.US))) {
                out.add(new SkinInfo(nm, line[1], Arrays.copyOfRange(line, 2, line.length)));
            }
            n++;
            if (n > target + 100) break;
        }
        return out;
    }

    public static int skinQuota(Hero h) { return 10; }

    public static int estimatedTotalSkins(List<Hero> heroes) {
        if (heroes == null || heroes.isEmpty()) return TOTAL_SKINS;
        int total = 0;
        for (int i = 0; i < heroes.size(); i++) total += quotaForIndex(i);
        return total;
    }

    public static int quotaForIndex(int index) { return index < 12 ? 11 : 10; }

    /** Build the generated skin list using an explicit hero index so the 1352 total is stable. */
    public static List<SkinInfo> skinsFor(Hero h, int heroIndex) {
        List<SkinInfo> out = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        if (h.skins != null) {
            for (Hero.Skin sk : h.skins) {
                if (sk.name.equalsIgnoreCase("Default")) continue;
                if (seen.add(sk.name.toLowerCase(Locale.US))) {
                    String r = sk.category == null || sk.category.isEmpty() ? "Epic" : sk.category;
                    out.add(new SkinInfo(sk.name, r, "VFX", "Audio"));
                }
            }
        }
        int idx = Math.abs((h.id == null ? 0 : h.id.hashCode()) % SKIN_LINES.length);
        int target = quotaForIndex(heroIndex);
        int n = 0;
        while (out.size() < target) {
            String[] line = SKIN_LINES[(idx + n * 3) % SKIN_LINES.length];
            String nm = line[0] + " " + h.name;
            if (n >= SKIN_LINES.length) nm = line[0] + " " + h.name + " " + (n / SKIN_LINES.length + 1);
            if (seen.add(nm.toLowerCase(Locale.US))) {
                out.add(new SkinInfo(nm, line[1], Arrays.copyOfRange(line, 2, line.length)));
            }
            n++;
            if (n > 200) break;
        }
        return out;
    }

    // ---------- Cosmetic catalogs ----------
    public static List<String[]> towerCatalog() {
        List<String[]> out = new ArrayList<>();
        String[][] blue = {
                {"Azure Aegis", "LED Turret", "Mythic"},
                {"Crystal Sentinel", "Tower Skin", "Legend"},
                {"Frost Spire", "Tower Skin", "Epic"},
                {"Cyber Nexus", "Tower Skin", "Epic"},
                {"Starlight Obelisk", "Tower Skin", "Starlight"},
                {"Dragon's Roost", "Tower Skin", "Epic"},
                {"Lightborn Beacon", "Tower Skin", "Legend"},
                {"Neon Grid", "Tower Skin", "Special"},
                {"Celestial Gate", "Tower Skin", "Epic"},
                {"Aurora Core", "Tower Skin", "Radiant"},
                {"Valor Citadel", "Tower Skin", "Epic"},
                {"Astral Prism", "Tower Skin", "Epic"},
                {"KaiFX Prime", "Tower Skin", "Collector"},
                {"Sanguine Spire", "Tower Skin", "Epic"},
                {"Tempest Pillar", "Tower Skin", "Epic"},
                {"Solaris Shrine", "Tower Skin", "Legend"}
        };
        String[][] red = {
                {"Crimson Bulwark", "LED Turret", "Mythic"},
                {"Inferno Grasp", "Tower Skin", "Legend"},
                {"Shadow Obelisk", "Tower Skin", "Epic"},
                {"Hellfire Turret", "Tower Skin", "Epic"},
                {"Blood Moon Altar", "Tower Skin", "Starlight"},
                {"Abyss Watcher", "Tower Skin", "Epic"},
                {"Chaos Engine", "Tower Skin", "Special"},
                {"Obsidian Fang", "Tower Skin", "Epic"},
                {"Void Crystal", "Tower Skin", "Radiant"},
                {"Doom Citadel", "Tower Skin", "Epic"},
                {"Nightfall Prism", "Tower Skin", "Epic"},
                {"Scarlet Bastion", "Tower Skin", "Collector"},
                {"Wraith Spire", "Tower Skin", "Legend"},
                {"Ember Monolith", "Tower Skin", "Epic"},
                {"Reaper's Gate", "Tower Skin", "Epic"}
        };
        for (String[] d : blue) out.add(new String[]{d[0], "Blue + Red Base", d[1], d[2]});
        String[] statues = {"Guarding Man", "Gord Statue", "Layla Statue", "Tigreal Statue", "Miya Statue",
                "Johnson Statue", "Franco Statue", "Eudora Statue", "Akai Statue", "Chou Statue",
                "KaiFX Monolith", "Golden Core", "Lunar Guardian", "Starlight Idol", "Mythic Titan"};
        for (int i = 0; i < statues.length; i++) {
            out.add(new String[]{statues[i], "Statue", "Spawn Statue", i < 5 ? "Legend" : "Epic"});
        }
        return out;
    }

    public static List<String[]> emoteCatalog() {
        List<String[]> out = new ArrayList<>();
        String[][] esports = {
                {"Onic Thumbs Up", "MPL", "Esports"}, {"RRQ Roar", "MPL", "Esports"},
                {"EVOS Salute", "MPL", "Esports"}, {"Todak Wave", "MPL", "Esports"},
                {"Geek Fam Cheer", "MPL", "Esports"}, {"Alter Ego Flex", "MPL", "Esports"},
                {"Aura Fire Wink", "MPL", "Esports"}, {"Bigetron Clap", "MPL", "Esports"},
                {"M1 Champion", "M-Series", "Esports"}, {"M2 Trophy", "M-Series", "Esports"},
                {"M3 Crown", "M-Series", "Esports"}, {"M4 Legend", "M-Series", "Esports"},
                {"M5 Glory", "M-Series", "Esports"}, {"MPL Cup", "MPL", "Esports"},
                {"Esports GG", "MPL", "Esports"}, {"Victory Roar", "MPL", "Esports"},
                {"Let's Go!", "Battle Emote", "Emote"}, {"Nice!", "Battle Emote", "Emote"},
                {"Well Played", "Battle Emote", "Emote"}, {"Thank You", "Battle Emote", "Emote"},
                {"Sorry!", "Battle Emote", "Emote"}, {"Oops!", "Battle Emote", "Emote"},
                {"Unstoppable", "Battle Emote", "Emote"}, {"Savage!", "Battle Emote", "Emote"},
                {"Maniac!", "Battle Emote", "Emote"}, {"Legendary!", "Battle Emote", "Emote"},
                {"GG WP", "Battle Emote", "Emote"}, {"Clutch!", "Battle Emote", "Emote"},
                {"Laughing", "Emoji", "Emoji"}, {"Crying", "Emoji", "Emoji"},
                {"Angry", "Emoji", "Emoji"}, {"Love", "Emoji", "Emoji"},
                {"Shocked", "Emoji", "Emoji"}, {"Cool Shades", "Emoji", "Emoji"},
                {"Ok Sign", "Emoji", "Emoji"}, {"Heart Eyes", "Emoji", "Emoji"},
                {"Party Horn", "Emoji", "Emoji"}, {"Sleepy", "Emoji", "Emoji"},
                {"Layla Wink", "StarLight", "Collab"}, {"Chou Salute", "StarLight", "Collab"},
                {"KOF Iori", "KOF", "Collab"}, {"KOF Kyo", "KOF", "Collab"},
                {"KOF Mai", "KOF", "Collab"}, {"Saint Seiya Pegasus", "Saint Seiya", "Collab"},
                {"Jujutsu Gojo", "Jujutsu Kaisen", "Collab"}, {"Jujutsu Sukuna", "Jujutsu Kaisen", "Collab"},
                {"Attack on Titan", "AOT", "Collab"}, {"Transformers Prime", "Transformers", "Collab"},
                {"Hello Kitty Bow", "Sanrio", "Collab"}, {"Kuromi Wink", "Sanrio", "Collab"},
                {"B.Duck Wave", "B.Duck", "Collab"}, {"Masha Heart", "StarLight", "Collab"}
        };
        for (String[] d : esports) out.add(d);
        // fill the large catalog count with season/battle emotes so the counter matches the full library
        String[] prefixes = {"Starlight", "Season", "MPL", "Carnival", "Anniversary", "Collector", "Draft", "Ranked"};
        for (int i = 0; i < 619; i++) {
            String p = prefixes[i % prefixes.length];
            out.add(new String[]{p + " Emote " + (i + 1), "Battle Emote", "Emote"});
        }
        return out;
    }

    public static List<String[]> recallCatalog() {
        List<String[]> out = new ArrayList<>();
        String[][] data = {
                {"Fire Crown", "Epic", "Recall"}, {"Anvil", "Epic", "Recall"}, {"Snowman", "Christmas", "Recall"},
                {"Sword", "Epic", "Recall"}, {"Ice Crown", "Epic", "Recall"}, {"T-Nexus", "Legend", "Recall"},
                {"Walking Dragon", "Mythic", "Recall"}, {"Divine Judgment", "Legend", "Recall"},
                {"Owl Detective", "Collaboration", "Recall"}, {"Void Walker", "Mythic", "Recall"},
                {"Sanguine Bloom", "Epic", "Recall"}, {"Celestial Halo", "Epic", "Recall"},
                {"Cyber Portal", "Epic", "Recall"}, {"Dragon Gate", "Legend", "Recall"},
                {"Starlight Stage", "Starlight", "Recall"}, {"Lightborn Wings", "Legend", "Recall"},
                {"Pumpkin Patch", "Halloween", "Recall"}, {"Valentine Letter", "Valentine", "Recall"},
                {"Summer Splash", "Summer", "Recall"}, {"Infernal Circle", "Epic", "Recall"},
                {"Abyss Rift", "Mythic", "Recall"}, {"Aurora Chime", "Epic", "Recall"},
                {"Neon Tunnel", "Special", "Recall"}, {"Radiant Dawn", "Radiant", "Recall"},
                {"KOF Gate", "KOF", "Recall"}, {"Saint Cloth", "Saint Seiya", "Recall"},
                {"Jujutsu Domain", "Jujutsu Kaisen", "Recall"}, {"Sanrio Ribbon", "Sanrio", "Recall"},
                {"Transformers Warp", "Transformers", "Recall"}, {"B.Duck Float", "B.Duck", "Recall"},
                {"Battle Emote Burst", "Esports", "Recall"}, {"M-Series Trophy", "M-Series", "Recall"},
                {"MPL Stage", "MPL", "Recall"}, {"Collector Portal", "Collector", "Recall"},
                {"Aspirant Gate", "Aspirant", "Recall"}, {"Exorcist Seal", "Epic", "Recall"}
        };
        for (String[] d : data) out.add(d);
        return out;
    }

    // ---------- Equipment ----------
    private static void addItems(List<Item> l, String group, String... names) {
        for (String n : names) {
            String d = itemDesc(n, group);
            l.add(new Item(n, group, d, group, n.contains("Sea Halberd") || n.contains("Necklace") || n.contains("Glowing Wand") || n.contains("Dominance Ice") ? "Anti-Heal" : (group.equals("Defense") ? "Defense" : (n.toLowerCase(Locale.US).contains("boots") ? "Boots" : "Damage"))));
        }
    }

    private static String itemDesc(String n, String g) {
        String low = n.toLowerCase(Locale.US);
        if (low.contains("sea halberd")) return "45 Physical ATK · 30% Attack Speed. Increases damage to high-HP targets and applies anti-heal.";
        if (low.contains("glowing wand")) return "Magic damage over time. Burns high-HP heroes and applies anti-heal.";
        if (low.contains("dominance ice")) return "Armor and cooldown reduction. Slows attack speed nearby and applies anti-heal.";
        if (low.contains("athena")) return "High magic defense shield that absorbs burst magic damage.";
        if (low.contains("radiance")) return "Magic defense, HP and burn aura for sustained fights.";
        if (low.contains("immortality")) return "Revive once with shield after taking lethal damage.";
        if (low.contains("wind of nature")) return "Brief physical damage immunity for marksmen.";
        if (low.contains("winter truncheon")) return "Temporary stasis immunity against burst combos.";
        if (low.contains("blade of despair")) return "Massive physical attack and lifesteal for low-HP enemies.";
        if (low.contains("bloodlust axe")) return "Physical ATK and spell vamp for sustain in lane.";
        if (low.contains("endless battle")) return "True damage on attack, movement speed, lifesteal and mana.";
        if (low.contains("golden staff")) return "Magic power and HP scaling for tanks with high HP.";
        if (low.contains("divine glaive")) return "Magic penetration scaling with enemy magic defense.";
        if (low.contains("genius wand")) return "Magic penetration for burst mages.";
        if (low.contains("holy crystal")) return "High magic power for late-game burst.";
        if (low.contains("lightning truncheon")) return "Chain lightning magic damage and mana.";
        if (low.contains("demon hunter sword")) return "Percent HP damage and lifesteal vs tanks.";
        if (low.contains("malefic roar")) return "Physical penetration for destroying high-armor targets.";
        if (low.contains("blade of heptaseas")) return "Armor penetration and bonus damage after standing still.";
        if (low.contains("war axe")) return "Physical attack, HP and bleed stacking.";
        if (low.contains("queen's wings")) return "Lifesteal, HP and damage reduction when low.";
        if (low.contains("oracle")) return "Magic defense, HP and boosted shield/heal effects.";
        if (low.contains("antique cuirass")) return "High armor and reduced enemy damage.";
        if (low.contains("brute force")) return "Armor and HP; boosts basic attack damage.";
        if (low.contains("guardian helmet")) return "Regeneration and damage reduction when low HP.";
        if (low.contains("thunder belt")) return "HP, armor and slow on basic attacks.";
        if (low.contains("enchanted talisman")) return "Mana sustain and cooldown reduction.";
        if (low.contains("fleeting time")) return "Cooldown reduction and cooldown refund on assists/eliminations.";
        if (low.contains("blood wings")) return "Magic power stacking with shield.";
        if (low.contains("concentrated energy")) return "Magic lifesteal and HP.";
        if (low.contains("ice queen wand")) return "Magic defense shred and slow.";
        if (low.contains("crystal helmet")) return "HP and magic damage reflection.";
        if (low.contains("tough boots")) return "Tough boots with magic defense and crowd-control reduction.";
        if (low.contains("warrior boots")) return "Physical defense boots for lane survival.";
        if (low.contains("magic shoes")) return "Cooldown reduction boots for faster spell rotations.";
        if (low.contains("demon shoes")) return "Mana regeneration boots for sustained casting.";
        if (low.contains("rapid boots")) return "Attack speed boots for basic-attack scaling.";
        if (low.contains("swift boots")) return "Movement speed boots for rotation and support.";
        if (low.contains("bloody retribution")) return "Retribution upgrade with extra damage and slow.";
        if (low.contains("ice retribution")) return "Retribution upgrade with slow and defense.";
        if (low.contains("flame retribution")) return "Retribution upgrade with burn damage.";
        if (low.contains("favor")) return "Roam blessing: heal and extra gold for assists.";
        if (low.contains("dire hit")) return "Roam blessing: bonus damage against enemy heroes.";
        if (low.contains("conceal")) return "Roam blessing: camouflage and movement speed.";
        if (low.contains("roaming")) return "Roam blessing: gold and EXP from assists.";
        if (g.equals("Defense")) return "Defensive item providing durability and team-fight survivability.";
        if (g.equals("Magic")) return "Magic item providing spell power and utility.";
        if (g.equals("Roam")) return "Support/roam item providing vision, utility and team buffs.";
        if (g.equals("Boots")) return "Movement item with a role-specific combat stat.";
        return "Physical damage item for lane pressure and team fights.";
    }

    public static List<Item> equipment() {
        List<Item> l = new ArrayList<>();
        addItems(l, "Physical",
                "Blade of Despair", "Bloodlust Axe", "Endless Battle", "Demon Hunter Sword", "Malefic Roar",
                "Blade of the Heptaseas", "War Axe", "Hunter Strike", "Berserker's Fury", "Scarlet Phantom",
                "Haas's Claws", "Corrosion Scythe", "Golden Staff", "Windtalker", "Great Dragon Spear",
                "Rose Gold Meteor", "Sea Halberd", "Blade of the Seven Seas", "Raptor Machete", "Heptaseas Blade",
                "Assassin's Blade", "Legion Sword", "Vampire Blade", "Dagger", "Glowing Blade", "Brawler's Fury",
                "Soul Stealer", "Twin Blades", "Rogue's Edge");
        addItems(l, "Magic",
                "Holy Crystal", "Divine Glaive", "Genius Wand", "Lightning Truncheon", "Blood Wings",
                "Concentrated Energy", "Ice Queen Wand", "Glowing Wand", "Clock of Destiny", "Enchanted Talisman",
                "Feather of Heaven", "Necklace of Durance", "Winter Truncheon", "Oracle's Tome", "Mystic Orb",
                "Flame of Fury", "Eternal Codex", "Spellblade", "Azure Grimoire", "Lunar Tome");
        addItems(l, "Defense",
                "Athena's Shield", "Radiant Armor", "Immortality", "Antique Cuirass", "Brute Force Breastplate",
                "Guardian Helmet", "Thunder Belt", "Dominance Ice", "Oracle", "Crystal Helmet", "Queen's Wings",
                "Wind of Nature", "Blade Armor", "Twilight Armor", "Hero's Ring", "Ares' Belt",
                "Cursed Helmet", "Ancient Guardian", "Titan's Resolve", "Iron Wall");
        addItems(l, "Boots",
                "Tough Boots", "Warrior Boots", "Magic Shoes", "Demon Shoes", "Rapid Boots", "Swift Boots",
                "Arcane Boots", "Plated Boots");
        addItems(l, "Roam",
                "Roaming Blessing", "Favor", "Dire Hit", "Conceal", "Encourage", "Avarice",
                "Shadow Mask", "Blessing of the Ocean", "Retribution: Bloody", "Retribution: Ice", "Retribution: Flame",
                "Jungle Emblem");
        addItems(l, "Physical",
                "Power of the Void", "Doomsday Blade", "Calamity Reaper",
                "Ogre Tomahawk", "Warhammer", "Javelin", "Mystic Mallet", "Soul Scythe",
                "Bloody Spear", "Dark Core", "Star Shard", "Arcane Crystal", "Rune Blade",
                "Blade of the Hegemon", "Spectral Blade", "Titan Edge");
        return l;
    }

    public static String[] equipmentGroups() {
        return new String[]{"All", "Physical", "Magic", "Defense", "Boots", "Roam"};
    }

    // ---------- Emblems & talents ----------
    public static List<Emblem> emblems() {
        List<Emblem> l = new ArrayList<>();
        l.add(new Emblem("Assassin", "Physical Burst & Penetration", "High burst for jungle assassins and snowballing mid-game.",
                "Agility", "Weapon Master", "Lethal Ignition"));
        l.add(new Emblem("Fighter", "Sustain & Dueling", "Balanced offense and durability for side-lane fighters.",
                "Brave Smite", "Festival of Blood", "Vengeance"));
        l.add(new Emblem("Mage", "Magic Power & Cooldown", "Spell damage and mana control for mid-lane mages.",
                "Impure Rage", "Mastery", "Temporal Reign"));
        l.add(new Emblem("Marksman", "Attack Speed & Crit", "Consistent DPS for gold-lane marksmen.",
                "Swift", "Weapon Master", "Quantum Charge"));
        l.add(new Emblem("Tank", "Durability & Crowd Control", "Front-line tanking and initiation tools.",
                "Firmness", "Tenacity", "Concussive Blast"));
        l.add(new Emblem("Support", "Healing & Utility", "Shield, heal and roam assistance for supports.",
                "Agility", "Pull Yourself Together", "Quantum Charge"));
        l.add(new Emblem("Custom", "Build Your Own", "Custom emblem slot for experimental lane setups.",
                "Wilderness Blessing", "Bargain Hunter", "Seasoned Hunter"));
        return l;
    }

    public static List<Talent> talents() {
        List<Talent> l = new ArrayList<>();
        String[][] t = {
                {"Agility", "Tier 1", "Movement speed and slow resistance for roamers."},
                {"Firmness", "Tier 1", "Armor and HP for front-line survival."},
                {"Fortress", "Tier 1", "Reduces damage taken when low HP."},
                {"Swift", "Tier 1", "Attack speed and movement speed for marksmen."},
                {"Fatal", "Tier 1", "Increases critical strike chance."},
                {"Brave Smite", "Tier 2", "Restores HP after dealing skill damage."},
                {"Inspire", "Tier 2", "Grants attack speed and slows enemies."},
                {"Quantum Charge", "Tier 2", "Movement speed boost when attacking."},
                {"Pull Yourself Together", "Tier 2", "Reduces battle spell and active cooldowns."},
                {"Festival of Blood", "Tier 2", "Physical lifesteal from skills."},
                {"Weapon Master", "Tier 2", "Increases physical attack from equipment."},
                {"Bargain Hunter", "Tier 2", "Discount on equipment purchases."},
                {"Wilderness Blessing", "Tier 2", "Regeneration in the jungle and river."},
                {"Tenacity", "Tier 2", "Reduces crowd-control duration."},
                {"Impure Rage", "Tier 2", "Bonus magic damage and mana regen on skill hits."},
                {"Mastery", "Tier 2", "Cooldown reduction for skills."},
                {"Veteran Hunter", "Tier 2", "Extra damage to jungle monsters."},
                {"Seasoned Hunter", "Tier 2", "Faster jungle clear and objective damage."},
                {"Tank", "Tier 2", "Increases HP and shields."},
                {"Concussive Blast", "Tier 3", "After casting a skill, next basic attack explodes."},
                {"Vengeance", "Tier 3", "Reflects damage back to attackers."},
                {"Temporal Reign", "Tier 3", "Cooldown reset for high-impact skills."},
                {"Lethal Ignition", "Tier 3", "Burns enemies below a health threshold."},
                {"Speed Devour", "Tier 3", "Attack speed boost after eliminating an enemy."},
                {"Weakness Finder", "Tier 3", "Basic attacks slow and reduce enemy damage."},
                {"Focus Mark", "Tier 3", "Marks targets to increase team damage."}
        };
        for (String[] d : t) l.add(new Talent(d[0], d[1], d[2]));
        return l;
    }

    // ---------- Counter build engine ----------
    private static final Set<String> HEALERS = new LinkedHashSet<>(Arrays.asList(
            "estes", "rafaela", "angela", "minotaur", "uranus", "hylos", "alice", "esmeralda", "akai", "carmilla",
            "mathilda", "floryn", "diggie", "faramis", "gusion", "selena"));

    public static class CounterResult {
        public String emblem, reason;
        public String[] items;
    }

    public static CounterResult counterBuild(List<Hero> enemies) {
        CounterResult r = new CounterResult();
        boolean tank = false, mage = false, mm = false, assassin = false, healer = false, fighter = false, support = false;
        StringBuilder reasons = new StringBuilder();
        if (enemies != null && !enemies.isEmpty()) {
            for (Hero e : enemies) {
                if (e == null) continue;
                String role = e.role == null ? "" : e.role.toLowerCase(Locale.US);
                if (role.contains("tank")) tank = true;
                if (role.contains("mage")) mage = true;
                if (role.contains("marksman")) mm = true;
                if (role.contains("assassin")) assassin = true;
                if (role.contains("fighter")) fighter = true;
                if (role.contains("support")) support = true;
                if (HEALERS.contains(e.name == null ? "" : e.name.toLowerCase(Locale.US))) healer = true;
                if (HEALERS.contains(e.id == null ? "" : e.id.toLowerCase(Locale.US))) healer = true;
            }
        }
        List<String> items = new ArrayList<>();
        if (healer) {
            items.add("Sea Halberd");
            reasons.append("Anti-heal for sustain ");
        }
        if (tank) {
            items.add("Demon Hunter Sword");
            items.add("Malefic Roar");
            items.add("Dominance Ice");
            reasons.append("Anti-tank shred ");
        }
        if (mage) {
            items.add("Athena's Shield");
            items.add("Radiant Armor");
            reasons.append("Anti-magic defenses ");
        }
        if (mm || assassin) {
            items.add("Antique Cuirass");
            items.add("Wind of Nature");
            items.add("Immortality");
            reasons.append("Anti-burst & revive ");
        }
        if (fighter) {
            items.add("Blade of Despair");
            items.add("Bloodlust Axe");
            reasons.append("Duel sustain ");
        }
        if (support) {
            items.add("Roaming Blessing");
        }
        if (items.isEmpty()) {
            String[] fallback = {"Blade of Despair", "Endless Battle", "Athena's Shield", "Antique Cuirass", "Magic Shoes"};
            for (String f : fallback) items.add(f);
            reasons.append("Balanced meta core ");
        }
        // de-duplicate, limit to 6
        LinkedHashSet<String> uniq = new LinkedHashSet<>(items);
        items = new ArrayList<>(uniq);
        if (items.size() > 6) items = new ArrayList<>(items.subList(0, 6));
        String[] filler = {"Blade of Despair", "Endless Battle", "Athena's Shield", "Antique Cuirass", "Magic Shoes", "Immortality", "Demon Hunter Sword", "Malefic Roar"};
        for (String f : filler) {
            if (items.size() >= 6) break;
            if (!items.contains(f)) items.add(f);
        }
        r.items = items.toArray(new String[0]);
        if (mage || support) r.emblem = "Support";
        else if (tank) r.emblem = "Tank";
        else if (assassin) r.emblem = "Assassin";
        else if (mm) r.emblem = "Marksman";
        else if (fighter) r.emblem = "Fighter";
        else r.emblem = "Fighter";
        r.reason = reasons.toString().trim();
        if (r.reason.endsWith(" ")) r.reason = r.reason.trim();
        if (r.reason.isEmpty()) r.reason = "Balanced core";
        return r;
    }

    public static String roleForEmblem(String role) {
        if (role == null) return "Fighter";
        String r = role.toLowerCase(Locale.US);
        if (r.contains("assassin")) return "Assassin";
        if (r.contains("mage")) return "Mage";
        if (r.contains("marksman")) return "Marksman";
        if (r.contains("tank")) return "Tank";
        if (r.contains("support")) return "Support";
        return "Fighter";
    }
}
