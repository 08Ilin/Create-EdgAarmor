package com.aegis;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Buttons: 0 put on, 1 take off, 2..7 mount a part, 10..13 plating, 20..23 glow, 30..35 arm weapon. */
public class StationMenu extends AbstractContainerMenu {
    final BlockPos pos;
    final ContainerData data;

    static Item item(int part) {
        return java.util.List.<net.neoforged.neoforge.registries.DeferredItem<? extends Item>>of(AegisMod.HELMET, AegisMod.CHEST,
            AegisMod.ARM_R, AegisMod.ARM_L, AegisMod.LEG_R, AegisMod.LEG_L).get(part).get();
    }

    public StationMenu(int id, Inventory inv, BlockPos console) {
        super(AegisMod.MENU.get(), id);
        pos = console;
        for (int i = 0; i < inv.getContainerSize(); i++) addSlot(new Slot(inv, i, -2000, -2000));
        Player player = inv.player;
        data = player.level().isClientSide ? new SimpleContainerData(1) : new ContainerData() {
            public int get(int i) { return status(player); }
            public void set(int i, int v) {}
            public int getCount() { return 1; }
        };
        addDataSlots(data);
    }

    StationBlockEntity station(Player p) {
        var state = p.level().getBlockState(pos);
        if (!state.is(AegisMod.STATION.get())) return null;
        return p.level().getBlockEntity(StationBlock.padOf(state, pos)) instanceof StationBlockEntity be ? be : null;
    }

    /** 1 = rotation, 2 = player on the platform. */
    private int status(Player p) {
        var be = station(p);
        if (be == null) return 0;
        var state = p.level().getBlockState(pos);
        return (StationBlock.powered(p.level(), pos.relative(StationBlock.input(state))) ? 1 : 0)
            | (p.blockPosition().equals(be.getBlockPos().above()) ? 2 : 0);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer p)) return false;
        var be = station(p);
        int status = status(p);
        if (be == null || (status & 1) == 0 || p.getPersistentData().getInt("aegis_suitup") > 0) return false;
        int stage = 1;
        if (id == 0 || id == 1) {
            if ((status & 2) == 0) return false;
            if (id == 0) { SuitEvents.start(p, be.getBlockPos()); return true; }
            if (!SuitEvents.takeOff(p, be)) return false;
            stage = 7;
        } else if (id >= 2 && id < 8) {
            int part = id - 2;
            ItemStack mounted = be.parts.get(part);
            if (!mounted.isEmpty()) {
                if (!p.getInventory().add(mounted.copy())) return false;
                be.parts.set(part, ItemStack.EMPTY);
            } else {
                int slot = -1;
                for (int i = 0; i < p.getInventory().items.size(); i++)
                    if (p.getInventory().items.get(i).is(item(part))) slot = i;
                if (slot < 0) return false;
                be.parts.set(part, p.getInventory().getItem(slot).split(1));
            }
            stage = part;
        } else if (id >= 10 && id < 14) be.plate = id - 10;
        else if (id >= 20 && id < 24) be.glow = id - 20;
        else if (id >= 30 && id < 36) {
            ItemStack arm = be.parts.get(2 + (id - 30) / 3);
            if (arm.isEmpty()) return false;
            Suit.set(arm, "weapon", (id - 30) % 3);
            stage = 2 + (id - 30) / 3;
        } else return false;
        be.sync();
        p.level().blockEvent(be.getBlockPos(), AegisMod.STATION.get(), 1, stage);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }

    @Override
    public boolean stillValid(Player player) {
        return player.level().getBlockState(pos).is(AegisMod.STATION.get()) && player.distanceToSqr(pos.getCenter()) < 64;
    }
}
