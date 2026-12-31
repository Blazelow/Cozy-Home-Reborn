package net.luckystudio.cozyhome.client.creative;

import net.luckystudio.cozyhome.block.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.function.Supplier;

public enum CreativeCategory {
    BATHTUBS(() -> ModBlocks.STONE_BRICK_BATHTUB),
    BENCHES(() -> ModBlocks.OAK_BENCH),
    CHAIRS(() -> ModBlocks.OAK_CHAIR),
    CHIMNEYS(() -> ModBlocks.STONE_BRICK_CHIMNEY),
    COUCHES(() -> ModBlocks.OAK_COUCH),
    COUNTERS(() -> ModBlocks.OAK_COUNTER),
    DESKS(() -> ModBlocks.OAK_DESK),
    DRAWERS(() -> ModBlocks.OAK_DRAWER),
    FOOTSTOOLS(() -> ModBlocks.OAK_FOOTSTOOL),
    FOUNTAIN_SPOUTS(() -> ModBlocks.STONE_BRICK_FOUNTAIN_SPOUT),
    FOUNTAINS(() -> ModBlocks.STONE_BRICK_FOUNTAIN),
    GRANDFATHER_CLOCKS(() -> ModBlocks.OAK_GRANDFATHER_CLOCK),
    LAMPS(() -> ModBlocks.OAK_LAMP),
    MIRROR_STANDS(() -> ModBlocks.OAK_MIRROR_STAND),
    SINK_COUNTERS(() -> ModBlocks.OAK_SINK_COUNTER),
    SINKS(() -> ModBlocks.STONE_BRICK_SINK),
    SOFAS(() -> ModBlocks.OAK_SOFA),
    STORAGE_COUNTERS(() -> ModBlocks.OAK_STORAGE_COUNTER),
    STUMP_CHAIRS(() -> ModBlocks.STUMP_CHAIR),
    STUMPS(() -> ModBlocks.OAK_LARGE_STUMP),
    TABLES(() -> ModBlocks.OAK_TABLE),
    TELESCOPE(() -> ModBlocks.TELESCOPE),
    TENTS(() -> ModBlocks.TENT),
    TOOL_RACKS(() -> ModBlocks.OAK_TOOL_RACK),
    WALL_CLOCKS(() -> ModBlocks.OAK_WALL_CLOCK),
    WALL_MIRRORS(() -> ModBlocks.OAK_WALL_MIRROR);

    private final Supplier<ItemLike> icon;

    CreativeCategory(Supplier<ItemLike> icon) {
        this.icon = icon;
    }

    public ItemStack icon() {
        return new ItemStack(icon.get());
    }

    public Component title() {
        return Component.translatable("cozyhome.creative." + name().toLowerCase(java.util.Locale.ROOT));
    }

    public boolean contains(ItemStack stack) {
        return of(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath()) == this;
    }

    public static CreativeCategory of(String path) {
        if (ends(path, "stump_chair")) return STUMP_CHAIRS;
        if (ends(path, "_large_stump")) return STUMPS;
        if (ends(path, "_storage_counter")) return STORAGE_COUNTERS;
        if (ends(path, "_sink_counter")) return SINK_COUNTERS;
        if (ends(path, "_chair")) return CHAIRS;
        if (ends(path, "_sofa", "cushion")) return SOFAS;
        if (ends(path, "_couch")) return COUCHES;
        if (ends(path, "_bench")) return BENCHES;
        if (ends(path, "_footstool")) return FOOTSTOOLS;
        if (ends(path, "_table")) return TABLES;
        if (ends(path, "_desk")) return DESKS;
        if (ends(path, "_counter")) return COUNTERS;
        if (ends(path, "_drawer")) return DRAWERS;
        if (ends(path, "_tool_rack")) return TOOL_RACKS;
        if (ends(path, "_sink")) return SINKS;
        if (ends(path, "_bathtub")) return BATHTUBS;
        if (ends(path, "_fountain")) return FOUNTAINS;
        if (ends(path, "_fountain_spout")) return FOUNTAIN_SPOUTS;
        if (ends(path, "_lamp")) return LAMPS;
        if (ends(path, "_chimney")) return CHIMNEYS;
        if (ends(path, "_wall_clock")) return WALL_CLOCKS;
        if (ends(path, "_grandfather_clock")) return GRANDFATHER_CLOCKS;
        if (ends(path, "_wall_mirror")) return WALL_MIRRORS;
        if (ends(path, "_mirror_stand")) return MIRROR_STANDS;
        if (ends(path, "telescope")) return TELESCOPE;
        return TENTS;
    }

    private static boolean ends(String path, String... suffixes) {
        for (String suffix : suffixes) {
            if (path.endsWith(suffix)) return true;
        }
        return false;
    }
}
