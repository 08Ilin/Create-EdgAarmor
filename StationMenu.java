package com.aegis;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

/** Buttons: 0 suit up, 1 remove all, 2..5 toggle one piece. */
public class StationMenu extends AbstractContainerMenu {
    private final BlockPos pos;
    final ContainerData data;

    public StationMenu(int id, Inventory inv) {
        super(AegisMod.MENU.get(), id);
        pos = null;
        hidden(inv);
        data = new SimpleContainerData(1);
        addDataSlots(data);
    }

    public StationMenu(int id, Inventory inv, BlockPos console) {
        super(AegisMod.MENU.get(), id);
        pos = console;
        hidden(inv);
        Player player = inv.player;
        data = new ContainerData() {
            public int get(int i) { return status(player); }
            public void set(int i, int v) {}
            public int getCount() { return 1; }
        };
        addDataSlots(data);
    }

    /** Off-screen slots, so armor changes reach the client while this window is open. */
    private void hidden(Inventory inv) {
        for (int i = 0; i < inv.getContainerSize(); i++) addSlot(new Slot(inv, i, -2000, -2000));
    }

    /** Bits 0-3 worn, 4-7 in inventory, 8 power, 9 player on the platform. */
    private int status(Player p) {
        var state = p.level().getBlockState(pos);
        if (!state.is(AegisMod.STATION.get())) return 0;
        int bits = 0;
        for (int i = 0; i < 4; i++) {
            EquipmentSlot s = SuitEvents.ORDER[i];
            if (p.getItemBySlot(s).getItem() instanceof AegisArmorItem) bits |= 1 << i;
            if (SuitEvents.find(p, s) >= 0) bits |= 16 << i;
        }
        if (StationBlock.powered(p.level(), pos.relative(StationBlock.input(state)))) bits |= 256;
        if (p.blockPosition().equals(StationBlock.padOf(state, pos).above())) bits |= 512;
        return bits;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (pos == null || !(player instanceof net.minecraft.server.level.ServerPlayer p)) return false;
        int bits = status(p);
        if ((bits & 768) != 768 || p.getPersistentData().getInt("aegis_suitup") > 0) return false;
        BlockPos pad = StationBlock.padOf(p.level().getBlockState(pos), pos);
        if (id == 0) SuitEvents.start(p, pad);
        else if (id == 1) SuitEvents.remove(p);
        else if (id >= 2 && id <= 5) SuitEvents.toggle(p, id - 2);
        else if (id >= 10 && id < 42) {
            int code = id - 10, part = code / 8, value = code % 4;
            ItemStack worn = p.getItemBySlot(SuitEvents.ORDER[part]);
            if (!(worn.getItem() instanceof AegisArmorItem)) return false;
            String key = code % 8 < 4 ? "plate" : "glow";
            net.minecraft.world.item.component.CustomData.update(
                net.minecraft.core.component.DataComponents.CUSTOM_DATA, worn, tag -> tag.putInt(key, value));
            p.level().blockEvent(pad, AegisMod.STATION.get(), 1, part);
            return true;
        }
        else return false;
        if (id != 0) p.level().blockEvent(pad, AegisMod.STATION.get(), 1, id == 1 ? 4 : id - 2);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }

    @Override
    public boolean stillValid(Player player) {
        return pos == null || player.level().getBlockState(pos).is(AegisMod.STATION.get())
            && player.distanceToSqr(pos.getCenter()) < 64;
    }
}
