package net.luckystudio.cozyhome.item.custom;

import net.minecraft.world.item.TooltipFlag;
import java.util.List;
import net.luckystudio.cozyhome.util.ModTooltips;
import net.minecraft.world.item.Item;

import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
public class DyedBlockItem extends BlockItem {

    public DyedBlockItem(Block block, Item.Properties settings) {
        super(block, settings);
    }

    @Override
    public Component getName(ItemStack stack) {
        int color = DyedItemColor.getOrDefault(stack, -393218); // Using 'this' as the BlockEntity
        Component colorName = ModColorHandler.getColorName(color);
        return colorName.copy().append(Component.literal(" ")).append(super.getName(stack));
    }
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        ModTooltips.append(getBlock(), tooltip::add);
    }
}
