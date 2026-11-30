package dev.brian.copperquarrypick;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

/** Special (non-book) crafting recipes that edit the pick's oxidation components. */
public final class ModRecipes {
	public static final RecipeSerializer<QuarryWaxRecipe> WAX = register("wax", QuarryWaxRecipe.INSTANCE);
	public static final RecipeSerializer<QuarryScrapeRecipe> SCRAPE = register("scrape", QuarryScrapeRecipe.INSTANCE);

	private ModRecipes() {
	}

	private static <T extends CustomRecipe> RecipeSerializer<T> register(String path, T instance) {
		return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Copperquarrypick.id(path),
			new RecipeSerializer<>(MapCodec.unit(instance), StreamCodec.unit(instance)));
	}

	public static void initialize() {
		// Class load registers the serializers.
	}
}
