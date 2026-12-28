package com.aegis;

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
        if (!e.getLevel().isClientSide) e.getEntity().getPersistentData().putInt("aegis_suitup", 40);
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
    }

    static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var data = p.getPersistentData();
        int t = data.getInt("aegis_suitup");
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
