package com.aegis;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class SuitEvents {
    static final EquipmentSlot[] ORDER = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

    /** Sneak + right-click with the helmet starts suiting up. */
    static void use(PlayerInteractEvent.RightClickItem e) {
        if (!e.getEntity().isShiftKeyDown() || !e.getItemStack().is(AegisMod.HELMET.get())) return;
        if (!e.getLevel().isClientSide) {
            e.getEntity().getPersistentData().remove("aegis_pad");
            e.getEntity().getPersistentData().putInt("aegis_suitup", 40);
        }
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
    }

    static boolean wearingFull(Player p) {
        for (EquipmentSlot s : ORDER)
            if (!(p.getItemBySlot(s).getItem() instanceof AegisArmorItem)) return false;
        return true;
    }

    static boolean hasAll(Player p) {
        for (EquipmentSlot s : ORDER) {
            ItemStack worn = p.getItemBySlot(s);
            if (worn.getItem() instanceof AegisArmorItem) continue;
            if (!worn.isEmpty()) return false;
            if (p.getInventory().items.stream().noneMatch(i -> i.getItem() instanceof AegisArmorItem a && a.getEquipmentSlot() == s)) return false;
        }
        return true;
    }

    static void start(ServerPlayer p, BlockPos pad) {
        p.getPersistentData().putInt("aegis_suitup", 40);
        p.getPersistentData().putLong("aegis_pad", pad.asLong());
        p.level().blockEvent(pad, AegisMod.STATION.get(), 1, 4);
    }

    static void remove(ServerPlayer p) {
        for (EquipmentSlot s : ORDER) {
            ItemStack stack = p.getItemBySlot(s).copy();
            if (p.getInventory().add(stack)) p.setItemSlot(s, ItemStack.EMPTY);
        }
        p.level().playSound(null, p.blockPosition(), SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.8F, 1.4F);
    }

    static int find(Player p, EquipmentSlot slot) {
        var items = p.getInventory().items;
        for (int i = 0; i < items.size(); i++)
            if (items.get(i).getItem() instanceof AegisArmorItem a && a.getEquipmentSlot() == slot) return i;
        return -1;
    }

    static void toggle(ServerPlayer p, int index) {
        EquipmentSlot slot = ORDER[index];
        ItemStack worn = p.getItemBySlot(slot);
        if (!(worn.getItem() instanceof AegisArmorItem)) equip(p, slot);
        else if (p.getInventory().add(worn.copy())) p.setItemSlot(slot, ItemStack.EMPTY);
    }

    /** True on the platform of a station whose console is spinning. */
    private static boolean charging(ServerPlayer p) {
        BlockPos pad = p.blockPosition().below();
        var state = p.level().getBlockState(pad);
        if (!state.is(AegisMod.STATION.get()) || state.getValue(StationBlock.KIND) != StationBlock.Kind.PAD) return false;
        for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockPos at = pad.relative(d, 2);
            var console = p.level().getBlockState(at);
            if (console.is(AegisMod.STATION.get()) && console.getValue(StationBlock.KIND) == StationBlock.Kind.CONSOLE
                && StationBlock.powered(p.level(), at.relative(StationBlock.input(console)))) return true;
        }
        return false;
    }

    static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var data = p.getPersistentData();
        int t = data.getInt("aegis_suitup");
        if (t > 0 && data.contains("aegis_pad")) {
            BlockPos pad = BlockPos.of(data.getLong("aegis_pad"));
            if (!p.blockPosition().equals(pad.above())) {
                p.level().blockEvent(pad, AegisMod.STATION.get(), 2, 0);
                data.putInt("aegis_suitup", 0);
                t = 0;
            }
        }
        if (t <= 0) data.remove("aegis_pad");
        if (t > 0) {
            if (t % 10 == 1) equip(p, ORDER[3 - t / 10]);
            data.putInt("aegis_suitup", t - 1);
        }
        boolean full = true;
        for (EquipmentSlot s : ORDER) full &= p.getItemBySlot(s).getItem() instanceof AegisArmorItem;
        ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
        boolean core = chest.getItem() instanceof AegisArmorItem;
        if (core && p.tickCount % 20 == 0 && charging(p) && AegisArmorItem.energy(chest) < AegisArmorItem.MAX_ENERGY)
            AegisArmorItem.addEnergy(chest, 600);
        if (p.isCreative() || p.isSpectator()) return;
        if (core && p.getAbilities().flying && p.tickCount % 20 == 0) AegisArmorItem.addEnergy(chest, -20);
        boolean powered = full && core && AegisArmorItem.energy(chest) > 0;
        if (powered && !p.getAbilities().mayfly) {
            data.putBoolean("aegis_flight", true);
            p.getAbilities().mayfly = true;
            p.onUpdateAbilities();
        } else if (!powered && data.getBoolean("aegis_flight")) {
            data.remove("aegis_flight");
            p.getAbilities().mayfly = false;
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
        if (full) p.fallDistance = 0F;
    }

    private static void equip(Player p, EquipmentSlot slot) {
        if (!p.getItemBySlot(slot).isEmpty()) return;
        var inv = p.getInventory();
        for (int i = 0; i < inv.items.size(); i++) {
            ItemStack stack = inv.items.get(i);
            if (stack.getItem() instanceof AegisArmorItem a && a.getEquipmentSlot() == slot) {
                p.setItemSlot(slot, stack.split(1));
                p.level().playSound(null, p.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.6F, 1.6F);
                return;
            }
        }
    }
}
