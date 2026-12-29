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

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(layer(EquipmentSlot.HEAD), AegisModels::head);
        e.registerLayerDefinition(layer(EquipmentSlot.CHEST), AegisModels::chest);
        e.registerLayerDefinition(layer(EquipmentSlot.LEGS), AegisModels::legs);
        e.registerLayerDefinition(layer(EquipmentSlot.FEET), AegisModels::feet);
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
                return cache.computeIfAbsent(slot, s -> new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(layer(s))));
            }
        }, AegisMod.HELMET.get(), AegisMod.CHEST.get(), AegisMod.LEGS.get(), AegisMod.BOOTS.get());
    }
}
