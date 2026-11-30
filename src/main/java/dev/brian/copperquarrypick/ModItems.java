package dev.brian.copperquarrypick;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;

public final class ModItems {
	public static final QuarryPickItem COPPER_QUARRY_PICK = register();

	private ModItems() {
	}

	private static QuarryPickItem register() {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Copperquarrypick.id("copper_quarry_pick"));
		// Same tool stats as the vanilla copper pickaxe (material, damage, speed, repair).
		Item.Properties properties = new Item.Properties()
			.setId(key)
			.pickaxe(ToolMaterial.COPPER, 1.0F, -2.8F)
			.component(ModComponents.STAGE, QuarryOxidation.FRESH)
			.component(ModComponents.MINED, 0);
		return Registry.register(BuiltInRegistries.ITEM, key, new QuarryPickItem(properties));
	}

	public static void initialize() {
		ResourceKey<CreativeModeTab> tools = ResourceKey.create(Registries.CREATIVE_MODE_TAB,
			Identifier.withDefaultNamespace("tools_and_utilities"));
		CreativeModeTabEvents.modifyOutputEvent(tools)
			.register(output -> output.insertAfter(Items.COPPER_PICKAXE, COPPER_QUARRY_PICK));
	}
}
