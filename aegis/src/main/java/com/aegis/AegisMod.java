package com.aegis;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.*;

@Mod("aegis")
public class AegisMod {
    static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, "aegis");
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("aegis");
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("aegis");
    static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "aegis");
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "aegis");
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "aegis");

    static final Holder<ArmorMaterial> MATERIAL = MATERIALS.register("aegis", () -> new ArmorMaterial(
        Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 10, ArmorItem.Type.LEGGINGS, 8, ArmorItem.Type.BOOTS, 0),
        15, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(Items.IRON_INGOT),
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("aegis", "aegis"))), 2F, 0.1F));

    static final DeferredItem<AegisArmorItem> HELMET = armor("aegis_helmet", ArmorItem.Type.HELMET);
    static final DeferredItem<AegisArmorItem> CHEST = armor("aegis_chestplate", ArmorItem.Type.CHESTPLATE);
    /** Worn form of the two leg parts; not obtainable by itself. */
    static final DeferredItem<AegisArmorItem> LEGS = armor("aegis_leggings", ArmorItem.Type.LEGGINGS);
    static final DeferredItem<Item> ARM_R = part("aegis_arm_right");
    static final DeferredItem<Item> ARM_L = part("aegis_arm_left");
    static final DeferredItem<Item> LEG_R = part("aegis_leg_right");
    static final DeferredItem<Item> LEG_L = part("aegis_leg_left");

    static final DeferredBlock<StationBlock> STATION = BLOCKS.register("assembly_station",
        () -> new StationBlock(BlockBehaviour.Properties.of().strength(3F, 1200F).noOcclusion()));
    static final DeferredItem<BlockItem> STATION_ITEM = ITEMS.registerSimpleBlockItem("assembly_station", STATION);
    static final Supplier<BlockEntityType<StationBlockEntity>> STATION_BE = ENTITIES.register("assembly_station",
        () -> BlockEntityType.Builder.of(StationBlockEntity::new, STATION.get()).build(null));
    static final Supplier<MenuType<StationMenu>> MENU = MENUS.register("assembly_station",
        () -> IMenuTypeExtension.create((id, inv, buf) -> new StationMenu(id, inv, buf.readBlockPos())));

    private static DeferredItem<AegisArmorItem> armor(String id, ArmorItem.Type type) {
        return ITEMS.register(id, () -> new AegisArmorItem(MATERIAL, type, new Item.Properties().durability(type.getDurability(37))));
    }

    private static DeferredItem<Item> part(String id) {
        return ITEMS.register(id, () -> new Item(new Item.Properties().stacksTo(1)));
    }

    static {
        TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.aegis"))
            .icon(() -> new ItemStack(HELMET.get()))
            .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> { if (i.get() != LEGS.get()) out.accept(i.get()); }))
            .build());
    }

    public AegisMod(IEventBus bus) {
        for (var register : List.of(MATERIALS, BLOCKS, ITEMS, ENTITIES, MENUS, TABS)) register.register(bus);
        bus.addListener(Weapons::payloads);
        NeoForge.EVENT_BUS.addListener(SuitEvents::tick);
        NeoForge.EVENT_BUS.addListener(Weapons::damage);
    }
}
