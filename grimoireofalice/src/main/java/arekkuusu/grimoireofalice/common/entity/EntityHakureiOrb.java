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

import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Reimu's yin-yang orb. It grows above its thrower while the gohei is held down, then flies off, bouncing off
 * blocks. It hurts more the bigger it grew.
 */
public class EntityHakureiOrb extends ThrowableProjectile {

	private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(EntityHakureiOrb.class, EntityDataSerializers.FLOAT);
	public static final float MAX_SIZE = 8;

	private boolean isMoving;

	public EntityHakureiOrb(EntityType<? extends EntityHakureiOrb> type, Level level) {
		super(type, level);
	}

	public EntityHakureiOrb(Level level, LivingEntity thrower) {
		super(ModEntities.HAKUREI_ORB.get(), thrower, level);
		setPos(thrower.getX(), thrower.getY() + 6, thrower.getZ());
		setSize(1F);
	}

	@Override
	protected void defineSynchedData() {
		entityData.define(SIZE, 0F);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
		super.onSyncedDataUpdated(key);
		if(SIZE.equals(key)) {
			refreshDimensions();
		}
	}

	@Override
	public EntityDimensions getDimensions(Pose pose) {
		return super.getDimensions(pose).scale(1 + getSize() * 8);
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide) {
			return;
		}
		if(!(getOwner() instanceof LivingEntity thrower) || !thrower.isAlive()) {
			discard();
			return;
		}
		if(thrower.isUsingItem() && !isMoving) {
			setPos(thrower.getX(), thrower.getY() + 4, thrower.getZ());
			setDeltaMovement(Vec3.ZERO);
			if(getSize() < MAX_SIZE) {
				setSize(getSize() + 0.1F);
			}
		} else if(!isMoving) {
			shootFromRotation(thrower, thrower.getXRot(), thrower.getYRot(), 0F, 1F, 1F);
			isMoving = true;
		} else {
			setDeltaMovement(getDeltaMovement().add(0, -0.05D, 0));
		}
		if(tickCount > 200) {
			discard();
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		Entity hit = result.getEntity();
		if(hit != getOwner()) {
			hit.hurt(damageSources().thorns(this), getSize() * 2);
			if(!level().isClientSide) {
				discard();
			}
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		Vec3 motion = getDeltaMovement();
		Direction.Axis axis = result.getDirection().getAxis();
		setDeltaMovement(axis == Direction.Axis.X ? motion.x * -0.5 : motion.x,
				axis == Direction.Axis.Y ? motion.y * -0.5 : motion.y,
				axis == Direction.Axis.Z ? motion.z * -0.5 : motion.z);
	}

	@Override
	protected float getGravity() {
		return 0;
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	public void setSize(float size) {
		entityData.set(SIZE, size);
	}

	public float getSize() {
		return entityData.get(SIZE);
	}
}
