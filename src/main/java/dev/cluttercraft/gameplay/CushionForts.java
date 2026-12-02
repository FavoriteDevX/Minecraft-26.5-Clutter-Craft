package dev.cluttercraft.gameplay;

import dev.cluttercraft.registry.CCTags;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Cushion forts, made with the game's own cushions:
 * <ul>
 * <li>use a cushion on a cushion to stack it on top (up to {@link #MAX_STACK} high, 2 blocks);</li>
 * <li>cushions are solid: stacks are soft walls you can bump into and stand on;</li>
 * <li>landing on a cushion never hurts;</li>
 * <li>Fort Blankets ({@link dev.cluttercraft.block.FortBlanketBlock}) hang between the stacks as a roof;</li>
 * <li>and hitting someone with a cushion is a pillow fight: big knockback, no damage.</li>
 * </ul>
 */
public final class CushionForts {
	public static final int MAX_STACK = 8;
	public static final double CUSHION_HEIGHT = 0.25;

	private CushionForts() {}

	public static void init() {
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
			!(source.is(DamageTypeTags.IS_FALL) && cushionUnder(entity)));

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			ItemStack held = player.getItemInHand(hand);
			if (!held.is(CCTags.Items.CUSHIONS) || !(entity instanceof LivingEntity target) || player.isSpectator()) {
				return InteractionResult.PASS;
			}
			if (level instanceof ServerLevel serverLevel) {
				pillowHit(serverLevel, player, target, held);
			}
			return InteractionResult.SUCCESS;
		});
	}

	public static boolean cushionUnder(Entity entity) {
		AABB feet = entity.getBoundingBox();
		AABB under = new AABB(feet.minX, feet.minY - 0.3, feet.minZ, feet.maxX, feet.minY + 0.05, feet.maxZ);
		return !entity.level().getEntitiesOfClass(Cushion.class, under).isEmpty();
	}

	public static void pillowHit(ServerLevel level, Player player, LivingEntity target, ItemStack cushion) {
		// pushed straight away from the player (knockback subtracts the vector it is given)
		double dx = target.getX() - player.getX();
		double dz = target.getZ() - player.getZ();
		if (dx * dx + dz * dz < 1.0E-4) {
			float yaw = player.getYRot() * Mth.DEG_TO_RAD;
			dx = -Mth.sin(yaw);
			dz = Mth.cos(yaw);
		}
		target.knockback(1.1, -dx, -dz, level.damageSources().playerAttack(player), 0.0F);
		target.needsSync = true;
		var color = cushion.getOrDefault(net.minecraft.core.component.DataComponents.CUSHION_COLOR, net.minecraft.world.item.DyeColor.WHITE);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.WOOL.pick(color).defaultBlockState()),
			target.getX(), target.getY(0.6), target.getZ(), 18, 0.3, 0.3, 0.3, 0.1);
		level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.CUSHION_PLACE, SoundSource.PLAYERS, 1.0F, 0.8F);
	}

	/** Stacks the held cushion on top of the column that {@code base} belongs to. */
	public static boolean stack(Cushion base, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(base.level() instanceof ServerLevel level)) {
			return true;
		}
		Vec3 top = base.position();
		int height = 1;
		for (int i = 0; i < 32; i++) {
			Vec3 next = top.add(0, CUSHION_HEIGHT, 0);
			Vec3 middle = next.add(0, CUSHION_HEIGHT / 2.0, 0); // probe the middle of the next slot, not the top of this one
			if (level.getEntitiesOfClass(Cushion.class, new AABB(middle, middle).inflate(0.2, 0.05, 0.2)).isEmpty()) {
				break;
			}
			top = next;
			height++;
		}
		if (height >= MAX_STACK) {
			player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.cluttercraft.cushion.too_high"));
			return true;
		}
		Vec3 pos = top.add(0, CUSHION_HEIGHT, 0);
		AABB box = EntityTypes.CUSHION.getSpawnAABB(pos);
		if (!level.noCollision(box.deflate(0.01))) { // touching the cushion below is fine
			return true;
		}
		Cushion cushion = EntityTypes.CUSHION.create(level, EntityType.createDefaultStackConfig(level, stack, player), BlockPos.containing(pos),
			EntitySpawnReason.SPAWN_ITEM_USE, false, false);
		if (cushion == null) {
			return true;
		}
		cushion.snapTo(pos, base.getYRot(), 0.0F);
		level.addFreshEntity(cushion);
		level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.CUSHION_PLACE, SoundSource.BLOCKS, 0.75F, 0.9F + height * 0.05F);
		stack.consume(1, player);
		return true;
	}
}
