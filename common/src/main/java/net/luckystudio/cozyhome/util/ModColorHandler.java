package net.luckystudio.cozyhome.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeItem;
import org.jetbrains.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.entity.BlockEntity;
public class ModColorHandler {
    public static final Map<Integer, Component> COLOR_MAP = new HashMap<>();

    static {
        // Basic colors
        COLOR_MAP.put(-393218, Component.translatable("cozyhome.color.white"));
        COLOR_MAP.put(-6447721, Component.translatable("cozyhome.color.gray"));
        COLOR_MAP.put(-14869215, Component.translatable("cozyhome.color.black"));
        COLOR_MAP.put(-8170446, Component.translatable("cozyhome.color.brown"));
        COLOR_MAP.put(-5231066, Component.translatable("cozyhome.color.red"));
        COLOR_MAP.put(-425955, Component.translatable("cozyhome.color.orange"));
        COLOR_MAP.put(-75715, Component.translatable("cozyhome.color.yellow"));
        COLOR_MAP.put(-8337633, Component.translatable("cozyhome.color.lime"));
        COLOR_MAP.put(-10585066, Component.translatable("cozyhome.color.green"));
        COLOR_MAP.put(-15295332, Component.translatable("cozyhome.color.cyan"));
        COLOR_MAP.put(-12930086, Component.translatable("cozyhome.color.light_blue"));
        COLOR_MAP.put(-12827478, Component.translatable("cozyhome.color.blue"));
        COLOR_MAP.put(-7785800, Component.translatable("cozyhome.color.purple"));
        COLOR_MAP.put(-3715395, Component.translatable("cozyhome.color.magenta"));
        COLOR_MAP.put(-816214, Component.translatable("cozyhome.color.pink"));
        COLOR_MAP.put(0xFF7B2713, Component.translatable("cozyhome.color.maroon"));
        COLOR_MAP.put(0xFFFF5E64, Component.translatable("cozyhome.color.rose"));
        COLOR_MAP.put(0xFFDF7758, Component.translatable("cozyhome.color.coral"));
        COLOR_MAP.put(0xFF331E57, Component.translatable("cozyhome.color.indigo"));
        COLOR_MAP.put(0xFF153D64, Component.translatable("cozyhome.color.navy"));
        COLOR_MAP.put(0xFF4C5E86, Component.translatable("cozyhome.color.slate"));
        COLOR_MAP.put(0xFF8C8F2A, Component.translatable("cozyhome.color.olive"));
        COLOR_MAP.put(0xFFD7AF00, Component.translatable("cozyhome.color.amber"));
        COLOR_MAP.put(0xFFE1D5A3, Component.translatable("cozyhome.color.beige"));
        COLOR_MAP.put(0xFF2F7B67, Component.translatable("cozyhome.color.teal"));
        COLOR_MAP.put(0xFF38CE7D, Component.translatable("cozyhome.color.mint"));
        COLOR_MAP.put(0xFF5EF0CC, Component.translatable("cozyhome.color.aqua"));
        COLOR_MAP.put(0xFF255714, Component.translatable("cozyhome.color.verdant"));
        COLOR_MAP.put(0xFF32A326, Component.translatable("cozyhome.color.forest"));
        COLOR_MAP.put(0xFFCF6121, Component.translatable("cozyhome.color.ginger"));
        COLOR_MAP.put(0xFFF49C5D, Component.translatable("cozyhome.color.tan"));
    }

    public static Component getColorName(int color) {
        return COLOR_MAP.getOrDefault(color, Component.translatable("cozyhome.custom_colored"));
    }

    public static int getBlockColor(@Nullable BlockEntity entity, int defaultColor) {
        if (entity == null) {
            return defaultColor;
        }
        DyedItemColor dyedColorComponent = entity.components().get(DataComponents.DYED_COLOR);
        return dyedColorComponent != null ? FastColor.ARGB32.opaque(dyedColorComponent.rgb()) : defaultColor;
    }

    private static final Map<String, Integer> DYENAMICS_COLORS = Map.ofEntries(
            Map.entry("peach_dye", 0xFFBF9873),
            Map.entry("aquamarine_dye", 0xFF2C7D7F),
            Map.entry("fluorescent_dye", 0xFFEEE9B6),
            Map.entry("mint_dye", 0xFF89E8B8),
            Map.entry("maroon_dye", 0xFF910000),
            Map.entry("bubblegum_dye", 0xFFF771C6),
            Map.entry("lavender_dye", 0xFFDD99FF),
            Map.entry("persimmon_dye", 0xFFD24119),
            Map.entry("cherenkov_dye", 0xFF0198CF),
            Map.entry("amber_dye", 0xFFD37319),
            Map.entry("honey_dye", 0xFFFFB446),
            Map.entry("ultramarine_dye", 0xFF5649FF),
            Map.entry("spring_green_dye", 0xFFC3FF99),
            Map.entry("rose_dye", 0xFFFF2865),
            Map.entry("navy_dye", 0xFF1C2871),
            Map.entry("icy_blue_dye", 0xFF9EEAFF),
            Map.entry("wine_dye", 0xFF721E5B),
            Map.entry("conifer_dye", 0xFFBADA55)
    );

    public static boolean isDye(ItemStack stack) {
        return dyenamicsColor(stack) != null || stack.getItem() instanceof DyeItem;
    }

    public static int dyeColor(ItemStack stack) {
        Integer extra = dyenamicsColor(stack);
        return extra != null ? extra : ((DyeItem) stack.getItem()).getDyeColor().getTextureDiffuseColor();
    }

    private static Integer dyenamicsColor(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals("dyenamics") ? DYENAMICS_COLORS.get(id.getPath()) : null;
    }
}
