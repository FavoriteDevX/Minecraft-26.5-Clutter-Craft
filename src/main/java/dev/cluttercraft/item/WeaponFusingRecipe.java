package dev.cluttercraft.item;

import com.mojang.serialization.MapCodec;
import dev.cluttercraft.registry.CCComponents;
import dev.cluttercraft.registry.CCTags;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Weapon Fusing: a weapon plus one mineral, anywhere in the crafting grid, gives the same weapon
 * (enchantments, name and damage kept) with that mineral fused in. Fusing again replaces the old one.
 */
public class WeaponFusingRecipe extends CustomRecipe {
	public static final WeaponFusingRecipe INSTANCE = new WeaponFusingRecipe();
	public static final MapCodec<WeaponFusingRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
	public static final StreamCodec<RegistryFriendlyByteBuf, WeaponFusingRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
	public static final RecipeSerializer<WeaponFusingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	@Override
	public boolean matches(CraftingInput input, Level level) {
		return find(input) != null;
	}

	@Override
	public ItemStack assemble(CraftingInput input) {
		Found found = find(input);
		return found == null ? ItemStack.EMPTY : fuse(found.weapon, found.material);
	}

	/** Returns a copy of {@code weapon} with {@code material} fused into it. */
	public static ItemStack fuse(ItemStack weapon, FuseMaterial material) {
		ItemStack result = weapon.copyWithCount(1);
		ItemAttributeModifiers base = result.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
		List<ItemAttributeModifiers.Entry> kept = new ArrayList<>();
		for (ItemAttributeModifiers.Entry entry : base.modifiers()) {
			if (!entry.modifier().id().getPath().startsWith("fused_")) {
				kept.add(entry);
			}
		}
		ItemAttributeModifiers modifiers = new ItemAttributeModifiers(kept);
		for (int i = 0; i < material.perks().size(); i++) {
			FuseMaterial.Perk perk = material.perks().get(i);
			modifiers = modifiers.withModifierAdded(perk.attribute(), perk.modifier(i), EquipmentSlotGroup.MAINHAND);
		}
		result.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers);
		result.set(CCComponents.FUSED_MATERIAL, new FusedMaterial(material.id()));
		return result;
	}

	private record Found(ItemStack weapon, FuseMaterial material) {}

	private static Found find(CraftingInput input) {
		if (input.ingredientCount() != 2) {
			return null;
		}
		ItemStack weapon = ItemStack.EMPTY;
		FuseMaterial material = null;
		for (int slot = 0; slot < input.size(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}
			if (stack.is(CCTags.Items.FUSABLE_WEAPONS)) {
				if (!weapon.isEmpty()) {
					return null;
				}
				weapon = stack;
			} else {
				var fuse = FuseMaterial.of(stack);
				if (fuse.isEmpty() || material != null) {
					return null;
				}
				material = fuse.get();
			}
		}
		if (weapon.isEmpty() || material == null) {
			return null;
		}
		FusedMaterial already = weapon.get(CCComponents.FUSED_MATERIAL);
		if (already != null && already.material().equals(material.id())) {
			return null;
		}
		return new Found(weapon, material);
	}

	@Override
	public RecipeSerializer<WeaponFusingRecipe> getSerializer() {
		return SERIALIZER;
	}
}
