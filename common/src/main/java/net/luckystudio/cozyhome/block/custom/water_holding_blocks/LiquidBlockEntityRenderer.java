package net.luckystudio.cozyhome.block.custom.water_holding_blocks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub.BathTubBlock;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.block.util.enums.DoubleLongPart;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.client.FluidLooks;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;

/** Draws the surface of the liquids that have no model of their own, with the texture and tint of the fluid. */
public class LiquidBlockEntityRenderer<T extends AbstractWaterHoldingBlockEntity> implements BlockEntityRenderer<T> {
    public LiquidBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(T blockEntity, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = blockEntity.getBlockState();
        if (blockEntity.getLevel() == null || !state.hasProperty(ModProperties.CONTAINS_ANY)
                || state.getValue(ModProperties.CONTAINS_ANY) != ContainsBlock.OTHER) return;
        boolean tub = state.getBlock() instanceof BathTubBlock;
        if (tub && state.getValue(BathTubBlock.PART) != DoubleLongPart.FRONT) return;
        int level = tub ? state.getValue(BathTubBlock.LEVEL) : state.getValue(ModProperties.FILLED_LEVEL_0_3);
        if (level == 0) return;
        FluidState fluid = blockEntity.getLiquid().defaultFluidState();
        if (fluid.isEmpty()) return;
        BlockPos pos = blockEntity.getBlockPos();
        FluidLooks.Look look = FluidLooks.of(fluid, blockEntity.getLevel(), pos);
        if (look == null) return;
        int glow = fluid.createLegacyBlock().getLightEmission();
        int packed = LightTexture.pack(Math.max(LightTexture.block(light), glow), LightTexture.sky(light));
        int color = (look.color() >>> 24) == 0 ? look.color() | 0xFF000000 : look.color();
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS));

        pose.pushPose();
        if (tub) {
            pose.translate(0.5F, 0.0F, 0.5F);
            pose.mulPose(Axis.YP.rotationDegrees(-state.getValue(BathTubBlock.FACING).toYRot()));
            pose.translate(-0.5F, 0.0F, -0.5F);
            float height = level == 1 ? 7 : 11;
            surface(pose, buffer, look.sprite(), color, packed, overlay, height, 2, 2, 14, 16, 2, 0, 14, 14);
            surface(pose, buffer, look.sprite(), color, packed, overlay, height, 2, 16, 14, 30, 2, 2, 14, 16);
        } else {
            float height = 9 + level * 2;
            surface(pose, buffer, look.sprite(), color, packed, overlay, height, 3, 3, 13, 13, 3, 3, 13, 13);
        }
        pose.popPose();
    }

    private static void surface(PoseStack pose, VertexConsumer buffer, TextureAtlasSprite sprite, int color, int light, int overlay,
                                float y, float x0, float z0, float x1, float z1, float u0, float v0, float u1, float v1) {
        vertex(pose, buffer, color, light, overlay, x0, y, z0, sprite.getU(u0 / 16), sprite.getV(v0 / 16));
        vertex(pose, buffer, color, light, overlay, x0, y, z1, sprite.getU(u0 / 16), sprite.getV(v1 / 16));
        vertex(pose, buffer, color, light, overlay, x1, y, z1, sprite.getU(u1 / 16), sprite.getV(v1 / 16));
        vertex(pose, buffer, color, light, overlay, x1, y, z0, sprite.getU(u1 / 16), sprite.getV(v0 / 16));
    }

    private static void vertex(PoseStack pose, VertexConsumer buffer, int color, int light, int overlay, float x, float y, float z, float u, float v) {
        buffer.addVertex(pose.last(), x / 16, y / 16, z / 16)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose.last(), 0.0F, 1.0F, 0.0F);
    }

    public AABB getRenderBoundingBox(T blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(1.0);
    }
}
