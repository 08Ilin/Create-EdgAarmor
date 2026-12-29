package com.aegis;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class StationScreen extends AbstractContainerScreen<StationMenu> {
    private static final String[] PARTS = {"boots", "leggings", "chestplate", "helmet"};
    private final Button[] buttons = new Button[6];

    public StationScreen(StationMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 200;
        imageHeight = 170;
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < 4; i++)
            add(2 + i, Component.empty(), leftPos + 100, topPos + 42 + (3 - i) * 22, 90);
        add(0, Component.translatable("aegis.gui.equip"), leftPos + 10, topPos + 140, 88);
        add(1, Component.translatable("aegis.gui.remove"), leftPos + 102, topPos + 140, 88);
    }

    private void add(int id, Component text, int x, int y, int width) {
        buttons[id] = addRenderableWidget(Button.builder(text,
            b -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id)).bounds(x, y, width, 20).build());
    }

    @Override
    protected void containerTick() {
        int bits = menu.data.get(0);
        boolean ready = (bits & 768) == 768;
        for (int i = 0; i < 4; i++) {
            boolean worn = (bits & 1 << i) != 0, have = (bits & 16 << i) != 0;
            buttons[2 + i].setMessage(Component.translatable(worn ? "aegis.gui.off" : have ? "aegis.gui.on" : "aegis.gui.none"));
            buttons[2 + i].active = ready && (worn || have);
        }
        buttons[0].active = buttons[1].active = ready;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xF0181C24);
        g.renderOutline(leftPos, topPos, imageWidth, imageHeight, 0xFFB88E48);
        g.fill(leftPos + 8, topPos + 36, leftPos + 192, topPos + 37, 0xFF28DCC8);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        int bits = menu.data.get(0);
        g.drawString(font, title, 10, 8, 0xFFFFFF, false);
        boolean power = (bits & 256) != 0, stand = (bits & 512) != 0;
        g.drawString(font, Component.translatable(!power ? "aegis.station.no_power" : !stand ? "aegis.station.stand" : "aegis.station.ready"),
            10, 22, power && stand ? 0x28DCC8 : 0xFF6060, false);
        for (int i = 0; i < 4; i++)
            g.drawString(font, Component.translatable("item.aegis.aegis_" + PARTS[i]).getString().split(" ")[0],
                10, 48 + (3 - i) * 22, 0xCDD4DC, false);
    }
}
