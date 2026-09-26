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
package arekkuusu.grimoireofalice.client.event;

import arekkuusu.grimoireofalice.common.core.capability.AliceCapabilities;
import arekkuusu.grimoireofalice.common.core.handler.ConfigHandler;
import arekkuusu.grimoireofalice.common.core.network.MalletMessage;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Draws small players small. The shrinking itself is ticked in the common mallet events.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID, value = Dist.CLIENT)
public final class MalletClientEvent {

	private MalletClientEvent() {
	}

	public static void handle(MalletMessage message) {
		if(Minecraft.getInstance().level == null) {
			return;
		}
		Entity entity = Minecraft.getInstance().level.getEntity(message.entityId());
		if(entity instanceof Player player) {
			AliceCapabilities.mallet(player).ifPresent(message::applyTo);
			player.refreshDimensions();
		}
	}

	private static float renderScale(Player player) {
		if(!ConfigHandler.SHRINK_ANIMATION.get()) {
			return 1F;
		}
		return AliceCapabilities.mallet(player).map(capability -> capability.getRenderScale()).orElse(1F);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
		float scale = renderScale(event.getEntity());
		if(scale != 1F) {
			event.getPoseStack().pushPose();
			event.getPoseStack().scale(scale, scale, scale);
		}
	}

	@SubscribeEvent
	public static void onRenderPlayerFinished(RenderPlayerEvent.Post event) {
		if(renderScale(event.getEntity()) != 1F) {
			event.getPoseStack().popPose();
		}
	}
}
