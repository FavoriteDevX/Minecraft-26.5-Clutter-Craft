package dev.cluttercraft.item;

import dev.cluttercraft.gameplay.EasyRedstone;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Redstone for Beginners: use it to switch the Easy Redstone hints on or off (same as /easyredstone). */
public class RedstoneGuideItem extends Item {
	public RedstoneGuideItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			EasyRedstone.set(serverPlayer, !EasyRedstone.isOn(serverPlayer));
		}
		return InteractionResult.SUCCESS;
	}
}
