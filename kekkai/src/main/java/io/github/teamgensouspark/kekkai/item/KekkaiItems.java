// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.item;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Comparator;

public final class KekkaiItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Kekkai.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Kekkai.MOD_ID);

    public static final RegistryObject<Item> DEBUG_DANMAKU = ITEMS.register("debug_danmaku",
            () -> new DebugDanmakuItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> SPELLCARD = ITEMS.register("spellcard",
            () -> new ItemSpellcard(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> DANMAKU = ITEMS.register("danmaku",
            () -> new ItemDanmaku(new Item.Properties()));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("kekkai", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.kekkai"))
            .icon(() -> new ItemStack(DEBUG_DANMAKU.get()))
            .displayItems((params, output) -> {
                output.accept(DEBUG_DANMAKU.get());
                KekkaiRegistries.SPELLCARDS.get().getValues().stream()
                        .sorted(Comparator.comparing(s -> s.getRegistryName().toString()))
                        .forEach(spellcard -> output.accept(ItemSpellcard.createStack(spellcard)));
                KekkaiRegistries.DANMAKU_VARIANTS.get().getValues().stream()
                        .sorted(Comparator.comparing(v -> v.getRegistryName().toString()))
                        .forEach(variant -> output.accept(ItemDanmaku.createStack(variant)));
            })
            .build());

    private KekkaiItems() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
    }
}
