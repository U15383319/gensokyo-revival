// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.particle;

import com.mojang.serialization.Codec;
import io.github.teamgensouspark.kekkai.Kekkai;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class KekkaiParticles {
    private static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, Kekkai.MOD_ID);

    public static final RegistryObject<ParticleType<GlowParticleOptions>> GLOW = PARTICLES.register("glow",
            () -> new ParticleType<>(false, GlowParticleOptions.DESERIALIZER) {
                @Override
                public Codec<GlowParticleOptions> codec() {
                    return GlowParticleOptions.CODEC;
                }
            });

    private KekkaiParticles() {
    }

    public static void register(IEventBus modBus) {
        PARTICLES.register(modBus);
    }
}
