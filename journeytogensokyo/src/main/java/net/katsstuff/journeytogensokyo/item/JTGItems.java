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
package net.katsstuff.journeytogensokyo.item;

import net.katsstuff.journeytogensokyo.block.JTGBlocks;
import net.katsstuff.journeytogensokyo.entity.JTGEntities;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Materials. In 1.12.2 only the crystals could be made (by smelting the ores) and only the bullet core was used, for
 * the danmaku crafting table. The rest come from chest loot and mob drops, and are used for nothing yet.
 */
public final class JTGItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, LibMod.MOD_ID);

    public static final RegistryObject<Item> BULLET_CORE = item("bullet_core");
    public static final RegistryObject<Item> GENSOKYO_DUST = item("dust_gensokyo");
    public static final RegistryObject<Item> MAKAI_DUST = item("dust_makai");
    public static final RegistryObject<Item> CELESTIAL_DUST = item("dust_celestial");
    public static final RegistryObject<Item> GENSOKYO_CRYSTAL = item("crystal_gensokyo");
    public static final RegistryObject<Item> MAKAI_CRYSTAL = item("crystal_makai");
    public static final RegistryObject<Item> CELESTIAL_CRYSTAL = item("crystal_celestial");
    public static final RegistryObject<Item> GENSOKYO_SPELL = item("spell_gensokyo");
    public static final RegistryObject<Item> MAKAI_SPELL = item("spell_makai");
    public static final RegistryObject<Item> CELESTIAL_SPELL = item("spell_celestial");
    public static final RegistryObject<Item> GENSOKYO_NOTES = item("gensokyo_notes");
    public static final RegistryObject<Item> PATCHED_GENSOKYO_NOTES = item("gensokyo_notes_patched");

    public static final RegistryObject<Item> DANMAKU_CRAFTING_TABLE = ITEMS.register("danmaku_crafting_table",
            () -> new BlockItem(JTGBlocks.DANMAKU_CRAFTING_TABLE.get(), new Item.Properties()) {
                @Override
                public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                            TooltipFlag flag) {
                    tooltip.add(Component.translatable(getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Item> GENSOKYO_ORE = ITEMS.register("ore_gensokyo",
            () -> new BlockItem(JTGBlocks.GENSOKYO_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> DEEPSLATE_GENSOKYO_ORE = ITEMS.register("deepslate_ore_gensokyo",
            () -> new BlockItem(JTGBlocks.DEEPSLATE_GENSOKYO_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MAKAI_ORE = ITEMS.register("ore_makai",
            () -> new BlockItem(JTGBlocks.MAKAI_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CELESTIAL_ORE = ITEMS.register("ore_celestial",
            () -> new BlockItem(JTGBlocks.CELESTIAL_ORE.get(), new Item.Properties()));

    // The colors of the 1.12.2 spawn eggs
    public static final RegistryObject<Item> FAIRY_SPAWN_EGG = ITEMS.register("fairy_spawn_egg",
            () -> new ForgeSpawnEggItem(JTGEntities.FAIRY, 0xCCCCCC, 0x65D159, new Item.Properties()));
    public static final RegistryObject<Item> TENGU_CROW_SPAWN_EGG = ITEMS.register("tengu_crow_spawn_egg",
            () -> new ForgeSpawnEggItem(JTGEntities.TENGU_CROW, 0x191713, 0x494742, new Item.Properties()));
    public static final RegistryObject<Item> HELL_RAVEN_SPAWN_EGG = ITEMS.register("hell_raven_spawn_egg",
            () -> new ForgeSpawnEggItem(JTGEntities.HELL_RAVEN, 0x0F1116, 0x1E5096, new Item.Properties()));
    public static final RegistryObject<Item> PHANTOM_SPAWN_EGG = ITEMS.register("phantom_spawn_egg",
            () -> new ForgeSpawnEggItem(JTGEntities.PHANTOM, 0x384FFF, 0xFFFFFF, new Item.Properties()));
    public static final RegistryObject<Item> RUMIA_EASY_SPAWN_EGG = ITEMS.register("rumia_easy_spawn_egg",
            () -> new ForgeSpawnEggItem(JTGEntities.RUMIA_EASY, 0xFFFFFF, 0x000000, new Item.Properties()));
    public static final RegistryObject<Item> REIMU_NPC_SPAWN_EGG = ITEMS.register("reimu_npc_spawn_egg",
            () -> new ForgeSpawnEggItem(JTGEntities.REIMU_NPC, 0xBE3E3F, 0xFCFCFC, new Item.Properties()));

    private JTGItems() {
    }

    /** With a line of tooltip, if the lang file has one. */
    private static RegistryObject<Item> item(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()) {
            @Override
            public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                        TooltipFlag flag) {
                String key = getDescriptionId() + ".tooltip";
                if (Language.getInstance().has(key)) {
                    tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
                }
            }
        });
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
