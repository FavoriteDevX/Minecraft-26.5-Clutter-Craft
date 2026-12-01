package dev.cluttercraft.gameplay;

import dev.cluttercraft.block.SheetedBedBlock;
import dev.cluttercraft.block.SheetedBedBlockEntity;
import dev.cluttercraft.registry.CCBlocks;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * Bed sheets: use a banner on a bed to spread its pattern over the bed like a sheet (the bed keeps
 * its colour, its sleeping rules and the respawn point). Use shears to take the banner back.
 */
public final class BedSheets {
	private BedSheets() {}

	public static void init() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			BlockState state = level.getBlockState(hit.getBlockPos());
			if (!(state.getBlock() instanceof BedBlock) || player.isSecondaryUseActive() || player.isSpectator()) {
				return InteractionResult.PASS;
			}
			boolean banner = stack.getItem() instanceof BannerItem;
			boolean shears = stack.is(Items.SHEARS) && state.is(CCBlocks.SHEETED_BED);
			if (!banner && !shears) {
				return InteractionResult.PASS;
			}
			if (level instanceof ServerLevel serverLevel) {
				if (banner) {
					applySheet(serverLevel, hit.getBlockPos(), stack, player);
				} else {
					removeSheet(serverLevel, hit.getBlockPos(), player);
					stack.hurtAndBreak(1, player, hand);
				}
			}
			return InteractionResult.SUCCESS;
		});
	}

	/** Spreads {@code banner} over the bed at {@code pos} (either half). Returns false if it isn't a whole bed. */
	public static boolean applySheet(ServerLevel level, BlockPos pos, ItemStack banner, Player player) {
		BlockState state = level.getBlockState(pos);
		BlockPos otherPos = pos.relative(AbstractBedBlock.getConnectedDirection(state));
		BlockState other = level.getBlockState(otherPos);
		if (!(state.getBlock() instanceof BedBlock bed) || !other.is(state.getBlock())) {
			return false;
		}
		DyeColor color = state.is(CCBlocks.SHEETED_BED) ? state.getValue(SheetedBedBlock.COLOR) : bed.getColor();
		if (state.is(CCBlocks.SHEETED_BED)) {
			SheetedBedBlockEntity sheet = SheetedBedBlock.sheet(level, pos);
			if (sheet != null && !sheet.banner().isEmpty()) {
				giveBack(player, sheet.takeBanner());
			}
		} else {
			level.setBlock(pos, sheeted(state, color), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
			level.setBlock(otherPos, sheeted(other, color), Block.UPDATE_ALL);
		}
		for (BlockPos half : new BlockPos[]{pos, otherPos}) {
			SheetedBedBlockEntity sheet = SheetedBedBlock.sheet(level, half);
			if (sheet != null) {
				sheet.setBanner(banner);
			}
		}
		banner.consume(1, player);
		level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		return true;
	}

	public static void removeSheet(ServerLevel level, BlockPos pos, Player player) {
		BlockState state = level.getBlockState(pos);
		BlockPos otherPos = pos.relative(AbstractBedBlock.getConnectedDirection(state));
		BlockState other = level.getBlockState(otherPos);
		ItemStack banner = ItemStack.EMPTY;
		for (BlockPos half : new BlockPos[]{pos, otherPos}) {
			SheetedBedBlockEntity sheet = SheetedBedBlock.sheet(level, half);
			if (sheet != null) {
				ItemStack taken = sheet.takeBanner();
				if (banner.isEmpty()) {
					banner = taken;
				}
			}
		}
		DyeColor color = state.getValue(SheetedBedBlock.COLOR);
		level.setBlock(pos, plain(state, color), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		if (other.is(CCBlocks.SHEETED_BED)) {
			level.setBlock(otherPos, plain(other, color), Block.UPDATE_ALL);
		}
		giveBack(player, banner);
		level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
	}

	private static void giveBack(Player player, ItemStack stack) {
		dev.cluttercraft.gameplay.Gifts.give(player, stack);
	}

	private static BlockState sheeted(BlockState bed, DyeColor color) {
		return CCBlocks.SHEETED_BED.defaultBlockState()
			.setValue(HorizontalDirectionalBlock.FACING, bed.getValue(HorizontalDirectionalBlock.FACING))
			.setValue(BedBlock.PART, bed.getValue(BedBlock.PART))
			.setValue(BedBlock.OCCUPIED, bed.getValue(BedBlock.OCCUPIED))
			.setValue(SheetedBedBlock.COLOR, color);
	}

	private static BlockState plain(BlockState bed, DyeColor color) {
		return SheetedBedBlock.plainBed(color).defaultBlockState()
			.setValue(HorizontalDirectionalBlock.FACING, bed.getValue(HorizontalDirectionalBlock.FACING))
			.setValue(BedBlock.PART, bed.getValue(BedBlock.PART))
			.setValue(BedBlock.OCCUPIED, bed.getValue(BedBlock.OCCUPIED));
	}
}
