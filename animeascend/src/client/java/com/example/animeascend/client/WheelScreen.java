package com.example.animeascend.client;

import com.example.animeascend.HeroData;
import com.example.animeascend.Roster;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Unlocked abilities arranged in a circle. Click one to select it, then cast with G. */
public class WheelScreen extends Screen {
    public WheelScreen() { super(Component.literal("Power Wheel")); }

    @Override
    protected void init() {
        HeroData data = AnimeAscendClient.data();
        Roster.Hero hero = Roster.HEROES.get(data.hero());
        List<Roster.Skill> list = hero.skills().stream()
            .filter(s -> s.active() && data.has(hero.id(), s.id())).toList();
        int radius = Math.min(width, height) / 3;
        for (int i = 0; i < list.size(); i++) {
            Roster.Skill s = list.get(i);
            double angle = Math.PI * 2 * i / list.size() - Math.PI / 2;
            int x = width / 2 + (int) (Math.cos(angle) * radius * 1.4) - 60;
            int y = height / 2 + (int) (Math.sin(angle) * radius) - 10;
            addRenderableWidget(Button.builder(Component.literal(s.name()), b -> {
                AnimeAscendClient.selected = s.id();
                onClose();
            }).bounds(x, y, 120, 20).build());
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        String hint = children().isEmpty() ? "Nothing unlocked yet. Press K." : "Pick a power, then press G";
        graphics.centeredText(font, hint, width / 2, height / 2 - 4, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
