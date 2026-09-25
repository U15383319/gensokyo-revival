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

import arekkuusu.grimoireofalice.common.item.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The seamless ceiling of Kinkaku-ji, falling on whatever is below it. Once it lands it can be picked up again.
 */
public class EntityKinkakuJiCeiling extends Entity {

	private boolean doSound;
	private boolean landed;

	public EntityKinkakuJiCeiling(EntityType<? extends EntityKinkakuJiCeiling> type, Level level) {
		super(type, level);
	}

	public EntityKinkakuJiCeiling(Level level, double x, double y, double z, float yaw) {
		this(ModEntities.KINKAKU_JI_CEILING.get(), level);
		setPos(x, y, z);
		setYRot(yaw % 360.0F);
	}

	/** Above the entity. */
	public EntityKinkakuJiCeiling(Level level, Entity entity) {
		this(level, entity.getX(), entity.getY() + 5, entity.getZ(), entity.getYRot());
	}

	@Override
	protected void defineSynchedData() {
	}

	@Override
	public void tick() {
		super.tick();
		Vec3 motion = getDeltaMovement();
		if(!level().isClientSide) {
			if(!landed && motion.y < 0) {
				level().getEntities(this, getBoundingBox().move(0, -1, 0))
						.forEach(e -> e.hurt(damageSources().fallingBlock(this), 50));
			}
			if(tickCount > 2000) {
				spawnAtLocation(ModItems.SEAMLESS_CEILING_OF_KINKAKUJI.get());
				discard();
				return;
			}
		}
		Vec3 from = position();
		Vec3 to = from.add(motion);
		BlockHitResult hit = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		landed = hit.getType() == HitResult.Type.BLOCK
				&& !level().getBlockState(hit.getBlockPos()).is(BlockTags.REPLACEABLE_BY_TREES);
		if(!landed) {
			motion = motion.add(0, -0.025, 0);
			setDeltaMovement(motion);
			setPos(getX() + motion.x, getY() + motion.y, getZ() + motion.z);
			doSound = true;
		} else {
			setDeltaMovement(Vec3.ZERO);
			if(doSound) {
				playSound(SoundEvents.ANVIL_LAND, 1F, 1F);
				doSound = false;
			}
		}
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		if(!level().isClientSide && !isRemoved() && landed) {
			if(!player.getAbilities().instabuild) {
				spawnAtLocation(ModItems.SEAMLESS_CEILING_OF_KINKAKUJI.get());
			}
			discard();
		}
		return InteractionResult.sidedSuccess(level().isClientSide);
	}

	@Override
	public boolean isPickable() {
		return true;
	}

	@Override
	public boolean isPushable() {
		return true;
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
	}
}
