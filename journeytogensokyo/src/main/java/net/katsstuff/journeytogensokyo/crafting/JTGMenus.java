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
package net.katsstuff.journeytogensokyo.crafting;

import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class JTGMenus {

    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, LibMod.MOD_ID);

    public static final RegistryObject<MenuType<DanmakuCraftingMenu>> DANMAKU_CRAFTING = MENUS.register(
            "danmaku_crafting", () -> new MenuType<>(DanmakuCraftingMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private JTGMenus() {
    }

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
    }
}
