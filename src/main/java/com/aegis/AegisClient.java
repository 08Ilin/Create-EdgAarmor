package com.aegis;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.*;

@EventBusSubscriber(modid = "aegis", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class AegisClient {
    private static ModelLayerLocation layer(EquipmentSlot s) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("aegis", "armor"), s.getName());
    }

    /** Current opening (0..1) and last update time for each wearer. */
    private static final Map<LivingEntity, float[]> OPEN = new WeakHashMap<>();

    private static void flaps(HumanoidModel<?> model, LivingEntity entity) {
        boolean flying = !(entity instanceof net.minecraft.world.entity.decoration.ArmorStand) && (entity == Minecraft.getInstance().player
            ? Minecraft.getInstance().player.getAbilities().flying || entity.isFallFlying()
            : !entity.onGround() && !entity.isInWater() && !entity.isPassenger());
        float now = entity.tickCount + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        float[] s = OPEN.computeIfAbsent(entity, e -> new float[]{0F, now});
        float step = Math.min(Math.abs(now - s[1]) / 8F, 1F);
        s[0] = flying ? Math.min(1F, s[0] + step) : Math.max(0F, s[0] - step);
        s[1] = now;
        float angle = 0.04F + s[0] * 0.75F;
        for (var part : new net.minecraft.client.model.geom.ModelPart[]{model.body, model.leftLeg, model.rightLeg})
            for (int i = 1; i <= 24; i++)
                if (part.hasChild("flap" + i)) part.getChild("flap" + i).xRot = angle;
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(layer(EquipmentSlot.HEAD), AegisModels::head);
        e.registerLayerDefinition(layer(EquipmentSlot.CHEST), AegisModels::chest);
        e.registerLayerDefinition(layer(EquipmentSlot.LEGS), AegisModels::legs);
        e.registerLayerDefinition(layer(EquipmentSlot.FEET), AegisModels::feet);
    }

    @SubscribeEvent
    static void keys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent e) {
        var fire = new net.minecraft.client.KeyMapping("key.aegis.fire", org.lwjgl.glfw.GLFW.GLFW_KEY_R, "itemGroup.aegis");
        e.register(fire);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post t) -> {
            while (fire.consumeClick())
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(new Weapons.Fire());
        });
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(AegisMod.STATION_BE.get(), ctx -> new StationRenderer());
    }

    @SubscribeEvent
    static void screens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent e) {
        e.register(AegisMod.MENU.get(), StationScreen::new);
    }

    @SubscribeEvent
    static void extensions(RegisterClientExtensionsEvent e) {
        e.registerItem(new IClientItemExtensions() {
            private final Map<EquipmentSlot, HumanoidModel<LivingEntity>> cache = new EnumMap<>(EquipmentSlot.class);

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                HumanoidModel<LivingEntity> model = cache.computeIfAbsent(slot,
                    s -> new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(layer(s))));
                flaps(model, entity);
                if (slot == EquipmentSlot.CHEST) {
                    int r = Suit.get(stack, "arm2"), l = Suit.get(stack, "arm3");
                    model.rightArm.visible = r > 0;
                    model.leftArm.visible = l > 0;
                    model.rightArm.getChild("pulse").visible = r == 2;
                    model.rightArm.getChild("blade").visible = r == 3;
                    model.leftArm.getChild("pulse").visible = l == 2;
                    model.leftArm.getChild("blade").visible = l == 3;
                } else if (slot == EquipmentSlot.LEGS) {
                    model.rightLeg.visible = Suit.get(stack, "leg4") > 0;
                    model.leftLeg.visible = Suit.get(stack, "leg5") > 0;
                }
                return model;
            }
        }, AegisMod.HELMET.get(), AegisMod.CHEST.get(), AegisMod.LEGS.get());
    }
}
