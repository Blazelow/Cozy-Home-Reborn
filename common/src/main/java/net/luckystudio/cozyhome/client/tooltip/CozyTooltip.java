package net.luckystudio.cozyhome.client.tooltip;

import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.mixin.ClientTextTooltipAccessor;
import net.luckystudio.cozyhome.util.ModTooltips;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTextTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Vector2ic;

import java.util.List;

/** Draws the tooltips of this mod as a cushion in the colour of the item's creative category. */
public final class CozyTooltip {
    private static final int TITLE_GAP = 3;
    private static final int LABEL = 0xFFE9DCC0;
    private static final int LABEL_EDGE = 0xFF5A3A34;
    private static final int TITLE_COLOR = 0x3F251F;

    private CozyTooltip() {
    }

    public static boolean render(GuiGraphics graphics, Font font, List<ClientTooltipComponent> components, int mouseX, int mouseY,
                                 ClientTooltipPositioner positioner) {
        String category = category(components);
        if (category == null || !(components.get(0) instanceof ClientTextTooltip title)) return false;
        FormattedCharSequence name = text(title);
        int first = components.size() > 1 && components.get(1).getWidth(font) == 0 ? 2 : 1;

        int width = font.width(name) + 6;
        int height = TITLE_GAP + title.getHeight();
        for (ClientTooltipComponent component : components.subList(first, components.size())) {
            width = Math.max(width, component.getWidth(font));
            height += component.getHeight();
        }

        Vector2ic position = positioner.positionTooltip(graphics.guiWidth(), graphics.guiHeight(), mouseX, mouseY, width + 6, height + 6);
        int x = position.x() + 3;
        int y = position.y() + 3;
        ResourceLocation cushion = ResourceLocation.fromNamespaceAndPath(CozyHome.MOD_ID, "textures/gui/creative/" + category + ".png");
        int boxWidth = width + 10;
        int boxHeight = height + 9;

        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 400.0F);
        cushion(graphics, cushion, x - 5, y - 5, boxWidth, boxHeight);
        graphics.fill(x - 1, y - 2, x + width + 1, y + 11, LABEL_EDGE);
        graphics.fill(x - 2, y - 1, x + width + 2, y + 10, LABEL_EDGE);
        graphics.fill(x - 1, y - 1, x + width + 1, y + 10, LABEL);
        graphics.drawString(font, coloured(name, TITLE_COLOR), x + (width - font.width(name)) / 2, y + 1, TITLE_COLOR, false);

        int line = y + 10 + TITLE_GAP;
        for (ClientTooltipComponent component : components.subList(first, components.size())) {
            if (component instanceof ClientTextTooltip entry) {
                graphics.drawString(font, readable(text(entry)), x, line, -1, true);
            } else {
                component.renderText(font, x, line, graphics.pose().last().pose(), graphics.bufferSource());
                component.renderImage(font, x, line, graphics);
            }
            line += component.getHeight();
        }
        graphics.flush();
        graphics.pose().popPose();
        return true;
    }

    private static FormattedCharSequence text(ClientTextTooltip component) {
        return ((ClientTextTooltipAccessor) component).cozyhome$text();
    }

    private static String category(List<ClientTooltipComponent> components) {
        String[] found = new String[1];
        for (ClientTooltipComponent component : components) {
            if (!(component instanceof ClientTextTooltip entry)) continue;
            text(entry).accept((index, style, codePoint) -> {
                String insertion = style.getInsertion();
                if (insertion != null && insertion.startsWith(ModTooltips.STYLE_MARKER)) {
                    found[0] = insertion.substring(ModTooltips.STYLE_MARKER.length());
                }
                return found[0] == null;
            });
            if (found[0] != null) break;
        }
        return found[0];
    }

    private static FormattedCharSequence coloured(FormattedCharSequence text, int color) {
        return sink -> text.accept((index, style, codePoint) -> sink.accept(index, style.withColor(color), codePoint));
    }

    /** Swaps the vanilla greys, blue and red, which get lost on the fabric, for light colours. */
    private static FormattedCharSequence readable(FormattedCharSequence text) {
        return sink -> text.accept((index, style, codePoint) -> {
            TextColor color = style.getColor();
            if (color == null) return sink.accept(index, style, codePoint);
            int light = switch (color.getValue()) {
                case 0xAAAAAA -> 0xFFE2AA;
                case 0x555555 -> 0xE8CDA0;
                case 0x5555FF -> 0xFFFAF0;
                case 0xFF5555 -> 0xFFF050;
                default -> color.getValue();
            };
            return sink.accept(index, style.withColor(light), codePoint);
        });
    }

    private static void cushion(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height) {
        int[][] across = {{x, 3, 0, 3}, {x + 3, width - 6, 3, 21}, {x + width - 3, 3, 25, 3}};
        int[][] down = {{y, 3, 0, 3}, {y + 3, height - 6, 3, 18}, {y + height - 3, 3, 21, 3}};
        for (int[] column : across) {
            for (int[] row : down) {
                for (int dx = 0; dx < column[1]; dx += column[3]) {
                    for (int dy = 0; dy < row[1]; dy += row[3]) {
                        graphics.blit(texture, column[0] + dx, row[0] + dy, column[2], row[2],
                                Math.min(column[3], column[1] - dx), Math.min(row[3], row[1] - dy), 28, 24);
                    }
                }
            }
        }
    }
}
