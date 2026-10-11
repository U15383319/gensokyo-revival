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
package net.katsstuff.journeytogensokyo.client;

import net.katsstuff.journeytogensokyo.JourneyToGensokyo;
import net.katsstuff.journeytogensokyo.client.gui.DanmakuCraftingScreen;
import net.katsstuff.journeytogensokyo.client.model.JTGModelLayers;
import net.katsstuff.journeytogensokyo.client.model.TouhouGirlModel;
import net.katsstuff.journeytogensokyo.client.render.RenderBigBird;
import net.katsstuff.journeytogensokyo.client.render.RenderFairy;
import net.katsstuff.journeytogensokyo.client.render.RenderPhantom;
import net.katsstuff.journeytogensokyo.client.render.RenderTouhouGirl;
import net.katsstuff.journeytogensokyo.crafting.JTGMenus;
import net.katsstuff.journeytogensokyo.entity.JTGEntities;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = LibMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class JTGClient {

    private JTGClient() {
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(JTGMenus.DANMAKU_CRAFTING.get(), DanmakuCraftingScreen::new));
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        JTGModelLayers.register(event);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(JTGEntities.FAIRY.get(), RenderFairy::new);
        event.registerEntityRenderer(JTGEntities.TENGU_CROW.get(), context -> new RenderBigBird<>(context,
                JTGModelLayers.TENGU_CROW, "tengu", JourneyToGensokyo.id("textures/entity/mob/tengu_crow.png")));
        event.registerEntityRenderer(JTGEntities.HELL_RAVEN.get(), context -> new RenderBigBird<>(context,
                JTGModelLayers.HELL_RAVEN, "raven", JourneyToGensokyo.id("textures/entity/mob/hell_raven.png")));
        event.registerEntityRenderer(JTGEntities.PHANTOM.get(), RenderPhantom::new);
        event.registerEntityRenderer(JTGEntities.RUMIA_EASY.get(), context -> new RenderTouhouGirl<>(context,
                new TouhouGirlModel.Simple<>(context.bakeLayer(JTGModelLayers.RUMIA), 1.527163F),
                JourneyToGensokyo.id("textures/entity/rumia.png")));
        event.registerEntityRenderer(JTGEntities.REIMU_NPC.get(), context -> new RenderTouhouGirl<>(context,
                new TouhouGirlModel.Simple<>(context.bakeLayer(JTGModelLayers.REIMU), 0.5061454830783556F),
                JourneyToGensokyo.id("textures/entity/reimu.png")));
    }
}
