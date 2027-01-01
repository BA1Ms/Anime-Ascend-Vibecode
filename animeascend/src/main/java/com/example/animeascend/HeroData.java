package com.example.animeascend;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;

/** Per-player progress. Immutable so that every change is saved and synced. */
public record HeroData(String hero, int xp, List<String> unlocked, List<String> trials) {
    public static final Codec<HeroData> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.STRING.fieldOf("hero").forGetter(HeroData::hero),
        Codec.INT.fieldOf("xp").forGetter(HeroData::xp),
        Codec.STRING.listOf().fieldOf("unlocked").forGetter(HeroData::unlocked),
        Codec.STRING.listOf().fieldOf("trials").forGetter(HeroData::trials)
    ).apply(i, HeroData::new));

    public static final HeroData EMPTY = new HeroData("goku", 0, List.of(), List.of());

    public int level() { return 1 + xp / 100; }

    public boolean has(String heroId, String skillId) { return unlocked.contains(heroId + ":" + skillId); }

    /** Points are tracked per character: each one earns level + 1 points. */
    public int points(Roster.Hero h) {
        int spent = h.skills().stream().filter(s -> has(h.id(), s.id())).mapToInt(Roster.Skill::cost).sum();
        return level() + 1 - spent;
    }

    public boolean canUnlock(Roster.Hero h, Roster.Skill s) {
        return !has(h.id(), s.id())
            && (s.parent().isEmpty() || has(h.id(), s.parent()))
            && level() >= s.level()
            && (s.trial().isEmpty() || trials.contains(s.trial()))
            && points(h) >= s.cost();
    }

    public HeroData withHero(String id) { return new HeroData(id, xp, unlocked, trials); }
    public HeroData addXp(int amount) { return new HeroData(hero, xp + amount, unlocked, trials); }
    public HeroData unlock(String key) { return new HeroData(hero, xp, plus(unlocked, key), trials); }
    public HeroData addTrial(String t) {
        return trials.contains(t) ? this : new HeroData(hero, xp, unlocked, plus(trials, t));
    }

    private static List<String> plus(List<String> list, String value) {
        List<String> copy = new ArrayList<>(list);
        copy.add(value);
        return List.copyOf(copy);
    }
}
