package dev.cluttercraft.gameplay;

import dev.cluttercraft.registry.CCBlocks;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;

/**
 * Custom carved pumpkins: use shears on a Carved Pumpkin or a Jack o'Lantern to carve the next face
 * (grin, creeper, spooky, happy, fangs, surprised, sleepy... and back to the classic face).
 */
public final class PumpkinCarving {
	private PumpkinCarving() {}

	public static List<Block> carvedCycle() {
		List<Block> cycle = new ArrayList<>();
		cycle.add(Blocks.CARVED_PUMPKIN);
		cycle.addAll(CCBlocks.CARVED_FACES.values());
		return cycle;
	}

	public static List<Block> lanternCycle() {
		List<Block> cycle = new ArrayList<>();
		cycle.add(Blocks.JACK_O_LANTERN);
		cycle.addAll(CCBlocks.LANTERN_FACES.values());
		return cycle;
	}

	public static @Nullable Block nextFace(BlockState state) {
		for (List<Block> cycle : List.of(carvedCycle(), lanternCycle())) {
			int index = cycle.indexOf(state.getBlock());
			if (index >= 0) {
				return cycle.get((index + 1) % cycle.size());
			}
		}
		return null;
	}

	public static boolean carve(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		Block next = nextFace(state);
		if (next == null) {
			return false;
		}
		level.setBlockAndUpdate(pos, next.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, state.getValue(CarvedPumpkinBlock.FACING)));
		level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
		return true;
	}

	public static void init() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (!player.getItemInHand(hand).is(Items.SHEARS) || nextFace(level.getBlockState(hit.getBlockPos())) == null) {
				return InteractionResult.PASS;
			}
			if (level instanceof ServerLevel serverLevel && carve(serverLevel, hit.getBlockPos())) {
				player.getItemInHand(hand).hurtAndBreak(1, player, hand);
			}
			return InteractionResult.SUCCESS;
		});
	}
}
