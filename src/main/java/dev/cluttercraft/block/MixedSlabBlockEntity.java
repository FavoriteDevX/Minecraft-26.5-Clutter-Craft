package dev.cluttercraft.block;

import dev.cluttercraft.registry.CCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** The two slabs of a {@link MixedSlabBlock}. */
public class MixedSlabBlockEntity extends BlockEntity {
	private BlockState bottom = Blocks.AIR.defaultBlockState();
	private BlockState top = Blocks.AIR.defaultBlockState();

	public MixedSlabBlockEntity(BlockPos pos, BlockState state) {
		super(CCBlockEntities.MIXED_SLAB, pos, state);
	}

	public BlockState bottom() {
		return this.bottom;
	}

	public BlockState top() {
		return this.top;
	}

	public void setSlabs(BlockState bottom, BlockState top) {
		this.bottom = half(bottom, SlabType.BOTTOM);
		this.top = half(top, SlabType.TOP);
		this.setChanged();
		if (this.level != null) {
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
		}
	}

	/** Forget both halves (so removing the block drops nothing more). */
	public void clear() {
		this.bottom = Blocks.AIR.defaultBlockState();
		this.top = Blocks.AIR.defaultBlockState();
	}

	public static BlockState half(BlockState slab, SlabType type) {
		return slab.hasProperty(SlabBlock.TYPE) ? slab.setValue(SlabBlock.TYPE, type).setValue(SlabBlock.WATERLOGGED, false) : slab;
	}

	/** Broken by an explosion, a piston or a command: both slabs drop. */
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (this.level instanceof ServerLevel level) {
			for (BlockState half : new BlockState[]{this.bottom, this.top}) {
				if (!half.isAir()) {
					Block.dropResources(half, level, pos);
				}
			}
		}
		this.clear();
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.bottom = input.read("bottom", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
		this.top = input.read("top", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.store("bottom", BlockState.CODEC, this.bottom);
		output.store("top", BlockState.CODEC, this.top);
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return this.saveWithoutMetadata(registries);
	}
}
