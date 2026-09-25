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

import arekkuusu.grimoireofalice.api.sound.GrimoireSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A flying book from Kosuzu's shop. It flutters around like a bat and rests on wooden blocks, and it burns in the sun.
 * Books spawn in dark places near bookshelves.
 */
public class EntityYoukaiBook extends AmbientCreature {

	private static final EntityDataAccessor<Byte> LAYING = SynchedEntityData.defineId(EntityYoukaiBook.class, EntityDataSerializers.BYTE);

	@Nullable
	private BlockPos targetPosition;

	public EntityYoukaiBook(EntityType<? extends EntityYoukaiBook> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return AmbientCreature.createMobAttributes().add(Attributes.MAX_HEALTH, 4.0D);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		entityData.define(LAYING, (byte) 0);
	}

	@Override
	protected float getSoundVolume() {
		return 0.1F;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 0.95F;
	}

	@Nullable
	@Override
	protected SoundEvent getAmbientSound() {
		return isBookLaying() && random.nextInt(2) != 0 ? null : GrimoireSoundEvents.PAGE_TURN.get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return GrimoireSoundEvents.PAGE_TURN.get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return GrimoireSoundEvents.PAGE_TURN.get();
	}

	@Override
	public boolean isPushable() {
		return true;
	}

	@Override
	protected void doPush(Entity entity) {
	}

	@Override
	protected void pushEntities() {
	}

	@Override
	public boolean canBeLeashed(Player player) {
		return true;
	}

	public boolean isBookLaying() {
		return (entityData.get(LAYING) & 1) != 0;
	}

	public void setBookLaying(boolean laying) {
		byte flags = entityData.get(LAYING);
		entityData.set(LAYING, laying ? (byte) (flags | 1) : (byte) (flags & -2));
	}

	@Override
	public void tick() {
		super.tick();
		if(isBookLaying()) {
			setDeltaMovement(Vec3.ZERO);
		} else {
			if(tickCount % 8 == 0) {
				playSound(GrimoireSoundEvents.WING_FLAP.get(), 0.5F, getVoicePitch());
				playSound(GrimoireSoundEvents.PAGE_TURN.get(), getSoundVolume(), getVoicePitch());
			}
			setDeltaMovement(getDeltaMovement().multiply(1.0D, 0.6D, 1.0D));
		}
		if(!level().isClientSide && level().isDay()) {
			float brightness = getLightLevelDependentMagicValue();
			if(brightness > 0.5F && random.nextFloat() * 30.0F < (brightness - 0.4F) * 2.0F
					&& level().canSeeSky(blockPosition())) {
				setSecondsOnFire(2);
			}
		}
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		BlockPos below = blockPosition().below();
		if(isBookLaying()) {
			if(level().getBlockState(below).is(BlockTags.MINEABLE_WITH_AXE)) {
				if(random.nextInt(200) == 0) {
					yHeadRot = random.nextInt(360);
				}
				if(level().getNearestPlayer(this, 4.0D) != null) {
					wakeUp(below);
				}
			} else {
				wakeUp(below);
			}
			return;
		}
		if(targetPosition != null && (!level().isEmptyBlock(targetPosition) || targetPosition.getY() <= level().getMinBuildHeight())) {
			targetPosition = null;
		}
		if(targetPosition == null || random.nextInt(30) == 0 || targetPosition.closerToCenterThan(position(), 2.0D)) {
			targetPosition = BlockPos.containing(getX() + random.nextInt(7) - random.nextInt(7),
					getY() + random.nextInt(6) - 2.0D, getZ() + random.nextInt(7) - random.nextInt(7));
		}
		double dx = targetPosition.getX() + 0.5D - getX();
		double dy = targetPosition.getY() + 0.1D - getY();
		double dz = targetPosition.getZ() + 0.5D - getZ();
		Vec3 motion = getDeltaMovement();
		Vec3 newMotion = motion.add((Math.signum(dx) * 0.5D - motion.x) * 0.1F, (Math.signum(dy) * 0.7D - motion.y) * 0.1F,
				(Math.signum(dz) * 0.5D - motion.z) * 0.1F);
		setDeltaMovement(newMotion);
		float yaw = (float) (Mth.atan2(newMotion.z, newMotion.x) * (180F / Math.PI)) - 90.0F;
		zza = 0.5F;
		setYRot(getYRot() + Mth.wrapDegrees(yaw - getYRot()));
		if(random.nextInt(100) == 0 && level().getBlockState(below).is(BlockTags.MINEABLE_WITH_AXE)) {
			setBookLaying(true);
		}
	}

	private void wakeUp(BlockPos pos) {
		setBookLaying(false);
		level().levelEvent(null, 1025, pos, 0);
	}

	@Override
	public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
	}

	@Override
	public boolean isIgnoringBlockTriggers() {
		return true;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if(isInvulnerableTo(source)) {
			return false;
		}
		if(!level().isClientSide && isBookLaying()) {
			setBookLaying(false);
		}
		return super.hurt(source, amount);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		entityData.set(LAYING, tag.getByte("BookFlags"));
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putByte("BookFlags", entityData.get(LAYING));
	}

	@Override
	protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
		return dimensions.height / 2.0F;
	}

	/**
	 * Books spawn out of the sky near bookshelves: the more bookshelves around, the likelier. Like in 1.12.2 they need
	 * a little light, unlike bats.
	 */
	public static boolean checkBookSpawnRules(EntityType<EntityYoukaiBook> type, ServerLevelAccessor level, MobSpawnType spawnType,
											  BlockPos pos, RandomSource random) {
		if(level.canSeeSky(pos) || level.getMaxLocalRawBrightness(pos) < random.nextInt(4)) {
			return false;
		}
		int bookshelves = 0;
		for(BlockPos around : BlockPos.betweenClosed(pos.offset(-4, -4, -4), pos.offset(4, 4, 4))) {
			if(level.getBlockState(around).is(Blocks.BOOKSHELF)) {
				bookshelves++;
			}
		}
		return bookshelves > 0 && bookshelves > random.nextInt(16) && checkMobSpawnRules(type, level, spawnType, pos, random);
	}
}
