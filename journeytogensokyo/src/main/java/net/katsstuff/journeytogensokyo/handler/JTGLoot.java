/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo.handler;

import net.katsstuff.journeytogensokyo.JourneyToGensokyo;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;

/**
 * Adds the spells and notes to dungeon, nether fortress and end city chests. Each table under
 * {@code journeytogensokyo:inject} holds the pools 1.12.2 added: one each for Gensokyo, Makai and Celestial.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID)
public final class JTGLoot {

    private static final Set<String> TABLES = Set.of("chests/simple_dungeon", "chests/end_city_treasure",
            "chests/nether_bridge");

    private JTGLoot() {
    }

    @SubscribeEvent
    public static void onLoot(LootTableLoadEvent event) {
        ResourceLocation name = event.getName();
        if (!name.getNamespace().equals("minecraft") || !TABLES.contains(name.getPath())) {
            return;
        }
        event.getTable().addPool(LootPool.lootPool()
                .name(LibMod.MOD_ID + "_pool")
                .setRolls(ConstantValue.exactly(1))
                .add(LootTableReference.lootTableReference(JourneyToGensokyo.id("inject/" + name.getPath())))
                .build());
    }
}
