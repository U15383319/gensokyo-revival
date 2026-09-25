// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.registry;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.danmaku.form.Form;
import io.github.teamgensouspark.kekkai.danmaku.subentity.SubEntityType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;

import java.util.function.Supplier;

/**
 * Custom registries of kekkai. Other mods add their own entries with
 * {@code DeferredRegister.create(KekkaiRegistries.FORM_KEY, modid)}.
 */
public final class KekkaiRegistries {
    public static final ResourceKey<Registry<Form>> FORM_KEY = ResourceKey.createRegistryKey(Kekkai.id("form"));
    public static final ResourceKey<Registry<SubEntityType>> SUB_ENTITY_TYPE_KEY =
            ResourceKey.createRegistryKey(Kekkai.id("sub_entity_type"));

    /** Kekkai's own entries. Other mods should create their own {@link DeferredRegister}. */
    public static final DeferredRegister<Form> FORMS_INTERNAL = DeferredRegister.create(FORM_KEY, Kekkai.MOD_ID);
    public static final DeferredRegister<SubEntityType> SUB_ENTITY_TYPES_INTERNAL =
            DeferredRegister.create(SUB_ENTITY_TYPE_KEY, Kekkai.MOD_ID);

    // Entries are identified over the network by their integer registry id, so the registries must be synced.
    public static final Supplier<IForgeRegistry<Form>> FORMS =
            FORMS_INTERNAL.makeRegistry(() -> new RegistryBuilder<Form>().disableSaving());
    public static final Supplier<IForgeRegistry<SubEntityType>> SUB_ENTITY_TYPES =
            SUB_ENTITY_TYPES_INTERNAL.makeRegistry(() -> new RegistryBuilder<SubEntityType>().disableSaving());

    private KekkaiRegistries() {
    }

    public static void register(IEventBus modBus) {
        FORMS_INTERNAL.register(modBus);
        SUB_ENTITY_TYPES_INTERNAL.register(modBus);
    }
}
