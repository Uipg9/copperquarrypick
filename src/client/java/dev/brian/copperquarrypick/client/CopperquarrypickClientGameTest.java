package dev.brian.copperquarrypick.client;

import dev.brian.copperquarrypick.Copperquarrypick;
import dev.brian.copperquarrypick.ModComponents;
import dev.brian.copperquarrypick.ModItems;
import dev.brian.copperquarrypick.QuarryOxidation;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * In-game test: server-side block breaking ({@code player.gameMode.destroyBlock}) with the quarry pick
 * at every stage, oxidation, silk touch, the wax/scrape special recipes, and stage item models.
 * Drops are counted in the same server call as the breaks, so the player cannot pick them up.
 */
public class CopperquarrypickClientGameTest implements FabricClientGameTest {
	/** Far enough from the player (3.5, 101, 3.5) that drops are not picked up between checks. */
	private static final BlockPos BREAK_POS = new BlockPos(3, 101, 8);

	@Override
	public void runTest(ClientGameTestContext context) {
		expect(FabricLoader.getInstance().isModLoaded(Copperquarrypick.MOD_ID), "mod not loaded");

		context.waitForScreen(TitleScreen.class);
		context.waitTicks(60);

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(100);

			// Item components are only bound once registries are loaded, so this cannot run at client startup.
			int maxDamage = context.computeOnClient(client -> new ItemStack(ModItems.COPPER_QUARRY_PICK).getMaxDamage());
			expect(maxDamage == QuarryOxidation.MAX_DURABILITY, "quarry pick max damage should be 1500, got " + maxDamage);

			world.getServer().runCommand("gamemode survival @p");
			world.getServer().runCommand("fill 0 100 0 8 100 10 stone");
			world.getServer().runCommand("fill 0 101 0 8 104 10 air");
			world.getServer().runCommand("tp @p 3.5 101 3.5 0 0");
			world.getServer().runCommand("kill @e[type=!minecraft:player]");
			context.waitTicks(10);

			// (a) drops by stage: 20 stone each, total cobble within the stage's range
			int[][] ranges = {{40, 80}, {40, 60}, {20, 40}, {20, 20}};
			for (int stage = 0; stage <= QuarryOxidation.OXIDIZED; stage++) {
				int s = stage;
				int cobble = world.getServer().computeOnServer(server -> {
					holdPick(server, new QuarryOxidation(s, 0, false));
					breakTimes(server, Blocks.STONE.defaultBlockState(), 20);
					return takeDrops(server, item -> item.is(Items.COBBLESTONE));
				});
				expect(cobble >= ranges[stage][0] && cobble <= ranges[stage][1],
					"stage " + stage + ": 20 stone gave " + cobble + " cobble, expected " + ranges[stage][0] + "-" + ranges[stage][1]);
			}
			pass("drops by stage");

			// (b) oxidation: the 120th block advances the stage; wax freezes it; non-quarry blocks do not count
			QuarryOxidation advanced = world.getServer().computeOnServer(server -> {
				holdPick(server, new QuarryOxidation(0, QuarryOxidation.BLOCKS_PER_STAGE - 1, false));
				breakTimes(server, Blocks.STONE.defaultBlockState(), 1);
				takeDrops(server, item -> true);
				return ModComponents.read(player(server).getMainHandItem());
			});
			expect(advanced.equals(new QuarryOxidation(1, 0, false)), "mined=119 + 1 stone should give stage 1 mined 0, got " + advanced);
			QuarryOxidation waxedBefore = new QuarryOxidation(1, 10, true);
			QuarryOxidation waxedAfter = world.getServer().computeOnServer(server -> {
				holdPick(server, waxedBefore);
				breakTimes(server, Blocks.STONE.defaultBlockState(), 3);
				takeDrops(server, item -> true);
				return ModComponents.read(player(server).getMainHandItem());
			});
			expect(waxedAfter.equals(waxedBefore), "waxed pick should not change, got " + waxedAfter);
			QuarryOxidation otherBlocks = world.getServer().computeOnServer(server -> {
				holdPick(server, new QuarryOxidation(0, 5, false));
				breakTimes(server, Blocks.DIRT.defaultBlockState(), 2);
				breakTimes(server, Blocks.COAL_ORE.defaultBlockState(), 2);
				breakTimes(server, Blocks.IRON_ORE.defaultBlockState(), 2);
				takeDrops(server, item -> true);
				return ModComponents.read(player(server).getMainHandItem());
			});
			expect(otherBlocks.equals(new QuarryOxidation(0, 5, false)), "dirt/ores should not count, got " + otherBlocks);
			pass("oxidation");

			// (c) silk touch: exactly one stone per block, no cobble, mined unchanged
			String silk = world.getServer().computeOnServer(server -> {
				holdPick(server, QuarryOxidation.NEW);
				player(server).getMainHandItem().enchant(server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
					.getOrThrow(Enchantments.SILK_TOUCH), 1);
				breakTimes(server, Blocks.STONE.defaultBlockState(), 10);
				int cobble = countDrops(server, item -> item.is(Items.COBBLESTONE));
				int stone = takeDrops(server, item -> item.is(Items.STONE));
				return stone + "/" + cobble + "/" + ModComponents.read(player(server).getMainHandItem()).mined();
			});
			expect(silk.equals("10/0/0"), "silk touch: expected stone/cobble/mined 10/0/0, got " + silk);
			pass("silk touch");

			// (d) wax recipe
			String wax = world.getServer().computeOnServer(server -> {
				CraftingRecipe recipe = recipe(server, "wax_quarry_pick");
				var level = server.overworld();
				CraftingInput fresh = grid(pick(QuarryOxidation.NEW), new ItemStack(Items.HONEYCOMB));
				boolean matchesFresh = recipe.matches(fresh, level);
				QuarryOxidation result = ModComponents.read(recipe.assemble(fresh));
				boolean matchesWaxed = recipe.matches(grid(pick(QuarryOxidation.NEW.wax()), new ItemStack(Items.HONEYCOMB)), level);
				boolean matchesTwoPicks = recipe.matches(grid(pick(QuarryOxidation.NEW), pick(QuarryOxidation.NEW)), level);
				return matchesFresh + "/" + result.waxed() + "/" + matchesWaxed + "/" + matchesTwoPicks;
			});
			expect(wax.equals("true/true/false/false"), "wax recipe: expected true/true/false/false, got " + wax);
			pass("wax recipe");

			// (e) scrape recipe
			String scrape = world.getServer().computeOnServer(server -> {
				CraftingRecipe recipe = recipe(server, "scrape_quarry_pick");
				var level = server.overworld();
				CraftingInput waxed = grid(pick(new QuarryOxidation(2, 7, true)), new ItemStack(Items.IRON_AXE));
				QuarryOxidation unwaxed = ModComponents.read(recipe.assemble(waxed));
				CraftingInput stageTwo = grid(pick(new QuarryOxidation(2, 7, false)), new ItemStack(Items.IRON_AXE));
				boolean matchesStageTwo = recipe.matches(stageTwo, level);
				QuarryOxidation stepped = ModComponents.read(recipe.assemble(stageTwo));
				boolean matchesFresh = recipe.matches(grid(pick(QuarryOxidation.NEW), new ItemStack(Items.IRON_AXE)), level);
				NonNullList<ItemStack> remaining = recipe.getRemainingItems(stageTwo);
				int axeDamage = remaining.stream().filter(stack -> stack.is(Items.IRON_AXE))
					.mapToInt(ItemStack::getDamageValue).findFirst().orElse(-1);
				return recipe.matches(waxed, level) + "/" + unwaxed + "/" + matchesStageTwo + "/" + stepped.stage()
					+ "/" + matchesFresh + "/" + axeDamage;
			});
			String expectedScrape = "true/" + new QuarryOxidation(2, 7, false) + "/true/1/false/1";
			expect(scrape.equals(expectedScrape), "scrape recipe: expected " + expectedScrape + ", got " + scrape);
			pass("scrape recipe");

			// (f) item model per stage
			context.getInput().lookAt(0f, 20f);
			for (int stage = 0; stage <= QuarryOxidation.OXIDIZED; stage++) {
				int s = stage;
				world.getServer().runOnServer(server -> holdPick(server, new QuarryOxidation(s, 0, false)));
				context.waitTicks(10);
				context.takeScreenshot("quarry_stage_" + stage);
			}
			pass("item model screenshots");
		}
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static ItemStack pick(QuarryOxidation oxidation) {
		ItemStack pick = new ItemStack(ModItems.COPPER_QUARRY_PICK);
		ModComponents.write(pick, oxidation);
		return pick;
	}

	private static void holdPick(MinecraftServer server, QuarryOxidation oxidation) {
		player(server).setItemInHand(InteractionHand.MAIN_HAND, pick(oxidation));
	}

	/** Places the block and breaks it as the player (survival rules, real tool damage), {@code times} times. */
	private static void breakTimes(MinecraftServer server, BlockState state, int times) {
		ServerPlayer player = player(server);
		for (int i = 0; i < times; i++) {
			server.overworld().setBlock(BREAK_POS, state, Block.UPDATE_ALL);
			expect(player.gameMode.destroyBlock(BREAK_POS), "destroyBlock failed for " + state);
		}
	}

	private static int countDrops(MinecraftServer server, Predicate<ItemStack> match) {
		return server.overworld().getEntitiesOfClass(ItemEntity.class, new AABB(BREAK_POS).inflate(4))
			.stream().filter(e -> match.test(e.getItem())).mapToInt(e -> e.getItem().getCount()).sum();
	}

	/** Counts matching drops, then removes every dropped item so the next check starts clean. */
	private static int takeDrops(MinecraftServer server, Predicate<ItemStack> match) {
		int count = countDrops(server, match);
		server.overworld().getEntitiesOfClass(ItemEntity.class, new AABB(BREAK_POS).inflate(4)).forEach(ItemEntity::discard);
		return count;
	}

	private static CraftingRecipe recipe(MinecraftServer server, String path) {
		return (CraftingRecipe) server.getRecipeManager()
			.byKey(ResourceKey.create(Registries.RECIPE, Copperquarrypick.id(path)))
			.orElseThrow(() -> new AssertionError("recipe missing: " + path)).value();
	}

	private static CraftingInput grid(ItemStack first, ItemStack second) {
		return CraftingInput.of(2, 1, List.of(first, second));
	}

	private static void pass(String step) {
		System.out.println("[copperquarrypick-gametest] PASS " + step);
	}

	private static void expect(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
