package com.aegis;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Holds the suit standing on the platform and the arm animation. */
public class StationBlockEntity extends BlockEntity {
    final NonNullList<ItemStack> parts = NonNullList.withSize(6, ItemStack.EMPTY);
    int plate, glow, ticks, length, stage;

    public StationBlockEntity(BlockPos pos, BlockState state) {
        super(AegisMod.STATION_BE.get(), pos, state);
    }

    void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.saveAdditional(tag, reg);
        ContainerHelper.saveAllItems(tag, parts, reg);
        tag.putInt("plate", plate);
        tag.putInt("glow", glow);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.loadAdditional(tag, reg);
        parts.clear();
        ContainerHelper.loadAllItems(tag, parts, reg);
        plate = tag.getInt("plate");
        glow = tag.getInt("glow");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider reg) { return saveCustomOnly(reg); }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == 1) { stage = param; length = ticks = param >= 6 ? 40 : 20; return true; }
        if (id == 2) { ticks = 0; return true; }
        return super.triggerEvent(id, param);
    }

    void clientTick() { if (ticks > 0) ticks--; }
}
