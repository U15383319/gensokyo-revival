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

import arekkuusu.grimoireofalice.common.core.handler.ConfigHandler;
import arekkuusu.grimoireofalice.common.item.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/**
 * Yukari's gap. Creatures that touch it come out of the closest other gap. A dyed gap only leads to gaps of the same
 * colour, white gaps lead anywhere. Dye it with any dye, sneak and use it with an empty hand to take it back.
 */
public class EntityGap extends Entity {

	private static final EntityDataAccessor<Byte> COLOR = SynchedEntityData.defineId(EntityGap.class, EntityDataSerializers.BYTE);

	private int portalCooldown;

	public EntityGap(EntityType<? extends EntityGap> type, Level level) {
		super(type, level);
		noPhysics = true;
	}

	public EntityGap(Level level, Player player) {
		this(ModEntities.GAP.get(), level);
		Vec3 look = player.getLookAngle();
		float distance = 2F;
		moveTo(player.getX() + look.x * distance, player.getEyeY() + look.y * distance - 0.5, player.getZ() + look.z * distance,
				player.getYRot(), player.getXRot());
	}

	@Override
	protected void defineSynchedData() {
		entityData.define(COLOR, (byte) DyeColor.WHITE.getId());
	}

	public DyeColor getColor() {
		return DyeColor.byId(entityData.get(COLOR) & 15);
	}

	public void setColor(DyeColor color) {
		entityData.set(COLOR, (byte) color.getId());
	}

	@Override
	public boolean isInvulnerable() {
		return true;
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide) {
			return;
		}
		if(portalCooldown == 0) {
			List<Entity> inRange = level().getEntities(this, getBoundingBox(), e -> e instanceof LivingEntity);
			if(!inRange.isEmpty()) {
				teleport((LivingEntity) inRange.get(0));
			}
		}
		if(portalCooldown > 0) {
			--portalCooldown;
		}
	}

	private void teleport(LivingEntity entity) {
		EntityGap gap = findDestination();
		if(gap == null) {
			return;
		}
		gap.portalCooldown = 50;
		Vec3 look = getLookAngle().scale(1.5);
		Vec3 target = gap.position().add(look);
		if(entity instanceof ServerPlayer player) {
			player.teleportTo(target.x, target.y, target.z);
		} else {
			entity.setPos(target.x, target.y, target.z);
		}
		gap.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.1F, 0.1F);
	}

	@Nullable
	private EntityGap findDestination() {
		double range = ConfigHandler.GAP_RANGE.get();
		double min = 2;
		return level().getEntitiesOfClass(EntityGap.class, getBoundingBox().inflate(range), g -> g != this)
				.stream()
				.filter(g -> getColor() == DyeColor.WHITE || g.getColor() == getColor())
				.filter(g -> {
					double distance = g.distanceToSqr(this);
					return distance > min * min && distance < range * range;
				})
				.min(Comparator.comparingDouble(g -> g.distanceToSqr(this)))
				.orElse(null);
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		DyeColor dye = DyeColor.getColor(stack);
		if(dye != null) {
			if(!level().isClientSide) {
				setColor(dye);
			}
			player.playSound(SoundEvents.ITEM_FRAME_ADD_ITEM, 1F, 1F);
			return InteractionResult.sidedSuccess(level().isClientSide);
		} else if(player.isShiftKeyDown()) {
			if(!level().isClientSide) {
				spawnAtLocation(ModItems.GAP.get());
				discard();
			}
			player.playSound(SoundEvents.ITEM_FRAME_BREAK, 1F, 1F);
			return InteractionResult.sidedSuccess(level().isClientSide);
		}
		return InteractionResult.PASS;
	}

	@Override
	public boolean isPickable() {
		return true;
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
		setColor(DyeColor.byId(tag.getByte("color") & 15));
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
		tag.putByte("color", (byte) getColor().getId());
	}
}
