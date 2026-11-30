package dev.brian.copperquarrypick;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public class QuarryPickItem extends Item {
	public QuarryPickItem(Properties properties) {
		super(properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
			Consumer<Component> out, TooltipFlag flag) {
		QuarryOxidation o = ModComponents.read(stack);
		String stageKey = Copperquarrypick.langKey("tooltip", "stage." + o.stageName());
		out.accept(Component.translatable(stageKey).withStyle(ChatFormatting.GOLD));
		String drops = o.minDrops() == o.maxDrops() ? Integer.toString(o.minDrops()) : o.minDrops() + "-" + o.maxDrops();
		out.accept(Component.translatable(Copperquarrypick.langKey("tooltip", "drops"), drops).withStyle(ChatFormatting.GRAY));
		if (o.waxed()) {
			out.accept(Component.translatable(Copperquarrypick.langKey("tooltip", "waxed")).withStyle(ChatFormatting.YELLOW));
		} else if (o.stage() < QuarryOxidation.OXIDIZED) {
			out.accept(Component.translatable(Copperquarrypick.langKey("tooltip", "progress"),
				o.mined(), QuarryOxidation.BLOCKS_PER_STAGE).withStyle(ChatFormatting.DARK_GRAY));
		}
	}
}
