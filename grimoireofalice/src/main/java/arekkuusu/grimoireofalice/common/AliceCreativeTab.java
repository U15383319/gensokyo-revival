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
package arekkuusu.grimoireofalice.common;

import arekkuusu.grimoireofalice.common.item.ItemNazrinStick;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import static arekkuusu.grimoireofalice.common.item.ModItems.*;

/**
 * Blocks and materials first, then the items grouped by the character they belong to.
 */
public final class AliceCreativeTab {

	private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LibMod.MOD_ID);

	public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup.grimoireofalice"))
			.icon(() -> new ItemStack(MIRACLE_MALLET.get()))
			.displayItems((params, output) -> {
				Set<Item> added = new LinkedHashSet<>();
				for(Supplier<Item> item : order()) {
					added.add(item.get());
				}
				// Anything not listed goes at the end
				ModItems.all().forEach(item -> added.add(item.get()));
				for(Item item : added) {
					if(item instanceof ItemNazrinStick) {
						// Two shapes of dowsing rod
						output.accept(ItemNazrinStick.withType(item, (byte) 0));
						output.accept(ItemNazrinStick.withType(item, (byte) 1));
					} else {
						output.accept(item);
					}
				}
			})
			.build());

	private AliceCreativeTab() {
	}

	private static List<Supplier<Item>> order() {
		List<Supplier<Item>> list = new ArrayList<>();
		//Blocks
		list.addAll(List.of(COMPACT_STONE::get, HIHIIROKANE_ORE::get, DEEPSLATE_HIHIIROKANE_ORE::get,
				RAW_HIHIIROKANE_BLOCK::get, ONBASHIRA::get, CRAFTING_ALTAR::get, STONE_SPHERE::get,
				SHIMENAWA::get, SHIDE::get, KYOUMARUBOTAN::get));
		for(DyeColor color : DyeColor.values()) {
			list.add(SHROOMS.get(color)::get);
		}
		for(DyeColor color : DyeColor.values()) {
			list.add(SHROOM_POWDERS.get(color)::get);
		}
		list.add(MORTAR_AND_PESTLE::get);
		//Materials
		list.addAll(List.of(RAW_HIHIIROKANE::get, HIHIIROKANE::get, TAMAHAGANE_STEEL::get, SOLIDIFIED_PAPER::get, PASTE::get, BLACK_FEATHER::get,
				COWRIE_SHELL::get, SWALLOW_EGG::get, DRAGON_SCALE::get, DRAGON_STONE::get, NETHER_SHARD::get,
				HARDENED_LEATHER::get, MASK::get, UFO_BLUE::get, UFO_GREEN::get, UFO_RED::get, TIME_ORB::get,
				SPELLCARD_POUCH::get));
		//By character
		list.addAll(List.of(
				YOUKAI_BOOK::get, //Kosuzu
				TENGU_FAN::get, AYA_CAMERA::get, //Aya
				HATATE_CAMERA::get, //Hatate
				ICICLE_SWORD::get, POPSICLE_STICK::get, WATERMELON_BLADE::get, WATERMELON_SWORD::get, //Cirno
				ELLY_SCYTHE::get, //Elly
				LAEVATEIN::get, //Flandre
				FOX_MASK::get, FUKU_NO_KAMI_MASK::get, HANNYA_MASK::get, HYOTTOKO_MASK::get, KOOMOTE_MASK::get,
				MASK_OF_HOPE::get, MONKEY_MASK::get, RAIDEN_MASK::get, UBA_MASK::get, KOKORO_MASKS::get, //Kokoro
				ICHIRIN_UNZAN::get, ICHIRIN_RING::get, //Ichirin
				JEWELED_HOURAI::get, BUDAH_BOWL::get, DRAGON_JEWEL::get, FIRE_ROBE::get, SWALLOW_COWRIE_SHELL::get,
				SEAMLESS_CEILING_OF_KINKAKUJI::get, RED_STONE_OF_AJA::get, //Kaguya
				KANAKO_SHIMENAWA::get, KANAKO_ONBASHIRA::get, //Kanako
				IBARAKI_BOX_EMPTY::get, IBARAKI_BOX_FILLED::get, KAPPAS_NOSTRUM::get, //Kasen
				HOURAI_ELIXIR::get, SYRINGE::get, ORB_ELIXIR::get, //Eirin
				THIRD_EYE::get, //Satori and Koishi
				KOMACHI_SCYTHE::get, //Komachi
				LUNASA_VIOLIN::get, LYRICA_PIANO::get, MERLIN_TRUMPET::get, //Prismrivers
				LEAF::get, //Mamizou
				MARISA_HAT::get, //Marisa
				GHOST_DIPPER::get, GHOST_ANCHOR::get, //Murasa
				MOMIJI_SCIMITAR_SWORD::get, MAPLE_LEAF_SHIELD::get, //Momiji
				GRILLED_LAMPREY::get, //Mystia
				NUE_TRIDENT::get, UFO::get, //Nue
				NAZRIN_PENDULUM::get, NAZRIN_STICK::get, //Nazrin
				CATTAIL_PLANT::get, KAPPA_HAT::get, //Nitori
				SUWAKO_HAT::get, //Suwako
				HAKUREI_GOHEI::get, SPIRITUAL_STRIKE_TALISMAN::get, //Reimu
				SANAE_GOHEI::get, CHARM_OF_HEALING::get, //Sanae
				BLOOD_THIRSTY_ORB::get, FOLDING_UMBRELLA::get, SUBSTITUTE_JIZO::get, NIMBLE_FABRIC::get,
				FAKE_MIRACLE_MALLET::get, SEND_OFF_LANTERN::get, CURSED_DECOY_DOLL::get, //Seija
				STOPWATCH::get, //Sakuya
				ORIN_SKULL::get, //Rin
				SWORD_OF_KUSANAGI::get, //Rinnosuke
				RUMIA_SWORD::get, //Rumia
				WALL_PASSING_CHISEL::get, //Seiga
				MOCHI_HAMMER::get, //Seiran
				ROD_REMORSE::get, //Eiki
				SHINMYOUMARU_HAT::get, MIRACLE_MALLET::get, SHINMYOUMARU_NEEDLE::get, //Shinmyoumaru
				SHOU_LAMP::get, //Shou
				IBUKI_GOURD::get, //Suika
				YUUGI_SAKE::get, //Yuugi
				HISOU_SWORD::get, TENSHI_HAT::get, HEAVENLY_PEACH::get, //Tenshi
				MIKO_CLOAK::get, SACRED_SWORD_OF_TOYOSATOMIMI::get, MIKO_STICK::get, TOYOSATOMIMI_HAT::get, //Miko
				UTSUHO_WINGS::get, NUCLEAR_BOOTS::get, NUCLEAR_ROD::get, //Utsuho
				ROUKANKEN::get, HAKUROUKEN::get, //Youmu
				GAP::get //Yukari
		));
		return list;
	}

	public static void register(IEventBus modBus) {
		TABS.register(modBus);
	}
}
