// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Optional;

/**
 * Optional integration with another mod. Items of other mods are looked up by id, so there is no compile time
 * dependency.
 */
public record ModCompat(String modid) {
    public static final ModCompat GOA = new ModCompat("grimoireofalice");

    public boolean isLoaded() {
        return ModList.get().isLoaded(modid);
    }

    public void loadedThen(Runnable action) {
        if (isLoaded()) {
            action.run();
        }
    }

    /** An item of the other mod, if it's loaded and has an item with that name. */
    public Optional<Item> item(String name) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        ResourceLocation id = ResourceLocation.tryBuild(modid, name);
        return id == null || !ForgeRegistries.ITEMS.containsKey(id)
                ? Optional.empty()
                : Optional.ofNullable(ForgeRegistries.ITEMS.getValue(id));
    }
}
