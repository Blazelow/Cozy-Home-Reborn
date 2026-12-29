package net.luckystudio.cozyhome.block.custom.water_holding_blocks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub.BathTubBlock;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.block.util.enums.DoubleLongPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LiquidBlockEntityRenderer<T extends AbstractWaterHoldingBlockEntity> implements BlockEntityRenderer<T, LiquidRenderState> {
    public LiquidBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public LiquidRenderState createRenderState() {
        return new LiquidRenderState();
    }

    @Override
    public void extractRenderState(T entity, LiquidRenderState state, float tickDelta, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(entity, state, tickDelta, cameraPos, breakProgress);
        state.sprite = null;
        BlockState block = entity.getBlockState();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !block.hasProperty(ModProperties.CONTAINS_ANY)
                || block.getValue(ModProperties.CONTAINS_ANY) != ContainsBlock.OTHER) return;
        state.tub = block.getBlock() instanceof BathTubBlock;
        if (state.tub && block.getValue(BathTubBlock.PART) != DoubleLongPart.FRONT) return;
        state.level = state.tub ? block.getValue(BathTubBlock.LEVEL) : block.getValue(ModProperties.FILLED_LEVEL_0_3);
        if (state.level == 0) return;
        FluidState fluid = entity.getLiquid().defaultFluidState();
        if (fluid.isEmpty()) return;
        if (state.tub) state.rotation = -block.getValue(BathTubBlock.FACING).toYRot();
        FluidModel model = minecraft.getModelManager().getFluidStateModelSet().get(fluid);
        BlockState liquid = fluid.createLegacyBlock();
        BlockTintSource tint = model.tintSource();
        int color = tint == null ? -1 : tint.colorInWorld(liquid, minecraft.level, entity.getBlockPos());
        state.color = (color >>> 24) == 0 ? color | 0xFF000000 : color;
        state.sprite = model.stillMaterial().sprite();
        state.light = LightCoordsUtil.pack(Math.max(LightCoordsUtil.block(state.lightCoords), liquid.getLightEmission()), LightCoordsUtil.sky(state.lightCoords));
    }

    @Override
    public void submit(LiquidRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        TextureAtlasSprite sprite = state.sprite;
        if (sprite == null) return;
        int color = state.color;
        int light = state.light;
        pose.pushPose();
        if (state.tub) {
            pose.translate(0.5F, 0.0F, 0.5F);
            pose.mulPose(Axis.YP.rotationDegrees(state.rotation));
            pose.translate(-0.5F, 0.0F, -0.5F);
        }
        boolean tub = state.tub;
        float height = tub ? (state.level == 1 ? 7 : 11) : 9 + state.level * 2;
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), (matrix, buffer) -> {
            if (tub) {
                surface(matrix, buffer, sprite, color, light, height, 2, 2, 14, 16, 2, 0, 14, 14);
                surface(matrix, buffer, sprite, color, light, height, 2, 16, 14, 30, 2, 2, 14, 16);
            } else {
                surface(matrix, buffer, sprite, color, light, height, 3, 3, 13, 13, 3, 3, 13, 13);
            }
        });
        pose.popPose();
    }

    private static void surface(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int color, int light,
                                float y, float x0, float z0, float x1, float z1, float u0, float v0, float u1, float v1) {
        vertex(pose, buffer, color, light, x0, y, z0, sprite.getU(u0 / 16), sprite.getV(v0 / 16));
        vertex(pose, buffer, color, light, x0, y, z1, sprite.getU(u0 / 16), sprite.getV(v1 / 16));
        vertex(pose, buffer, color, light, x1, y, z1, sprite.getU(u1 / 16), sprite.getV(v1 / 16));
        vertex(pose, buffer, color, light, x1, y, z0, sprite.getU(u1 / 16), sprite.getV(v0 / 16));
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, int color, int light, float x, float y, float z, float u, float v) {
        buffer.addVertex(pose, x / 16, y / 16, z / 16)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    public AABB getRenderBoundingBox(T entity) {
        return new AABB(entity.getBlockPos()).inflate(1.0);
    }
}
