package com.aegis;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;

/** Invisible armor stand that shows the suit mounted on a station (client only). */
final class Preview {
    private static ArmorStand stand;

    static ArmorStand of(StationBlockEntity be, float yaw) {
        if (stand == null || stand.level() != be.getLevel()) {
            stand = new ArmorStand(be.getLevel(), 0, 0, 0);
            stand.setInvisible(true);
        }
        var worn = Suit.assemble(be.parts, be.plate, be.glow);
        stand.setItemSlot(EquipmentSlot.HEAD, worn[0]);
        stand.setItemSlot(EquipmentSlot.CHEST, worn[1]);
        stand.setItemSlot(EquipmentSlot.LEGS, worn[2]);
        stand.setYRot(yaw);
        stand.yBodyRot = stand.yBodyRotO = stand.yHeadRot = stand.yHeadRotO = yaw;
        return stand;
    }
}
