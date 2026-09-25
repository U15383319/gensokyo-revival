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

import arekkuusu.grimoireofalice.common.core.helper.FreezeHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;

/**
 * Cirno's ice block. Freezes a creature in place for six seconds, then melts away.
 */
public class EntityIceBlock extends EntityOwned {

	private static final EntityDataAccessor<Float> WIDTH = SynchedEntityData.defineId(EntityIceBlock.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> HEIGHT = SynchedEntityData.defineId(EntityIceBlock.class, EntityDataSerializers.FLOAT);

	public EntityIceBlock(EntityType<? extends EntityIceBlock> type, Level level) {
		super(type, level);
	}

	/** The owner here is the frozen creature. */
	public EntityIceBlock(Level level, LivingEntity frozen) {
		super(ModEntities.ICE_BLOCK.get(), level, frozen);
		setPos(frozen.getX(), frozen.getY(), frozen.getZ());
		entityData.set(WIDTH, frozen.getBbWidth());
		entityData.set(HEIGHT, frozen.getBbHeight() + 0.8F);
		blocksBuilding = true;
	}

	@Override
	protected void defineSynchedData() {
		entityData.define(WIDTH, 0F);
		entityData.define(HEIGHT, 0F);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
		super.onSyncedDataUpdated(key);
		if(WIDTH.equals(key) || HEIGHT.equals(key)) {
			refreshDimensions();
		}
	}

	@Override
	public EntityDimensions getDimensions(Pose pose) {
		return EntityDimensions.scalable(Math.max(0.1F, getIceBlockWidth()), Math.max(0.1F, getIceBlockHeight()));
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide) {
			return;
		}
		LivingEntity frozen = getOwner();
		if(tickCount > 150) {
			discard();
			return;
		}
		if(tickCount >= 125) {
			// Melting
			if(frozen != null) {
				FreezeHelper.unfreeze(frozen);
			}
			if(getIceBlockHeight() > 0) {
				entityData.set(HEIGHT, getIceBlockHeight() - 0.1F);
			}
			return;
		}
		if(frozen != null && !frozen.isOnFire()) {
			FreezeHelper.freeze(frozen);
			if(tickCount % 20 == 0) {
				frozen.hurt(damageSources().drown(), 0.15F);
			}
		} else {
			discard();
		}
	}

	@Override
	public void remove(RemovalReason reason) {
		if(level() instanceof ServerLevel server) {
			server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 20, 0D, 0D, 0D, 0D);
			LivingEntity frozen = getOwner();
			if(frozen != null) {
				FreezeHelper.unfreeze(frozen);
			}
		}
		super.remove(reason);
	}

	@Override
	public boolean isPushable() {
		return true;
	}

	@Override
	public boolean isPickable() {
		return true;
	}

	public float getIceBlockWidth() {
		return entityData.get(WIDTH);
	}

	public float getIceBlockHeight() {
		return entityData.get(HEIGHT);
	}
}
