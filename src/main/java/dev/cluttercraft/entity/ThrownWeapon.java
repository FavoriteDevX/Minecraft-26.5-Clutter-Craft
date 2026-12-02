package dev.cluttercraft.entity;

import dev.cluttercraft.registry.CCEntities;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Any weapon (sword, axe, spear, mace...) shot out of a crossbow. It hits for the weapon's own
 * attack damage plus a crossbow bonus, loses 1 durability per hit, sticks into blocks like a trident
 * (you can stand on it, see {@code ThrownTridentMixin}) and is picked back up by sneaking into it.
 */
public class ThrownWeapon extends AbstractArrow {
	public static final float CROSSBOW_BONUS = 2.0F;
	private static final EntityDataAccessor<ItemStack> DATA_WEAPON = SynchedEntityData.defineId(ThrownWeapon.class, EntityDataSerializers.ITEM_STACK);
	private boolean dealtDamage;

	public ThrownWeapon(EntityType<? extends ThrownWeapon> type, Level level) {
		super(type, level);
	}

	public ThrownWeapon(Level level, LivingEntity owner, ItemStack weapon) {
		super(CCEntities.THROWN_WEAPON, owner, level, weapon, null);
		this.entityData.set(DATA_WEAPON, weapon.copyWithCount(1));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_WEAPON, new ItemStack(Items.IRON_SWORD));
	}

	public ItemStack weapon() {
		return this.entityData.get(DATA_WEAPON);
	}

	/** Attack damage of the weapon as the game computes it for the main hand (base 1, like a fist). */
	public static float weaponDamage(ItemStack weapon) {
		ItemAttributeModifiers modifiers = weapon.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
		return (float) modifiers.compute(Attributes.ATTACK_DAMAGE, 1.0, EquipmentSlot.MAINHAND);
	}

	@Override
	protected @Nullable EntityHitResult findHitEntity(Vec3 from, Vec3 to) {
		return this.dealtDamage ? null : super.findHitEntity(from, to);
	}

	@Override
	protected void onHitEntity(EntityHitResult hitResult) {
		Entity target = hitResult.getEntity();
		Entity owner = this.getOwner();
		DamageSource source = this.damageSources().thrown(this, owner == null ? this : owner);
		float damage = weaponDamage(this.getPickupItemStackOrigin()) + CROSSBOW_BONUS;
		if (this.level() instanceof ServerLevel serverLevel) {
			damage = EnchantmentHelper.modifyDamage(serverLevel, this.getPickupItemStackOrigin(), target, source, damage);
		}
		this.dealtDamage = true;
		boolean hurt = target.hurtOrSimulate(source, damage);
		if (hurt) {
			ItemStack worn = this.getPickupItemStackOrigin().copy();
			if (worn.isDamageableItem() && worn.getDamageValue() < worn.getMaxDamage() - 1) {
				worn.setDamageValue(worn.getDamageValue() + 1);
				this.setPickupItemStack(worn);
			}
			if (target instanceof LivingEntity living) {
				this.doKnockback(living, source);
				this.doPostHurtEffects(living);
			}
		}
		if (target.projectileReceivesSideEffectsOnHit(hurt)) {
			this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.2F);
			this.deflect(ProjectileDeflection.REVERSE, target, this.owner, false, new Vec3(0.02, 0.2, 0.02));
		}
	}

	@Override
	public void playerTouch(Player player) {
		if (this.isInGround() && !player.isShiftKeyDown()) {
			return; // stuck weapons are footholds: sneak into them to pick them up
		}
		if (this.ownedBy(player) || this.getOwner() == null) {
			super.playerTouch(player);
		}
	}

	public boolean stuck() {
		return this.isInGround();
	}

	@Override
	protected ItemStack getDefaultPickupItem() {
		return new ItemStack(Items.IRON_SWORD);
	}

	@Override
	protected SoundEvent getDefaultHitGroundSoundEvent() {
		return SoundEvents.TRIDENT_HIT_GROUND;
	}

	@Override
	public ItemStack getWeaponItem() {
		return this.getPickupItemStackOrigin();
	}

	@Override
	public boolean canBeCollidedWith(@Nullable Entity other) {
		return this.isInGround() || super.canBeCollidedWith(other);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.dealtDamage = input.getBooleanOr("DealtDamage", false);
		this.entityData.set(DATA_WEAPON, this.getPickupItemStackOrigin().copyWithCount(1));
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("DealtDamage", this.dealtDamage);
	}

	@Override
	public boolean shouldRender(double camX, double camY, double camZ) {
		return true;
	}
}
