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

import arekkuusu.grimoireofalice.api.items.GoheiMode;
import arekkuusu.grimoireofalice.common.core.helper.MiscHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * A barrier of the Hakurei gohei. It stays in front of the player while the gohei is held down, and then stays put.
 * The first thing to touch it is blown up, or pushed away.
 */
public class EntityBarrier extends EntityOwned {

	private static final EntityDataAccessor<Byte> TYPE = SynchedEntityData.defineId(EntityBarrier.class, EntityDataSerializers.BYTE);

	private boolean isStatic;

	public EntityBarrier(EntityType<? extends EntityBarrier> type, Level level) {
		super(type, level);
		setNoGravity(true);
	}

	public EntityBarrier(Level level, Player player, GoheiMode mode) {
		super(ModEntities.BARRIER.get(), level, player);
		setNoGravity(true);
		entityData.set(TYPE, (byte) Barrier.fromMode(mode).ordinal());
		setPositionAndAngles(player);
	}

	@Override
	protected void defineSynchedData() {
		entityData.define(TYPE, (byte) Barrier.NOTHING.ordinal());
	}

	public Barrier getBarrierType() {
		return Barrier.values()[entityData.get(TYPE)];
	}

	private void setPositionAndAngles(LivingEntity player) {
		Vec3 look = player.getLookAngle();
		float distance = 4F;
		moveTo(player.getX() + look.x * distance, player.getY() + 1 + look.y * distance, player.getZ() + look.z * distance,
				player.getYRot(), player.getXRot());
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide) {
			return;
		}
		LivingEntity player = getOwner();
		if(player == null || tickCount > 200) {
			discard();
			return;
		}
		if(player.isUsingItem() && !isStatic) {
			setPositionAndAngles(player);
		} else {
			isStatic = true;
		}
		Vec3 look = getLookAngle();
		AABB area = new AABB(getX() - 1, getY() - 1, getZ() - 1, getX() + 1.6, getY() + 1.6, getZ() + 1.6).move(look);
		List<Entity> entities = level().getEntities(this, area,
				e -> !(e instanceof EntityBarrier) && e.isPickable() && e != player);
		if(!entities.isEmpty()) {
			onDetectEntity(entities.get(0), player);
		}
	}

	private void onDetectEntity(Entity entity, LivingEntity player) {
		if(getBarrierType() == Barrier.EXPLODE) {
			if(level() instanceof ServerLevel server) {
				server.sendParticles(ParticleTypes.EXPLOSION, getX() + 0.5, getY() + 0.5, getZ() + 0.5, 1, 0, 0, 0, 0.1D);
			}
			playSound(SoundEvents.GENERIC_EXPLODE, 1F, random.nextFloat() + 0.8F);
			entity.hurt(damageSources().explosion(this, player), 5);
			discard();
		} else if(getBarrierType() == Barrier.MOTION) {
			MiscHelper.pushEntity(this, entity);
		}
	}

	@Override
	public boolean isPickable() {
		return true;
	}

	public enum Barrier {
		EXPLODE,
		MOTION,
		NOTHING;

		public static Barrier fromMode(GoheiMode mode) {
			return switch(mode) {
				case BARRIER_EXPLODE -> EXPLODE;
				case BARRIER_MOTION -> MOTION;
				default -> NOTHING;
			};
		}
	}
}
