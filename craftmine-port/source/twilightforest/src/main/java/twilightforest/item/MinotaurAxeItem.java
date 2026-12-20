package twilightforest.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

import java.util.List;

public class MinotaurAxeItem extends Item {

	public MinotaurAxeItem(ToolMaterial material, Properties properties) {
		super(properties);
	}


	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, java.util.function.Consumer<Component> tooltip, net.minecraft.world.item.component.TooltipDisplay display, TooltipFlag flags) {
		super.appendHoverText(stack, context, tooltip, display, flags);
		tooltip.accept(Component.translatable("item.twilightforest.minotaur_axe.desc").withStyle(ChatFormatting.GRAY));
	}
}