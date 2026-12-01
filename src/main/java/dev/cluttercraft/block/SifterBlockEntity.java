package dev.cluttercraft.block;

import dev.cluttercraft.ClutterCraft;
import dev.cluttercraft.registry.CCBlockEntities;
import dev.cluttercraft.registry.CCTags;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Sifter's single input slot and its clock. Finds come from data-driven loot tables:
 * {@code cluttercraft:sifting/<dimension namespace>/<dimension path>/<block>} if the current
 * dimension has its own table, otherwise {@code cluttercraft:sifting/<block>}. A new dimension (or a
 * data pack) only has to add tables to change what sifting finds there.
 */
public class SifterBlockEntity extends BlockEntity implements WorldlyContainer {
	public static final int SIFT_TICKS = 40;
	private static final int[] INPUT = {0};
	private static final int[] NONE = {};
	private ItemStack input = ItemStack.EMPTY;
	private int progress;

	public SifterBlockEntity(BlockPos pos, BlockState state) {
		super(CCBlockEntities.SIFTER, pos, state);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, SifterBlockEntity sifter) {
		if (sifter.input.isEmpty()) {
			sifter.progress = 0;
			return;
		}
		if (++sifter.progress >= SIFT_TICKS) {
			sifter.progress = 0;
			sifter.siftOne((ServerLevel) level, pos, state);
		} else if (sifter.progress % 8 == 0) {
			level.playSound(null, pos, SoundEvents.SAND_STEP, SoundSource.BLOCKS, 0.35F, 0.8F + level.getRandom().nextFloat() * 0.4F);
		}
	}

	public void shake() {
		this.progress = SIFT_TICKS - 1;
	}

	/** Puts as much of {@code stack} as fits into the input; returns how many were moved. */
	public int insert(ItemStack stack, boolean creative) {
		if (!this.input.isEmpty() && !ItemStack.isSameItemSameComponents(this.input, stack)) {
			return 0;
		}
		int room = stack.getMaxStackSize() - this.input.getCount();
		int moved = Math.min(room, stack.getCount());
		if (moved <= 0) {
			return 0;
		}
		if (this.input.isEmpty()) {
			this.input = stack.copyWithCount(moved);
		} else {
			this.input.grow(moved);
		}
		if (!creative) {
			stack.shrink(moved);
		}
		this.setChanged();
		return moved;
	}

	private void siftOne(ServerLevel level, BlockPos pos, BlockState state) {
		ItemStack block = this.input.split(1);
		this.setChanged();
		Identifier itemId = BuiltInRegistries.ITEM.getKey(block.getItem());
		List<ItemStack> finds = roll(level, pos, itemId);

		Direction front = state.getValue(HorizontalDirectionalBlock.FACING);
		Container below = HopperBlockEntity.getContainerAt(level, pos.below());
		for (ItemStack find : finds) {
			ItemStack rest = below != null ? HopperBlockEntity.addItem(this, below, find, Direction.UP) : find;
			if (!rest.isEmpty()) {
				Vec3 out = Vec3.atCenterOf(pos).add(front.getStepX() * 0.7, -0.15, front.getStepZ() * 0.7);
				ItemEntity entity = new ItemEntity(level, out.x, out.y, out.z, rest);
				entity.setDeltaMovement(front.getStepX() * 0.15, 0.1, front.getStepZ() * 0.15);
				level.addFreshEntity(entity);
			}
		}
		if (block.getItem() instanceof BlockItem blockItem) {
			level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, blockItem.getBlock().defaultBlockState()),
				pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 12, 0.3, 0.05, 0.3, 0.0);
		}
		level.sendParticles(ParticleTypes.POOF, pos.getX() + 0.5 + front.getStepX() * 0.6, pos.getY() + 0.4,
			pos.getZ() + 0.5 + front.getStepZ() * 0.6, 3, 0.1, 0.1, 0.1, 0.02);
		level.playSound(null, pos, SoundEvents.BRUSH_GRAVEL_COMPLETED, SoundSource.BLOCKS, 0.9F, 1.0F);
	}

	/** Rolls the sifting table for one block (dimension-specific table first). */
	public static List<ItemStack> roll(ServerLevel level, BlockPos pos, Identifier itemId) {
		Identifier dimension = level.dimension().identifier();
		LootTable table = table(level, ClutterCraft.id("sifting/" + dimension.getNamespace() + "/" + dimension.getPath() + "/" + itemId.getPath()));
		if (table == LootTable.EMPTY) {
			table = table(level, ClutterCraft.id("sifting/" + itemId.getPath()));
		}
		LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
			.create(LootContextParamSets.CHEST);
		return table.getRandomItems(params);
	}

	private static LootTable table(ServerLevel level, Identifier id) {
		return level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id));
	}

	// ------------------------------------------------------------------ container (hoppers)

	@Override
	public int[] getSlotsForFace(Direction direction) {
		return direction == Direction.UP ? INPUT : NONE;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack itemStack, @Nullable Direction direction) {
		return direction == Direction.UP && this.canPlaceItem(slot, itemStack);
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack itemStack, Direction direction) {
		return false;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack itemStack) {
		return itemStack.is(CCTags.Items.SIFTABLE);
	}

	@Override
	public int getContainerSize() {
		return 1;
	}

	@Override
	public boolean isEmpty() {
		return this.input.isEmpty();
	}

	@Override
	public ItemStack getItem(int slot) {
		return this.input;
	}

	@Override
	public ItemStack removeItem(int slot, int count) {
		ItemStack taken = this.input.split(count);
		this.setChanged();
		return taken;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		ItemStack taken = this.input;
		this.input = ItemStack.EMPTY;
		this.setChanged();
		return taken;
	}

	@Override
	public void setItem(int slot, ItemStack itemStack) {
		this.input = itemStack;
		this.setChanged();
	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		this.input = ItemStack.EMPTY;
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.input = input.read("input", ItemStack.CODEC).orElse(ItemStack.EMPTY);
		this.progress = input.getIntOr("progress", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		if (!this.input.isEmpty()) {
			output.store("input", ItemStack.CODEC, this.input);
		}
		output.putInt("progress", this.progress);
	}
}
