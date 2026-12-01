package dev.cluttercraft.gameplay;

import dev.cluttercraft.block.MixedSlabBlockEntity;
import dev.cluttercraft.registry.CCBlockEntities;
import dev.cluttercraft.registry.CCBlocks;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Mixed slabs: place any slab on top of (or under) a slab of a different kind and both share the
 * block, the way two slabs of the same kind become a double slab. Mining takes off only the half
 * you are looking at.
 */
public final class MixedSlabs {
	private MixedSlabs() {}

	public static void init() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (!(stack.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof SlabBlock) || player.isSpectator()) {
				return InteractionResult.PASS;
			}
			BlockPos pos = hit.getBlockPos();
			BlockState existing = level.getBlockState(pos);
			if (!(existing.getBlock() instanceof SlabBlock) || existing.is(item.getBlock()) || existing.getValue(SlabBlock.TYPE) == SlabType.DOUBLE) {
				return InteractionResult.PASS;
			}
			boolean newOnTop;
			if (existing.getValue(SlabBlock.TYPE) == SlabType.BOTTOM && hit.getDirection() == Direction.UP) {
				newOnTop = true;
			} else if (existing.getValue(SlabBlock.TYPE) == SlabType.TOP && hit.getDirection() == Direction.DOWN) {
				newOnTop = false;
			} else {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				BlockState added = item.getBlock().defaultBlockState();
				merge(level, pos, newOnTop ? existing : added, newOnTop ? added : existing);
				SoundType sound = added.getSoundType();
				level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
				level.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
				stack.consume(1, player);
			}
			return InteractionResult.SUCCESS;
		});

		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
			if (!state.is(CCBlocks.MIXED_SLAB) || !(level instanceof ServerLevel serverLevel)) {
				return true;
			}
			HitResult hit = player.pick(player.blockInteractionRange() + 1.0, 0.0F, false);
			boolean top = !(hit instanceof BlockHitResult blockHit) || blockHit.getLocation().y - pos.getY() >= 0.5;
			breakHalf(serverLevel, pos, player, top);
			return false;
		});
	}

	public static void merge(Level level, BlockPos pos, BlockState bottom, BlockState top) {
		level.setBlock(pos, CCBlocks.MIXED_SLAB.defaultBlockState(), Block.UPDATE_ALL);
		level.getBlockEntity(pos, CCBlockEntities.MIXED_SLAB).ifPresent(be -> be.setSlabs(bottom, top));
	}

	/** Removes one half and leaves the other one as a normal slab. */
	public static void breakHalf(ServerLevel level, BlockPos pos, Player player, boolean top) {
		MixedSlabBlockEntity slabs = level.getBlockEntity(pos, CCBlockEntities.MIXED_SLAB).orElse(null);
		if (slabs == null) {
			return;
		}
		BlockState broken = top ? slabs.top() : slabs.bottom();
		BlockState kept = top ? slabs.bottom() : slabs.top();
		slabs.clear();
		level.levelEvent(2001, pos, Block.getId(broken));
		if (!player.preventsBlockDrops() && player.hasCorrectToolForDrops(broken)) {
			Block.dropResources(broken, level, pos, null, player, player.getMainHandItem());
		}
		level.setBlock(pos, kept, Block.UPDATE_ALL);
		level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
	}
}
