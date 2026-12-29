package com.aegis;

import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.*;

@Mod("aegis")
public class AegisMod {
    static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, "aegis");
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("aegis");

    static final Holder<ArmorMaterial> MATERIAL = MATERIALS.register("aegis", () -> new ArmorMaterial(
        Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 8, ArmorItem.Type.LEGGINGS, 6, ArmorItem.Type.BOOTS, 3),
        15, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(Items.IRON_INGOT),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("aegis", "aegis"))), 2F, 0.1F));

    static final DeferredItem<AegisArmorItem> HELMET = piece("aegis_helmet", ArmorItem.Type.HELMET);
    static final DeferredItem<AegisArmorItem> CHEST = piece("aegis_chestplate", ArmorItem.Type.CHESTPLATE);
    static final DeferredItem<AegisArmorItem> LEGS = piece("aegis_leggings", ArmorItem.Type.LEGGINGS);
    static final DeferredItem<AegisArmorItem> BOOTS = piece("aegis_boots", ArmorItem.Type.BOOTS);

    private static DeferredItem<AegisArmorItem> piece(String id, ArmorItem.Type type) {
        return ITEMS.register(id, () -> new AegisArmorItem(MATERIAL, type, new Item.Properties().durability(type.getDurability(37))));
    }

    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("aegis");
    static final DeferredBlock<StationBlock> STATION = BLOCKS.register("assembly_station",
        () -> new StationBlock(BlockBehaviour.Properties.of().strength(3F, 1200F).noOcclusion()));
    static final DeferredItem<BlockItem> STATION_ITEM = ITEMS.registerSimpleBlockItem("assembly_station", STATION);

    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "aegis");

    static {
        TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.aegis"))
            .icon(() -> new ItemStack(HELMET.get()))
            .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
            .build());
    }

    public AegisMod(IEventBus bus) {
        BLOCKS.register(bus);
        MATERIALS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        NeoForge.EVENT_BUS.addListener(SuitEvents::tick);
        NeoForge.EVENT_BUS.addListener(SuitEvents::use);
    }
}
