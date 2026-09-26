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

import arekkuusu.grimoireofalice.common.core.handler.ConfigHandler;
import arekkuusu.grimoireofalice.common.entity.EntityStopWatch;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The colors invert while a stop watch is near.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID, value = Dist.CLIENT)
public final class TimeStopEvent {

	private static final ResourceLocation INVERT = ResourceLocation.tryParse("shaders/post/invert.json");

	private static boolean isTimeStop;

	private TimeStopEvent() {
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if(event.phase != TickEvent.Phase.END) {
			return;
		}
		LocalPlayer player = Minecraft.getInstance().player;
		boolean isStopwatch = player != null && ConfigHandler.TIME_STOP_EFFECT.get() && !player.level().getEntitiesOfClass(
				EntityStopWatch.class, player.getBoundingBox().inflate(EntityStopWatch.RANGE)).isEmpty();
		if(isStopwatch) {
			startTimeStop();
		} else {
			stopTimeStop();
		}
	}

	private static void startTimeStop() {
		if(!isTimeStop || !isShaderActive()) {
			Minecraft.getInstance().gameRenderer.loadEffect(INVERT);
			isTimeStop = true;
		}
	}

	private static boolean isShaderActive() {
		PostChain effect = Minecraft.getInstance().gameRenderer.currentEffect();
		return effect != null && INVERT.toString().equals(effect.getName());
	}

	private static void stopTimeStop() {
		if(isTimeStop) {
			GameRenderer renderer = Minecraft.getInstance().gameRenderer;
			if(isShaderActive()) {
				renderer.shutdownEffect();
			}
			isTimeStop = false;
		}
	}
}
