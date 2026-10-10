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
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Reimu's yin-yang orb. It grows above its thrower while the gohei is held down, then flies off, bouncing off
 * blocks. It hurts more the bigger it grew.
 * <p>
 * In 1.12.2 it hurt only the one creature on the line its centre flew along, however big it was drawn. Now it bursts
 * as soon as the drawn orb touches a creature, and hurts every creature it covers as much.
 */
public class EntityHakureiOrb extends ThrowableProjectile {

	private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(EntityHakureiOrb.class, EntityDataSerializers.FLOAT);
	/** 8 in 1.12.2, which drew it 16 blocks wide, around its thrower, and now that it bursts that was far too much. */
	public static final float MAX_SIZE = 4;
	/** Slower bounces, such as rolling on the ground, stay quiet. */
	private static final double BOUNCE_SOUND_SPEED = 0.3;
	/** The yin-yang fills about this much of the square it is drawn on, which is two blocks wide per size. */
	private static final double DRAWN_RADIUS = 0.9;
	/** Between the thrower's head and the bottom of the orb held above it. */
	private static final double HOLD_GAP = 0.5;
	private static final DustParticleOptions RED = new DustParticleOptions(new Vector3f(0.9F, 0.1F, 0.1F), 2F);
	private static final DustParticleOptions WHITE = new DustParticleOptions(new Vector3f(1F, 1F, 1F), 2F);

	private boolean isMoving;

	public EntityHakureiOrb(EntityType<? extends EntityHakureiOrb> type, Level level) {
		super(type, level);
	}

	public EntityHakureiOrb(Level level, LivingEntity thrower) {
		super(ModEntities.HAKUREI_ORB.get(), thrower, level);
		setSize(1F);
		holdAbove(thrower);
	}

	@Override
	protected void defineSynchedData() {
		entityData.define(SIZE, 0F);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
		super.onSyncedDataUpdated(key);
		if(SIZE.equals(key)) {
			setBoundingBox(makeBoundingBox());
		}
	}

	/** Grown by the size on every side, like 1.12.2, so the orb is drawn centred on the path it hits along. */
	@Override
	protected AABB makeBoundingBox() {
		return super.makeBoundingBox().inflate(getSize());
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
			if(getSize() < MAX_SIZE) {
				setSize(Math.min(getSize() + 0.1F, MAX_SIZE));
			}
			holdAbove(thrower);
			setDeltaMovement(Vec3.ZERO);
		} else if(!isMoving) {
			shootFromRotation(thrower, thrower.getXRot(), thrower.getYRot(), 0F, 1F, 1F);
			isMoving = true;
		} else {
			setDeltaMovement(getDeltaMovement().add(0, -0.05D, 0));
			if(!targets(thrower).isEmpty()) {
				burst(null);
				return;
			}
		}
		if(tickCount > 200) {
			discard();
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		Entity hit = result.getEntity();
		if(hit != getOwner() && !level().isClientSide) {
			burst(hit);
		}
	}

	/**
	 * Just over the thrower's head, higher the bigger it grows. 1.12.2 kept it 4 blocks up, where a grown orb covered
	 * its thrower.
	 */
	private void holdAbove(LivingEntity thrower) {
		setPos(thrower.getX(), thrower.getY() + thrower.getBbHeight() + HOLD_GAP + radius(), thrower.getZ());
	}

	private double radius() {
		return getSize() * DRAWN_RADIUS;
	}

	/** The creatures the drawn orb covers, but not its thrower or the thrower's allies and pets. */
	private List<LivingEntity> targets(@Nullable Entity thrower) {
		double radius = radius();
		Vec3 centre = position();
		return level().getEntitiesOfClass(LivingEntity.class, getBoundingBox(), entity -> entity.isAlive() && !entity.isSpectator()
				&& entity != thrower && (thrower == null || !thrower.isAlliedTo(entity))
				&& !(entity instanceof OwnableEntity pet && thrower != null && pet.getOwnerUUID() != null && pet.getOwnerUUID().equals(thrower.getUUID()))
				&& entity.getBoundingBox().distanceToSqr(centre) <= radius * radius);
	}

	/** Hurts everything the orb covers, and {@code hit} too if the orb flew straight into it, then goes away. */
	private void burst(@Nullable Entity hit) {
		// Half the size of 1.12.2 with twice the damage per size, so a full orb still deals 16
		float damage = getSize() * 4;
		List<LivingEntity> targets = targets(getOwner());
		for(LivingEntity target : targets) {
			target.hurt(damageSources().thorns(this), damage);
		}
		if(hit != null && !targets.contains(hit)) {
			hit.hurt(damageSources().thorns(this), damage);
		}
		if(level() instanceof ServerLevel server) {
			burstEffects(server, position());
		}
		discard();
	}

	/** A burst as big as the orb, which 1.12.2 never showed. */
	private void burstEffects(ServerLevel level, Vec3 pos) {
		float size = getSize();
		double spread = 0.5 + size * 0.4;
		level.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y, pos.z, 2 + (int) size, spread * 0.6, spread * 0.6, spread * 0.6, 0);
		level.sendParticles(RED, pos.x, pos.y, pos.z, 20 + (int) (size * 10), spread, spread, spread, 0);
		level.sendParticles(WHITE, pos.x, pos.y, pos.z, 20 + (int) (size * 10), spread, spread, spread, 0);
		level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.3F + size * 0.05F, 1.6F - size * 0.05F);
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		Vec3 motion = getDeltaMovement();
		Direction.Axis axis = result.getDirection().getAxis();
		if(level() instanceof ServerLevel server && motion.lengthSqr() > BOUNCE_SOUND_SPEED * BOUNCE_SOUND_SPEED) {
			Vec3 pos = result.getLocation();
			server.sendParticles(WHITE, pos.x, pos.y, pos.z, 6, 0.3, 0.3, 0.3, 0);
			server.playSound(null, pos.x, pos.y, pos.z, SoundEvents.SHULKER_BULLET_HIT, SoundSource.PLAYERS, 0.5F, 0.6F);
		}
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
