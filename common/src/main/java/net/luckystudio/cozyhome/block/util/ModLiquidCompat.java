package net.luckystudio.cozyhome.block.util;

import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public final class ModLiquidCompat {
    private ModLiquidCompat() {}

    public static Item bucketOf(Fluid fluid) {
        ResourceKey<Item> key = fluid.getBucket();
        return key == null ? Items.AIR : BuiltInRegistries.ITEM.getValue(key);
    }

    public static ContainsBlock getLiquidFromBucket(Item item) {
        if (item == Items.WATER_BUCKET) return ContainsBlock.WATER;
        if (item == Items.LAVA_BUCKET) return ContainsBlock.LAVA;
        return getFluidFromBucket(item) == Fluids.EMPTY ? ContainsBlock.NONE : ContainsBlock.OTHER;
    }

    public static Fluid getFluidFromBucket(Item item) {
        if (!(item instanceof BucketItem bucket) || item instanceof MobBucketItem) return Fluids.EMPTY;
        Fluid fluid = bucket.getContent();
        return fluid != Fluids.EMPTY && bucketOf(fluid) == item ? fluid : Fluids.EMPTY;
    }

    public static ItemStack getFilledBucket(ContainsBlock contents, Fluid fluid) {
        return switch (contents) {
            case WATER -> new ItemStack(Items.WATER_BUCKET);
            case LAVA -> new ItemStack(Items.LAVA_BUCKET);
            case OTHER -> bucketOf(fluid) == Items.AIR ? ItemStack.EMPTY : new ItemStack(bucketOf(fluid));
            default -> ItemStack.EMPTY;
        };
    }

    public static SoundEvent getFillSound(ContainsBlock contents, Fluid fluid) {
        if (contents == ContainsBlock.LAVA) return SoundEvents.BUCKET_FILL_LAVA;
        if (contents == ContainsBlock.OTHER) return fluid.getPickupSound().orElse(SoundEvents.BUCKET_FILL);
        return SoundEvents.BUCKET_FILL;
    }

    public static SoundEvent getEmptySound(ContainsBlock contents) {
        return contents == ContainsBlock.LAVA ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
    }

    public static ContainsBlock getLiquidFromSource(BlockState state) {
        FluidState fluid = state.getFluidState();
        if (fluid.getType() == Fluids.WATER
                || state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED)
                || state.getBlock() == Blocks.WATER_CAULDRON) {
            return ContainsBlock.WATER;
        }
        if (state.getBlock() == Blocks.LAVA_CAULDRON) return ContainsBlock.LAVA;
        if (fluid.isEmpty() || !fluid.isSource()) return ContainsBlock.NONE;
        if (fluid.getType() == Fluids.LAVA) return ContainsBlock.LAVA;
        return bucketOf(fluid.getType()) == Items.AIR ? ContainsBlock.NONE : ContainsBlock.OTHER;
    }

    public static boolean isFinite(ContainsBlock contents) {
        return contents != ContainsBlock.NONE && contents != ContainsBlock.WATER;
    }
}
