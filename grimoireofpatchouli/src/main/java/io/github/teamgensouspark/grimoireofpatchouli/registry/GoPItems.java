// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.registry;

import io.github.teamgensouspark.grimoireofpatchouli.Patchouli;
import io.github.teamgensouspark.grimoireofpatchouli.item.BlackSakuraItem;
import io.github.teamgensouspark.grimoireofpatchouli.item.CardBagItem;
import io.github.teamgensouspark.grimoireofpatchouli.item.MoonPhaserItem;
import io.github.teamgensouspark.grimoireofpatchouli.item.ShiningTripodItem;
import io.github.teamgensouspark.grimoireofpatchouli.item.ShionsBowlItem;
import io.github.teamgensouspark.grimoireofpatchouli.util.GoPTooltips;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class GoPItems {
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Patchouli.MOD_ID);

    public static final RegistryObject<Item> CARD_BAG = ITEMS.register("card_bag",
            () -> new CardBagItem(new Item.Properties()));
    public static final RegistryObject<Item> SHIONS_BOWL = ITEMS.register("shions_bowl",
            () -> new ShionsBowlItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SHINING_TRIPOD = ITEMS.register("shining_tripod",
            () -> new ShiningTripodItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BLACK_SAKURA = ITEMS.register("black_sakura",
            () -> new BlackSakuraItem(new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> MOON_PHASER = ITEMS.register("moon_phaser",
            () -> new MoonPhaserItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SPELLCARD_STAGE = ITEMS.register("spellcard_stage",
            () -> new BlockItem(GoPBlocks.SPELLCARD_STAGE.get(), new Item.Properties()) {
                @Override
                public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                            TooltipFlag flag) {
                    GoPTooltips.append(getBlock().getDescriptionId(), tooltip);
                }
            });

    private GoPItems() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
