/*
 * This class was created by <ArekkuusuJerii>. It's distributed as
 * part of the Grimoire Of Alice Mod. Get the Source Code in github:
 * https://github.com/ArekkuusuJerii/Grimoire-Of-Alice
 *
 * Grimoire Of Alice is Open Source and distributed under the
 * Grimoire Of Alice license: https://github.com/ArekkuusuJerii/Grimoire-Of-Alice/blob/master/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2. See NOTICE.
 */
package arekkuusu.grimoireofalice.common.entity;

import arekkuusu.grimoireofalice.common.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Elly's thrown scythe. It flies back towards the thrower like a boomerang, weakening over time, and sticks in the
 * blocks it hits. Only the thrower can pick it up again. This merges 1.12.2's {@code EntityThrow} into the scythe,
 * its only user.
 */
public class EntityEllyScythe extends ThrowableProjectile {

	private static final EntityDataAccessor<Boolean> CRITICAL = SynchedEntityData.defineId(EntityEllyScythe.class, EntityDataSerializers.BOOLEAN);
	private static final double RETURN_STRENGTH = 0.05D;
	private static final float MIN_FLOAT_STRENGTH = 0.4F;

	private ItemStack stack = ItemStack.EMPTY;
	private float strength;
	private int shake;
	private boolean inGround;
	private boolean creativePickup;

	public EntityEllyScythe(EntityType<? extends EntityEllyScythe> type, Level level) {
		super(type, level);
	}

	public EntityEllyScythe(Level level, LivingEntity thrower, ItemStack stack, float velocity) {
		super(ModEntities.ELLY_SCYTHE.get(), thrower, level);
		shootFromRotation(thrower, thrower.getXRot(), thrower.getYRot(), 0.0F, velocity, 0.0F);
		this.stack = stack.copy();
		this.strength = Math.min(1.5F, velocity);
		this.shake = 20;
		this.creativePickup = thrower instanceof Player player && player.getAbilities().instabuild;
	}

	@Override
	protected void defineSynchedData() {
		entityData.define(CRITICAL, false);
	}

	public boolean getCritical() {
		return entityData.get(CRITICAL);
	}

	public void setCritical(boolean critical) {
		entityData.set(CRITICAL, critical);
	}

	public ItemStack getStack() {
		return stack.isEmpty() ? new ItemStack(ModItems.ELLY_SCYTHE.get()) : stack;
	}

	@Override
	public void tick() {
		if(shake > 0) {
			--shake;
		}
		if(inGround) {
			baseTick();
		} else {
			super.tick();
		}
		if(level().isClientSide) {
			if(getCritical()) {
				Vec3 motion = getDeltaMovement();
				for(int i = 0; i < 2; i++) {
					level().addParticle(ParticleTypes.ENCHANTED_HIT, getX() + motion.x * i / 4D, getY() + motion.y * i / 4D,
							getZ() + motion.z * i / 4D, -motion.x, -motion.y + 0.2D, -motion.z);
				}
			}
			return;
		}
		Entity thrower = getOwner();
		if(thrower == null || tickCount > 250) {
			stop();
			return;
		}
		strength *= 0.994F;
		if(strength < MIN_FLOAT_STRENGTH) {
			setCritical(false);
			strength = 0F;
		}
		if(strength > 0F && !inGround) {
			Vec3 away = new Vec3(getX() - thrower.getX(), getY() - thrower.getEyeY(), getZ() - thrower.getZ()).normalize();
			setDeltaMovement(getDeltaMovement().subtract(away.scale(RETURN_STRENGTH)));
		}
	}

	private void stop() {
		ItemStack item = getStack();
		if(item.getDamageValue() < item.getMaxDamage()) {
			ItemEntity entity = new ItemEntity(level(), getX(), getY(), getZ(), item);
			entity.setDefaultPickUpDelay();
			level().addFreshEntity(entity);
		}
		discard();
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		Vec3 hit = result.getLocation();
		Vec3 back = hit.subtract(position()).normalize().scale(0.05D);
		setPos(hit.x - back.x, hit.y - back.y, hit.z - back.z);
		setDeltaMovement(Vec3.ZERO);
		inGround = true;
		setCritical(false);
		shake = 0;
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		setDeltaMovement(getDeltaMovement().scale(-0.1D));
		setYRot(getYRot() + 180F);
		yRotO += 180F;
		Entity hit = result.getEntity();
		if(hit != getOwner() && getOwner() instanceof Player thrower && hit instanceof LivingEntity target && !level().isClientSide) {
			if(target.getMobType() == MobType.UNDEAD) {
				target.addEffect(new MobEffectInstance(MobEffects.HEAL, 64, 0));
			} else {
				target.addEffect(new MobEffectInstance(MobEffects.HARM, 64, 0));
			}
			target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 64, 0));
			thrower.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 64, 3));
			stack.hurtAndBreak(1, thrower, p -> {
			});
		}
	}

	@Override
	public void playerTouch(Player player) {
		if(level().isClientSide || !(inGround || shake <= 0) || getOwner() == null) {
			return;
		}
		boolean canPickup = creativePickup ? player.getAbilities().instabuild : player == getOwner();
		if(canPickup) {
			if(!player.getAbilities().instabuild) {
				ItemHandlerHelper.giveItemToPlayer(player, stack);
			}
			discard();
		} else {
			setDeltaMovement(getDeltaMovement().scale(-0.1D));
		}
	}

	@Override
	protected float getGravity() {
		return 0;
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.put("Stack", stack.save(new CompoundTag()));
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		stack = ItemStack.of(tag.getCompound("Stack"));
	}
}
