package dev.brian.copperquarrypick;

import java.util.List;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Extra stone drops. AFTER spawns (roll - 1) more copies of the block's normal drops and advances oxidation.
 * Fabric fires AFTER just before Block.destroy inside ServerPlayerGameMode.destroyBlock, i.e. before
 * vanilla copies and damages the main-hand tool, so the held pick is still intact (no BEFORE snapshot).
 */
public final class QuarryBreakHandler {
	public static final TagKey<Block> QUARRY_STONE = TagKey.create(Registries.BLOCK, Copperquarrypick.id("quarry_stone"));

	private QuarryBreakHandler() {
	}

	public static void register() {
		PlayerBlockBreakEvents.AFTER.register(QuarryBreakHandler::after);
	}

	private static void after(Level level, Player player, BlockPos pos, BlockState state, BlockEntity be) {
		ItemStack tool = player.getMainHandItem();
		if (!tool.is(ModItems.COPPER_QUARRY_PICK) || !(level instanceof ServerLevel serverLevel) || player.isCreative()) {
			return;
		}
		if (!state.is(QUARRY_STONE) || !player.hasCorrectToolForDrops(state) || hasSilkTouch(serverLevel, tool)) {
			return;
		}
		QuarryOxidation oxidation = ModComponents.read(tool);
		int extra = oxidation.rollDrops(bound -> serverLevel.getRandom().nextInt(bound)) - 1;
		if (extra > 0) {
			List<ItemStack> drops = Block.getDrops(state, serverLevel, pos, be, player, tool);
			for (int i = 0; i < extra; i++) {
				for (ItemStack drop : drops) {
					Block.popResource(serverLevel, pos, drop.copy());
				}
			}
		}
		QuarryOxidation next = oxidation.afterMine();
		if (!next.equals(oxidation)) {
			ModComponents.write(tool, next);
		}
	}

	private static boolean hasSilkTouch(ServerLevel level, ItemStack tool) {
		var silkTouch = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
		return EnchantmentHelper.getItemEnchantmentLevel(silkTouch, tool) > 0;
	}
}
