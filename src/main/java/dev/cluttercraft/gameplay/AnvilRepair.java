package dev.cluttercraft.gameplay;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;

/**
 * Sneak + use Iron Ingots on a Chipped or Damaged Anvil to hammer it back one stage
 * ({@link #INGOTS_PER_STAGE} ingots each). There is also a crafting recipe for each stage.
 */
public final class AnvilRepair {
	public static final int INGOTS_PER_STAGE = 4;

	private AnvilRepair() {}

	public static @Nullable Block repaired(BlockState state) {
		if (state.is(Blocks.DAMAGED_ANVIL)) {
			return Blocks.CHIPPED_ANVIL;
		}
		if (state.is(Blocks.CHIPPED_ANVIL)) {
			return Blocks.ANVIL;
		}
		return null;
	}

	public static boolean repair(Player player, ServerLevel level, BlockPos pos, ItemStack ingots) {
		BlockState state = level.getBlockState(pos);
		Block next = repaired(state);
		if (next == null) {
			return false;
		}
		if (!player.hasInfiniteMaterials() && ingots.getCount() < INGOTS_PER_STAGE) {
			player.sendOverlayMessage(Component.translatable("message.cluttercraft.anvil.needs_iron", INGOTS_PER_STAGE));
			return false;
		}
		level.setBlockAndUpdate(pos, next.defaultBlockState().setValue(AnvilBlock.FACING, state.getValue(AnvilBlock.FACING)));
		ingots.consume(INGOTS_PER_STAGE, player);
		level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, 1.2F);
		level.sendParticles(ParticleTypes.WAX_OFF, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.35, 0.1, 0.35, 0.05);
		level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		return true;
	}

	public static void init() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (!player.isSecondaryUseActive() || !stack.is(Items.IRON_INGOT) || repaired(level.getBlockState(hit.getBlockPos())) == null) {
				return InteractionResult.PASS;
			}
			if (level instanceof ServerLevel serverLevel) {
				repair(player, serverLevel, hit.getBlockPos(), stack);
			}
			return InteractionResult.SUCCESS;
		});
	}
}
