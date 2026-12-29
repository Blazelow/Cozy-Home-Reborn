package net.luckystudio.cozyhome.client;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;

public final class FluidLooks {
    public record Look(TextureAtlasSprite sprite, int color) {
    }

    public interface Provider {
        Look look(FluidState fluid, BlockAndTintGetter level, BlockPos pos);
    }

    private static Provider provider = (fluid, level, pos) -> null;

    private FluidLooks() {
    }

    public static void set(Provider loader) {
        provider = loader;
    }

    public static Look of(FluidState fluid, BlockAndTintGetter level, BlockPos pos) {
        return provider.look(fluid, level, pos);
    }
}
