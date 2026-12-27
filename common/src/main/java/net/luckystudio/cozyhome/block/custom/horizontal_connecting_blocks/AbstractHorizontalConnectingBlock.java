package net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

import net.luckystudio.cozyhome.block.util.Connections;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.interfaces.AllSidesConnectingBlock;
import org.jetbrains.annotations.Nullable;
public abstract class AbstractHorizontalConnectingBlock extends Block implements SimpleWaterloggedBlock, AllSidesConnectingBlock {
    public static final IntegerProperty CONNECTIONS = ModProperties.CONNECTIONS;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public AbstractHorizontalConnectingBlock(BlockBehaviour.Properties settings) {
        super(settings);
        this.registerDefaultState(
                this.stateDefinition.any()
                        .setValue(CONNECTIONS, 0)
                        .setValue(WATERLOGGED, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONNECTIONS, WATERLOGGED);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState state = this.defaultBlockState();
        BlockPos pos = ctx.getClickedPos();
        LevelReader world = ctx.getLevel();
        FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
        boolean bl = fluidState.getType() == Fluids.WATER;
        return state
                .setValue(CONNECTIONS, connectionsAt(state, world, pos))
                .setValue(WATERLOGGED, bl);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess tickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            tickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        return state.setValue(CONNECTIONS, connectionsAt(state, world, pos));
    }

    private int connectionsAt(BlockState state, LevelReader world, BlockPos pos) {
        int mask = 0;
        if (connectsTo(state, world, pos.north())) mask |= Connections.NORTH;
        if (connectsTo(state, world, pos.east())) mask |= Connections.EAST;
        if (connectsTo(state, world, pos.south())) mask |= Connections.SOUTH;
        if (connectsTo(state, world, pos.west())) mask |= Connections.WEST;
        if (Connections.hasAll(mask, Connections.NORTH | Connections.EAST) && connectsTo(state, world, pos.north().east())) mask |= Connections.NORTH_EAST;
        if (Connections.hasAll(mask, Connections.SOUTH | Connections.EAST) && connectsTo(state, world, pos.south().east())) mask |= Connections.SOUTH_EAST;
        if (Connections.hasAll(mask, Connections.SOUTH | Connections.WEST) && connectsTo(state, world, pos.south().west())) mask |= Connections.SOUTH_WEST;
        if (Connections.hasAll(mask, Connections.NORTH | Connections.WEST) && connectsTo(state, world, pos.north().west())) mask |= Connections.NORTH_WEST;
        return Connections.index(mask);
    }

    private boolean connectsTo(BlockState state, LevelReader world, BlockPos target) {
        return isMatchingBlock(state, world.getBlockState(target));
    }

    public static boolean isConnected(BlockState state, int side) {
        return Connections.hasAll(Connections.mask(state.getValue(CONNECTIONS)), side);
    }

    @Override
    public boolean isMatchingBlock(BlockState state, BlockState targetState) {
        return targetState.getBlock() == this;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(CONNECTIONS, Connections.rotate(state.getValue(CONNECTIONS), rotation));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(CONNECTIONS, Connections.mirror(state.getValue(CONNECTIONS), mirror));
    }
}
