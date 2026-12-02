package dev.cluttercraft.gameplay;

import dev.cluttercraft.registry.CCBlocks;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Gunpowder can be poured on top of blocks like redstone dust, making a fuse (see {@link dev.cluttercraft.block.GunpowderTrailBlock}). */
public final class GunpowderTrails {
	private GunpowderTrails() {}

	public static void init() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (!player.getItemInHand(hand).is(Items.GUNPOWDER) || player.isSpectator() || hit.getDirection() != Direction.UP) {
				return InteractionResult.PASS;
			}
			BlockState clicked = level.getBlockState(hit.getBlockPos());
			if (!player.isSecondaryUseActive() && (clicked.getBlock() instanceof EntityBlock || clicked.getMenuProvider(level, hit.getBlockPos()) != null)) {
				return InteractionResult.PASS; // keep chests, furnaces... usable while holding gunpowder
			}
			return Placement.place(player, level, hand, hit, CCBlocks.GUNPOWDER_TRAIL.defaultBlockState());
		});
	}
}
