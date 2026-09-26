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
import arekkuusu.grimoireofalice.common.core.helper.FreezeHelper;
import arekkuusu.grimoireofalice.common.item.ModItems;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/**
 * Sakuya's stop watch. Stops time for everything within 32 blocks of its user, except other users of a stop watch,
 * while making them very hungry. It ends when the user punches while sneaking, uses another stop watch, or gets
 * too hungry.
 */
public class EntityStopWatch extends EntityOwned {

	public static final double RANGE = 32D;

	private final Set<Entity> excludedPlayers = new HashSet<>();

	public EntityStopWatch(EntityType<? extends EntityStopWatch> type, Level level) {
		super(type, level);
		noPhysics = true;
	}

	public EntityStopWatch(Level level, Player player) {
		super(ModEntities.STOP_WATCH.get(), level, player);
		noPhysics = true;
		excludedPlayers.add(player);
		followPlayer(player);
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide) {
			return;
		}
		Player user = getOwner() instanceof Player player ? player : null;
		if(user == null || !ConfigHandler.TIME_STOP_EFFECT.get()) {
			stopEntity(user);
			return;
		}
		boolean usingWatch = user.isUsingItem() && user.getUseItem().is(ModItems.STOPWATCH.get());
		if(tickCount > 1000 || user.isShiftKeyDown() && user.swinging || user.getFoodData().getFoodLevel() <= 6 || usingWatch) {
			stopEntity(user);
			return;
		}
		followPlayer(user);
		level().getEntities(user, user.getBoundingBox().inflate(RANGE)).forEach(this::haltEntity);
		// Danmaku are not entities in kekkai 2, they are stopped on their own. Renewed every tick like the entities.
		DanmakuManager.get(level()).getDanmakuInAABB(user.getBoundingBox().inflate(RANGE), d -> true)
				.forEach(danmaku -> danmaku.freeze(2));
		if(tickCount % 8 == 0) {
			playSound(SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF, 0.25F, 1.8F);
			if(!user.getAbilities().instabuild) {
				user.causeFoodExhaustion(4);
			}
		}
	}

	public void followPlayer(LivingEntity user) {
		Vec3 look = user.getLookAngle();
		float distance = 1.25F;
		setPos(user.getX() + look.x * distance, user.getEyeY() + look.y * distance, user.getZ() + look.z * distance);
	}

	private void haltEntity(Entity entity) {
		if(entity instanceof EntityOwned || entity instanceof HangingEntity) {
			return;
		}
		if(entity instanceof EntityStopWatch watch && watch.getOwner() != null) {
			excludedPlayers.add(watch.getOwner());
		}
		if(entity.tickCount >= 2 && !excludedPlayers.contains(entity)) {
			FreezeHelper.freeze(entity);
		}
	}

	private void stopEntity(@Nullable Player user) {
		if(user != null) {
			if(!user.getAbilities().instabuild) {
				ItemHandlerHelper.giveItemToPlayer(user, new ItemStack(ModItems.STOPWATCH.get()));
			}
		} else {
			spawnAtLocation(ModItems.STOPWATCH.get());
		}
		discard();
	}

	@Override
	public boolean isPushable() {
		return false;
	}
}
