package com.aegis;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Arm code on the chest: 0 no arm, 1 bare, 2 pulse emitter, 3 blade. */
final class Weapons {
    record Fire() implements CustomPacketPayload {
        static final Type<Fire> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("aegis", "fire"));
        @Override public Type<Fire> type() { return TYPE; }
    }

    static void payloads(RegisterPayloadHandlersEvent e) {
        e.registrar("1").playToServer(Fire.TYPE, StreamCodec.unit(new Fire()), (msg, ctx) -> fire((ServerPlayer) ctx.player()));
    }

    private static boolean firing;

    private static boolean has(Player p, int code) {
        ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
        return chest.is(AegisMod.CHEST.get()) && (Suit.get(chest, "arm2") == code || Suit.get(chest, "arm3") == code);
    }

    private static void fire(ServerPlayer p) {
        ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
        if (!has(p, 2) || p.getCooldowns().isOnCooldown(AegisMod.CHEST.get()) || AegisArmorItem.energy(chest) < 200) return;
        p.getCooldowns().addCooldown(AegisMod.CHEST.get(), 15);
        AegisArmorItem.addEnergy(chest, -200);
        Vec3 from = p.getEyePosition(), look = p.getLookAngle();
        Vec3 to = p.pick(24, 1F, false).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p.level(), p, from, to,
            new AABB(from, to).inflate(1), x -> x instanceof LivingEntity && x != p);
        if (hit != null) {
            to = hit.getLocation();
            firing = true;
            hit.getEntity().hurt(p.damageSources().playerAttack(p), 7F);
            firing = false;
        }
        double length = from.distanceTo(to);
        for (double d = 1; d < length; d += 0.5) {
            Vec3 at = from.add(look.scale(d));
            p.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y - 0.3, at.z, 2, 0.02, 0.02, 0.02, 0);
        }
        p.level().playSound(null, p.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 0.7F, 1.6F);
    }

    static void damage(LivingIncomingDamageEvent e) {
        if (!firing && e.getSource().getDirectEntity() instanceof Player p && p.getMainHandItem().isEmpty() && has(p, 3))
            e.setAmount(e.getAmount() + 7F);
    }
}
