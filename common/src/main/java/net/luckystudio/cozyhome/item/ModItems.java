package net.luckystudio.cozyhome.item;

import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.item.custom.CushionItem;
import net.luckystudio.cozyhome.item.custom.DyeableCushionItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
public class ModItems {

    // Register Items Here
    public static final Item CUSHION = registerItem("cushion", new DyeableCushionItem(new Item.Properties()));
    public static final Item HAY_CUSHION = registerItem("hay_cushion", new CushionItem(new Item.Properties()));
    public static final Item TRADER_CUSHION = registerItem("trader_cushion", new CushionItem(new Item.Properties().rarity(Rarity.UNCOMMON)));

    // Helper Method to register items
    private static Item registerItem(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(CozyHome.MOD_ID, name), item);
    }

    public static void registerModItems() {
        CozyHome.LOGGER.info("Registering Mod Items for " + CozyHome.MOD_ID);
    }
}
