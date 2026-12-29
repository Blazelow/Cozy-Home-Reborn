package net.luckystudio.cozyhome.mixin;

import net.luckystudio.cozyhome.client.tooltip.CozyTooltip;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** NeoForge adds an overload with the item stack and calls that one, so both are covered. */
@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {
    @Inject(method = "tooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;I)V", at = @At("HEAD"), cancellable = true)
    private void cozyhome$cushionTooltip(Font font, List<ClientTooltipComponent> components, int mouseX, int mouseY,
            ClientTooltipPositioner positioner, Identifier style, int extraSpaceAfter, CallbackInfo ci) {
        cozyhome$render(font, components, mouseX, mouseY, positioner, ci);
    }

    @Inject(method = "tooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;ILnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void cozyhome$cushionItemTooltip(Font font, List<ClientTooltipComponent> components, int mouseX, int mouseY,
            ClientTooltipPositioner positioner, Identifier style, int extraSpaceAfter, ItemStack stack, CallbackInfo ci) {
        cozyhome$render(font, components, mouseX, mouseY, positioner, ci);
    }

    @Unique
    private void cozyhome$render(Font font, List<ClientTooltipComponent> components, int mouseX, int mouseY,
                                 ClientTooltipPositioner positioner, CallbackInfo ci) {
        if (!components.isEmpty() && CozyTooltip.render((GuiGraphicsExtractor) (Object) this, font, components, mouseX, mouseY, positioner)) {
            ci.cancel();
        }
    }
}
