package net.luckystudio.cozyhome.mixin;

import net.luckystudio.cozyhome.client.SunGlare;
import net.minecraft.resources.Identifier;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlock;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    private boolean isHidden;

    @Shadow
    private void extractCameraOverlays(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void extractOverlayMessage(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void cozyhome$onlyScopeThroughTelescope(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (this.minecraft.player == null || this.isHidden || this.minecraft.gui.screen() instanceof ChatScreen
                || !this.minecraft.options.getCameraType().isFirstPerson()
                || !TelescopeBlock.isLookingThrough(this.minecraft.player)) return;
        this.minecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden = false;
        this.extractCameraOverlays(graphics, deltaTracker);
        graphics.nextStratum();
        this.extractOverlayMessage(graphics, deltaTracker);
        ci.cancel();
    }

    @Shadow
    private void extractTextureOverlay(GuiGraphicsExtractor graphics, Identifier texture, float alpha) {
    }

    @Inject(method = "extractCameraOverlays", at = @At("TAIL"))
    private void cozyhome$sunGlare(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        float glare = SunGlare.strength();
        if (glare <= 0.0F || this.minecraft.player == null) return;
        this.extractTextureOverlay(graphics, Identifier.fromNamespaceAndPath("cozyhome", "textures/gui/sun_glare.png"), glare * 0.85F);
        int hurt = this.minecraft.player.hurtTime;
        if (glare > 0.9F && hurt > 0) graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), Math.min(hurt, 10) * 9 << 24 | 0xFF7A18);
    }
}
