package com.example.animeascend.client;

import com.example.animeascend.HeroData;
import com.example.animeascend.Roster;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Character tabs on top, skill tree below. Indentation shows which node leads to which. */
public class TreeScreen extends Screen {
    private HeroData shown;

    public TreeScreen() { super(Component.literal("Skill Tree")); }

    @Override
    protected void init() {
        shown = AnimeAscendClient.data();
        Roster.Hero hero = Roster.HEROES.get(shown.hero());

        int i = 0;
        int tab = Math.min(70, (width - 10) / 4);
        for (Roster.Hero h : Roster.HEROES.values()) {
            addRenderableWidget(Button.builder(Component.literal(h.name()), b -> {
                AnimeAscendClient.selected = "";
                AnimeAscendClient.send("hero", h.id());
            }).bounds(width / 2 - tab * 2 + (i % 4) * tab, 16 + (i / 4) * 18, tab - 2, 16).build());
            i++;
        }

        Map<String, Integer> depth = new HashMap<>();
        int y = 56;
        int step = Math.min(20, (height - 60) / hero.skills().size());
        for (Roster.Skill s : hero.skills()) {
            int d = s.parent().isEmpty() ? 0 : depth.get(s.parent()) + 1;
            depth.put(s.id(), d);
            String state = shown.has(hero.id(), s.id()) ? "[OWNED] "
                : "[Lv " + s.level() + (s.trial().isEmpty() ? "" : ", beat " + s.trial().replace('_', ' ')) + "] ";
            Button button = Button.builder(Component.literal(state + s.name()),
                    b -> AnimeAscendClient.send("unlock", s.id()))
                .bounds(width / 2 - 150 + d * 12, y, 240, step - 2).build();
            button.active = shown.canUnlock(hero, s);
            addRenderableWidget(button);
            y += step;
        }
    }

    @Override
    public void tick() {
        // redraw once the server has synced a change
        if (!AnimeAscendClient.data().equals(shown)) rebuildWidgets();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        Roster.Hero hero = Roster.HEROES.get(shown.hero());
        graphics.centeredText(font, hero.name() + "  |  Level " + shown.level() + "  |  Points " + shown.points(hero),
            width / 2, 4, 0xFFFFD75E);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
