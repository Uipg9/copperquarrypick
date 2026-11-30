package dev.brian.copperquarrypick;

import net.minecraft.core.NonNullList;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Copper Quarry Pick + any axe = scraped pick (wax removed, or one stage back).
 * The axe stays in the grid with 1 durability used.
 */
public class QuarryScrapeRecipe extends CustomRecipe {
	public static final QuarryScrapeRecipe INSTANCE = new QuarryScrapeRecipe();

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
		ModComponents.write(result, ModComponents.read(pick).scrape());
		return result;
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
		NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
		for (int i = 0; i < input.size(); i++) {
			ItemStack stack = input.getItem(i);
			if (stack.is(ItemTags.AXES)) {
				ItemStack axe = stack.copyWithCount(1);
				if (axe.isDamageableItem()) {
					int damage = axe.getDamageValue() + 1;
					if (damage >= axe.getMaxDamage()) {
						continue;
					}
					axe.setDamageValue(damage);
				}
				remaining.set(i, axe);
			}
		}
		return remaining;
	}

	/** The pick if the grid is exactly one scrapable pick and one axe, else EMPTY. */
	private static ItemStack findPick(CraftingInput input) {
		if (input.ingredientCount() != 2) {
			return ItemStack.EMPTY;
		}
		ItemStack pick = ItemStack.EMPTY;
		boolean axe = false;
		for (ItemStack stack : input.items()) {
			if (stack.is(ModItems.COPPER_QUARRY_PICK)) {
				pick = stack;
			} else if (stack.is(ItemTags.AXES)) {
				axe = true;
			}
		}
		return axe && !pick.isEmpty() && ModComponents.read(pick).canScrape() ? pick : ItemStack.EMPTY;
	}

	@Override
	public RecipeSerializer<QuarryScrapeRecipe> getSerializer() {
		return ModRecipes.SCRAPE;
	}
}
