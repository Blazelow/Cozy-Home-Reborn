package net.luckystudio.cozyhome.mixin;

import net.luckystudio.cozyhome.client.IrisWater;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", remap = false)
public abstract class SodiumWaterMixin {
    @Unique
    private boolean cozyhome$ourBlock;

    @Unique
    private boolean cozyhome$water;

    @Inject(method = "renderModel", at = @At("HEAD"), require = 0, remap = false)
    private void cozyhome$beginModel(BlockStateModel model, BlockState state, BlockPos pos, BlockPos origin, CallbackInfo ci) {
        this.cozyhome$ourBlock = IrisWater.isOurBlock(state);
    }

    @Inject(method = "renderModel", at = @At("TAIL"), require = 0, remap = false)
    private void cozyhome$endModel(BlockStateModel model, BlockState state, BlockPos pos, BlockPos origin, CallbackInfo ci) {
        this.cozyhome$ourBlock = false;
    }

    @Inject(method = "processQuad", at = @At("HEAD"), require = 0, remap = false)
    private void cozyhome$beginQuad(@Coerce Object quad, CallbackInfo ci) {
        this.cozyhome$water = this.cozyhome$ourBlock && IrisWater.begin(this, quad);
    }

    @ModifyArg(method = "processQuad", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/DefaultMaterials;forChunkLayer"), require = 0, remap = false)
    private ChunkSectionLayer cozyhome$waterLayer(ChunkSectionLayer layer) {
        return this.cozyhome$water ? ChunkSectionLayer.TRANSLUCENT : layer;
    }

    @Inject(method = "processQuad", at = @At("RETURN"), require = 0, remap = false)
    private void cozyhome$endQuad(@Coerce Object quad, CallbackInfo ci) {
        if (this.cozyhome$water) {
            this.cozyhome$water = false;
            IrisWater.end(this);
        }
    }
}
