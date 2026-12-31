package net.luckystudio.cozyhome.compat;

import net.luckystudio.cozyhome.compat.biomesoplenty.BiomesOPlentyWoods;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.platform.Platform;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.resources.model.ClientItemInfoLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class CompatItemModels {
    private CompatItemModels() {
    }

    public static CompletableFuture<ClientItemInfoLoader.LoadedClientInfos> filtered(CompletableFuture<ClientItemInfoLoader.LoadedClientInfos> loading) {
        if (Platform.get().isModLoaded(BiomesOPlentyWoods.MOD_ID)) return loading;
        return loading.thenApply(infos -> {
            Map<Identifier, ClientItem> contents = new HashMap<>(infos.contents());
            contents.keySet().removeIf(CompatItemModels::isAbsentWood);
            return new ClientItemInfoLoader.LoadedClientInfos(contents);
        });
    }

    private static boolean isAbsentWood(Identifier id) {
        return id.getNamespace().equals(CozyHome.MOD_ID)
                && CompatWoods.TYPES.keySet().stream().anyMatch(wood -> id.getPath().startsWith(wood + "_"))
                && !BuiltInRegistries.ITEM.containsKey(id);
    }
}
