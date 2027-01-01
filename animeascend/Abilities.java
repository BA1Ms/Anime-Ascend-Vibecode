package com.example.animeascend;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class Abilities {
    private static final Map<String, Long> COOLDOWNS = new HashMap<>();

    public static void use(ServerPlayer player, Roster.Hero hero, Roster.Skill s) {
        ServerLevel level = (ServerLevel) player.level();
        String key = player.getStringUUID() + hero.id() + s.id();
        long now = level.getServer().getTickCount();
        long left = COOLDOWNS.getOrDefault(key, 0L) - now;
        // the upper bound ignores stale entries left over from another world
        if (left > 0 && left <= 2400) {
            player.sendOverlayMessage(Component.literal(s.name() + " ready in " + (left / 20 + 1) + "s"));
            return;
        }
        int seconds = switch (s.type()) {
            case FORM -> 90;
            case BEAM, BLAST -> 3 + s.power() / 3;
            case DASH -> 3;
            default -> 10;
        };
        COOLDOWNS.put(key, now + seconds * 20L);
        player.sendOverlayMessage(Component.literal(s.name() + "!"));

        Vec3 look = player.getLookAngle();
        switch (s.type()) {
            case FORM -> form(player, s.power());
            case BEAM -> {
                Vec3 eye = player.getEyePosition();
                for (int i = 2; i <= 24; i++) {
                    Vec3 p = eye.add(look.scale(i));
                    level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 4, 0.2, 0.2, 0.2, 0.01);
                }
                // each target is hit once if it is near the line of sight
                for (LivingEntity e : nearby(player, 24)) {
                    Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
                    double along = to.dot(look);
                    if (along > 0 && along < 24 && to.subtract(look.scale(along)).length() < 1.5
                            && player.hasLineOfSight(e)) {
                        hit(player, e, s.power(), look);
                    }
                }
            }
            case BLAST -> {
                level.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 1, player.getZ(), 20, 3, 1, 3, 0);
                for (LivingEntity e : nearby(player, 7)) {
                    hit(player, e, s.power(), e.position().subtract(player.position()).normalize());
                }
            }
            case PULL -> {
                for (LivingEntity e : nearby(player, 12)) {
                    Vec3 v = player.position().subtract(e.position()).normalize().scale(0.5 + s.power() * 0.3);
                    e.push(v.x, 0.3, v.z);
                    e.syncVelocity = true;
                }
            }
            case DASH -> {
                Vec3 v = look.scale(1.0 + s.power() * 0.5);
                player.push(v.x, v.y * 0.5 + 0.2, v.z);
                player.syncVelocity = true;
                give(player, MobEffects.SLOW_FALLING, 60, 0);
            }
            case HEAL -> player.heal(s.power());
            case PASSIVE -> { }
        }
    }

    private static List<LivingEntity> nearby(ServerPlayer player, double range) {
        // skips yourself, allies and other players when PvP rules forbid harm
        return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range),
            e -> e != player && e.isAlive() && !player.isAlliedTo(e)
                && (!(e instanceof ServerPlayer other) || player.canHarmPlayer(other)));
    }

    private static void hit(ServerPlayer player, LivingEntity target, int damage, Vec3 push) {
        ServerLevel level = (ServerLevel) player.level();
        float bonus = ModItems.isWeapon(player.getItemBySlot(EquipmentSlot.MAINHAND).getItem()) ? 1.25f : 1f;
        target.hurtServer(level, level.damageSources().indirectMagic(player, player), damage * bonus);
        target.push(push.x * 0.8, 0.3, push.z * 0.8);
        target.syncVelocity = true;
    }

    private static void form(ServerPlayer player, int tier) {
        int ticks = 20 * 45;
        give(player, MobEffects.STRENGTH, ticks, tier - 1);
        give(player, MobEffects.SPEED, ticks, Math.min(tier - 1, 2));
        if (tier >= 2) give(player, MobEffects.JUMP_BOOST, ticks, 1);
        if (tier >= 3) give(player, MobEffects.RESISTANCE, ticks, 1);
        if (tier >= 4) give(player, MobEffects.REGENERATION, ticks, 1);
        ((ServerLevel) player.level()).sendParticles(ParticleTypes.FLAME,
            player.getX(), player.getY() + 1, player.getZ(), 80, 0.5, 1, 0.5, 0.1);
    }

    /** Called every second: strongest unlocked passive of the current hero, plus the outfit bonus. */
    public static void passives(ServerPlayer player, HeroData data) {
        Roster.Hero hero = Roster.HEROES.get(data.hero());
        if (hero == null) return;
        int tier = hero.skills().stream()
            .filter(s -> s.type() == Roster.Type.PASSIVE && data.has(hero.id(), s.id()))
            .mapToInt(Roster.Skill::power).max().orElse(0);
        if (tier >= 1) give(player, MobEffects.SPEED, 60, 0);
        if (tier >= 2) give(player, MobEffects.STRENGTH, 60, 0);
        if (tier >= 3) give(player, MobEffects.RESISTANCE, 60, 0);
        if (ModItems.wearsFullOutfit(player)) give(player, MobEffects.RESISTANCE, 60, 0);
    }

    private static void give(ServerPlayer p, Holder<MobEffect> effect, int ticks, int amplifier) {
        p.addEffect(new MobEffectInstance(effect, ticks, amplifier, false, false, true));
    }
}
