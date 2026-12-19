package vazkii.patchouli.client.book.template.test;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;

import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

public class RecipeTestProcessor implements IComponentProcessor {

	private Recipe<?> recipe;

	@Override
	public void setup(Level level, IVariableProvider variables) {
		// TODO probably add a recipe serializer?
		String recipeId = variables.get("recipe", level.registryAccess()).asString();
		var server = net.minecraft.client.Minecraft.getInstance().getSingleplayerServer();
		if (server == null) throw new IllegalStateException("Recipe lookup requires an integrated server");
		var serverLevel = server.getAllLevels().stream().filter(serverLevel -> serverLevel.dimension() == Level.OVERWORLD).findFirst().orElseThrow();
		var manager = (RecipeManager) serverLevel.recipeAccess();
		recipe = manager.byKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, ResourceLocation.tryParse(recipeId))).orElseThrow(IllegalArgumentException::new).value();
	}

	@Override
	public IVariable process(Level level, String key) {
		if (key.startsWith("item")) {
			int index = Integer.parseInt(key.substring(4)) - 1;
			var ingredients = recipe.placementInfo().ingredients();
			ItemStack stack = ItemStack.EMPTY;
			if (index >= 0 && index < ingredients.size()) {
				Ingredient ingredient = ingredients.get(index);
				stack = ingredient.display().resolveForFirstStack(net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(level));
			}

			return IVariable.from(stack, level.registryAccess());
		} else if (key.equals("text")) {
			ItemStack out = vazkii.patchouli.client.book.page.RecipeDisplayUtil.output(recipe, level);
			return IVariable.wrap(out.getCount() + "x$(br)" + out.getHoverName(), level.registryAccess());
		} else if (key.equals("icount")) {
			return IVariable.wrap(vazkii.patchouli.client.book.page.RecipeDisplayUtil.output(recipe, level).getCount(), level.registryAccess());
		} else if (key.equals("iname")) {
			return IVariable.wrap(vazkii.patchouli.client.book.page.RecipeDisplayUtil.output(recipe, level).getHoverName().getString(), level.registryAccess());
		}

		return null;
	}

}
