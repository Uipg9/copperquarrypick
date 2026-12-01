package dev.brian.copperquarrypick;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

public class Copperquarrypick implements ModInitializer {
	public static final String MOD_ID = "copperquarrypick";

	@Override
	public void onInitialize() {
		ModComponents.initialize();
		ModConfig.initialize();
		ModItems.initialize();
		ModRecipes.initialize();
		QuarryBreakHandler.register();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	/** Translation key following the vanilla convention: {@code category.modid.path}. */
	public static String langKey(String category, String path) {
		return category + "." + MOD_ID + "." + path;
	}
}
