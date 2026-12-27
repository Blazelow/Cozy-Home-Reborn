package net.luckystudio.cozyhome.client;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.luckystudio.cozyhome.CozyHome;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.lang.reflect.Method;
import java.util.Set;

public final class IrisWater {
    private static final Set<ResourceLocation> WATER_SPRITES = Set.of(
            ResourceLocation.withDefaultNamespace("block/water_still"),
            ResourceLocation.withDefaultNamespace("block/water_flow"),
            ResourceLocation.fromNamespaceAndPath(CozyHome.MOD_ID, "block/liquid/inset_water_still"));

    private static boolean failed;
    private static Method finderSource;
    private static Method quadSprite;
    private static Method overrideBlock;
    private static Method restoreBlock;
    private static Method blockStateIds;
    private static Object settings;
    private static Method packInUse;
    private static Object irisApi;

    private IrisWater() {
    }

    public static boolean isOurBlock(BlockState state) {
        return !failed && BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals(CozyHome.MOD_ID);
    }

    public static boolean begin(Object renderer, Object quad) {
        if (failed) return false;
        try {
            int id = waterId();
            if (id < 0) return false;
            if (finderSource == null) {
                finderSource = Class.forName("net.caffeinemc.mods.sodium.client.render.texture.SpriteFinderCache").getMethod("forBlockAtlas");
            }
            Object finder = finderSource.invoke(null);
            if (quadSprite == null) {
                for (Method method : quad.getClass().getMethods()) {
                    if (method.getName().equals("sprite") && method.getParameterCount() == 1
                            && method.getParameterTypes()[0].isAssignableFrom(finder.getClass())) {
                        quadSprite = method;
                        break;
                    }
                }
                if (quadSprite == null) throw new NoSuchMethodException("sprite");
            }
            if (!(quadSprite.invoke(quad, finder) instanceof TextureAtlasSprite sprite)
                    || !WATER_SPRITES.contains(sprite.contents().name())) {
                return false;
            }
            if (overrideBlock == null) {
                Method override = renderer.getClass().getMethod("overrideBlock", int.class);
                restoreBlock = renderer.getClass().getMethod("restoreBlock");
                overrideBlock = override;
            }
            overrideBlock.invoke(renderer, id);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            fail(error);
            return false;
        }
    }

    public static void end(Object renderer) {
        try {
            restoreBlock.invoke(renderer);
        } catch (ReflectiveOperationException | RuntimeException error) {
            fail(error);
        }
    }

    private static void fail(Throwable error) {
        failed = true;
        CozyHome.LOGGER.warn("Shader water is disabled", error);
    }

    @SuppressWarnings("unchecked")
    private static int waterId() throws ReflectiveOperationException {
        if (settings == null) {
            Class<?> type;
            try {
                type = Class.forName("net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings");
            } catch (ClassNotFoundException noIris) {
                failed = true;
                return -1;
            }
            blockStateIds = type.getMethod("getBlockStateIds");
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            packInUse = api.getMethod("isShaderPackInUse");
            irisApi = api.getMethod("getInstance").invoke(null);
            settings = type.getField("INSTANCE").get(null);
        }
        if (!(boolean) packInUse.invoke(irisApi)) return -1;
        Object2IntMap<BlockState> ids = (Object2IntMap<BlockState>) blockStateIds.invoke(settings);
        if (ids == null) return -1;
        BlockState water = Blocks.WATER.defaultBlockState();
        return ids.containsKey(water) ? ids.getInt(water) : -1;
    }
}
