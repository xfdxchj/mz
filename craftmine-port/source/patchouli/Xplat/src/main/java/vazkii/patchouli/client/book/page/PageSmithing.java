package vazkii.patchouli.client.book.page;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.client.book.page.abstr.PageDoubleRecipeRegistry;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

public class PageSmithing extends PageDoubleRecipeRegistry<SmithingRecipe> {

	public PageSmithing() {
		super(RecipeType.SMITHING);
	}

	@Override
	protected void drawRecipe(GuiGraphics graphics, SmithingRecipe recipe, int recipeX, int recipeY, int mouseX, int mouseY, boolean second) {
		Level level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}

		RenderSystem.enableBlend();
		graphics.blit(net.minecraft.client.renderer.RenderType::guiTextured, book.craftingTexture, recipeX, recipeY, 11, 135, 96, 43, 128, 256);
		parent.drawCenteredStringNoShadow(graphics, getTitle(second).getVisualOrderText(), GuiBook.PAGE_WIDTH / 2, recipeY - 10, book.headerColor);

		var display = recipe.display().stream().filter(SmithingRecipeDisplay.class::isInstance)
			.map(SmithingRecipeDisplay.class::cast).findFirst().orElse(null);
		if (display != null) {
			var context = SlotDisplayContext.fromLevel(level);
			parent.renderItemStack(graphics, recipeX + 4, recipeY + 4, mouseX, mouseY, display.base().resolveForFirstStack(context));
			parent.renderItemStack(graphics, recipeX + 4, recipeY + 23, mouseX, mouseY, display.addition().resolveForFirstStack(context));
			parent.renderItemStack(graphics, recipeX + 40, recipeY + 4, mouseX, mouseY, display.template().resolveForFirstStack(context));
		}
		parent.renderItemStack(graphics, recipeX + 40, recipeY + 20, mouseX, mouseY, RecipeDisplayUtil.station(recipe, level));
		parent.renderItemStack(graphics, recipeX + 76, recipeY + 13, mouseX, mouseY, RecipeDisplayUtil.output(recipe, level));
	}

	@Override
	protected ItemStack getRecipeOutput(Level level, SmithingRecipe recipe) {
		if (recipe == null || level == null) {
			return ItemStack.EMPTY;
		}

		return RecipeDisplayUtil.output(recipe, level);
	}

	@Override
	protected int getRecipeHeight() {
		return 60;
	}
}
