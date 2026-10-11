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
package net.katsstuff.journeytogensokyo;

import io.github.teamgensouspark.kekkai.item.ItemSpellcard;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.katsstuff.journeytogensokyo.item.JTGItems;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Everything of the mod, in registration order, then the spellcards. */
public final class JTGCreativeTab {

    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB,
            LibMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.journeytogensokyo"))
            .icon(() -> new ItemStack(JTGItems.DANMAKU_CRAFTING_TABLE.get()))
            .displayItems((params, output) -> {
                JTGItems.ITEMS.getEntries().forEach(item -> output.accept(item.get()));
                KekkaiRegistries.SPELLCARDS.get().getEntries().stream()
                        .filter(card -> card.getKey().location().getNamespace().equals(LibMod.MOD_ID))
                        .forEach(card -> output.accept(ItemSpellcard.createStack(card.getValue())));
            })
            .build());

    private JTGCreativeTab() {
    }

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
