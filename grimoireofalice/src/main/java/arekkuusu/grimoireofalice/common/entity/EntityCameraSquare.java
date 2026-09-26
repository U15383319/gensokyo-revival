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

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * The viewfinder of a tengu camera. It grows in front of the player while the camera is held, stopping everything
 * inside it, and hurts all of it when the picture is taken.
 */
public class EntityCameraSquare extends EntityOwned {

	private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(EntityCameraSquare.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> ANGLE = SynchedEntityData.defineId(EntityCameraSquare.class, EntityDataSerializers.FLOAT);

	private int maxSize;

	public EntityCameraSquare(EntityType<? extends EntityCameraSquare> type, Level level) {
		super(type, level);
		noPhysics = true;
	}

	public EntityCameraSquare(Level level, Player player, int maxSize, float angle) {
		super(ModEntities.CAMERA_SQUARE.get(), level, player);
		noPhysics = true;
		this.maxSize = maxSize;
		entityData.set(ANGLE, angle);
		setPosition(player);
	}

	@Override
	protected void defineSynchedData() {
		entityData.define(SIZE, 0F);
		entityData.define(ANGLE, 0F);
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide) {
			return;
		}
		LivingEntity player = getOwner();
		if(player == null) {
			discard();
			return;
		}
		if(player.isUsingItem() && tickCount <= 200) {
			setPosition(player);
			if(getSize() < maxSize) {
				entityData.set(SIZE, getSize() + 0.1F);
			}
			for(Entity entity : getEntities(player)) {
				entity.setDeltaMovement(Vec3.ZERO);
				entity.hurtMarked = true;
			}
		} else {
			finish(player);
		}
	}

	private void setPosition(LivingEntity player) {
		Vec3 look = player.getLookAngle();
		double distance = 4;
		setPos(player.getX() + look.x * distance, player.getEyeY() + look.y * distance, player.getZ() + look.z * distance);
	}

	private void finish(LivingEntity player) {
		getEntities(player).forEach(entity -> entity.hurt(player instanceof Player p
				? damageSources().playerAttack(p) : damageSources().mobAttack(player), 10));
		discard();
	}

	private List<Entity> getEntities(LivingEntity player) {
		Vec3 look = player.getLookAngle();
		double size = getSize() * 0.5D;
		AABB area = new AABB(getX() - size, getY() - 0.5D - size, getZ() - size, getX() + size, getY() + size, getZ() + size)
				.move(look.x * size, player.getEyeHeight() + look.y * size, look.z * size);
		return level().getEntities(this, area,
				e -> e != player && !e.isInvulnerable() && !(e instanceof HangingEntity) && !(e instanceof EntityOwned));
	}

	/** For showing the square without a player, like in screenshots. */
	public void setShowcaseSize(float size) {
		entityData.set(SIZE, size);
	}

	public float getSize() {
		return entityData.get(SIZE);
	}

	public float getAngle() {
		return entityData.get(ANGLE);
	}
}
