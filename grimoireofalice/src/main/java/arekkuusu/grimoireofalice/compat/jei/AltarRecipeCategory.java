/*
 * This class was created by <ArekkuusuJerii>. It's distributed as
 * part of the Grimoire Of Alice Mod. Get the Source Code in github:
 * https://github.com/ArekkuusuJerii/Grimoire-Of-Alice
 *
 * Grimoire Of Alice is Open Source and distributed under the
 * Grimoire Of Alice license: https://github.com/ArekkuusuJerii/Grimoire-Of-Alice/blob/master/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2. See NOTICE.
 */
package arekkuusu.grimoireofalice.compat.jei;

import arekkuusu.grimoireofalice.api.recipes.AltarRecipe;
import arekkuusu.grimoireofalice.common.item.ModItems;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

/**
 * The mini shrine: the first eight items go on the inner stone spheres, the next eight on the outer onbashiras, and
 * the result appears on the shrine in the middle. What the world must be like is written below.
 */
public class AltarRecipeCategory implements IRecipeCategory<AltarRecipe> {

	private static final int WIDTH = 150;
	private static final int GRID_X = (WIDTH - 98) / 2;
	private static final int TEXT_Y = 104;

	private static final int O_LVL_1 = 0;
	private static final int O_LVL_2 = 36 + 4;
	private static final int O_LVL_3 = 72 + 8;
	private static final int[][] OUTER_PILLARS = {
			{O_LVL_1, O_LVL_1},
			{O_LVL_1, O_LVL_2},
			{O_LVL_1, O_LVL_3},
			{O_LVL_2, O_LVL_1},
			{O_LVL_2, O_LVL_3},
			{O_LVL_3, O_LVL_1},
			{O_LVL_3, O_LVL_2},
			{O_LVL_3, O_LVL_3}
	};
	private static final int I_LVL_1 = 18;
	private static final int I_LVL_2 = 36 + 4;
	private static final int I_LVL_3 = 54 + 8;
	private static final int[][] INNER_PILLARS = {
			{I_LVL_1, I_LVL_1},
			{I_LVL_1, I_LVL_2},
			{I_LVL_1, I_LVL_3},
			{I_LVL_2, I_LVL_1},
			{I_LVL_2, I_LVL_3},
			{I_LVL_3, I_LVL_1},
			{I_LVL_3, I_LVL_2},
			{I_LVL_3, I_LVL_3}
	};
	private static final ResourceLocation FURNACE = ResourceLocation.tryParse("textures/gui/container/furnace.png");

	private final IGuiHelper guiHelper;
	private final IDrawable background;
	private final IDrawable icon;
	private final IDrawable outputSlot;

	public AltarRecipeCategory(IGuiHelper guiHelper) {
		this.guiHelper = guiHelper;
		this.background = guiHelper.createBlankDrawable(WIDTH, TEXT_Y + 20);
		this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModItems.CRAFTING_ALTAR.get()));
		this.outputSlot = guiHelper.createDrawable(FURNACE, 111, 30, 26, 26);
	}

	@Override
	public RecipeType<AltarRecipe> getRecipeType() {
		return AliceJeiPlugin.ALTAR;
	}

	@Override
	public Component getTitle() {
		return Component.translatable("grimoire.jei.altar.title");
	}

	@SuppressWarnings("removal")
	@Override
	public IDrawable getBackground() {
		return background;
	}

	@Override
	public IDrawable getIcon() {
		return icon;
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, AltarRecipe recipe, IFocusGroup focuses) {
		builder.addSlot(RecipeIngredientRole.OUTPUT, GRID_X + 41, 41)
				.addItemStack(recipe.getResult())
				.setBackground(outputSlot, -5, -5)
				.addRichTooltipCallback((view, tooltip) ->
						tooltip.add(Component.translatable("grimoire.jei.altar.build_hint").withStyle(ChatFormatting.GRAY)));
		List<Ingredient> inputs = recipe.getIngredients();
		for(int i = 0; i < 8; i++) {
			var inner = builder.addSlot(RecipeIngredientRole.INPUT, GRID_X + INNER_PILLARS[i][0] + 1, INNER_PILLARS[i][1] + 1)
					.setBackground(guiHelper.getSlotDrawable(), -1, -1);
			if(i < inputs.size()) {
				inner.addIngredients(inputs.get(i));
			}
			var outer = builder.addSlot(RecipeIngredientRole.INPUT, GRID_X + OUTER_PILLARS[i][0] + 1, OUTER_PILLARS[i][1] + 1)
					.setBackground(guiHelper.getSlotDrawable(), -1, -1);
			if(i + 8 < inputs.size()) {
				outer.addIngredients(inputs.get(i + 8));
			}
		}
	}

	@Override
	public void draw(AltarRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
		Component condition = recipe.getCondition().describe();
		if(condition == null) {
			return;
		}
		Font font = Minecraft.getInstance().font;
		List<FormattedCharSequence> lines = font.split(condition, WIDTH);
		for(int i = 0; i < lines.size(); i++) {
			FormattedCharSequence line = lines.get(i);
			graphics.drawString(font, line, (WIDTH - font.width(line)) / 2, TEXT_Y + i * (font.lineHeight + 1), 0x404040, false);
		}
	}
}
