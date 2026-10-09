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
package arekkuusu.grimoireofalice.common.core.helper;

import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Predicate;

@Mod.EventBusSubscriber(modid = LibMod.MOD_ID)
public final class MiscHelper {

	private static final Map<Player, Vec3> PLAYER_POSITIONS = new WeakHashMap<>();

	private MiscHelper() {
	}

	/** Knocks {@code pushed} away from {@code pusher}, harder when it is closer. */
	public static void pushEntity(Entity pusher, Entity pushed) {
		Vec3 pusherPos = pusher.position();
		Vec3 pushedPos = pushed.position();
		double ratio = pusherPos.distanceTo(pushedPos) / 4;
		double scaling = 1 - ratio;
		Vec3 motion = pusherPos.subtract(pushedPos).scale(scaling);
		pushed.setDeltaMovement(-motion.x * 2, 0.3F, -motion.z * 2);
		pushed.hurtMarked = true;
	}

	/**
	 * The entity the looker is looking at, if no block is in the way. Replaces DanmakuCore's
	 * {@code Vector3.getEntityLookedAt}.
	 */
	public static Optional<Entity> getEntityLookedAt(LivingEntity looker, Predicate<Entity> filter, double range) {
		Vec3 eye = looker.getEyePosition();
		Vec3 end = eye.add(looker.getLookAngle().scale(range));
		HitResult blockHit = looker.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, looker));
		if(blockHit.getType() != HitResult.Type.MISS) {
			end = blockHit.getLocation();
		}
		AABB box = looker.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0D);
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(looker, eye, end, box,
				e -> e != looker && !e.isSpectator() && filter.test(e), eye.distanceToSqr(end));
		return hit == null ? Optional.empty() : Optional.of(hit.getEntity());
	}

	/** Gives the stack to the entity if it has an inventory, otherwise drops it at the entity. */
	public static void giveOrDrop(Entity entity, ItemStack stack) {
		if(stack.isEmpty()) {
			return;
		}
		if(entity instanceof Player player) {
			ItemHandlerHelper.giveItemToPlayer(player, stack);
			return;
		}
		ItemStack rest = entity.getCapability(ForgeCapabilities.ITEM_HANDLER)
				.map(handler -> ItemHandlerHelper.insertItemStacked(handler, stack, false))
				.orElse(stack);
		if(!rest.isEmpty()) {
			entity.spawnAtLocation(rest);
		}
	}

	/**
	 * The hostile creatures in an area. 1.12.2 mostly asked for {@code EntityMob}, which left out hostile creatures
	 * like slimes, ghasts and phantoms. This takes everything the game counts as an enemy.
	 */
	public static List<Mob> enemiesIn(Level level, AABB area) {
		return level.getEntitiesOfClass(Mob.class, area, mob -> mob instanceof Enemy);
	}

	/**
	 * The distance an entity moved in the last tick. Players are moved by their client between their ticks, after
	 * the server already set their previous position, so their move is measured from where they were at the end of
	 * their last tick instead. 1.12.2 used the motion, which servers no longer know for players.
	 */
	public static Vec3 lastMovement(Entity entity) {
		return entity.position().subtract(previousPosition(entity));
	}

	/** Where the entity was a tick ago, see {@link #lastMovement}. */
	public static Vec3 previousPosition(Entity entity) {
		Vec3 tracked = entity.level().isClientSide ? null : PLAYER_POSITIONS.get(entity);
		return tracked != null ? tracked : new Vec3(entity.xo, entity.yo, entity.zo);
	}

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if(event.phase == TickEvent.Phase.END && !event.player.level().isClientSide) {
			PLAYER_POSITIONS.put(event.player, event.player.position());
		}
	}
}
