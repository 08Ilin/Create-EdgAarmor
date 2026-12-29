package com.aegis;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class SuitEvents {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS};

    static void start(ServerPlayer p, BlockPos pad) {
        p.getPersistentData().putInt("aegis_suitup", 40);
        p.getPersistentData().putLong("aegis_pad", pad.asLong());
        p.level().blockEvent(pad, AegisMod.STATION.get(), 1, 4);
    }

    /** Moves one worn group (0 head, 1 torso and arms, 2 legs) from the station to the player. */
    private static void putOn(ServerPlayer p, StationBlockEntity be, int group) {
        if (!p.getItemBySlot(SLOTS[group]).isEmpty()) return;
        ItemStack stack = Suit.assemble(be.parts, be.plate, be.glow)[group];
        if (stack.isEmpty()) return;
        p.setItemSlot(SLOTS[group], stack);
        int[][] used = {{0}, {1, 2, 3}, {4, 5}};
        for (int i : used[group]) be.parts.set(i, ItemStack.EMPTY);
        be.sync();
        p.level().playSound(null, p.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.6F, 1.6F);
    }

    /** Puts the worn suit back onto the empty station. */
    static boolean takeOff(ServerPlayer p, StationBlockEntity be) {
        if (!be.parts.stream().allMatch(ItemStack::isEmpty)) return false;
        for (int group = 0; group < 3; group++) {
            ItemStack worn = p.getItemBySlot(SLOTS[group]);
            if (!(worn.getItem() instanceof AegisArmorItem)) continue;
            be.plate = Suit.get(worn, "plate");
            be.glow = Suit.get(worn, "glow");
            if (group < 2) be.parts.set(group, worn.copy());
            for (int i = group == 1 ? 2 : 4; group > 0 && i <= (group == 1 ? 3 : 5); i++) {
                int code = Suit.get(worn, (group == 1 ? "arm" : "leg") + i);
                if (code == 0) continue;
                ItemStack part = new ItemStack(StationMenu.item(i));
                if (group == 1) Suit.set(part, "weapon", code - 1);
                be.parts.set(i, part);
            }
            p.setItemSlot(SLOTS[group], ItemStack.EMPTY);
        }
        return true;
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

    static boolean complete(Player p) {
        ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST), legs = p.getItemBySlot(EquipmentSlot.LEGS);
        return p.getItemBySlot(EquipmentSlot.HEAD).is(AegisMod.HELMET.get())
            && chest.is(AegisMod.CHEST.get()) && Suit.get(chest, "arm2") > 0 && Suit.get(chest, "arm3") > 0
            && legs.is(AegisMod.LEGS.get()) && Suit.get(legs, "leg4") > 0 && Suit.get(legs, "leg5") > 0;
    }

    static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var data = p.getPersistentData();
        int t = data.getInt("aegis_suitup");
        if (t > 0) {
            BlockPos pad = BlockPos.of(data.getLong("aegis_pad"));
            if (p.blockPosition().equals(pad.above()) && p.level().getBlockEntity(pad) instanceof StationBlockEntity be) {
                if (t == 31) putOn(p, be, 2);
                if (t == 21) putOn(p, be, 1);
                if (t == 11) putOn(p, be, 0);
                data.putInt("aegis_suitup", t - 1);
            } else {
                p.level().blockEvent(pad, AegisMod.STATION.get(), 2, 0);
                data.putInt("aegis_suitup", 0);
            }
        }
        ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
        boolean core = chest.is(AegisMod.CHEST.get());
        if (core && p.tickCount % 20 == 0 && AegisArmorItem.energy(chest) < AegisArmorItem.MAX_ENERGY && charging(p))
            AegisArmorItem.addEnergy(chest, 600);
        if (p.isCreative() || p.isSpectator()) return;
        if (core && p.getAbilities().flying && p.tickCount % 20 == 0) AegisArmorItem.addEnergy(chest, -20);
        boolean full = complete(p), powered = full && AegisArmorItem.energy(chest) > 0;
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
}
