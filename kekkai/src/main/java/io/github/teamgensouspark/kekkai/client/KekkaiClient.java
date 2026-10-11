// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.client.hud.CoreDataHud;
import io.github.teamgensouspark.kekkai.client.hud.SpellcardHud;
import io.github.teamgensouspark.kekkai.client.particle.GlowParticle;
import io.github.teamgensouspark.kekkai.client.render.FallingDataRenderer;
import io.github.teamgensouspark.kekkai.client.render.SpellcardRenderer;
import io.github.teamgensouspark.kekkai.entity.KekkaiEntities;
import io.github.teamgensouspark.kekkai.particle.KekkaiParticles;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client side registrations.
 */
public final class KekkaiClient {
    private KekkaiClient() {
    }

    @Mod.EventBusSubscriber(modid = Kekkai.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModEvents {
        private ModEvents() {
        }

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(KekkaiEntities.FALLING_DATA.get(), FallingDataRenderer::new);
            event.registerEntityRenderer(KekkaiEntities.SPELLCARD.get(), SpellcardRenderer::new);
        }

        @SubscribeEvent
        public static void registerParticles(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(KekkaiParticles.GLOW.get(), GlowParticle.Provider::new);
        }

        @SubscribeEvent
        public static void registerOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("spellcard", SpellcardHud.INSTANCE);
            event.registerAboveAll("core_data", CoreDataHud.INSTANCE);
        }
    }

    @Mod.EventBusSubscriber(modid = Kekkai.MOD_ID, value = Dist.CLIENT)
    public static final class ForgeEvents {
        private ForgeEvents() {
        }

        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            SpellcardHud.INSTANCE.clear();
        }
    }
}
