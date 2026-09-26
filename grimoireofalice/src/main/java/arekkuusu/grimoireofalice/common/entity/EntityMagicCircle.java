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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * A magic circle under the feet of its host. It grows in, then shrinks away over its life, and disappears when the
 * host starts using an item.
 */
public class EntityMagicCircle extends EntityOwned {

	private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(EntityMagicCircle.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Integer> TEXTURE = SynchedEntityData.defineId(EntityMagicCircle.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> ANIMATION = SynchedEntityData.defineId(EntityMagicCircle.class, EntityDataSerializers.FLOAT);

	private int last;
	private int endTime;

	public EntityMagicCircle(EntityType<? extends EntityMagicCircle> type, Level level) {
		super(type, level);
		noPhysics = true;
	}

	public EntityMagicCircle(Level level, LivingEntity host, EnumTextures texture, int end) {
		super(ModEntities.MAGIC_CIRCLE.get(), level, host);
		noPhysics = true;
		entityData.set(TEXTURE, texture.ordinal());
		endTime = end;
		moveTo(host.getX(), host.getY() + 0.1D, host.getZ(), host.getYRot(), host.getXRot());
	}

	@Override
	protected void defineSynchedData() {
		entityData.define(SIZE, 0F);
		entityData.define(TEXTURE, 0);
		entityData.define(ANIMATION, 0F);
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide) {
			return;
		}
		LivingEntity host = getOwner();
		if(host == null || host.isUsingItem()) {
			discard();
			return;
		}
		entityData.set(ANIMATION, (float) last);
		if(endTime < tickCount && endTime >= 0) {
			discard();
			return;
		}
		float animation = getAnimationCount();
		entityData.set(SIZE, animation < 5 ? animation / 5.0F : (endTime - animation) / (float) endTime);
		moveTo(host.getX(), host.getY() + 0.1D, host.getZ(), Mth.wrapDegrees(host.getYHeadRot()), Mth.wrapDegrees(host.getXRot()));
		if(tickCount > last) {
			last = tickCount;
		}
	}

	/** For showing the circle without a host, like in screenshots. */
	public void setShowcaseSize(float size) {
		entityData.set(SIZE, size);
	}

	public float getCircleSize() {
		return entityData.get(SIZE);
	}

	public float getAnimationCount() {
		return entityData.get(ANIMATION);
	}

	public int getTexture() {
		return entityData.get(TEXTURE);
	}

	public enum EnumTextures {
		RED_NORMAL,
		PURPLE_CIRCLES,
		BLUE_STAR,
		GOLD_STAR_SMALL,
		BLUE_NORMAL,
		EMPTY
	}
}
