package dev.cluttercraft.block;

import dev.cluttercraft.registry.CCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Holds the banner used as the bed sheet (one copy on each half of the bed). */
public class SheetedBedBlockEntity extends BlockEntity {
	private ItemStack banner = ItemStack.EMPTY;

	public SheetedBedBlockEntity(BlockPos pos, BlockState state) {
		super(CCBlockEntities.SHEETED_BED, pos, state);
	}

	public ItemStack banner() {
		return this.banner;
	}

	public void setBanner(ItemStack banner) {
		this.banner = banner.copyWithCount(1);
		this.setChanged();
		if (this.level != null) {
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
		}
	}

	/** Takes the banner out without dropping it (used by shears, which hand it back themselves). */
	public ItemStack takeBanner() {
		ItemStack taken = this.banner;
		this.banner = ItemStack.EMPTY;
		return taken;
	}

	/** Breaking the bed gives the banner back (once, from the head half). */
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (this.level != null && !this.banner.isEmpty() && state.hasProperty(BedBlock.PART) && state.getValue(BedBlock.PART) == BedPart.HEAD) {
			Containers.dropItemStack(this.level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, this.banner.copy());
			this.banner = ItemStack.EMPTY;
		}
	}

	public DyeColor baseColor() {
		return this.banner.getItem() instanceof BannerItem item ? item.getColor() : DyeColor.WHITE;
	}

	public BannerPatternLayers patterns() {
		return this.banner.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.banner = input.read("banner", ItemStack.CODEC).orElse(ItemStack.EMPTY);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		if (!this.banner.isEmpty()) {
			output.store("banner", ItemStack.CODEC, this.banner);
		}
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
