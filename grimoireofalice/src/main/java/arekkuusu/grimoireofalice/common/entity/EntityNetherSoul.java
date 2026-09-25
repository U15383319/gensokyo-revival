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

import arekkuusu.grimoireofalice.common.ModParticles;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A soul from the sword of Kusanagi. It homes in on its target, or the closest creature, and hurts more the higher
 * the thrower's level.
 */
public class EntityNetherSoul extends ThrowableProjectile {

	private static final double MOVING_STRENGTH = 0.01D;

	@Nullable
	private Entity target;

	public EntityNetherSoul(EntityType<? extends EntityNetherSoul> type, Level level) {
		super(type, level);
	}

	public EntityNetherSoul(Level level, LivingEntity thrower, @Nullable Entity target) {
		super(ModEntities.NETHER_SOUL.get(), thrower, level);
		this.target = target;
	}

	@Override
	protected void defineSynchedData() {
	}

	@Override
	public void tick() {
		super.tick();
		if(isRemoved()) {
			return;
		}
		if(level().isClientSide) {
			level().addParticle(ModParticles.NETHER_FIRE.get(), getX(), getY(), getZ(), 0, 0, 0);
			if(tickCount % 4 == 0) {
				for(int i = 0; i < 5; i++) {
					level().addParticle(ModParticles.RED_GAS.get(), getX(), getY(), getZ(), 0, 0, 0);
				}
			}
			return;
		}
		if(target != null && target.isAlive()) {
			Vec3 toTarget = new Vec3(target.getX(), target.getEyeY(), target.getZ()).subtract(position()).normalize();
			setDeltaMovement(getDeltaMovement().add(toTarget.scale(MOVING_STRENGTH)));
		} else {
			Entity owner = getOwner();
			float closest = 30;
			target = null;
			for(Entity entity : level().getEntities(owner, getBoundingBox().inflate(30),
					e -> e instanceof LivingEntity && e.isPickable() && e != this)) {
				float distance = entity.distanceTo(this);
				if(distance < closest) {
					closest = distance;
					target = entity;
				}
			}
			if(target == null) {
				if(owner != null) {
					Vec3 look = owner.getLookAngle();
					shoot(look.x, look.y, look.z, 0.5F, 0);
				} else {
					discard();
				}
			}
		}
		if(tickCount >= 200) {
			discard();
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		float damage = getOwner() instanceof Player player ? Mth.clamp(player.experienceLevel * 0.5F, 0, 60) : 1F;
		result.getEntity().hurt(damageSources().magic(), damage);
		if(!level().isClientSide) {
			discard();
		}
	}

	@Override
	protected void onHit(HitResult result) {
		// Souls pass through blocks, only creatures stop them
		if(result.getType() == HitResult.Type.ENTITY) {
			super.onHit(result);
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
}
