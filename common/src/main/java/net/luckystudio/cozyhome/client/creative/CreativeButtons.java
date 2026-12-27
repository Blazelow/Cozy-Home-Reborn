package net.luckystudio.cozyhome.client.creative;

import net.luckystudio.cozyhome.CozyHome;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public final class CreativeButtons {
    private static final int SHOWN = 7;
    private static final int STEP = 23;

    private static CreativeCategory selected;
    private static int offset;

    private CreativeButtons() {
    }

    public static CreativeCategory selected() {
        return selected;
    }

    public static List<AbstractButton> create(int left, int top, Runnable filterChanged) {
        List<AbstractButton> buttons = new ArrayList<>();
        int first = top - 15;
        for (CreativeCategory category : CreativeCategory.values()) {
            buttons.add(new CategoryButton(left - 30, first, category, button -> {
                selected = selected == category ? null : category;
                filterChanged.run();
            }));
        }
        buttons.add(new ArrowButton(left - 30, top - 28, -1, button -> scroll(buttons, -1)));
        buttons.add(new ArrowButton(left - 30, top + 149, 1, button -> scroll(buttons, 1)));
        return buttons;
    }

    public static void update(List<AbstractButton> buttons, boolean shown) {
        for (AbstractButton button : buttons) {
            if (button instanceof CategoryButton entry) {
                int slot = entry.category.ordinal() - offset;
                entry.visible = shown && slot >= 0 && slot < SHOWN;
                entry.setY(entry.first + slot * STEP);
            } else if (button instanceof ArrowButton arrow) {
                arrow.visible = shown;
                arrow.active = arrow.direction < 0 ? offset > 0 : offset < lastOffset();
            }
        }
    }

    private static void scroll(List<AbstractButton> buttons, int direction) {
        offset = Math.max(0, Math.min(lastOffset(), offset + direction));
        update(buttons, true);
    }

    private static int lastOffset() {
        return CreativeCategory.values().length - SHOWN;
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(CozyHome.MOD_ID, "textures/gui/creative/" + name + ".png");
    }

    private static final class CategoryButton extends AbstractButton {
        private final CreativeCategory category;
        private final Consumer<CategoryButton> action;
        private final int first;

        private CategoryButton(int x, int y, CreativeCategory category, Consumer<CategoryButton> action) {
            super(x, y, 28, 24, category.title());
            this.category = category;
            this.action = action;
            this.first = y;
            setTooltip(Tooltip.create(category.title()));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            action.accept(this);
            setFocused(false);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            boolean active = selected == category;
            int x = active ? getX() - 2 : getX();
            String name = category.name().toLowerCase(Locale.ROOT);
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture(active ? name + "_selected" : name), x, getY(), 0, 0, width, height, width, height);
            if (isHovered()) graphics.fill(x + 2, getY() + 2, x + width - 2, getY() + height - 2, 0x30FFFFFF);
            graphics.item(category.icon(), x + 6, getY() + 4);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    private static final class ArrowButton extends AbstractButton {
        private final int direction;
        private final Consumer<ArrowButton> action;

        private ArrowButton(int x, int y, int direction, Consumer<ArrowButton> action) {
            super(x, y, 28, 11, Component.translatable(direction < 0 ? "cozyhome.creative.up" : "cozyhome.creative.down"));
            this.direction = direction;
            this.action = action;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            action.accept(this);
            setFocused(false);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture(direction < 0 ? "arrow_up" : "arrow_down"), getX(), getY(), 0, 0, width, height, width, height);
            if (!active) graphics.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, 0x90202020);
            else if (isHovered()) graphics.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, 0x40FFFFFF);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
