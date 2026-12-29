package com.aegis;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Small helpers for data stored on the parts. */
final class Suit {
    static int get(ItemStack stack, String key) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(key);
    }

    static void set(ItemStack stack, String key, int value) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(key, value));
    }

    /** Worn stacks {helmet, chest, legs} for the parts 0 helmet, 1 torso, 2/3 arms, 4/5 legs. */
    static ItemStack[] assemble(java.util.List<ItemStack> parts, int plate, int glow) {
        ItemStack head = parts.get(0).copy(), chest = parts.get(1).copy(), legs = ItemStack.EMPTY;
        if (!chest.isEmpty()) {
            for (int i = 2; i <= 3; i++)
                set(chest, "arm" + i, parts.get(i).isEmpty() ? 0 : 1 + get(parts.get(i), "weapon"));
        }
        if (!parts.get(4).isEmpty() || !parts.get(5).isEmpty()) {
            legs = new ItemStack(AegisMod.LEGS.get());
            for (int i = 4; i <= 5; i++) set(legs, "leg" + i, parts.get(i).isEmpty() ? 0 : 1);
        }
        ItemStack[] worn = {head, chest, legs};
        for (ItemStack s : worn) if (!s.isEmpty()) { set(s, "plate", plate); set(s, "glow", glow); }
        return worn;
    }
}
