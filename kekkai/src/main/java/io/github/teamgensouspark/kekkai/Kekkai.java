// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai;

import com.mojang.logging.LogUtils;
import io.github.teamgensouspark.kekkai.danmaku.KekkaiDanmakuVariants;
import io.github.teamgensouspark.kekkai.danmaku.form.KekkaiForms;
import io.github.teamgensouspark.kekkai.danmaku.subentity.KekkaiSubEntities;
import io.github.teamgensouspark.kekkai.entity.KekkaiEntities;
import io.github.teamgensouspark.kekkai.item.KekkaiItems;
import io.github.teamgensouspark.kekkai.network.KekkaiNetwork;
import io.github.teamgensouspark.kekkai.particle.KekkaiParticles;
import io.github.teamgensouspark.kekkai.phase.KekkaiPhases;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import io.github.teamgensouspark.kekkai.spellcard.KekkaiSpellcards;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Kekkai.MOD_ID)
public final class Kekkai {
    public static final String MOD_ID = "kekkai";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Kekkai(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();

        KekkaiForms.init();
        KekkaiSubEntities.init();
        KekkaiSpellcards.init();
        KekkaiPhases.init();
        KekkaiDanmakuVariants.init();
        KekkaiRegistries.register(modBus);
        KekkaiItems.register(modBus);
        KekkaiEntities.register(modBus);
        KekkaiParticles.register(modBus);

        context.registerConfig(ModConfig.Type.COMMON, KekkaiConfig.COMMON_SPEC);
        context.registerConfig(ModConfig.Type.CLIENT, KekkaiConfig.CLIENT_SPEC);
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(KekkaiNetwork::register);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.tryBuild(MOD_ID, path);
    }
}
