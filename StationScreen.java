package com.aegis;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Body preview in the middle, parts on the left, the selected part's options on the right. */
public class StationScreen extends AbstractContainerScreen<StationMenu> {
    private static final String[] PARTS = {"boots", "leggings", "chestplate", "helmet"};
    private static final int[] PLATES = {0xFFCDD4DC, 0xFF6E7480, 0xFFCDA55A, 0xFFF0F0EB};
    private static final int[] GLOWS = {0xFF28DCC8, 0xFFFF9628, 0xFFAA6EFF, 0xFF6EF064};
    private final Button[] swatches = new Button[8];
    private Button toggle, all, off;
    private int part = 2;

    public StationScreen(StationMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 256;
        imageHeight = 180;
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < 4; i++) {
            int index = i;
            button(Component.translatable("aegis.gui.part." + PARTS[i]), 8, 38 + (3 - i) * 26, 72, b -> part = index);
        }
        toggle = button(Component.empty(), 176, 38, 72, b -> send(2 + part));
        for (int i = 0; i < 8; i++) {
            int index = i;
            swatches[i] = button(Component.empty(), 176 + i % 4 * 18, i < 4 ? 78 : 116, 18, b -> send(10 + part * 8 + index));
        }
        all = button(Component.translatable("aegis.gui.equip"), 24, 152, 100, b -> { send(0); onClose(); });
        off = button(Component.translatable("aegis.gui.remove"), 132, 152, 100, b -> send(1));
    }

    private Button button(Component text, int x, int y, int width, Button.OnPress press) {
        return addRenderableWidget(Button.builder(text, press).bounds(leftPos + x, topPos + y, width, 20).build());
    }

    private void send(int id) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Override
    protected void containerTick() {
        int bits = menu.data.get(0);
        boolean ready = (bits & 768) == 768, worn = (bits & 1 << part) != 0, have = (bits & 16 << part) != 0;
        toggle.setMessage(Component.translatable(worn ? "aegis.gui.off" : have ? "aegis.gui.on" : "aegis.gui.none"));
        toggle.active = ready && (worn || have);
        for (Button b : swatches) b.active = ready && worn;
        all.active = off.active = ready;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        for (int i = 0; i < 8; i++)
            g.fill(swatches[i].getX() + 3, swatches[i].getY() + 3, swatches[i].getX() + 15, swatches[i].getY() + 17,
                i < 4 ? PLATES[i] : GLOWS[i - 4]);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xF0181C24);
        g.renderOutline(leftPos, topPos, imageWidth, imageHeight, 0xFFB88E48);
        g.fill(leftPos + 86, topPos + 34, leftPos + 170, topPos + 146, 0xFF0C1016);
        g.renderOutline(leftPos + 86, topPos + 34, 84, 112, 0xFF28DCC8);
        g.renderOutline(leftPos + 6, topPos + 36 + (3 - part) * 26, 76, 24, 0xFF28DCC8);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, leftPos + 86, topPos + 34, leftPos + 170, topPos + 146,
            48, 0.0625F, mx, my, minecraft.player);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        int bits = menu.data.get(0);
        boolean power = (bits & 256) != 0, stand = (bits & 512) != 0;
        g.drawString(font, title, 10, 8, 0xFFFFFF, false);
        g.drawString(font, Component.translatable(!power ? "aegis.station.no_power" : !stand ? "aegis.station.stand" : "aegis.station.ready"),
            10, 22, power && stand ? 0x28DCC8 : 0xFF6060, false);
        var chest = minecraft.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
        if (chest.getItem() instanceof AegisArmorItem)
            g.drawString(font, Component.translatable("aegis.gui.energy",
                AegisArmorItem.energy(chest) * 100 / AegisArmorItem.MAX_ENERGY), 176, 136, 0x28DCC8, false);
        g.drawString(font, Component.translatable("aegis.gui.plate"), 176, 66, 0xCDD4DC, false);
        g.drawString(font, Component.translatable("aegis.gui.glow"), 176, 104, 0xCDD4DC, false);
    }
}
