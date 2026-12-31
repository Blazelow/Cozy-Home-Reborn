package net.luckystudio.cozyhome.block.compat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class CompatWoods {
    public static final String BIOMES_O_PLENTY = "biomesoplenty";

    public static final Map<String, CompatWoodType> TYPES = new LinkedHashMap<>();

    private static final Map<String, List<Block>> BLOCKS = new HashMap<>();

    static {
        for (String id : List.of("fir", "pine", "maple", "redwood", "mahogany", "jacaranda", "palm", "willow", "dead", "magic", "umbran", "hellbark", "empyreal")) {
            TYPES.put(id, CompatWoodType.register(id));
        }
    }

    private CompatWoods() {
    }

    public static void add(String kind, Block block) {
        BLOCKS.computeIfAbsent(kind, key -> new ArrayList<>()).add(block);
    }

    public static List<Block> of(String kind) {
        return BLOCKS.getOrDefault(kind, List.of());
    }

    public static Block[] with(Block[] base, String... kinds) {
        List<Block> all = new ArrayList<>(Arrays.asList(base));
        for (String kind : kinds) all.addAll(of(kind));
        return all.toArray(Block[]::new);
    }

    public static Item[] items(Item[] base, String... kinds) {
        List<Item> all = new ArrayList<>(Arrays.asList(base));
        for (String kind : kinds) of(kind).forEach(block -> all.add(block.asItem()));
        return all.toArray(Item[]::new);
    }
}
