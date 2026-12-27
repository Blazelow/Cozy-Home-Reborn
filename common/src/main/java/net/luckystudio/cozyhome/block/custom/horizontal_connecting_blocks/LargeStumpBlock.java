package net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.util.interfaces.ConnectingBlock;
import net.luckystudio.cozyhome.block.util.Connections;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
public class LargeStumpBlock extends AbstractHorizontalConnectingBlock implements ConnectingBlock {

    public static final MapCodec<LargeStumpBlock> CODEC = simpleCodec(LargeStumpBlock::new);

    @Override
    public MapCodec<LargeStumpBlock> codec() {
        return CODEC;
    }

    public static final VoxelShape TOP = Block.box(0, 10, 0, 16, 16, 16);

    public LargeStumpBlock(BlockBehaviour.Properties settings) {
        super(settings);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        VoxelShape shape = TOP;
        shape = Shapes.or(shape, Block.box(
                isConnected(state, Connections.WEST) ? 0 : 4,
                0,
                isConnected(state, Connections.NORTH) ? 0 : 4,
                isConnected(state, Connections.EAST) ? 16 : 12,
                10,
                isConnected(state, Connections.SOUTH) ? 16 : 12));

        // Chip away corners based on diagonal connections
        if (!isConnected(state, Connections.NORTH_EAST)) shape = Shapes.join(shape, Block.box(12, 0, 0, 16, 10, 4), BooleanOp.ONLY_FIRST);
        if (!isConnected(state, Connections.NORTH_WEST)) shape = Shapes.join(shape, Block.box(0, 0, 0, 4, 10, 4), BooleanOp.ONLY_FIRST);
        if (!isConnected(state, Connections.SOUTH_EAST)) shape = Shapes.join(shape, Block.box(12, 0, 12, 16, 10, 16), BooleanOp.ONLY_FIRST);
        if (!isConnected(state, Connections.SOUTH_WEST)) shape = Shapes.join(shape, Block.box(0, 0, 12, 4, 10, 16), BooleanOp.ONLY_FIRST);
        return shape;
    }

    @Override
    public boolean isMatchingBlock(BlockState targetState) {
        return targetState.getBlock() instanceof LargeStumpBlock;
    }
}
