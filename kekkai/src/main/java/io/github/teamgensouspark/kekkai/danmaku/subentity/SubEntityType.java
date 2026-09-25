// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.subentity;

import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

/**
 * Registry entry that creates a fresh {@link SubEntity} for every danmaku using it.
 */
public class SubEntityType {
    private final Supplier<? extends SubEntity> factory;
    private String descriptionId;

    public SubEntityType(Supplier<? extends SubEntity> factory) {
        this.factory = factory;
    }

    public SubEntity instantiate() {
        return factory.get();
    }

    public ResourceLocation getRegistryName() {
        return KekkaiRegistries.SUB_ENTITY_TYPES.get().getKey(this);
    }

    public String getDescriptionId() {
        if (descriptionId == null) {
            descriptionId = Util.makeDescriptionId("sub_entity", getRegistryName());
        }
        return descriptionId;
    }

    public Component getName() {
        return Component.translatable(getDescriptionId());
    }

    @Override
    public String toString() {
        return "SubEntityType[" + getRegistryName() + "]";
    }
}
