package com.example.animeascend;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class AnimeAscend implements ModInitializer {
    public static final String ID = "animeascend";

    public static final AttachmentType<HeroData> DATA = AttachmentRegistry.create(
        Identifier.fromNamespaceAndPath(ID, "hero_data"),
        builder -> builder
            .initializer(() -> HeroData.EMPTY)
            .persistent(HeroData.CODEC)
            .copyOnDeath()
            .syncWith(ByteBufCodecs.fromCodecWithRegistries(HeroData.CODEC), AttachmentSyncPredicate.targetOnly()));

    @Override
    public void onInitialize() {
        ModItems.init();
        PayloadTypeRegistry.serverboundPlay().register(Action.TYPE, Action.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Action.TYPE, (payload, context) -> handle(context.player(), payload));

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(source.getEntity() instanceof ServerPlayer player) || entity == player) return;
            String mob = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
            HeroData old = player.getAttachedOrCreate(DATA);
            HeroData data = old.addXp((int) Math.max(5, entity.getMaxHealth() * 2));
            if (mob.equals("wither") || mob.equals("ender_dragon") || mob.equals("warden") || mob.equals("elder_guardian")) {
                data = data.addTrial(mob);
            }
            player.setAttached(DATA, data);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            server.getPlayerList().getPlayers().forEach(p -> Abilities.passives(p, p.getAttachedOrCreate(DATA)));
        });
    }

    /** The server checks every request, so a modified client cannot skip the tree. */
    private static void handle(ServerPlayer player, Action action) {
        if (!player.isAlive() || player.isSpectator()) return;
        HeroData data = player.getAttachedOrCreate(DATA);
        if (action.kind().equals("hero")) {
            if (Roster.HEROES.containsKey(action.id())) player.setAttached(DATA, data.withHero(action.id()));
            return;
        }
        Roster.Hero hero = Roster.HEROES.get(data.hero());
        Roster.Skill skill = hero == null ? null : hero.skill(action.id());
        if (skill == null) return;
        if (action.kind().equals("unlock") && data.canUnlock(hero, skill)) {
            player.setAttached(DATA, data.unlock(hero.id() + ":" + skill.id()));
        } else if (action.kind().equals("use") && skill.active() && data.has(hero.id(), skill.id())) {
            Abilities.use(player, hero, skill);
        }
    }
}
