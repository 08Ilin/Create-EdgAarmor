package com.aegis;

import net.minecraft.core.Holder;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;

public class AegisArmorItem extends ArmorItem {
    public AegisArmorItem(Holder<ArmorMaterial> material, Type type, Properties props) {
        super(material, type, props);
    }

    static final int MAX_ENERGY = 12000; // ten minutes of flight

    static int energy(ItemStack stack) {
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains("energy") ? tag.getInt("energy") : MAX_ENERGY;
    }

    static void addEnergy(ItemStack stack, int amount) {
        int value = Math.max(0, Math.min(MAX_ENERGY, energy(stack) + amount));
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("energy", value));
    }

    private boolean core() { return getType() == Type.CHESTPLATE; }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return core() ? energy(stack) < MAX_ENERGY : super.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return core() ? Math.round(13F * energy(stack) / MAX_ENERGY) : super.getBarWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return core() ? 0x28DCC8 : super.getBarColor(stack);
    }

    static int style(ItemStack stack, String key) {
        return Math.floorMod(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(key), 4);
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean inner) {
        return ResourceLocation.fromNamespaceAndPath("aegis",
            "textures/models/armor/aegis_" + style(stack, "plate") + "_" + style(stack, "glow") + ".png");
    }
}
