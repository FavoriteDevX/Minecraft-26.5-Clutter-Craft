package dev.cluttercraft.item;

import dev.cluttercraft.ClutterCraft;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The minerals that can be fused into a weapon at the crafting table, each with its own perk.
 * The perk is a real attribute modifier on the weapon, so the game itself shows it in the tooltip.
 */
public enum FuseMaterial {
	COPPER("copper", Items.COPPER_INGOT, 0xB4684D, List.of(new Perk(Attributes.ATTACK_SPEED, 0.25))),
	IRON("iron", Items.IRON_INGOT, 0xD8D8D8, List.of(new Perk(Attributes.ATTACK_DAMAGE, 0.5), new Perk(Attributes.ATTACK_KNOCKBACK, 0.2))),
	GOLD("gold", Items.GOLD_INGOT, 0xF5C842, List.of(new Perk(Attributes.LUCK, 2.0))),
	REDSTONE("redstone", Items.REDSTONE, 0xD42A2A, List.of(new Perk(Attributes.ATTACK_SPEED, 0.4))),
	LAPIS("lapis", Items.LAPIS_LAZULI, 0x3657C9, List.of(new Perk(Attributes.LUCK, 1.0), new Perk(Attributes.ATTACK_SPEED, 0.15))),
	QUARTZ("quartz", Items.QUARTZ, 0xEDE6DC, List.of(new Perk(Attributes.SWEEPING_DAMAGE_RATIO, 0.3))),
	AMETHYST("amethyst", Items.AMETHYST_SHARD, 0x9A5CC6, List.of(new Perk(Attributes.ATTACK_KNOCKBACK, 0.75))),
	EMERALD("emerald", Items.EMERALD, 0x17DD62, List.of(new Perk(Attributes.LUCK, 1.5), new Perk(Attributes.ATTACK_DAMAGE, 0.5))),
	DIAMOND("diamond", Items.DIAMOND, 0x4AEDD9, List.of(new Perk(Attributes.ATTACK_DAMAGE, 1.0))),
	NETHERITE("netherite", Items.NETHERITE_INGOT, 0x5C4A4E, List.of(new Perk(Attributes.ATTACK_DAMAGE, 1.5), new Perk(Attributes.ATTACK_KNOCKBACK, 0.3)));

	private final String id;
	private final Item item;
	private final int color;
	private final List<Perk> perks;

	FuseMaterial(String id, Item item, int color, List<Perk> perks) {
		this.id = id;
		this.item = item;
		this.color = color;
		this.perks = perks;
	}

	public String id() {
		return this.id;
	}

	public Item item() {
		return this.item;
	}

	public int color() {
		return this.color;
	}

	public List<Perk> perks() {
		return this.perks;
	}

	public static Optional<FuseMaterial> of(ItemStack stack) {
		for (FuseMaterial material : values()) {
			if (stack.is(material.item)) {
				return Optional.of(material);
			}
		}
		return Optional.empty();
	}

	public static Optional<FuseMaterial> byId(String id) {
		for (FuseMaterial material : values()) {
			if (material.id.equals(id)) {
				return Optional.of(material);
			}
		}
		return Optional.empty();
	}

	public record Perk(Holder<Attribute> attribute, double amount) {
		public AttributeModifier modifier(int index) {
			return new AttributeModifier(ClutterCraft.id("fused_" + index), this.amount, AttributeModifier.Operation.ADD_VALUE);
		}
	}
}
