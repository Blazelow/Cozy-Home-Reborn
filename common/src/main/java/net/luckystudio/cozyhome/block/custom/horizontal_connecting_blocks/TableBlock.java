package net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.luckystudio.cozyhome.block.util.Connections;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.mojang.serialization.MapCodec;
public class TableBlock extends AbstractHorizontalConnectingBlock implements SimpleWaterloggedBlock {
    private final Map<BlockState, VoxelShape> shapes = new ConcurrentHashMap<>();

    public static final MapCodec<TableBlock> CODEC = simpleCodec(TableBlock::new);

    @Override
    public MapCodec<TableBlock> codec() {
        return CODEC;
    }

    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final VoxelShape TABLE_TOP = Block.box(0, 14, 0, 16, 16, 16);
    public static final VoxelShape NORTH_WEST_LEG = Block.box(1, 0, 1, 3, 14, 3);
    public static final VoxelShape NORTH_EAST_LEG = Block.box(13, 0, 1, 15, 14, 3);
    public static final VoxelShape SOUTH_WEST_LEG = Block.box(1, 0, 13, 3, 14, 15);
    public static final VoxelShape SOUTH_EAST_LEG = Block.box(13, 0, 13, 15, 14, 15);

    public TableBlock(BlockBehaviour.Properties settings) {
        super(settings);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return this.shapes.computeIfAbsent(state, this::buildShape);
    }

    private VoxelShape buildShape(BlockState state) {
        VoxelShape shape = TABLE_TOP;
        // Added lower part of the table.
        shape = Shapes.or(shape, Block.box(
                isConnected(state, Connections.WEST) ? 0 : 1,
                12,
                isConnected(state, Connections.NORTH) ? 0 : 1,
                isConnected(state, Connections.EAST) ? 16 : 15,
                14,
                isConnected(state, Connections.SOUTH) ? 16 : 15));

        // Adding legs to the table.
        if (isConnected(state, Connections.NORTH) && isConnected(state, Connections.WEST) && !isConnected(state, Connections.NORTH_WEST) || !isConnected(state, Connections.NORTH) && !isConnected(state, Connections.WEST)) shape = Shapes.or(shape, NORTH_WEST_LEG);
        if (isConnected(state, Connections.NORTH) && isConnected(state, Connections.EAST) && !isConnected(state, Connections.NORTH_EAST) || !isConnected(state, Connections.NORTH) && !isConnected(state, Connections.EAST)) shape = Shapes.or(shape, NORTH_EAST_LEG);
        if (isConnected(state, Connections.SOUTH) && isConnected(state, Connections.WEST) && !isConnected(state, Connections.SOUTH_WEST) || !isConnected(state, Connections.SOUTH) && !isConnected(state, Connections.WEST)) shape = Shapes.or(shape, SOUTH_WEST_LEG);
        if (isConnected(state, Connections.SOUTH) && isConnected(state, Connections.EAST) && !isConnected(state, Connections.SOUTH_EAST) || !isConnected(state, Connections.SOUTH) && !isConnected(state, Connections.EAST)) shape = Shapes.or(shape, SOUTH_EAST_LEG);

        return shape;
    }
}