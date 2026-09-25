// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client.render;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Draws all danmaku of the client level after particles.
 */
@Mod.EventBusSubscriber(modid = Kekkai.MOD_ID, value = Dist.CLIENT)
public final class DanmakuLevelRenderer {
    private static final DanmakuRenderContext CONTEXT = new DanmakuRenderContext();

    private DanmakuLevelRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        DanmakuManager manager = DanmakuManager.get(level);
        if (manager.count() == 0) {
            return;
        }

        Frustum frustum = event.getFrustum();
        CONTEXT.begin(event.getCamera(), event.getPartialTick());
        for (Danmaku danmaku : manager.all()) {
            AABB bounds = danmaku.encompassingAABB().expandTowards(danmaku.prevPos().subtract(danmaku.pos()).toVec3());
            if (frustum != null && !frustum.isVisible(bounds)) {
                continue;
            }
            FormRenderers.get(danmaku.shot().form()).render(danmaku, CONTEXT);
        }
        CONTEXT.end(event.getPoseStack());
    }

    @Mod.EventBusSubscriber(modid = Kekkai.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModEvents {
        private ModEvents() {
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(FormRenderers::registerDefaults);
        }
    }
}
