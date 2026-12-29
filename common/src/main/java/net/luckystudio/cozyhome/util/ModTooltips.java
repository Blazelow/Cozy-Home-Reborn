package net.luckystudio.cozyhome.util;

import net.luckystudio.cozyhome.block.custom.chimneys.ChimneyBlock;
import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.GrandfatherClockBlock;
import net.luckystudio.cozyhome.block.custom.clocks.wall_clock.WallClockBlock;
import net.luckystudio.cozyhome.block.custom.counters.CounterBlock;
import net.luckystudio.cozyhome.block.custom.counters.StorageCounterBlock;
import net.luckystudio.cozyhome.block.custom.drawers.DeskBlock;
import net.luckystudio.cozyhome.block.custom.drawers.DrawerBlock;
import net.luckystudio.cozyhome.block.custom.fountains.FountainBlock;
import net.luckystudio.cozyhome.block.custom.fountains.FountainSpoutBlock;
import net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks.LargeStumpBlock;
import net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks.ShelfTableBlock;
import net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks.TableBlock;
import net.luckystudio.cozyhome.block.custom.lamps.AbstractLampBlock;
import net.luckystudio.cozyhome.block.custom.mirror_stands.MirrorStandBlock;
import net.luckystudio.cozyhome.block.custom.seatable.StumpChairBlock;
import net.luckystudio.cozyhome.block.custom.seatable.benches.BenchBlock;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairBlock;
import net.luckystudio.cozyhome.block.custom.seatable.couches.CouchBlock;
import net.luckystudio.cozyhome.block.custom.seatable.footstool.FootstoolBlock;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlock;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlock;
import net.luckystudio.cozyhome.block.custom.tent.TentBlock;
import net.luckystudio.cozyhome.block.custom.toolrack.ToolRackBlock;
import net.luckystudio.cozyhome.block.custom.wall_mirrors.WallMirrorBlock;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub.BathTubBlock;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink.AbstractSinkBlock;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink.SinkCounterBlock;
import net.luckystudio.cozyhome.client.creative.CreativeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Block;

import java.util.Locale;
import java.util.function.Consumer;

public final class ModTooltips {
    private ModTooltips() {
    }

    public static final String STYLE_MARKER = "cozyhome:";

    public static void append(Block block, Consumer<Component> out) {
        lines(block, marked(out, CreativeCategory.of(BuiltInRegistries.BLOCK.getKey(block).getPath())));
    }

    private static Consumer<Component> marked(Consumer<Component> out, CreativeCategory category) {
        String marker = STYLE_MARKER + category.name().toLowerCase(Locale.ROOT);
        return text -> out.accept(text.copy().withStyle(style -> style.withInsertion(marker)));
    }

    private static void lines(Block block, Consumer<Component> out) {
        if (block instanceof TentBlock) {
            dyeableLine(out);
            gap(out);
            section(out, "right_click_empty", "toggle_tent");
            section(out, "with_dye", "dye_tent");
        } else if (block instanceof TelescopeBlock) {
            gap(out);
            section(out, "right_click", "look_through", "scroll_zoom", "aim_moon");
            out.accept(line("sun_warning").withStyle(ChatFormatting.RED));
        } else if (block instanceof ChairBlock) {
            gap(out);
            section(out, "right_click", "sit_down");
            section(out, "sneak_right_click", "tuck");
            section(out, "cushions", "cushion_add");
        } else if (block instanceof StumpChairBlock || block instanceof BenchBlock) {
            gap(out);
            section(out, "right_click", "sit_down");
        } else if (block instanceof SofaBlock || block instanceof CouchBlock) {
            dyeableLine(out);
            gap(out);
            section(out, "right_click", "sit_down");
            section(out, "with_dye", "dye_aim");
        } else if (block instanceof FootstoolBlock) {
            dyeableLine(out);
            gap(out);
            section(out, "right_click", "sit_down");
        } else if (block instanceof AbstractLampBlock lamp) {
            if (lamp.isDyeable()) dyeableLine(out);
            gap(out);
            section(out, "right_click", "toggle_light");
            section(out, "building", "lamp_stack");
        } else if (block instanceof WallMirrorBlock) {
            gap(out);
            section(out, "right_click_empty", "see_reflection");
            section(out, "building", "mirror_body");
        } else if (block instanceof MirrorStandBlock) {
            gap(out);
            section(out, "right_click_empty", "see_body");
        } else if (block instanceof WallClockBlock || block instanceof GrandfatherClockBlock) {
            gap(out);
            section(out, "right_click", "tells_time");
        } else if (block instanceof ChimneyBlock) {
            gap(out);
            section(out, "right_click", "chimney_light", "chimney_out");
        } else if (block instanceof AbstractSinkBlock) {
            gap(out);
            section(out, "sneak_right_click", "tap");
            section(out, "liquids", block instanceof SinkCounterBlock ? "source_behind_below" : "source_behind");
        } else if (block instanceof BathTubBlock) {
            gap(out);
            section(out, "sneak_right_click", "tap");
            section(out, "liquids", "source_behind");
        } else if (block instanceof FountainBlock) {
            gap(out);
            section(out, "water", "fountain_fill");
        } else if (block instanceof FountainSpoutBlock) {
            gap(out);
            section(out, "water", "spout_from", "spout_into");
        } else if (block instanceof ToolRackBlock) {
            gap(out);
            note(out, "rack_hang");
            note(out, "rack_take");
        } else if (block instanceof DrawerBlock) {
            gap(out);
            section(out, "right_click", "open_drawer");
        } else if (block instanceof StorageCounterBlock) {
            gap(out);
            section(out, "right_click", "open_storage");
        } else if (block instanceof CounterBlock) {
            gap(out);
            section(out, "building", "joins_corners");
        } else if (block instanceof DeskBlock) {
            gap(out);
            section(out, "building", "joins_row", "desk_tuck");
        } else if (block instanceof TableBlock) {
            gap(out);
            section(out, "building", "joins_all", "chairs_tuck");
        } else if (block instanceof LargeStumpBlock || block instanceof ShelfTableBlock) {
            gap(out);
            section(out, "building", "joins_all");
        }
    }

    public static void cushion(Consumer<Component> out) {
        Consumer<Component> marked = marked(out, CreativeCategory.SOFAS);
        gap(marked);
        section(marked, "use_on_seat", "put_on");
    }

    public static void dyeable(Consumer<Component> out) {
        dyeableLine(marked(out, CreativeCategory.SOFAS));
    }

    private static void dyeableLine(Consumer<Component> out) {
        out.accept(line("dyeable").withStyle(ChatFormatting.GRAY));
    }

    private static void gap(Consumer<Component> out) {
        out.accept(CommonComponents.EMPTY);
    }

    private static void section(Consumer<Component> out, String header, String... entries) {
        out.accept(line(header).withStyle(ChatFormatting.GRAY));
        for (String entry : entries) note(out, entry);
    }

    private static void note(Consumer<Component> out, String key) {
        out.accept(ModScreenTexts.entry().append(line(key)));
    }

    private static MutableComponent line(String key) {
        return Component.translatable("tooltip.cozyhome." + key);
    }
}
