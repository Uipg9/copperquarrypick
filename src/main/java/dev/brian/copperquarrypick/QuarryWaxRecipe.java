package dev.brian.copperquarrypick;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Copper Quarry Pick + honeycomb = waxed pick (stage frozen). */
public class QuarryWaxRecipe extends CustomRecipe {
	public static final QuarryWaxRecipe INSTANCE = new QuarryWaxRecipe();

	@Override
	public boolean matches(CraftingInput input, Level level) {
		return !findPick(input).isEmpty();
	}

	@Override
	public ItemStack assemble(CraftingInput input) {
		ItemStack pick = findPick(input);
		if (pick.isEmpty()) {
			return ItemStack.EMPTY;
		}
		ItemStack result = pick.copyWithCount(1);
		ModComponents.write(result, ModComponents.read(pick).wax());
		return result;
	}

	/** The pick if the grid is exactly one waxable pick and one honeycomb, else EMPTY. */
	private static ItemStack findPick(CraftingInput input) {
		if (input.ingredientCount() != 2) {
			return ItemStack.EMPTY;
		}
		ItemStack pick = ItemStack.EMPTY;
		boolean honeycomb = false;
		for (ItemStack stack : input.items()) {
			if (stack.is(ModItems.COPPER_QUARRY_PICK)) {
				pick = stack;
			} else if (stack.is(Items.HONEYCOMB)) {
				honeycomb = true;
			}
		}
		return honeycomb && !pick.isEmpty() && ModComponents.read(pick).canWax() ? pick : ItemStack.EMPTY;
	}

	@Override
	public RecipeSerializer<QuarryWaxRecipe> getSerializer() {
		return ModRecipes.WAX;
	}
}
