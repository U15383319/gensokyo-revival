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
package arekkuusu.grimoireofalice.client;

import arekkuusu.grimoireofalice.client.render.tile.TileItemStackRenderer;
import arekkuusu.grimoireofalice.common.block.tile.ModTiles;
import arekkuusu.grimoireofalice.common.item.ItemGhostAnchor;
import arekkuusu.grimoireofalice.common.item.ItemThirdEye;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client setup: item model properties and renderers.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientProxy {

	private ClientProxy() {
	}

	private static ResourceLocation property(String name) {
		return ResourceLocation.tryBuild(LibMod.MOD_ID, name);
	}

	@SubscribeEvent
	public static void clientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ItemProperties.register(ModItems.THIRD_EYE.get(), property("status"),
					(stack, level, entity, seed) -> ItemThirdEye.isClosed(stack) ? 1F : 0F);
			ItemProperties.register(ModItems.GHOST_ANCHOR.get(), property("active"),
					(stack, level, entity, seed) -> entity != null && ItemGhostAnchor.isActive(entity) ? 1F : 0F);
			ItemProperties.register(ModItems.MAPLE_LEAF_SHIELD.get(), property("blocking"),
					(stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1F : 0F);
			ItemProperties.register(ModItems.MOCHI_HAMMER.get(), property("deaths"),
					(stack, level, entity, seed) -> stack.getTag() == null ? 0F
							: Mth.clamp(stack.getTag().getInt("Lunatic"), 0F, 90F));
		});
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(ModTiles.STONE_SPHERE.get(), context -> new TileItemStackRenderer<>(context, 0.38F));
		event.registerBlockEntityRenderer(ModTiles.MINI_SHRINE.get(), context -> new TileItemStackRenderer<>(context, 1.38F));
	}
}
