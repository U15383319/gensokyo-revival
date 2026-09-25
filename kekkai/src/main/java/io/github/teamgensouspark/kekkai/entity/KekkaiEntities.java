// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class KekkaiEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Kekkai.MOD_ID);

    public static final RegistryObject<EntityType<FallingDataEntity>> FALLING_DATA = ENTITIES.register("falling_data",
            () -> EntityType.Builder.<FallingDataEntity>of(FallingDataEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(2)
                    .noSummon()
                    .build("falling_data"));

    public static final RegistryObject<EntityType<EntitySpellcard>> SPELLCARD = ENTITIES.register("spellcard",
            () -> EntityType.Builder.<EntitySpellcard>of(EntitySpellcard::new, MobCategory.MISC)
                    .sized(0.4F, 0.6F)
                    .clientTrackingRange(6)
                    .updateInterval(2)
                    .noSummon()
                    .build("spellcard"));

    private KekkaiEntities() {
    }

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
    }
}
