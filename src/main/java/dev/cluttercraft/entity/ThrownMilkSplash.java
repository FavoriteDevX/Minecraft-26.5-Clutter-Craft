package dev.cluttercraft.entity;

import dev.cluttercraft.registry.CCEntities;
import dev.cluttercraft.registry.CCItems;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

/** A thrown Splash Potion of Milk: clears every effect from whoever is inside the splash. */
public class ThrownMilkSplash extends ThrowableItemProjectile {
	public static final double RADIUS = 4.0;
	/** Level event of a splash potion breaking (particles + glass sound), tinted milk white. */
	private static final int SPLASH_EVENT = 2002;

	public ThrownMilkSplash(EntityType<? extends ThrownMilkSplash> type, Level level) {
		super(type, level);
	}

	public ThrownMilkSplash(Level level, LivingEntity owner, ItemStack stack) {
		super(CCEntities.MILK_SPLASH, owner, level, stack);
	}

	@Override
	protected Item getDefaultItem() {
		return CCItems.SPLASH_POTION_OF_MILK;
	}

	@Override
	protected double getDefaultGravity() {
		return 0.05;
	}

	@Override
	protected void onHit(HitResult hitResult) {
		super.onHit(hitResult);
		if (this.level() instanceof ServerLevel level) {
			splash(level);
			this.discard();
		}
	}

	public void splash(ServerLevel level) {
		AABB area = this.getBoundingBox().inflate(RADIUS, 2.0, RADIUS);
		List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area, e -> e.distanceToSqr(this) <= RADIUS * RADIUS * 4);
		for (LivingEntity target : targets) {
			target.removeAllEffects();
		}
		level.levelEvent(SPLASH_EVENT, this.blockPosition(), 0xF4F1E8);
	}
}
