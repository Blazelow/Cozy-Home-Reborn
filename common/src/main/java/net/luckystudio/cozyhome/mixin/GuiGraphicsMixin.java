package net.luckystudio.cozyhome.mixin;

import net.luckystudio.cozyhome.client.tooltip.CozyTooltip;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Inject(method = "renderTooltipInternal", at = @At("HEAD"), cancellable = true)
    private void cozyhome$cushionTooltip(Font font, List<ClientTooltipComponent> components, int mouseX, int mouseY,
                                         ClientTooltipPositioner positioner, CallbackInfo ci) {
        if (!components.isEmpty() && CozyTooltip.render((GuiGraphics) (Object) this, font, components, mouseX, mouseY, positioner)) {
            ci.cancel();
        }
    }
}
