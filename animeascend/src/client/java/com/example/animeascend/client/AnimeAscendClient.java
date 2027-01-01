package com.example.animeascend.client;

import com.example.animeascend.Action;
import com.example.animeascend.AnimeAscend;
import com.example.animeascend.HeroData;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.sdl.SDLScancode;

public class AnimeAscendClient implements ClientModInitializer {
    static String selected = "";

    @Override
    public void onInitializeClient() {
        KeyMapping wheel = key("wheel", SDLScancode.SDL_SCANCODE_R);
        KeyMapping cast = key("cast", SDLScancode.SDL_SCANCODE_G);
        KeyMapping tree = key("tree", SDLScancode.SDL_SCANCODE_K);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (wheel.consumeClick()) if (client.player != null) client.gui.setScreen(new WheelScreen());
            while (tree.consumeClick()) if (client.player != null) client.gui.setScreen(new TreeScreen());
            while (cast.consumeClick()) if (client.player != null && !selected.isEmpty()) send("use", selected);
        });
    }

    private static KeyMapping key(String name, int code) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.animeascend." + name, InputConstants.Type.KEYBOARD, code, KeyMapping.Category.MISC));
    }

    static void send(String kind, String id) {
        ClientPlayNetworking.send(new Action(kind, id));
    }

    static HeroData data() {
        return Minecraft.getInstance().player.getAttachedOrElse(AnimeAscend.DATA, HeroData.EMPTY);
    }
}
