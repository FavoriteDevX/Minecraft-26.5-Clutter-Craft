package dev.cluttercraft.entity;

import dev.cluttercraft.registry.CCEntities;
import dev.cluttercraft.registry.CCItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Milk Arrow: whoever it hits loses every potion effect (good and bad), like drinking milk. */
public class MilkArrow extends AbstractArrow {
	public MilkArrow(EntityType<? extends MilkArrow> type, Level level) {
		super(type, level);
	}

	public MilkArrow(Level level, LivingEntity owner, ItemStack pickup, @Nullable ItemStack firedFromWeapon) {
		super(CCEntities.MILK_ARROW, owner, level, pickup, firedFromWeapon);
	}

	public MilkArrow(Level level, double x, double y, double z, ItemStack pickup, @Nullable ItemStack firedFromWeapon) {
		super(CCEntities.MILK_ARROW, x, y, z, level, pickup, firedFromWeapon);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide() && !this.isInGround() && this.tickCount % 2 == 0) {
			this.level().addParticle(ParticleTypes.ITEM_SNOWBALL, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
		}
	}

	@Override
	protected void doPostHurtEffects(LivingEntity target) {
		super.doPostHurtEffects(target);
		target.removeAllEffects();
	}

	@Override
	protected ItemStack getDefaultPickupItem() {
		return new ItemStack(CCItems.MILK_ARROW);
	}
}
