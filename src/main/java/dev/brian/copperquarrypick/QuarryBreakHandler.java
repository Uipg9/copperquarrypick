package dev.brian.copperquarrypick;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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
 * Extra stone drops. The tool is snapshotted in BEFORE (it may break while mining the block),
 * then AFTER spawns (roll - 1) more copies of the block's normal drops and advances oxidation.
 */
public final class QuarryBreakHandler {
	public static final TagKey<Block> QUARRY_STONE = TagKey.create(Registries.BLOCK, Copperquarrypick.id("quarry_stone"));

	private static final Map<UUID, ItemStack> TOOL_SNAPSHOT = new HashMap<>();

	private QuarryBreakHandler() {
	}

	public static void register() {
		PlayerBlockBreakEvents.BEFORE.register(QuarryBreakHandler::before);
		PlayerBlockBreakEvents.AFTER.register(QuarryBreakHandler::after);
		PlayerBlockBreakEvents.CANCELED.register((level, player, pos, state, be) -> TOOL_SNAPSHOT.remove(player.getUUID()));
	}

	private static boolean before(Level level, Player player, BlockPos pos, BlockState state, BlockEntity be) {
		ItemStack held = player.getMainHandItem();
		if (!level.isClientSide() && held.is(ModItems.COPPER_QUARRY_PICK)) {
			TOOL_SNAPSHOT.put(player.getUUID(), held.copy());
		}
		return true;
	}

	private static void after(Level level, Player player, BlockPos pos, BlockState state, BlockEntity be) {
		ItemStack tool = TOOL_SNAPSHOT.remove(player.getUUID());
		if (tool == null || !(level instanceof ServerLevel serverLevel) || player.isCreative()) {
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
		// The live stack is gone if the pick broke on this block; nothing to oxidize then.
		ItemStack live = player.getMainHandItem();
		if (live.is(ModItems.COPPER_QUARRY_PICK)) {
			QuarryOxidation current = ModComponents.read(live);
			QuarryOxidation next = current.afterMine();
			if (!next.equals(current)) {
				ModComponents.write(live, next);
			}
		}
	}

	private static boolean hasSilkTouch(ServerLevel level, ItemStack tool) {
		var silkTouch = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
		return EnchantmentHelper.getItemEnchantmentLevel(silkTouch, tool) > 0;
	}
}
