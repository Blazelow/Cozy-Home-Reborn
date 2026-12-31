package net.luckystudio.cozyhome.client;
import net.luckystudio.cozyhome.block.compat.CompatWoods;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

import net.luckystudio.cozyhome.block.ModBlocks;
import net.luckystudio.cozyhome.block.util.ModBlockUtilities;
import net.luckystudio.cozyhome.item.ModItems;
import net.luckystudio.cozyhome.util.ModColorHandler;

public class ModRenderLayers {

    /** Tints the blocks that can hold water (or other liquids) with the colour of what they hold. */
    private static final BlockTintSource CONTAINS_TINT = new BlockTintSource() {
        @Override
        public int color(BlockState state) {
            return -1;
        }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            return ModBlockUtilities.getColorFromContainsState(state, level, pos);
        }
    };

    /** Tints the blocks that are dyed through their block entity. */
    private static final BlockTintSource DYED_TINT = new BlockTintSource() {
        @Override
        public int color(BlockState state) {
            return -17170434;
        }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            return ModColorHandler.getBlockColor(level.getBlockEntity(pos), -17170434);
        }
    };

    public static List<BlockTintSource> containsTintSources() {
        return List.of(CONTAINS_TINT);
    }

    public static List<BlockTintSource> dyedTintSources() {
        return List.of(DYED_TINT);
    }

    /** Items that are tinted with the dye colour stored in the stack, used to generate the item definitions. */
    public static Item[] dyedItemList() {
        return dyedItems();
    }

    public static Block[] containsBlocks() {
        return CompatWoods.with(new Block[]{
                ModBlocks.OAK_SINK_COUNTER,
                ModBlocks.SPRUCE_SINK_COUNTER,
                ModBlocks.BIRCH_SINK_COUNTER,
                ModBlocks.JUNGLE_SINK_COUNTER,
                ModBlocks.ACACIA_SINK_COUNTER,
                ModBlocks.DARK_OAK_SINK_COUNTER,
                ModBlocks.MANGROVE_SINK_COUNTER,
                ModBlocks.CHERRY_SINK_COUNTER,
                ModBlocks.BAMBOO_SINK_COUNTER,
                ModBlocks.CRIMSON_SINK_COUNTER,
                ModBlocks.WARPED_SINK_COUNTER,
                ModBlocks.STONE_BRICK_SINK,
                ModBlocks.MOSSY_STONE_BRICK_SINK,
                ModBlocks.GRANITE_SINK,
                ModBlocks.DIORITE_SINK,
                ModBlocks.ANDESITE_SINK,
                ModBlocks.DEEPSLATE_SINK,
                ModBlocks.CALCITE_SINK,
                ModBlocks.TUFF_SINK,
                ModBlocks.BRICK_SINK,
                ModBlocks.MUD_SINK,
                ModBlocks.SANDSTONE_SINK,
                ModBlocks.RED_SANDSTONE_SINK,
                ModBlocks.PRISMARINE_SINK,
                ModBlocks.NETHER_BRICK_SINK,
                ModBlocks.RED_NETHER_BRICK_SINK,
                ModBlocks.BLACKSTONE_SINK,
                ModBlocks.ENDSTONE_SINK,
                ModBlocks.PURPUR_SINK,
                ModBlocks.IRON_SINK,
                ModBlocks.GOLD_SINK,
                ModBlocks.STONE_BRICK_BATHTUB,
                ModBlocks.MOSSY_STONE_BRICK_BATHTUB,
                ModBlocks.GRANITE_BATHTUB,
                ModBlocks.DIORITE_BATHTUB,
                ModBlocks.ANDESITE_BATHTUB,
                ModBlocks.DEEPSLATE_BATHTUB,
                ModBlocks.CALCITE_BATHTUB,
                ModBlocks.TUFF_BATHTUB,
                ModBlocks.BRICK_BATHTUB,
                ModBlocks.MUD_BATHTUB,
                ModBlocks.SANDSTONE_BATHTUB,
                ModBlocks.RED_SANDSTONE_BATHTUB,
                ModBlocks.PRISMARINE_BATHTUB,
                ModBlocks.NETHER_BRICK_BATHTUB,
                ModBlocks.RED_NETHER_BRICK_BATHTUB,
                ModBlocks.BLACKSTONE_BATHTUB,
                ModBlocks.ENDSTONE_BATHTUB,
                ModBlocks.PURPUR_BATHTUB,
                ModBlocks.IRON_BATHTUB,
                ModBlocks.GOLD_BATHTUB,
                ModBlocks.STONE_BRICK_FOUNTAIN,
                ModBlocks.STONE_BRICK_FOUNTAIN_SPOUT,
                ModBlocks.MOSSY_STONE_BRICK_FOUNTAIN,
                ModBlocks.MOSSY_STONE_BRICK_FOUNTAIN_SPOUT,
                ModBlocks.GRANITE_FOUNTAIN,
                ModBlocks.GRANITE_FOUNTAIN_SPOUT,
                ModBlocks.DIORITE_FOUNTAIN,
                ModBlocks.DIORITE_FOUNTAIN_SPOUT,
                ModBlocks.ANDESITE_FOUNTAIN,
                ModBlocks.ANDESITE_FOUNTAIN_SPOUT,
                ModBlocks.DEEPSLATE_FOUNTAIN,
                ModBlocks.DEEPSLATE_FOUNTAIN_SPOUT,
                ModBlocks.CALCITE_FOUNTAIN,
                ModBlocks.CALCITE_FOUNTAIN_SPOUT,
                ModBlocks.TUFF_FOUNTAIN,
                ModBlocks.TUFF_FOUNTAIN_SPOUT,
                ModBlocks.BRICK_FOUNTAIN,
                ModBlocks.BRICK_FOUNTAIN_SPOUT,
                ModBlocks.MUD_FOUNTAIN,
                ModBlocks.MUD_FOUNTAIN_SPOUT,
                ModBlocks.SANDSTONE_FOUNTAIN,
                ModBlocks.SANDSTONE_FOUNTAIN_SPOUT,
                ModBlocks.RED_SANDSTONE_FOUNTAIN,
                ModBlocks.RED_SANDSTONE_FOUNTAIN_SPOUT,
                ModBlocks.PRISMARINE_FOUNTAIN,
                ModBlocks.PRISMARINE_FOUNTAIN_SPOUT,
                ModBlocks.NETHER_BRICK_FOUNTAIN,
                ModBlocks.NETHER_BRICK_FOUNTAIN_SPOUT,
                ModBlocks.RED_NETHER_BRICK_FOUNTAIN,
                ModBlocks.RED_NETHER_BRICK_FOUNTAIN_SPOUT,
                ModBlocks.BLACKSTONE_FOUNTAIN,
                ModBlocks.BLACKSTONE_FOUNTAIN_SPOUT,
                ModBlocks.ENDSTONE_FOUNTAIN,
                ModBlocks.ENDSTONE_FOUNTAIN_SPOUT,
                ModBlocks.PURPUR_FOUNTAIN,
                ModBlocks.PURPUR_FOUNTAIN_SPOUT,
                ModBlocks.FALLING_LIQUID
        }, "sink_counter");
    }

    public static Block[] dyedBlocks() {
        return CompatWoods.with(new Block[]{
                ModBlocks.TENT,
                ModBlocks.OAK_FOOTSTOOL,
                ModBlocks.SPRUCE_FOOTSTOOL,
                ModBlocks.BIRCH_FOOTSTOOL,
                ModBlocks.JUNGLE_FOOTSTOOL,
                ModBlocks.ACACIA_FOOTSTOOL,
                ModBlocks.DARK_OAK_FOOTSTOOL,
                ModBlocks.MANGROVE_FOOTSTOOL,
                ModBlocks.CHERRY_FOOTSTOOL,
                ModBlocks.BAMBOO_FOOTSTOOL,
                ModBlocks.CRIMSON_FOOTSTOOL,
                ModBlocks.WARPED_FOOTSTOOL,
                ModBlocks.OAK_COUCH,
                ModBlocks.SPRUCE_COUCH,
                ModBlocks.BIRCH_COUCH,
                ModBlocks.JUNGLE_COUCH,
                ModBlocks.ACACIA_COUCH,
                ModBlocks.DARK_OAK_COUCH,
                ModBlocks.MANGROVE_COUCH,
                ModBlocks.CHERRY_COUCH,
                ModBlocks.BAMBOO_COUCH,
                ModBlocks.CRIMSON_COUCH,
                ModBlocks.WARPED_COUCH,
                ModBlocks.OAK_LAMP,
                ModBlocks.SPRUCE_LAMP,
                ModBlocks.BIRCH_LAMP,
                ModBlocks.JUNGLE_LAMP,
                ModBlocks.ACACIA_LAMP,
                ModBlocks.DARK_OAK_LAMP,
                ModBlocks.MANGROVE_LAMP,
                ModBlocks.CHERRY_LAMP,
                ModBlocks.BAMBOO_LAMP,
                ModBlocks.CRIMSON_LAMP,
                ModBlocks.WARPED_LAMP,
                ModBlocks.IRON_LAMP,
                ModBlocks.GLASS_LAMP,
                ModBlocks.UNDEAD_LAMP,
                ModBlocks.OMINOUS_LAMP
        }, "footstool", "couch", "lamp");
    }

    private static Item[] dyedItems() {
        return CompatWoods.items(new Item[]{
                ModBlocks.TENT.asItem(),
                ModBlocks.OAK_FOOTSTOOL.asItem(),
                ModBlocks.SPRUCE_FOOTSTOOL.asItem(),
                ModBlocks.BIRCH_FOOTSTOOL.asItem(),
                ModBlocks.JUNGLE_FOOTSTOOL.asItem(),
                ModBlocks.ACACIA_FOOTSTOOL.asItem(),
                ModBlocks.DARK_OAK_FOOTSTOOL.asItem(),
                ModBlocks.MANGROVE_FOOTSTOOL.asItem(),
                ModBlocks.CHERRY_FOOTSTOOL.asItem(),
                ModBlocks.BAMBOO_FOOTSTOOL.asItem(),
                ModBlocks.CRIMSON_FOOTSTOOL.asItem(),
                ModBlocks.WARPED_FOOTSTOOL.asItem(),
                ModItems.CUSHION,
                ModBlocks.OAK_COUCH.asItem(),
                ModBlocks.SPRUCE_COUCH.asItem(),
                ModBlocks.BIRCH_COUCH.asItem(),
                ModBlocks.JUNGLE_COUCH.asItem(),
                ModBlocks.ACACIA_COUCH.asItem(),
                ModBlocks.DARK_OAK_COUCH.asItem(),
                ModBlocks.MANGROVE_COUCH.asItem(),
                ModBlocks.CHERRY_COUCH.asItem(),
                ModBlocks.BAMBOO_COUCH.asItem(),
                ModBlocks.CRIMSON_COUCH.asItem(),
                ModBlocks.WARPED_COUCH.asItem(),
                ModBlocks.OAK_LAMP.asItem(),
                ModBlocks.SPRUCE_LAMP.asItem(),
                ModBlocks.BIRCH_LAMP.asItem(),
                ModBlocks.JUNGLE_LAMP.asItem(),
                ModBlocks.ACACIA_LAMP.asItem(),
                ModBlocks.DARK_OAK_LAMP.asItem(),
                ModBlocks.MANGROVE_LAMP.asItem(),
                ModBlocks.CHERRY_LAMP.asItem(),
                ModBlocks.BAMBOO_LAMP.asItem(),
                ModBlocks.CRIMSON_LAMP.asItem(),
                ModBlocks.WARPED_LAMP.asItem(),
                ModBlocks.IRON_LAMP.asItem(),
                ModBlocks.GLASS_LAMP.asItem(),
                ModBlocks.UNDEAD_LAMP.asItem(),
                ModBlocks.OMINOUS_LAMP.asItem()
        }, "footstool", "couch", "lamp");
    }
}
