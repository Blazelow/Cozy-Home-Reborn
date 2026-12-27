package net.luckystudio.cozyhome.mixin;

import net.luckystudio.cozyhome.client.creative.CreativeButtons;
import net.luckystudio.cozyhome.client.creative.CreativeCategory;
import net.luckystudio.cozyhome.item.ModItemGroups;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeScreenMixin extends EffectRenderingInventoryScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
    @Shadow
    private static CreativeModeTab selectedTab;

    @Shadow
    private float scrollOffs;

    @Unique
    private final List<AbstractButton> cozyhome$buttons = new ArrayList<>();

    private CreativeScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void cozyhome$addButtons(CallbackInfo ci) {
        this.cozyhome$buttons.clear();
        if (this.minecraft == null || this.minecraft.gameMode == null || !this.minecraft.gameMode.hasInfiniteItems()) return;
        for (AbstractButton widget : CreativeButtons.create(this.leftPos, this.topPos, () -> cozyhome$filter())) {
            this.cozyhome$buttons.add(widget);
            this.addRenderableWidget(widget);
        }
        cozyhome$refresh();
    }

    @Inject(method = "selectTab", at = @At("TAIL"))
    private void cozyhome$onSelectTab(CreativeModeTab tab, CallbackInfo ci) {
        cozyhome$refresh();
    }

    @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
    private void cozyhome$keepCarriedItem(double mouseX, double mouseY, int guiLeft, int guiTop, int button, CallbackInfoReturnable<Boolean> cir) {
        for (AbstractButton widget : this.cozyhome$buttons) {
            if (widget.visible && widget.isMouseOver(mouseX, mouseY)) cir.setReturnValue(false);
        }
    }

    @Unique
    private void cozyhome$refresh() {
        boolean ours = selectedTab == ModItemGroups.COZY_HOME;
        CreativeButtons.update(this.cozyhome$buttons, ours);
        if (ours && CreativeButtons.selected() != null) cozyhome$filter();
    }

    @Unique
    private void cozyhome$filter() {
        if (selectedTab != ModItemGroups.COZY_HOME) return;
        CreativeCategory category = CreativeButtons.selected();
        this.menu.items.clear();
        for (ItemStack stack : selectedTab.getDisplayItems()) {
            if (category == null || category.contains(stack)) this.menu.items.add(stack);
        }
        this.scrollOffs = 0.0F;
        this.menu.scrollTo(0.0F);
    }
}
