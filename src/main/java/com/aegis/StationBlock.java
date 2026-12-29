package com.aegis;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** One block type for the whole 5x5x4 station; X/Y/Z store the place inside it. */
public class StationBlock extends Block implements EntityBlock {
    public enum Kind implements StringRepresentable {
        FRAME, PAD, CONSOLE;
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    static final EnumProperty<Kind> KIND = EnumProperty.create("kind", Kind.class);
    static final IntegerProperty X = IntegerProperty.create("x", 0, 4);
    static final IntegerProperty Y = IntegerProperty.create("y", 0, 3);
    static final IntegerProperty Z = IntegerProperty.create("z", 0, 4);

    public StationBlock(Properties props) { super(props); }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(KIND, X, Y, Z);
    }

    private static boolean occupied(int x, int y, int z) {
        return y == 0;
    }

    private BlockState part(Kind kind, int x, int y, int z) {
        return defaultBlockState().setValue(KIND, kind).setValue(X, x).setValue(Y, y).setValue(Z, z);
    }

    private static BlockPos origin(BlockState s, BlockPos pos) {
        return pos.offset(-s.getValue(X), -s.getValue(Y), -s.getValue(Z));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction d = ctx.getHorizontalDirection();
        BlockState console = part(Kind.CONSOLE, 2 - 2 * d.getStepX(), 0, 2 - 2 * d.getStepZ());
        BlockPos o = origin(console, ctx.getClickedPos());
        for (int x = 0; x < 5; x++) for (int y = 0; y < 4; y++) for (int z = 0; z < 5; z++) {
            BlockPos at = o.offset(x, y, z);
            if (occupied(x, y, z) && (ctx.getLevel().isOutsideBuildHeight(at) || !ctx.getLevel().getBlockState(at).canBeReplaced())) return null;
        }
        return console;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        BlockPos o = origin(state, pos);
        for (int x = 0; x < 5; x++) for (int y = 0; y < 4; y++) for (int z = 0; z < 5; z++) {
            BlockPos at = o.offset(x, y, z);
            if (occupied(x, y, z) && !at.equals(pos))
                level.setBlock(at, part(x == 2 && z == 2 ? Kind.PAD : Kind.FRAME, x, y, z), 3);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!state.is(next.getBlock())) {
            if (level.getBlockEntity(pos) instanceof StationBlockEntity be)
                net.minecraft.world.Containers.dropContents(level, pos, be.parts);
            BlockPos o = origin(state, pos);
            for (int x = 0; x < 5; x++) for (int y = 0; y < 4; y++) for (int z = 0; z < 5; z++) {
                BlockPos at = o.offset(x, y, z);
                BlockState s = level.getBlockState(at);
                if (s.is(this) && origin(s, at).equals(o)) level.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
            }
        }
        super.onRemove(state, level, pos, next, moved);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(KIND) == Kind.PAD ? new StationBlockEntity(pos, state) : null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!level.isClientSide || type != AegisMod.STATION_BE.get()) return null;
        return (l, p, st, be) -> ((StationBlockEntity) be).clientTick();
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        BlockEntity be = level.getBlockEntity(pos);
        return be != null && be.triggerEvent(id, param);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(KIND) != Kind.CONSOLE) return InteractionResult.PASS;
        if (player instanceof ServerPlayer p)
            p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new StationMenu(id, inv, pos),
                Component.translatable("block.aegis.assembly_station")), pos);
        return InteractionResult.SUCCESS;
    }

    /** The rotation socket is on the outer face of the console. */
    static Direction input(BlockState s) {
        if (s.getValue(Z) == 0) return Direction.NORTH;
        if (s.getValue(Z) == 4) return Direction.SOUTH;
        return s.getValue(X) == 0 ? Direction.WEST : Direction.EAST;
    }

    static BlockPos padOf(BlockState s, BlockPos pos) {
        return origin(s, pos).offset(2, 0, 2);
    }

    /** Reads the speed of a Create kinetic block without a compile-time dependency. */
    static boolean powered(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) return false;
        try {
            return be.getClass().getMethod("getSpeed").invoke(be) instanceof Float f && f != 0F;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }
}
