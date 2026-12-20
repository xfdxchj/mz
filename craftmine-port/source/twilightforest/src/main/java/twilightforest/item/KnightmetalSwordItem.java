package twilightforest.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;

public class KnightmetalSwordItem extends Item {

	public KnightmetalSwordItem(ToolMaterial material, Properties properties) {
		super(properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, java.util.function.Consumer<Component> tooltips, net.minecraft.world.item.component.TooltipDisplay display, TooltipFlag flags) {
		super.appendHoverText(stack, context, tooltips, display, flags);
		tooltips.accept(Component.translatable(this.getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
	}
}