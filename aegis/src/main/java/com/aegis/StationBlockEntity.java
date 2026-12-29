package com.aegis;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Holds the arm animation on the client; started by block events. */
public class StationBlockEntity extends BlockEntity {
    int ticks, length, stage;

    public StationBlockEntity(BlockPos pos, BlockState state) {
        super(AegisMod.STATION_BE.get(), pos, state);
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == 1) { stage = param; length = ticks = param == 4 ? 40 : 10; return true; }
        if (id == 2) { ticks = 0; return true; }
        return super.triggerEvent(id, param);
    }

    void clientTick() { if (ticks > 0) ticks--; }
}
