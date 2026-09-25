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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A lantern thrown by the miracle mallet.
 */
public class EntityMiracleLantern extends ThrowableProjectile {

	public EntityMiracleLantern(EntityType<? extends EntityMiracleLantern> type, Level level) {
		super(type, level);
	}

	public EntityMiracleLantern(Level level, LivingEntity thrower) {
		super(ModEntities.MIRACLE_LANTERN.get(), thrower, level);
		Vec3 look = thrower.getLookAngle();
		setPos(thrower.getX() + look.x * 2F, thrower.getEyeY(), thrower.getZ() + look.z * 2F);
	}

	@Override
	protected void defineSynchedData() {
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide && tickCount % 4 == 0) {
			for(int i = 0; i < 5; i++) {
				level().addParticle(ModParticles.SHINMYOUMARU_SPARKLE.get(), getX(), getY(), getZ(), 0, 0, 0);
			}
		}
	}

	@Override
	protected float getGravity() {
		return 0.01F;
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		result.getEntity().hurt(damageSources().magic(), 5F);
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		playSound(SoundEvents.ANVIL_PLACE, 0.1F, 0.1F);
		if(!level().isClientSide) {
			discard();
		}
	}

	@Override
	public boolean fireImmune() {
		return true;
	}
}
