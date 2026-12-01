package dev.cluttercraft.gameplay;

import dev.cluttercraft.registry.CCAttachments;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Minecart trains: use an Iron Chain on one minecart and then on the one behind it to chain them.
 * Each chained cart follows the cart in front of it like a spring, so pushing, powering or riding the
 * first cart pulls the whole train. Shears unchain a cart and give the chain back.
 */
public final class MinecartTrains {
	/** Distance the chain keeps between the centres of two carts. */
	public static final double LINK_LENGTH = 2.2;
	/** Past this distance the chain snaps. */
	public static final double BREAK_LENGTH = 10.0;
	public static final double MAX_SELECT_DISTANCE = 6.0;
	private static final Map<UUID, UUID> SELECTED = new HashMap<>();

	private MinecartTrains() {}

	public static void init() {
		UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (!(entity instanceof AbstractMinecart cart) || player.isSpectator()) {
				return InteractionResult.PASS;
			}
			ItemStack stack = player.getItemInHand(hand);
			if (stack.is(Items.SHEARS) && cart.hasAttached(CCAttachments.TRAIN_LEADER)) {
				if (!level.isClientSide()) {
					unchain(cart, true);
					stack.hurtAndBreak(1, player, hand);
				}
				return InteractionResult.SUCCESS;
			}
			if (!stack.is(Items.IRON_CHAIN)) {
				return InteractionResult.PASS;
			}
			if (level instanceof ServerLevel serverLevel) {
				select(player, serverLevel, cart, stack);
			}
			return InteractionResult.SUCCESS;
		});
	}

	private static void select(Player player, ServerLevel level, AbstractMinecart cart, ItemStack chain) {
		UUID firstId = SELECTED.remove(player.getUUID());
		Entity first = firstId == null ? null : level.getEntity(firstId);
		if (!(first instanceof AbstractMinecart front) || front == cart || front.distanceTo(cart) > MAX_SELECT_DISTANCE) {
			SELECTED.put(player.getUUID(), cart.getUUID());
			player.sendOverlayMessage(Component.translatable("message.cluttercraft.train.first"));
			level.playSound(null, cart.getX(), cart.getY(), cart.getZ(), SoundEvents.CHAIN_HIT, SoundSource.NEUTRAL, 0.8F, 1.2F);
			return;
		}
		if (!chain(level, front, cart)) {
			player.sendOverlayMessage(Component.translatable("message.cluttercraft.train.loop"));
			return;
		}
		chain.consume(1, player);
		player.sendOverlayMessage(Component.translatable("message.cluttercraft.train.linked"));
	}

	/** Chains {@code follower} behind {@code leader}; refuses loops. */
	public static boolean chain(ServerLevel level, AbstractMinecart leader, AbstractMinecart follower) {
		Entity walk = leader;
		for (int i = 0; i < 64 && walk != null; i++) {
			if (walk == follower) {
				return false;
			}
			UUID next = walk.getAttached(CCAttachments.TRAIN_LEADER);
			walk = next == null ? null : level.getEntity(next);
		}
		follower.setAttached(CCAttachments.TRAIN_LEADER, leader.getUUID());
		level.playSound(null, follower.getX(), follower.getY(), follower.getZ(), SoundEvents.CHAIN_PLACE, SoundSource.NEUTRAL, 1.0F, 1.0F);
		return true;
	}

	public static void unchain(AbstractMinecart cart, boolean dropChain) {
		if (cart.removeAttached(CCAttachments.TRAIN_LEADER) != null && dropChain && cart.level() instanceof ServerLevel level) {
			cart.spawnAtLocation(level, new ItemStack(Items.IRON_CHAIN));
			level.playSound(null, cart.getX(), cart.getY(), cart.getZ(), SoundEvents.CHAIN_BREAK, SoundSource.NEUTRAL, 1.0F, 1.0F);
		}
	}

	public static @Nullable AbstractMinecart leader(AbstractMinecart cart) {
		UUID id = cart.getAttached(CCAttachments.TRAIN_LEADER);
		if (id == null) {
			return null;
		}
		return cart.level().getEntity(id) instanceof AbstractMinecart leader ? leader : null;
	}

	/** Called every server tick for every minecart, before it moves. */
	public static void tick(AbstractMinecart cart) {
		if (!(cart.level() instanceof ServerLevel level)) {
			return;
		}
		UUID id = cart.getAttached(CCAttachments.TRAIN_LEADER);
		if (id == null) {
			return;
		}
		Entity found = level.getEntity(id);
		if (found == null) {
			return; // the cart in front may be in an unloaded chunk: keep the chain
		}
		if (!(found instanceof AbstractMinecart leader) || leader.isRemoved()) {
			unchain(cart, true);
			return;
		}
		Vec3 delta = leader.position().subtract(cart.position());
		double distance = delta.length();
		if (distance > BREAK_LENGTH) {
			unchain(cart, true);
			return;
		}
		if (distance < 1.0E-4) {
			return;
		}
		Vec3 direction = delta.scale(1.0 / distance);
		double stretch = distance - LINK_LENGTH;
		double closing = leader.getDeltaMovement().subtract(cart.getDeltaMovement()).dot(direction);
		Vec3 pull = direction.scale(stretch * 0.35 + closing * 0.5);
		cart.setDeltaMovement(cart.getDeltaMovement().add(pull));
		leader.setDeltaMovement(leader.getDeltaMovement().subtract(pull.scale(0.1)));
	}
}
