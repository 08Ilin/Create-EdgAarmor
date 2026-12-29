package com.aegis;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class SuitEvents {
    private static final EquipmentSlot[] ORDER = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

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
    }

    static void remove(ServerPlayer p) {
        for (EquipmentSlot s : ORDER) {
            ItemStack stack = p.getItemBySlot(s).copy();
            if (p.getInventory().add(stack)) p.setItemSlot(s, ItemStack.EMPTY);
        }
        p.level().playSound(null, p.blockPosition(), SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.8F, 1.4F);
    }

    /** Sparks fly from the four pillars to the player while the suit goes on. */
    private static void sparks(ServerPlayer p, int t) {
        BlockPos pad = BlockPos.of(p.getPersistentData().getLong("aegis_pad"));
        double height = 1.0 + (40 - t) / 40.0 * 1.8;
        for (int x = -2; x <= 2; x += 4) for (int z = -2; z <= 2; z += 4)
            for (double k = 0.2; k < 1.0; k += 0.2)
                p.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    pad.getX() + 0.5 + x * (1 - k), pad.getY() + 3.5 + (height - 3.5) * k, pad.getZ() + 0.5 + z * (1 - k),
                    1, 0, 0, 0, 0);
    }

    static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var data = p.getPersistentData();
        int t = data.getInt("aegis_suitup");
        if (t > 0 && data.contains("aegis_pad")) {
            if (p.blockPosition().equals(BlockPos.of(data.getLong("aegis_pad")).above())) sparks(p, t);
            else t = 0;
            if (t == 0) data.putInt("aegis_suitup", 0);
        }
        if (t <= 0) data.remove("aegis_pad");
        if (t > 0) {
            if (t % 10 == 0) equip(p, ORDER[4 - t / 10]);
            data.putInt("aegis_suitup", t - 1);
        }
        boolean full = true;
        for (EquipmentSlot s : ORDER) full &= p.getItemBySlot(s).getItem() instanceof AegisArmorItem;
        if (p.isCreative() || p.isSpectator()) return;
        if (full && !p.getAbilities().mayfly) {
            data.putBoolean("aegis_flight", true);
            p.getAbilities().mayfly = true;
            p.onUpdateAbilities();
        } else if (!full && data.getBoolean("aegis_flight")) {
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
