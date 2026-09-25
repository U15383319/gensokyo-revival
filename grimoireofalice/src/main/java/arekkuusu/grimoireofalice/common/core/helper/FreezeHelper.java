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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Stops entities in time, for the stop watch and the ice block. In 1.12.2 this was the entity field
 * {@code updateBlocked}, which no longer exists.
 *
 * <p>Living entities skip their tick. Other entities, like projectiles and items, still tick but are held in place.
 * A freeze has to be renewed every tick, so it ends by itself if its source goes away. Server only.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID)
public final class FreezeHelper {

	private static final Map<Entity, Frozen> FROZEN = new WeakHashMap<>();

	private record Frozen(Vec3 pos, long until) {
	}

	private FreezeHelper() {
	}

	/** Keeps the entity frozen until the end of the next tick. */
	public static void freeze(Entity entity) {
		Frozen old = FROZEN.get(entity);
		Vec3 pos = old != null ? old.pos() : entity.position();
		FROZEN.put(entity, new Frozen(pos, entity.level().getGameTime() + 1));
	}

	public static void unfreeze(Entity entity) {
		FROZEN.remove(entity);
	}

	public static boolean isFrozen(Entity entity) {
		Frozen frozen = FROZEN.get(entity);
		return frozen != null && frozen.until() >= entity.level().getGameTime();
	}

	@SubscribeEvent
	public static void onLivingTick(LivingEvent.LivingTickEvent event) {
		LivingEntity entity = event.getEntity();
		if(!entity.level().isClientSide && isFrozen(entity)) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if(event.phase != TickEvent.Phase.END) {
			return;
		}
		FROZEN.entrySet().removeIf(entry -> {
			Entity entity = entry.getKey();
			if(entity.isRemoved() || entry.getValue().until() < entity.level().getGameTime()) {
				return true;
			}
			if(!(entity instanceof LivingEntity)) {
				Vec3 pos = entry.getValue().pos();
				entity.setPos(pos.x, pos.y, pos.z);
				entity.setDeltaMovement(Vec3.ZERO);
				entity.hurtMarked = true;
			}
			return false;
		});
	}
}
