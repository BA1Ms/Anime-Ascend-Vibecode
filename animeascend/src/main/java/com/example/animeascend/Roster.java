package com.example.animeascend;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** All characters and skill trees. Edit this file to add or rebalance. */
public final class Roster {
    /** PASSIVE = always on, FORM = timed transformation, others are attacks or utility. */
    public enum Type { PASSIVE, FORM, BEAM, BLAST, DASH, PULL, HEAL }

    /** parent = id of the required node ("" for a root). trial = mob you must have killed ("" for none). */
    public record Skill(String id, String name, String parent, int level, String trial, Type type, int power) {
        public int cost() { return type == Type.FORM ? 2 : 1; }
        public boolean active() { return type != Type.PASSIVE; }
    }

    public record Hero(String id, String name, List<Skill> skills) {
        public Skill skill(String skillId) {
            return skills.stream().filter(s -> s.id().equals(skillId)).findFirst().orElse(null);
        }
    }

    public static final Map<String, Hero> HEROES = new LinkedHashMap<>();

    // Row format: id|Name|parent|level|trial|TYPE|power
    private static void hero(String id, String name, String... rows) {
        List<Skill> list = new ArrayList<>();
        for (String row : rows) {
            String[] p = row.split("\\|", -1);
            list.add(new Skill(p[0], p[1], p[2], Integer.parseInt(p[3]), p[4], Type.valueOf(p[5]), Integer.parseInt(p[6])));
        }
        HEROES.put(id, new Hero(id, name, list));
    }

    static {
        hero("goku", "Goku",
            "train|Roshi's Training||1||PASSIVE|1",
            "kame|Kamehameha|train|2||BEAM|8",
            "kaio|Kaio-ken|kame|5||FORM|1",
            "spirit|Spirit Bomb|kaio|9||BLAST|18",
            "ssj|Super Saiyan|spirit|14|elder_guardian|FORM|2",
            "ssj3|Super Saiyan 3|ssj|22|wither|FORM|3",
            "ui|Ultra Instinct|ssj3|32|ender_dragon|FORM|4",
            "it|Instant Transmission|ssj|16||DASH|3");
        hero("naruto", "Naruto",
            "genin|Genin Training||1||PASSIVE|1",
            "clone|Shadow Clone Barrage|genin|2||BLAST|6",
            "rasengan|Rasengan|clone|5||BEAM|10",
            "sage|Sage Mode|rasengan|11||FORM|2",
            "kcm|Nine-Tails Chakra Mode|sage|20|wither|FORM|3",
            "six|Six Paths Sage Mode|kcm|30|ender_dragon|FORM|4",
            "shuriken|Rasenshuriken|sage|14||BLAST|16");
        hero("luffy", "Luffy",
            "rubber|Rubber Body||1||PASSIVE|1",
            "pistol|Gum-Gum Pistol|rubber|2||BEAM|7",
            "g2|Gear Second|pistol|6||FORM|1",
            "g3|Gear Third|g2|10||BLAST|15",
            "g4|Gear Fourth|g3|18|wither|FORM|3",
            "haki|Conqueror's Haki|g4|24||BLAST|20",
            "g5|Gear Fifth|haki|32|ender_dragon|FORM|4");
        hero("ichigo", "Ichigo",
            "reaper|Substitute Soul Reaper||1||PASSIVE|1",
            "getsuga|Getsuga Tensho|reaper|3||BEAM|9",
            "shikai|Shikai|getsuga|6||FORM|1",
            "bankai|Bankai|shikai|13|elder_guardian|FORM|2",
            "hollow|Hollow Mask|bankai|20|wither|FORM|3",
            "true|True Zangetsu|hollow|30|ender_dragon|FORM|4",
            "flash|Flash Step|shikai|9||DASH|2");
        hero("tanjiro", "Tanjiro",
            "breath|Total Concentration||1||PASSIVE|1",
            "water|Water Surface Slash|breath|2||BEAM|7",
            "wheel|Water Wheel|water|5||BLAST|10",
            "sun|Hinokami Kagura|wheel|12||FORM|2",
            "constant|Total Concentration Constant|sun|16||PASSIVE|2",
            "mark|Demon Slayer Mark|constant|22|wither|FORM|3",
            "world|Transparent World|mark|30|warden|PASSIVE|3");
        hero("deku", "Deku",
            "body|Beach Cleanup||1||PASSIVE|1",
            "smash|Detroit Smash|body|3||BEAM|12",
            "full|Full Cowling|smash|7||FORM|1",
            "shoot|Shoot Style|full|12||BLAST|12",
            "whip|Blackwhip|shoot|18||PULL|3",
            "hundred|One For All 100%|whip|28|wither|FORM|4");
        hero("gojo", "Gojo",
            "eyes|Six Eyes||1||PASSIVE|1",
            "blue|Cursed Technique: Blue|eyes|4||PULL|2",
            "red|Reversal: Red|blue|10||BLAST|14",
            "rct|Reverse Cursed Technique|red|16|wither|HEAL|10",
            "purple|Hollow Purple|rct|24|warden|BEAM|30",
            "void|Unlimited Void|purple|32|ender_dragon|BLAST|30");
        hero("saitama", "Saitama",
            "pushups|100 Push-ups||1||PASSIVE|1",
            "situps|100 Sit-ups|pushups|4||PASSIVE|2",
            "run|10 km Run|situps|8||PASSIVE|3",
            "normal|Normal Punch|run|15||BEAM|25",
            "serious|Serious Punch|normal|35|ender_dragon|BEAM|100");
    }

    private Roster() {}
}
