package dev.cluttercraft.gameplay;

import dev.cluttercraft.ClutterCraft;
import dev.cluttercraft.registry.CCFluids;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Sift Water breaks things down: an item that soaks in it for {@link #SOAK_TICKS} ticks is taken
 * apart into the raw materials of its crafting recipe (Copper Chestplate: 8 Copper Ingots; Iron
 * Block: 9 Iron Ingots; Golden Sword: 2 Gold Ingots and a Stick). Worn-out tools and armour give back
 * a share that matches their remaining durability. Raw materials themselves (ingots, gems, nuggets,
 * dusts, raw ores, logs, planks, sticks...) are left alone, and what comes out is never broken down again.
 */
public final class SiftWater {
	public static final int SOAK_TICKS = 40;
	public static final TagKey<Item> RAW_MATERIALS = TagKey.create(Registries.ITEM, ClutterCraft.id("sift_raw_materials"));
	private static final AttachmentType<Integer> SOAKED = AttachmentRegistry.create(ClutterCraft.id("sift_soaked"));
	private static final AttachmentType<Boolean> SIFTED = AttachmentRegistry.create(ClutterCraft.id("sift_result"));
	private static final Map<RecipeManager, Map<Item, Breakdown>> CACHE = new IdentityHashMap<>();

	/** What one craft of {@code result} (making {@code resultCount} items) was made of. */
	public record Breakdown(List<ItemStack> ingredients, int resultCount) {}

	private SiftWater() {}

	public static boolean isSiftWater(FluidState fluid) {
		return fluid.getType() == CCFluids.SIFT_WATER || fluid.getType() == CCFluids.FLOWING_SIFT_WATER;
	}

	/** Called every tick for every item entity (server side). */
	public static void tick(ItemEntity item) {
		if (!(item.level() instanceof ServerLevel level) || item.isRemoved() || item.hasAttached(SIFTED)) {
			return;
		}
		BlockPos pos = item.blockPosition();
		if (!isSiftWater(level.getFluidState(pos)) && !isSiftWater(level.getFluidState(pos.below()))) {
			if (item.hasAttached(SOAKED)) {
				item.removeAttached(SOAKED);
			}
			return;
		}
		int soaked = item.getAttachedOrElse(SOAKED, 0) + 1;
		if (soaked % 8 == 0) {
			level.sendParticles(ParticleTypes.BUBBLE, item.getX(), item.getY() + 0.1, item.getZ(), 4, 0.15, 0.05, 0.15, 0.02);
		}
		if (soaked < SOAK_TICKS) {
			item.setAttached(SOAKED, soaked);
			return;
		}
		item.removeAttached(SOAKED);
		List<ItemStack> parts = breakDown(level, item.getItem());
		if (parts == null) {
			item.setAttached(SIFTED, true); // nothing to take apart: leave it alone from now on
			return;
		}
		Vec3 at = item.position();
		item.discard();
		for (ItemStack part : parts) {
			ItemEntity out = new ItemEntity(level, at.x, at.y + 0.1, at.z, part);
			out.setDeltaMovement((level.getRandom().nextDouble() - 0.5) * 0.12, 0.18, (level.getRandom().nextDouble() - 0.5) * 0.12);
			out.setAttached(SIFTED, true);
			out.setDefaultPickUpDelay();
			level.addFreshEntity(out);
		}
		level.sendParticles(ParticleTypes.BUBBLE_POP, at.x, at.y + 0.2, at.z, 14, 0.25, 0.1, 0.25, 0.05);
		level.playSound(null, at.x, at.y, at.z, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.NEUTRAL, 1.0F, 0.8F);
	}

	/** The raw materials {@code stack} breaks down into, or null if it doesn't break down. */
	public static @Nullable List<ItemStack> breakDown(ServerLevel level, ItemStack stack) {
		if (stack.isEmpty() || stack.is(RAW_MATERIALS)) {
			return null;
		}
		Breakdown breakdown = breakdowns(level).get(stack.getItem());
		if (breakdown == null || stack.getCount() < breakdown.resultCount()) {
			return null;
		}
		int crafts = stack.getCount() / breakdown.resultCount();
		double share = 1.0;
		if (stack.isDamageableItem() && stack.getMaxDamage() > 0) {
			share = 1.0 - (double) stack.getDamageValue() / stack.getMaxDamage();
		}
		Map<Item, Integer> totals = new HashMap<>();
		List<Item> order = new ArrayList<>();
		for (ItemStack part : breakdown.ingredients()) {
			if (!totals.containsKey(part.getItem())) {
				order.add(part.getItem());
			}
			totals.merge(part.getItem(), part.getCount() * crafts, Integer::sum);
		}
		List<ItemStack> out = new ArrayList<>();
		for (Item item : order) {
			int count = (int) Math.floor(totals.get(item) * share + 1.0E-6);
			while (count > 0) {
				int n = Math.min(count, item.getDefaultMaxStackSize());
				out.add(new ItemStack(item, n));
				count -= n;
			}
		}
		int leftover = stack.getCount() - crafts * breakdown.resultCount();
		if (leftover > 0) {
			out.add(stack.copyWithCount(leftover));
		}
		return out;
	}

	private static Map<Item, Breakdown> breakdowns(ServerLevel level) {
		RecipeManager recipes = level.getServer().getRecipeManager();
		return CACHE.computeIfAbsent(recipes, r -> {
			CACHE.clear();
			Map<Item, Breakdown> map = new HashMap<>();
			for (RecipeHolder<?> holder : r.getRecipes()) {
				List<Optional<Ingredient>> ingredients;
				ItemStack result;
				if (holder.value() instanceof ShapedRecipe shaped) {
					ingredients = shaped.getIngredients();
					result = shaped.assemble(CraftingInput.EMPTY);
				} else if (holder.value() instanceof ShapelessRecipe shapeless) {
					ingredients = shapeless.placementInfo().ingredients().stream().map(Optional::of).toList();
					result = shapeless.assemble(CraftingInput.EMPTY);
				} else {
					continue;
				}
				if (result.isEmpty() || map.containsKey(result.getItem())) {
					continue;
				}
				List<ItemStack> parts = new ArrayList<>();
				boolean usable = true;
				for (Optional<Ingredient> ingredient : ingredients) {
					if (ingredient.isEmpty()) {
						continue;
					}
					Optional<Holder<Item>> first = ingredient.get().items().findFirst();
					if (first.isEmpty() || first.get().value() == result.getItem()) {
						usable = false;
						break;
					}
					parts.add(new ItemStack(first.get().value()));
				}
				if (usable && !parts.isEmpty()) {
					map.put(result.getItem(), new Breakdown(parts, result.getCount()));
				}
			}
			return map;
		});
	}

	public static void init() {}
}
