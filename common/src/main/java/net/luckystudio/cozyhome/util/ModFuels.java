package net.luckystudio.cozyhome.util;

import net.luckystudio.cozyhome.CozyHome;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;

import java.util.List;
import java.util.Map;

public class ModFuels {
    private static final List<String> WOODS = List.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "bamboo",
            "fir", "pine", "maple", "redwood", "mahogany", "jacaranda", "palm", "willow", "dead", "magic", "umbran", "hellbark", "empyreal");
    private static final Map<String, Integer> TICKS = Map.ofEntries(
            Map.entry("table", 300),
            Map.entry("bench", 150),
            Map.entry("chair", 150),
            Map.entry("wall_clock", 60),
            Map.entry("grandfather_clock", 900),
            Map.entry("sofa", 600),
            Map.entry("desk", 300),
            Map.entry("drawer", 300),
            Map.entry("wall_mirror", 100),
            Map.entry("large_stump", 100));

    public static ResourceKey<ContextIntProvider> burnTime(String name) {
        for (String wood : WOODS) {
            if (!name.startsWith(wood + "_")) continue;
            Integer ticks = TICKS.get(name.substring(wood.length() + 1));
            if (ticks != null) {
                return ResourceKey.create(Registries.CONTEXT_INT_PROVIDER,
                        Identifier.fromNamespaceAndPath(CozyHome.MOD_ID, "cooking/time_" + ticks));
            }
        }
        return null;
    }
}
