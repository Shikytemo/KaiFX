package com.kaifx;

import java.util.ArrayList;
import java.util.List;

public class Hero {
    public static class Skill {
        public String name, cd, desc;
        public Skill(String n, String c, String d) { name = n; cd = c; desc = d; }
    }
    public static class Combo {
        public String name, sequence, note;
        public Combo(String n, String s, String t) { name = n; sequence = s; note = t; }
    }
    public static class Build {
        public String name, emblem;
        public double wr;
        public List<String> items = new ArrayList<>();
        public Build(String n, double w, String e, List<String> i) { name = n; wr = w; emblem = e; items = i; }
    }
    public static class Skin {
        public String name, category;
        public int price;
        public Skin(String n, String c, int p) { name = n; category = c; price = p; }
    }

    public String id, name, role, lane, title, tier, img, desc, synergy;
    public double wr, pr, br;
    public int offense, mobility, difficulty, durability;
    public String passiveName = "", passiveDesc = "";
    public List<Skill> skills = new ArrayList<>();
    public List<Combo> combos = new ArrayList<>();
    public List<String> strong = new ArrayList<>();
    public List<String> weak = new ArrayList<>();
    public List<Build> builds = new ArrayList<>();
    public List<Skin> skins = new ArrayList<>();

    public String strongestCombo() {
        if (combos.isEmpty()) return "S1 → S2 → Ultimate";
        return combos.get(0).sequence;
    }
    public String coreBurstCombo() {
        for (Combo c : combos) if (c.name != null && c.name.toLowerCase().contains("core")) return c.sequence;
        return strongestCombo();
    }
}
