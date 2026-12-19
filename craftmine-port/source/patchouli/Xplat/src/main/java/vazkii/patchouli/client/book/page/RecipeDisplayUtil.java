package vazkii.patchouli.client.book.page;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;

public final class RecipeDisplayUtil {
    private RecipeDisplayUtil() {}

    public static ItemStack station(Recipe<?> recipe, Level level) {
        if (recipe == null || level == null) return ItemStack.EMPTY;
        return recipe.display().stream().findFirst()
            .map(display -> display.craftingStation().resolveForFirstStack(SlotDisplayContext.fromLevel(level)))
            .orElse(ItemStack.EMPTY);
    }

    public static ItemStack output(Recipe<?> recipe, Level level) {
        if (recipe == null || level == null) return ItemStack.EMPTY;
        return recipe.display().stream()
            .findFirst()
            .map(display -> display.result().resolveForFirstStack(SlotDisplayContext.fromLevel(level)))
            .orElse(ItemStack.EMPTY);
    }
}
