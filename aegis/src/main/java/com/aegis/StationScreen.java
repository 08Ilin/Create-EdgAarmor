package com.aegis;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Parts on the left, mounted suit in the middle, colors and weapons on the right. */
public class StationScreen extends AbstractContainerScreen<StationMenu> {
    private static final String[] PARTS = {"helmet", "torso", "arm_right", "arm_left", "leg_right", "leg_left"};
    private static final int[] PLATES = {0xFFCDD4DC, 0xFF6E7480, 0xFFCDA55A, 0xFFF0F0EB};
    private static final int[] GLOWS = {0xFF28DCC8, 0xFFFF9628, 0xFFAA6EFF, 0xFF6EF064};
    private final Button[] mount = new Button[6], swatches = new Button[8], weapons = new Button[3];
    private Button on, off;
    private int part = 1;

    public StationScreen(StationMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 300;
        imageHeight = 210;
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < 6; i++) {
            int n = i;
            button(Component.translatable("aegis.gui.part." + PARTS[i]), 8, 36 + i * 24, 76, b -> part = n);
            mount[i] = button(Component.empty(), 86, 36 + i * 24, 20, b -> send(2 + n));
        }
        for (int i = 0; i < 8; i++) {
            int n = i;
            swatches[i] = button(Component.empty(), 218 + i % 4 * 18, i < 4 ? 46 : 80, 18, b -> send(i(n)));
        }
        for (int i = 0; i < 3; i++) {
            int n = i;
            weapons[i] = button(Component.translatable("aegis.gui.weapon." + i), 218, 116 + i * 22, 72,
                b -> send(30 + (part - 2) * 3 + n));
        }
        on = button(Component.translatable("aegis.gui.equip"), 40, 184, 100, b -> { send(0); onClose(); });
        off = button(Component.translatable("aegis.gui.remove"), 160, 184, 100, b -> send(1));
    }

    private static int i(int swatch) { return swatch < 4 ? 10 + swatch : 16 + swatch; }

    private Button button(Component text, int x, int y, int width, Button.OnPress press) {
        return addRenderableWidget(Button.builder(text, press).bounds(leftPos + x, topPos + y, width, 20).build());
    }

    private void send(int id) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Override
    protected void containerTick() {
        var be = menu.station(minecraft.player);
        if (be == null) return;
        int bits = menu.data.get(0);
        boolean power = (bits & 1) != 0, stand = (bits & 2) != 0;
        for (int i = 0; i < 6; i++) {
            boolean mounted = !be.parts.get(i).isEmpty();
            mount[i].setMessage(Component.literal(mounted ? "-" : "+"));
            mount[i].active = power && (mounted || minecraft.player.getInventory().countItem(StationMenu.item(i)) > 0);
        }
        for (Button b : swatches) b.active = power;
        boolean arm = (part == 2 || part == 3) && !be.parts.get(part).isEmpty();
        for (Button b : weapons) b.active = power && arm;
        on.active = power && stand;
        off.active = power && stand && be.parts.stream().allMatch(s -> s.isEmpty());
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
        g.fill(leftPos + 112, topPos + 34, leftPos + 212, topPos + 178, 0xFF0C1016);
        g.renderOutline(leftPos + 6, topPos + 34 + part * 24, 80, 24, 0xFF28DCC8);
        var be = menu.station(minecraft.player);
        if (be != null) InventoryScreen.renderEntityInInventoryFollowsMouse(g, leftPos + 112, topPos + 34,
            leftPos + 212, topPos + 178, 60, 0.0625F, mx, my, Preview.of(be, 180F));
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        int bits = menu.data.get(0);
        g.drawString(font, title, 10, 8, 0xFFFFFF, false);
        String status = (bits & 1) == 0 ? "aegis.station.no_power" : (bits & 2) == 0 ? "aegis.station.stand" : "aegis.station.ready";
        g.drawString(font, Component.translatable(status), 10, 21, bits == 3 ? 0x28DCC8 : 0xFF6060, false);
        g.drawString(font, Component.translatable("aegis.gui.plate"), 218, 36, 0xCDD4DC, false);
        g.drawString(font, Component.translatable("aegis.gui.glow"), 218, 70, 0xCDD4DC, false);
        g.drawString(font, Component.translatable("aegis.gui.weapon"), 218, 105, 0xCDD4DC, false);
    }
}
