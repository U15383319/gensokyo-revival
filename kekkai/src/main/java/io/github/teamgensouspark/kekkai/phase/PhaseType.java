// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.phase;

import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * A kind of {@link Phase}, registered in {@link KekkaiRegistries#PHASE_TYPE_KEY} so phases can be saved and loaded.
 */
public abstract class PhaseType {

    /** Creates a phase with default settings. Used when loading, before the saved settings are read. */
    public abstract Phase instantiate(PhaseManager manager);

    public ResourceLocation getRegistryName() {
        return KekkaiRegistries.PHASE_TYPES.get().getKey(this);
    }

    @Override
    public String toString() {
        return "PhaseType[" + getRegistryName() + "]";
    }
}
