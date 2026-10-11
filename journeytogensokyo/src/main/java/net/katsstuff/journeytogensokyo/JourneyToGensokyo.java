/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo;

import com.mojang.logging.LogUtils;
import net.katsstuff.journeytogensokyo.block.JTGBlocks;
import net.katsstuff.journeytogensokyo.crafting.JTGMenus;
import net.katsstuff.journeytogensokyo.crafting.JTGRecipes;
import net.katsstuff.journeytogensokyo.entity.JTGEntities;
import net.katsstuff.journeytogensokyo.handler.JTGConfig;
import net.katsstuff.journeytogensokyo.item.JTGItems;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.katsstuff.journeytogensokyo.network.JTGNetwork;
import net.katsstuff.journeytogensokyo.phase.JTGPhases;
import net.katsstuff.journeytogensokyo.spellcard.JTGSpellcards;
import net.katsstuff.journeytogensokyo.subentity.JTGSubEntities;
import net.katsstuff.journeytogensokyo.world.JTGSpawns;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(LibMod.MOD_ID)
public final class JourneyToGensokyo {

    public static final Logger LOGGER = LogUtils.getLogger();

    public JourneyToGensokyo(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        JTGBlocks.register(modBus);
        JTGItems.register(modBus);
        JTGEntities.register(modBus);
        JTGRecipes.register(modBus);
        JTGMenus.register(modBus);
        JTGPhases.register(modBus);
        JTGSubEntities.register(modBus);
        JTGSpellcards.register(modBus);
        JTGSpawns.register(modBus);
        JTGCreativeTab.register(modBus);
        context.registerConfig(ModConfig.Type.COMMON, JTGConfig.SPEC);
        modBus.addListener((FMLCommonSetupEvent event) -> JTGNetwork.register());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.tryBuild(LibMod.MOD_ID, path);
    }
}
