// Development only, not part of the mod jar.
package arekkuusu.grimoireofalice.devtools;

import arekkuusu.grimoireofalice.common.Alice;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

/**
 * Keeps the showcases out of the way: the window is hidden as soon as the game sets up, the game doesn't pause when
 * it isn't focused, and it is silent. Screenshots still work, they are taken from the game's own framebuffer, not
 * from the window.
 */
public final class BackgroundWindow {

	private static final boolean ENABLED = Boolean.getBoolean("grimoireofalice.showcase") || Boolean.getBoolean("grimoireofalice.worldgen")
			|| Boolean.getBoolean("grimoireofalice.interaction");

	private BackgroundWindow() {
	}

	private static void hide() {
		Minecraft mc = Minecraft.getInstance();
		long window = mc.getWindow().getWindow();
		if(GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_VISIBLE) == GLFW.GLFW_TRUE) {
			GLFW.glfwHideWindow(window);
			Alice.LOGGER.info("Showcase: window hidden");
		}
		mc.options.pauseOnLostFocus = false;
		mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0);
	}

	@Mod.EventBusSubscriber(modid = LibMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
	public static final class Setup {

		private Setup() {
		}

		@SubscribeEvent
		public static void onClientSetup(FMLClientSetupEvent event) {
			if(ENABLED) {
				event.enqueueWork(BackgroundWindow::hide);
			}
		}
	}

	/** Hides it again, if anything showed it after the setup. */
	@Mod.EventBusSubscriber(modid = LibMod.MOD_ID, value = Dist.CLIENT)
	public static final class Ticks {

		private static int ticks;

		private Ticks() {
		}

		@SubscribeEvent
		public static void onClientTick(TickEvent.ClientTickEvent event) {
			if(ENABLED && event.phase == TickEvent.Phase.END && ticks++ % 20 == 0) {
				hide();
			}
		}
	}
}
