package twilightforest.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class MysticCrownItem extends Item {
	public MysticCrownItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		var stack = player.getItemInHand(hand);
		var equippable = stack.get(DataComponents.EQUIPPABLE);
		return equippable == null ? InteractionResult.PASS : equippable.swapWithEquipmentSlot(stack, player);
	}
}
