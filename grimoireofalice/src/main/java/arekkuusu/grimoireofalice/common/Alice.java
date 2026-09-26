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
package arekkuusu.grimoireofalice.common;

import arekkuusu.grimoireofalice.common.core.capability.AliceCapabilities;
import arekkuusu.grimoireofalice.common.core.network.PacketHandler;
import arekkuusu.grimoireofalice.common.danmaku.GOADanmaku;
import arekkuusu.grimoireofalice.common.inventory.ModMenus;
import arekkuusu.grimoireofalice.common.world.ModWorldGen;
import arekkuusu.grimoireofalice.api.sound.GrimoireSoundEvents;
import arekkuusu.grimoireofalice.common.block.ModBlocks;
import arekkuusu.grimoireofalice.common.block.tile.ModTiles;
import arekkuusu.grimoireofalice.common.core.handler.ConfigHandler;
import arekkuusu.grimoireofalice.common.entity.ModEntities;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.item.crafting.ModRecipes;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import arekkuusu.grimoireofalice.common.potion.ModPotions;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(LibMod.MOD_ID)
public final class Alice {

	public static final Logger LOGGER = LogUtils.getLogger();

	public Alice(FMLJavaModLoadingContext context) {
		IEventBus modBus = context.getModEventBus();
		ModBlocks.register(modBus);
		ModTiles.register(modBus);
		ModItems.register(modBus);
		ModRecipes.register(modBus);
		ModEntities.register(modBus);
		ModParticles.register(modBus);
		GrimoireSoundEvents.register(modBus);
		ModPotions.register(modBus);
		AliceCreativeTab.register(modBus);
		GOADanmaku.register(modBus);
		ModMenus.register(modBus);
		ModWorldGen.register(modBus);
		modBus.addListener(AliceCapabilities::register);
		context.registerConfig(ModConfig.Type.COMMON, ConfigHandler.SPEC);
		modBus.addListener(this::commonSetup);
		LOGGER.info("Oh Deep Voice, we want the Answer to the ultimate question of life the universe and everything");
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(ModItems::init);
		PacketHandler.register();
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.tryBuild(LibMod.MOD_ID, path);
	}
}
