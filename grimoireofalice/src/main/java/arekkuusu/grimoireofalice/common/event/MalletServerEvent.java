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
package arekkuusu.grimoireofalice.common.event;

import arekkuusu.grimoireofalice.common.ModParticles;
import arekkuusu.grimoireofalice.common.core.capability.AliceCapabilities;
import arekkuusu.grimoireofalice.common.core.capability.MalletCapability;
import arekkuusu.grimoireofalice.common.core.handler.ConfigHandler;
import arekkuusu.grimoireofalice.common.core.network.MalletMessage;
import arekkuusu.grimoireofalice.common.core.network.PacketHandler;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Being small, from the miracle mallet. The size is set through {@link EntityEvent.Size}: players stay full size
 * while they shrink, and are 0.3 blocks big once they are small. Their eyes follow the animation.
 *
 * <p>The animation runs on both sides, the server sends the state whenever it changes and when a player is seen.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID)
public final class MalletServerEvent {

	public static final EntityDimensions SMALL = EntityDimensions.scalable(0.3F, 0.3F);
	public static final float SMALL_EYE_HEIGHT = 0.2F;

	private MalletServerEvent() {
	}

	/** Makes the player small, or big again, and tells everyone. */
	public static void toggle(Player player) {
		AliceCapabilities.mallet(player).ifPresent(capability -> {
			capability.setSmall(!capability.isSmall());
			capability.markDirty();
			player.refreshDimensions();
			sync(player, capability);
		});
	}

	public static void sync(Player player, MalletCapability capability) {
		if(!player.level().isClientSide) {
			PacketHandler.sendToTrackingAndSelf(player, new MalletMessage(player, capability));
		}
	}

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if(event.phase != TickEvent.Phase.END) {
			return;
		}
		Player player = event.player;
		AliceCapabilities.mallet(player).filter(MalletCapability::doAnimation).ifPresent(capability -> {
			if(player.level().isClientSide && ConfigHandler.SHRINK_ANIMATION.get()) {
				spawnSparks(player, capability.getScaled());
			}
			int scale = capability.getScaled();
			if(capability.isSmall() && scale > 0) {
				capability.setScaled(--scale);
			} else if(!capability.isSmall() && scale < MalletCapability.FULL_SCALE) {
				capability.setScaled(++scale);
			}
			if((capability.isSmall() && scale <= 0) || (!capability.isSmall() && scale >= MalletCapability.FULL_SCALE)) {
				capability.doAnimation(false);
			}
			player.refreshDimensions();
		});
	}

	private static void spawnSparks(Player player, int scale) {
		RandomSource rand = player.getRandom();
		for(int i = 0; i < 10; ++i) {
			player.level().addParticle(ModParticles.SHINMYOUMARU_SPARKLE.get(),
					player.getX() + (rand.nextDouble() - 0.5D) * player.getBbWidth(),
					player.getY() + rand.nextDouble() * (player.getBbHeight() * scale / MalletCapability.FULL_SCALE),
					player.getZ() + (rand.nextDouble() - 0.5D) * player.getBbWidth(),
					(rand.nextDouble() - 0.5D) * 0.2D, -rand.nextDouble() * 0.1D, (rand.nextDouble() - 0.5D) * 0.2D);
		}
	}

	/** Deprecated, but still the only way to size players on 1.20.1. */
	@SuppressWarnings("removal")
	@SubscribeEvent
	public static void onSize(EntityEvent.Size event) {
		if(!(event.getEntity() instanceof Player player)) {
			return;
		}
		AliceCapabilities.mallet(player).ifPresent(capability -> {
			if(capability.doAnimation()) {
				event.setNewEyeHeight(Math.max(SMALL_EYE_HEIGHT, event.getNewEyeHeight() * capability.getRenderScale()));
			} else if(capability.isSmall()) {
				event.setNewSize(SMALL, false);
				event.setNewEyeHeight(SMALL_EYE_HEIGHT);
			}
		});
	}

	@SubscribeEvent
	public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
		refresh(event.getEntity());
	}

	@SubscribeEvent
	public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
		refresh(event.getEntity());
	}

	@SubscribeEvent
	public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
		refresh(event.getEntity());
	}

	@SubscribeEvent
	public static void onStartTracking(PlayerEvent.StartTracking event) {
		if(event.getTarget() instanceof Player target && event.getEntity() instanceof ServerPlayer tracker) {
			AliceCapabilities.mallet(target).ifPresent(capability ->
					PacketHandler.sendTo(tracker, new MalletMessage(target, capability)));
		}
	}

	private static void refresh(Player player) {
		AliceCapabilities.mallet(player).ifPresent(capability -> {
			player.refreshDimensions();
			sync(player, capability);
		});
	}
}
