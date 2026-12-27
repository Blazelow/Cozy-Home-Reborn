package net.luckystudio.cozyhome.mixin;

import net.luckystudio.cozyhome.client.SunGlare;
import net.minecraft.resources.ResourceLocation;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlock;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    private void renderCameraOverlays(GuiGraphics graphics, DeltaTracker deltaTracker) {
    }

    @Shadow
    private void renderOverlayMessage(GuiGraphics graphics, DeltaTracker deltaTracker) {
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void cozyhome$onlyScopeThroughTelescope(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (this.minecraft.player == null || this.minecraft.options.hideGui || this.minecraft.screen instanceof ChatScreen
                || !this.minecraft.options.getCameraType().isFirstPerson()
                || !TelescopeBlock.isLookingThrough(this.minecraft.player)) return;
        this.renderCameraOverlays(graphics, deltaTracker);
        this.renderOverlayMessage(graphics, deltaTracker);
        ci.cancel();
    }

    @Shadow
    private void renderTextureOverlay(GuiGraphics graphics, ResourceLocation texture, float alpha) {
    }

    @Inject(method = "renderCameraOverlays", at = @At("TAIL"))
    private void cozyhome$sunGlare(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        float glare = SunGlare.strength();
        if (glare <= 0.0F || this.minecraft.player == null) return;
        this.renderTextureOverlay(graphics, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/gui/sun_glare.png"), glare * 0.85F);
        int hurt = this.minecraft.player.hurtTime;
        if (glare > 0.9F && hurt > 0) graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), Math.min(hurt, 10) * 9 << 24 | 0xFF7A18);
    }
}
