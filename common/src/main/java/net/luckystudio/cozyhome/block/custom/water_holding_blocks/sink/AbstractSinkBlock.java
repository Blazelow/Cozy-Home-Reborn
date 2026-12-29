package net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink;

import net.minecraft.world.level.material.Fluid;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.AbstractWaterHoldingBlockEntity;
import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.luckystudio.cozyhome.block.util.ModLiquidCompat;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.block.util.interfaces.WaterHoldingBlock;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
public abstract class AbstractSinkBlock extends BaseEntityBlock implements WaterHoldingBlock {

    // Boolean properties
    public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;

    // Direction properties
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    // Enum properties
    public static final EnumProperty<ContainsBlock> CONTAINS = ModProperties.CONTAINS_ANY;

    // Integer properties
    public static final IntegerProperty LEVEL = ModProperties.FILLED_LEVEL_0_3;

    public AbstractSinkBlock(BlockBehaviour.Properties settings) {
        super(settings);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(TRIGGERED, false)
                .setValue(FACING, Direction.NORTH)
                .setValue(CONTAINS, ContainsBlock.NONE)
                .setValue(LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(TRIGGERED, FACING, CONTAINS, LEVEL));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        Item item = stack.getItem();
        ContainsBlock contents = state.getValue(CONTAINS);
        int level = state.getValue(LEVEL);

        // --- 0. Check if the block has water and the item is a soup ---
        if (WaterHoldingBlock.trySoup(item, world, pos, player, hand, contents)) {
            return ItemInteractionResult.SUCCESS;
        }

        // --- 1. Filling a bucket from a full block ---
        if (item == Items.BUCKET && level == 3 && contents != ContainsBlock.NONE) {
            Fluid fluid = AbstractWaterHoldingBlockEntity.getLiquid(world, pos);
            ItemStack filledBucket = ModLiquidCompat.getFilledBucket(contents, fluid);
            if (filledBucket.isEmpty()) return WaterHoldingBlock.toggleSwitch(state, world, pos, player);
            SoundEvent soundEvent = ModLiquidCompat.getFillSound(contents, fluid);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filledBucket));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(item));
            world.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
            world.setBlock(pos, state.setValue(LEVEL, 0).setValue(CONTAINS, ContainsBlock.NONE), 3);
            world.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
            return ItemInteractionResult.SUCCESS;
        }

        // --- 2. Pouring a liquid bucket (water, lava, or Create's honey and chocolate) into the block ---
        if (ModLiquidCompat.getLiquidFromBucket(item) != ContainsBlock.NONE && level < 3) {
            ContainsBlock newContents = ModLiquidCompat.getLiquidFromBucket(item);
            SoundEvent soundEvent = ModLiquidCompat.getEmptySound(newContents);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(item));
            AbstractWaterHoldingBlockEntity.setLiquid(world, pos, ModLiquidCompat.getFluidFromBucket(item));
            world.setBlock(pos, state.setValue(LEVEL, 3).setValue(CONTAINS, newContents), 3);
            world.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
            world.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            return ItemInteractionResult.SUCCESS;
        }

        // --- 3. Using a water bottle to fill the block ---
        if (item == Items.POTION && ((contents == ContainsBlock.WATER && level < 3) || contents == ContainsBlock.NONE)) {
            PotionContents potionContentsComponent = stack.get(DataComponents.POTION_CONTENTS);
            if (potionContentsComponent != null && potionContentsComponent.is(Potions.WATER)) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(item));
                world.setBlock(pos, state.setValue(LEVEL, level + 1).setValue(CONTAINS, ContainsBlock.WATER), 3);
                world.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                world.gameEvent(null, GameEvent.FLUID_PLACE, pos);
                return ItemInteractionResult.SUCCESS;
            } else {
                return WaterHoldingBlock.toggleSwitch(state, world, pos, player);
            }
        }

        // --- 4. Filling a bottle from the block ---
        if (item == Items.GLASS_BOTTLE && contents == ContainsBlock.WATER && level > 0) {
            int newLevel = level - 1;
            ContainsBlock newContents = newLevel == 0 ? ContainsBlock.NONE : contents;
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, PotionContents.createItemStack(Items.POTION, Potions.WATER)));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(item));
            world.setBlock(pos, state.setValue(LEVEL, level - 1).setValue(CONTAINS, newContents), 3);
            world.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            world.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
            return ItemInteractionResult.SUCCESS;
        }
        return WaterHoldingBlock.toggleSwitch(state, world, pos, player);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntityTypes.SINK_BLOCK_ENTITY, SinkBlockEntity::tick);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState()
                .setValue(CONTAINS, ContainsBlock.NONE)
                .setValue(FACING, ctx.getHorizontalDirection())
                .setValue(TRIGGERED, false);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public float getLiquidLevelHeight(BlockState state) {
        int level = state.getValue(LEVEL);
        return switch (level) {
            case 1 -> 0.438f;
            case 2 -> 0.688f;
            case 3 -> 0.938f;
            default -> 0.125f;
        };
    }

    @Override
    public boolean isFull(BlockState state) {
        return state.getValue(LEVEL) == 3;
    }

    @Override
    public void addLiquid(BlockState state, Level world, BlockPos pos, BlockState pullState, Direction pullDirection) {
        ContainsBlock contains = ModLiquidCompat.getLiquidFromSource(pullState);
        if (contains == ContainsBlock.NONE) return;
        BlockPos pullPos = pos.relative(pullDirection);

        if (pullState.getBlock() == Blocks.WATER_CAULDRON) {
            LayeredCauldronBlock.lowerFillLevel(pullState, world, pullPos);
        } else if (pullState.getBlock() == Blocks.LAVA_CAULDRON) {
            world.setBlock(pullPos, Blocks.CAULDRON.defaultBlockState(), 3);
        } else if (ModLiquidCompat.isFinite(contains)) {
            world.setBlock(pullPos, Blocks.AIR.defaultBlockState(), 3);
        }

        int newLevel = ModLiquidCompat.isFinite(contains) ? 3 : Math.min(3, state.getValue(LEVEL) + 1);
        AbstractWaterHoldingBlockEntity.setLiquid(world, pos, pullState.getFluidState().getType());
        world.setBlock(pos, state.setValue(LEVEL, newLevel).setValue(CONTAINS, contains), 3);
    }

    @Override
    public void removeLiquid(BlockState state, Level world, BlockPos pos) {
        int level = state.getValue(LEVEL);
        int newLevel = Math.max(0, level - 1); // ensures level never goes below 0
        ContainsBlock contains = newLevel == 0 ? ContainsBlock.NONE : state.getValue(CONTAINS);
        world.setBlock(pos, state.setValue(LEVEL, newLevel).setValue(CONTAINS, contains), 3);
    }

    @Override
    public List<Direction> getDirectionsToPull(BlockState state) {
        Direction behind = state.getValue(FACING);
        return List.of(behind);
    }

    @Override
    public Direction pullingDirection(BlockState state, Level world, BlockPos pos) {
        for (Direction direction : getDirectionsToPull(state)) {
            BlockPos offsetPos = pos.relative(direction);
            BlockState offsetState = world.getBlockState(offsetPos);
            if (ModLiquidCompat.getLiquidFromSource(offsetState) != ContainsBlock.NONE) {
                return direction;
            }
        }
        return null;
    }

    // Handles entity effects based on the block’s fill state (LAVA, POWDER_SNOW, WATER)
    @Override
    public void stepOn(Level world, BlockPos pos, BlockState state, Entity entity) {
        ContainsBlock fillState = state.getValue(CONTAINS);

        // If block contains lava, apply burn damage and set the entity on fire
        if (fillState == ContainsBlock.LAVA && entity instanceof LivingEntity) {
            entity.hurt(world.damageSources().hotFloor(), 4.0F);
            entity.igniteForSeconds(3);
        }

        // Call the superclass method after handling custom effects
        super.stepOn(world, pos, state, entity);
    }

    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        super.animateTick(state, world, pos, random);
        if (world.getBlockEntity(pos) instanceof AbstractWaterHoldingBlockEntity blockEntity) {
            if (world.isClientSide && blockEntity.soupTime > 0) {

                // The particle ID (e.g. "supplementaries:suds") — must be registered with a factory!
                ResourceLocation id = ResourceLocation.fromNamespaceAndPath("supplementaries", "suds");
                ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.get(id);

                if (type != null) {
                    double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
                    double y = pos.getY() + getLiquidLevelHeight(state);
                    double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3;

                    world.addParticle((ParticleOptions) type, x, y, z, 0.0, 0.01, 0.0);
                }
            }
        }
    }

}
