package dev.brian.copperquarrypick;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;

/**
 * Oxidation state on the pick. The stage is its own component so the item model can
 * {@code select} on it; mined count and wax live separately.
 */
public final class ModComponents {
	public static final DataComponentType<Integer> STAGE = register("stage",
		DataComponentType.<Integer>builder().persistent(Codec.intRange(QuarryOxidation.FRESH, QuarryOxidation.OXIDIZED))
			.networkSynchronized(ByteBufCodecs.VAR_INT).build());
	public static final DataComponentType<Integer> MINED = register("mined",
		DataComponentType.<Integer>builder().persistent(Codec.intRange(0, QuarryOxidation.BLOCKS_PER_STAGE))
			.networkSynchronized(ByteBufCodecs.VAR_INT).build());
	public static final DataComponentType<Unit> WAXED = register("waxed",
		DataComponentType.<Unit>builder().persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC).build());

	private ModComponents() {
	}

	private static <T> DataComponentType<T> register(String path, DataComponentType<T> type) {
		return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Copperquarrypick.id(path), type);
	}

	public static QuarryOxidation read(ItemStack stack) {
		return new QuarryOxidation(stack.getOrDefault(STAGE, 0), stack.getOrDefault(MINED, 0), stack.has(WAXED));
	}

	public static void write(ItemStack stack, QuarryOxidation o) {
		stack.set(STAGE, o.stage());
		stack.set(MINED, o.mined());
		if (o.waxed()) {
			stack.set(WAXED, Unit.INSTANCE);
		} else {
			stack.remove(WAXED);
		}
	}

	public static void initialize() {
		// Class load registers the components.
	}
}
