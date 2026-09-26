// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.registry;

import io.github.teamgensouspark.grimoireofpatchouli.Patchouli;
import io.github.teamgensouspark.kekkai.item.ItemSpellcard;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class GoPTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Patchouli.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.grimoireofpatchouli"))
            .icon(() -> new ItemStack(GoPItems.CARD_BAG.get()))
            .displayItems((params, output) -> {
                GoPItems.ITEMS.getEntries().forEach(item -> output.accept(item.get()));
                // All of GoP's, including those only there with other mods
                KekkaiRegistries.SPELLCARDS.get().getEntries().stream()
                        .filter(card -> card.getKey().location().getNamespace().equals(Patchouli.MOD_ID))
                        .forEach(card -> output.accept(ItemSpellcard.createStack(card.getValue())));
            })
            .build());

    private GoPTabs() {
    }

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
