package com.strongerscouts;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class WheelScreen extends Screen {
    private final int mask;

    public WheelScreen(int mask) {
        super(Component.literal("Emir Çarkı"));
        this.mask = mask;
    }

    @Override
    protected void init() {
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < Orders.NAMES.length; i++) {
            if ((mask & (1 << i)) != 0) ids.add(i);
        }
        for (int n = 0; n < ids.size(); n++) {
            int id = ids.get(n);
            double angle = -Math.PI / 2 + 2 * Math.PI * n / ids.size();
            int x = width / 2 + (int) (Math.cos(angle) * 110) - 55;
            int y = height / 2 + (int) (Math.sin(angle) * 70) - 10;
            addRenderableWidget(Button.builder(Component.literal(Orders.NAMES[id]), b -> {
                Net.CHANNEL.sendToServer(new Net.Action(id));
                onClose();
            }).bounds(x, y, 110, 20).build());
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.drawCenteredString(font, "§6⚔ Emirler ⚔", width / 2, height / 2 - 4, 0xFFFFFF);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
