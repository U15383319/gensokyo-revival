// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.subentity;

import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * The sub entities that come with kekkai.
 */
public final class KekkaiSubEntities {
    private static final DeferredRegister<SubEntityType> TYPES = KekkaiRegistries.SUB_ENTITY_TYPES_INTERNAL;

    public static final RegistryObject<SubEntityType> DEFAULT =
            TYPES.register("default", () -> new SubEntityType(DefaultSubEntity::new));

    private KekkaiSubEntities() {
    }

    public static void init() {
    }
}
