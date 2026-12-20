package twilightforest.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

public class KnightmetalSwordItem extends SwordItem {

	public KnightmetalSwordItem(Tier material, Properties properties) {
		super(material, properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, java.util.function.Consumer<Component> tooltips, net.minecraft.world.item.component.TooltipDisplay display, TooltipFlag flags) {
		super.appendHoverText(stack, context, tooltips, display, flags);
		tooltips.accept(Component.translatable(this.getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
	}
}