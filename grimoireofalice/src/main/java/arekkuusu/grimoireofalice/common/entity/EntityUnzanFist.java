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

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.tags.BlockTags;

/**
 * A fist of Unzan, Ichirin's cloud. It flies for half a second and explodes on whatever it hits.
 */
public class EntityUnzanFist extends ThrowableProjectile {

	public EntityUnzanFist(EntityType<? extends EntityUnzanFist> type, Level level) {
		super(type, level);
	}

	public EntityUnzanFist(Level level, LivingEntity thrower) {
		super(ModEntities.UNZAN_FIST.get(), thrower, level);
	}

	@Override
	protected void defineSynchedData() {
	}

	@Override
	public void tick() {
		super.tick();
		if(!level().isClientSide && tickCount > 10) {
			discard();
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		BlockState state = level().getBlockState(result.getBlockPos());
		if(!level().isClientSide && !state.is(BlockTags.REPLACEABLE_BY_TREES)) {
			explode();
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		Entity hit = result.getEntity();
		if(!level().isClientSide && hit != getOwner()) {
			if(isOnFire()) {
				hit.setSecondsOnFire(5);
			}
			explode();
		}
	}

	@Override
	public void playerTouch(Player player) {
		if(!level().isClientSide && player != getOwner()) {
			explode();
		}
	}

	private void explode() {
		playSound(SoundEvents.GENERIC_EXPLODE, 1F, random.nextFloat() + 0.8F);
		if(level() instanceof ServerLevel server) {
			server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX() + 0.5, getY() + 0.5, getZ() + 0.5, 3, 0, 0, 0, 0.1);
		}
		Entity thrower = getOwner();
		level().getEntitiesOfClass(LivingEntity.class, getBoundingBox(), e -> e != thrower)
				.forEach(e -> e.hurt(damageSources().explosion(this, thrower), 6F));
		discard();
	}

	@Override
	protected float getGravity() {
		return 0;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean isAttackable() {
		return true;
	}

	@Override
	public boolean isPickable() {
		return false;
	}
}
