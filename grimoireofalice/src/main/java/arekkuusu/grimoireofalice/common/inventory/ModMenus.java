/*
 * This class was created by <ArekkuusuJerii>. It's distributed as
 * part of the Grimoire Of Alice Mod. Get the Source Code in github:
 * https://github.com/ArekkuusuJerii/Grimoire-Of-Alice
 *
 * Grimoire Of Alice is Open Source and distributed under the
 * Grimoire Of Alice license: https://github.com/ArekkuusuJerii/Grimoire-Of-Alice/blob/master/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2. See NOTICE.
 */
package arekkuusu.grimoireofalice.common.inventory;

import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Replaces the 1.12.2 {@code GuiHandler}.
 */
public final class ModMenus {

	private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, LibMod.MOD_ID);

	public static final RegistryObject<MenuType<ItemInventoryMenu>> MARISA_HAT = MENUS.register("marisa_hat",
			() -> IForgeMenuType.create((id, inv, buf) ->
					new ItemInventoryMenu(ItemInventoryMenu.Kind.HAT, id, inv, buf.readEnum(InteractionHand.class))));
	public static final RegistryObject<MenuType<ItemInventoryMenu>> SPELLCARD_POUCH = MENUS.register("spellcard_pouch",
			() -> IForgeMenuType.create((id, inv, buf) ->
					new ItemInventoryMenu(ItemInventoryMenu.Kind.POUCH, id, inv, buf.readEnum(InteractionHand.class))));

	private ModMenus() {
	}

	public static void register(IEventBus modBus) {
		MENUS.register(modBus);
	}
}
