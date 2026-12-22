package net.luckystudio.cozyhome.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.Unit;

public final class CrumblingParts {
    private CrumblingParts() {
    }

    public static void submit(SubmitNodeCollector collector, ModelPart part, PoseStack poseStack, RenderType renderType,
                              int light, int overlay, ModelFeatureRenderer.CrumblingOverlay crumbling) {
        if (crumbling == null) return;
        Model.Simple model = new Model.Simple(part, id -> renderType);
        collector.order(1).submitCrumblingOverlay(model, Unit.INSTANCE, poseStack, renderType, light, overlay, -1, crumbling);
    }
}
