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
package arekkuusu.grimoireofalice.common.item;

import arekkuusu.grimoireofalice.api.AliceAPI;
import arekkuusu.grimoireofalice.common.block.BlockShroom;
import arekkuusu.grimoireofalice.common.block.ModBlocks;
import arekkuusu.grimoireofalice.common.entity.EntityCursedDecoyDoll;
import arekkuusu.grimoireofalice.common.entity.EntityGap;
import arekkuusu.grimoireofalice.common.entity.EntitySpiritualStrikeTalisman;
import arekkuusu.grimoireofalice.common.entity.EntityYoukaiBook;
import arekkuusu.grimoireofalice.common.entity.ModEntities;
import arekkuusu.grimoireofalice.common.item.food.ItemHouraiElixir;
import arekkuusu.grimoireofalice.common.item.food.ItemIbarakiBoxFilled;
import arekkuusu.grimoireofalice.common.item.food.ItemIbukiGourd;
import arekkuusu.grimoireofalice.common.item.food.ItemKappasNostrum;
import arekkuusu.grimoireofalice.common.item.food.ItemUltramarineOrbElixir;
import arekkuusu.grimoireofalice.common.item.masks.ItemKokorosMasks;
import arekkuusu.grimoireofalice.common.item.masks.ItemModMask;
import arekkuusu.grimoireofalice.common.item.masks.ItemModMask.Effect;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import arekkuusu.grimoireofalice.common.lib.LibName;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public final class ModItems {

	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, LibMod.MOD_ID);

	//--------------------------------Materials--------------------------------//
	public static final RegistryObject<Item> TAMAHAGANE_STEEL = ITEMS.register(LibName.TAMAHAGANE_STEEL,
			() -> new Item(props().stacksTo(16).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> HIHIIROKANE = ITEMS.register(LibName.HIHIIROKANE,
			() -> new Item(props().stacksTo(32).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> RAW_HIHIIROKANE = ITEMS.register(LibName.RAW_HIHIIROKANE,
			() -> new Item(props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> TIME_ORB = ITEMS.register(LibName.TIME_ORB,
			() -> new ItemTimeOrb(props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> MASK = simple(LibName.MASK);
	public static final RegistryObject<Item> PASTE = simple(LibName.PASTE);
	public static final RegistryObject<Item> SOLIDIFIED_PAPER = simple(LibName.SOLIDIFIED_PAPER);
	public static final RegistryObject<Item> BLACK_FEATHER = simple(LibName.BLACK_FEATHER);
	public static final RegistryObject<Item> NETHER_SHARD = simple(LibName.NETHER_SHARD);
	public static final RegistryObject<Item> HARDENED_LEATHER = simple(LibName.HARDENED_LEATHER);
	public static final RegistryObject<Item> SWALLOW_EGG = simple(LibName.SWALLOW_EGG);
	public static final RegistryObject<Item> COWRIE_SHELL = simple(LibName.COWRIE_SHELL);
	public static final RegistryObject<Item> DRAGON_SCALE = simple(LibName.DRAGON_SCALE);
	public static final RegistryObject<Item> UFO_RED = simple(LibName.UFO_RED);
	public static final RegistryObject<Item> UFO_BLUE = simple(LibName.UFO_BLUE);
	public static final RegistryObject<Item> UFO_GREEN = simple(LibName.UFO_GREEN);
	public static final RegistryObject<Item> MORTAR_AND_PESTLE = ITEMS.register(LibName.MORTAR_AND_PESTLE,
			() -> new ItemMortarPestle(props().durability(50)));

	//--------------------------------Items--------------------------------//
	public static final RegistryObject<Item> YOUKAI_BOOK = ITEMS.register(LibName.YOUKAI_BOOK, () -> new ItemSpawnEntity(ModItems::youkaiBook, null, 0, false, true, props().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> IBARAKI_BOX_EMPTY = ITEMS.register(LibName.IBARAKI_BOX_EMPTY,
			() -> new ItemIbarakiBoxEmpty(props().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> UFO = ITEMS.register(LibName.UFO,
			() -> new ItemUFOs(props().stacksTo(1).rarity(Rarity.RARE)));
	public static final RegistryObject<Item> ORIN_SKULL = ITEMS.register(LibName.ORIN_SKULL,
			() -> new ItemSkull(props().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> NAZRIN_PENDULUM = ITEMS.register(LibName.NAZRIN_PENDULUM, () -> new ItemNazrinPendulum(props().stacksTo(1).rarity(Rarity.RARE)));
	public static final RegistryObject<Item> GHOST_DIPPER = ITEMS.register(LibName.GHOST_DIPPER, () -> new ItemGhostDipper(props().durability(100).rarity(Rarity.EPIC)));
	public static final RegistryObject<Item> WALL_PASSING_CHISEL = ITEMS.register(LibName.WALL_PASSING_CHISEL, () -> new ItemWallPassingChisel(props().durability(100).rarity(Rarity.RARE)));
	public static final RegistryObject<Item> ROD_REMORSE = ITEMS.register(LibName.ROD_REMORSE, () -> new ItemRodOfRemorse(props().durability(1).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> BUDAH_BOWL = ITEMS.register(LibName.BUDAH_BOUL,
			() -> new ItemBudahBoul(ModMaterials.BUDAH_BOUL, props().rarity(Rarity.EPIC)));
	public static final RegistryObject<Item> DRAGON_JEWEL = ITEMS.register(LibName.DRAGON_JEWEL, () -> new ItemDragonJewel(props().stacksTo(1)));
	public static final RegistryObject<Item> BLOOD_THIRSTY_ORB = ITEMS.register(LibName.BLOOD_THIRSTY_ORB,
			() -> new ItemBloodThirstyOrb(props().durability(5)));
	public static final RegistryObject<Item> FOLDING_UMBRELLA = ITEMS.register(LibName.FOLDING_UMBRELLA, () -> new ItemGapFoldingUmbrella(props().durability(10)));
	public static final RegistryObject<Item> SUBSTITUTE_JIZO = ITEMS.register(LibName.SUBSTITUTE_JIZO,
			() -> new ItemSubstituteJizo(props().stacksTo(4).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> NIMBLE_FABRIC = ITEMS.register(LibName.NIMBLE_FABRIC, () -> new ItemNimbleFabric(props().durability(10).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> FAKE_MIRACLE_MALLET = ITEMS.register(LibName.FAKE_MIRACLE_MALLET, () -> new ItemFakeMiracleMallet(props().durability(10)));
	public static final RegistryObject<Item> SEND_OFF_LANTERN = ITEMS.register(LibName.SEND_OFF_LANTERN, () -> new ItemGhastlySendOffLantern(props()));
	public static final RegistryObject<Item> CURSED_DECOY_DOLL = ITEMS.register(LibName.CURSED_DECOY_DOLL, () -> new ItemSpawnEntity(ModItems::decoyDoll, SoundEvents.ARMOR_EQUIP_GENERIC, 0, true, false, props().stacksTo(1)));
	public static final RegistryObject<Item> HAKUREI_GOHEI = ITEMS.register(LibName.HAKUREI_GOHEI, () -> new ItemHakureiGohei(props().durability(120).rarity(Rarity.EPIC)));
	public static final RegistryObject<Item> SANAE_GOHEI = ITEMS.register(LibName.SANAE_GOHEI, () -> new ItemSanaeGohei(props().stacksTo(1).rarity(Rarity.EPIC)));
	public static final RegistryObject<Item> CHARM_OF_HEALING = ITEMS.register(LibName.CHARM_OF_HEALING,
			() -> new ItemCharmofHealing(props().durability(25)));
	public static final RegistryObject<Item> SPIRITUAL_STRIKE_TALISMAN = ITEMS.register(LibName.SPIRITUAL_STRIKE_TALISMAN, () -> new ItemSpawnEntity(ModItems::talisman, SoundEvents.FIRE_EXTINGUISH, 50, false, true, props().stacksTo(16).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> GAP = ITEMS.register(LibName.GAP, () -> new ItemSpawnEntity(EntityGap::new, SoundEvents.SHULKER_TELEPORT, 0, false, false, props().stacksTo(1).rarity(Rarity.RARE)));
	public static final RegistryObject<Item> SEAMLESS_CEILING_OF_KINKAKUJI = ITEMS.register(LibName.SEAMLESS_CEILING_OF_KINKAKUJI, () -> new ItemKinkakuJiCeiling(props().stacksTo(1).rarity(Rarity.EPIC)));
	public static final RegistryObject<Item> RED_STONE_OF_AJA = ITEMS.register(LibName.RED_STONE_OF_AJA,
			() -> new ItemRedStoneofAja(props().durability(150).rarity(Rarity.EPIC)));
	public static final RegistryObject<Item> LEAF = ITEMS.register(LibName.LEAF, () -> new ItemLeaf(props().rarity(Rarity.UNCOMMON)));

	//--------------------------------Food--------------------------------//
	public static final Map<DyeColor, RegistryObject<Item>> SHROOM_POWDERS = new EnumMap<>(DyeColor.class);

	static {
		for(DyeColor color : DyeColor.values()) {
			SHROOM_POWDERS.put(color, ITEMS.register(LibName.SHROOM_POWDER + "_" + color.getName(),
					() -> new ItemShroomPowder(color, props().rarity(Rarity.UNCOMMON))));
		}
	}

	public static final RegistryObject<Item> GRILLED_LAMPREY = ITEMS.register(LibName.GRILLED_LAMPREY, () -> new Item(props()
			.food(new FoodProperties.Builder().nutrition(20).saturationMod(2F).meat().alwaysEat()
					.effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 2400, 0), 1F).build())));
	public static final RegistryObject<Item> HEAVENLY_PEACH = ITEMS.register(LibName.HEAVENLY_PEACH, () -> new Item(props()
			.stacksTo(16).rarity(Rarity.RARE)
			.food(new FoodProperties.Builder().nutrition(20).saturationMod(5F).alwaysEat()
					.effect(() -> new MobEffectInstance(MobEffects.LEVITATION, 160, 0), 1F).build())));
	public static final RegistryObject<Item> IBARAKI_BOX_FILLED = ITEMS.register(LibName.IBARAKI_BOX_FILLED,
			() -> new ItemIbarakiBoxFilled(props().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> KAPPAS_NOSTRUM = ITEMS.register(LibName.KAPPAS_NOSTRUM,
			() -> new ItemKappasNostrum(props().durability(4).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> IBUKI_GOURD = ITEMS.register(LibName.IBUKI_GOURD,
			() -> new ItemIbukiGourd(1, true, props().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> SWALLOW_COWRIE_SHELL = ITEMS.register(LibName.SWALLOW_COWRIE_SHELL, () -> new ItemSwallowCowrieShell(props().stacksTo(1).rarity(Rarity.EPIC)));
	public static final RegistryObject<Item> ORB_ELIXIR = ITEMS.register(LibName.ORB_ELIXIR, () -> new ItemUltramarineOrbElixir(props().stacksTo(1).rarity(Rarity.RARE)));
	public static final RegistryObject<Item> HOURAI_ELIXIR = ITEMS.register(LibName.HOURAI_ELIXIR,
			() -> new ItemHouraiElixir(props().durability(2).rarity(Rarity.EPIC)));
	public static final RegistryObject<Item> YUUGI_SAKE = ITEMS.register(LibName.YUUGI_SAKE,
			() -> new ItemIbukiGourd(5, false, props().stacksTo(1).rarity(Rarity.EPIC)));

	//--------------------------------Armor--------------------------------//
	public static final RegistryObject<Item> MAPLE_LEAF_SHIELD = ITEMS.register(LibName.MAPLE_LEAF_SHIELD,
			() -> new ItemMapleLeafShield(props().durability(250).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> FOX_MASK = mask(LibName.FOX_MASK, 40,
			List.of(new Effect(MobEffects.MOVEMENT_SPEED, 0, 0)),
			List.of(new Effect(MobEffects.DAMAGE_RESISTANCE, 0, 1), new Effect(MobEffects.MOVEMENT_SPEED, 0, 0)),
			ItemModMask.MAGIC, Rarity.UNCOMMON);
	public static final RegistryObject<Item> RAIDEN_MASK = mask(LibName.RAIDEN_MASK, 50,
			List.of(new Effect(MobEffects.WEAKNESS, 0, 0)),
			List.of(new Effect(MobEffects.WATER_BREATHING, 0, 4), new Effect(MobEffects.DIG_SPEED, 0, 0)),
			ItemModMask.FIRE, Rarity.UNCOMMON);
	public static final RegistryObject<Item> MONKEY_MASK = mask(LibName.MONKEY_MASK, 60,
			List.of(new Effect(MobEffects.MOVEMENT_SLOWDOWN, 0, 2)),
			List.of(new Effect(MobEffects.INVISIBILITY, 80, 0), new Effect(MobEffects.MOVEMENT_SLOWDOWN, 0, 2)),
			ItemModMask.PROJECTILE_OR_EXPLOSION, Rarity.UNCOMMON);
	public static final RegistryObject<Item> HYOTTOKO_MASK = mask(LibName.HYOTTOKO_MASK, 70,
			List.of(new Effect(MobEffects.JUMP, 0, 2)),
			List.of(new Effect(MobEffects.REGENERATION, 80, 4), new Effect(MobEffects.JUMP, 0, 4)),
			ItemModMask.MAGIC, Rarity.UNCOMMON);
	public static final RegistryObject<Item> FUKU_NO_KAMI_MASK = mask(LibName.FUKU_NO_KAMI_MASK, 80,
			List.of(new Effect(MobEffects.CONFUSION, 200, 0)),
			List.of(new Effect(MobEffects.FIRE_RESISTANCE, 0, 0), new Effect(MobEffects.NIGHT_VISION, 0, 0)),
			ItemModMask.WITHER, Rarity.UNCOMMON);
	public static final RegistryObject<Item> UBA_MASK = mask(LibName.UBA_MASK, 90,
			List.of(new Effect(MobEffects.DIG_SLOWDOWN, 0, 4), new Effect(MobEffects.BLINDNESS, 0, 0)),
			List.of(new Effect(MobEffects.WEAKNESS, 0, 0)),
			ItemModMask.EXPLOSION, Rarity.UNCOMMON);
	public static final RegistryObject<Item> HANNYA_MASK = mask(LibName.HANNYA_MASK, 100,
			List.of(new Effect(MobEffects.DAMAGE_BOOST, 0, 0)),
			List.of(new Effect(MobEffects.DAMAGE_BOOST, 0, 4)),
			ItemModMask.MAGIC, Rarity.UNCOMMON);
	public static final RegistryObject<Item> KOOMOTE_MASK = mask(LibName.KOOMOTE_MASK, 110,
			List.of(new Effect(MobEffects.HUNGER, 200, 2)),
			List.of(new Effect(MobEffects.ABSORPTION, 200, 2)),
			ItemModMask.EXPLOSION, Rarity.UNCOMMON);
	public static final RegistryObject<Item> MASK_OF_HOPE = mask(LibName.MASK_OF_HOPE, 120,
			List.of(new Effect(MobEffects.WITHER, 666, 4)),
			List.of(new Effect(MobEffects.POISON, 666, 4)),
			ItemModMask.NONE, Rarity.RARE);
	public static final RegistryObject<Item> KOKORO_MASKS = ITEMS.register(LibName.KOKORO_MASKS,
			() -> new ItemKokorosMasks(props().rarity(Rarity.EPIC)));
	public static final RegistryObject<Item> TOYOSATOMIMI_HAT = ITEMS.register(LibName.TOYOSATOMIMI_HAT,
			() -> new ItemEffectArmor(ModMaterials.Armor.WEAK_PAPER, ArmorItem.Type.HELMET, "toyosatomimi_hat",
					MobEffects.JUMP, 0, 10, props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> KANAKO_SHIMENAWA = ITEMS.register(LibName.KANAKO_SHIMENAWA,
			() -> new ItemKanakoShimenawa(props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> ICHIRIN_UNZAN = ITEMS.register(LibName.ICHIRIN_UNZAN, () -> new ItemIchirinUnzan(props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> SUWAKO_HAT = ITEMS.register(LibName.SUWAKO_HAT,
			() -> new ItemSuwakoHat(props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> FIRE_ROBE = ITEMS.register(LibName.FIRE_ROBE,
			() -> new ItemFireRobe(props().durability(10).fireResistant().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> UTSUHO_WINGS = ITEMS.register(LibName.UTSUHO_WINGS,
			() -> new ItemUnbreakableArmor(ModMaterials.Armor.FIRE_LEATHER, ArmorItem.Type.CHESTPLATE, "utsuho_wings",
					props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> KAPPA_HAT = ITEMS.register(LibName.KAPPA_HAT,
			() -> new ItemKappaHat(props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> MARISA_HAT = ITEMS.register(LibName.MARISA_HAT,
			() -> new ItemMarisaHat(props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> MIKO_CLOAK = ITEMS.register(LibName.MIKO_CLOAK,
			() -> new ItemToyosatomimiCloak(props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> SHINMYOUMARU_HAT = ITEMS.register(LibName.SHINMYOUMARU_HAT,
			() -> new ItemBaseArmor(ModMaterials.Armor.STRONG_LEATHER, ArmorItem.Type.HELMET, "shinmyoumaru_hat",
					props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> NUCLEAR_BOOTS = ITEMS.register(LibName.NUCLEAR_BOOTS,
			() -> new ItemNuclearBoots(props().rarity(Rarity.RARE)));
	public static final RegistryObject<Item> THIRD_EYE = ITEMS.register(LibName.THIRD_EYE,
			() -> new ItemThirdEye(props().durability(125).rarity(Rarity.RARE)));
	public static final RegistryObject<Item> TENSHI_HAT = ITEMS.register(LibName.TENSHI_HAT,
			() -> new ItemBaseArmor(ModMaterials.Armor.LEATHER, ArmorItem.Type.HELMET, "tenshi_hat",
					props().durability(10_000).rarity(Rarity.RARE)));

	//--------------------------------Weapons--------------------------------//
	public static final RegistryObject<Item> MIKO_STICK = ITEMS.register(LibName.MIKO_STICK,
			() -> new ItemToyosatomimiStick(props().durability(10).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> MOCHI_HAMMER = ITEMS.register(LibName.MOCHI_HAMMER,
			() -> new ItemBaseSword(ModMaterials.STRONG_STONE, 3, ItemBaseSword.SPEED * 0.2F, props())
					.repairWith(() -> Ingredient.of(ItemTags.PLANKS)));
	public static final RegistryObject<Item> MOMIJI_SCIMITAR_SWORD = ITEMS.register(LibName.MOMIJI_SCIMITAR_SWORD,
			() -> new ItemBaseSword(ModMaterials.STRONG_IRON, 3, ItemBaseSword.SPEED * -0.7F, props())
					.repairWith(() -> Ingredient.of(Items.IRON_INGOT)));
	public static final RegistryObject<Item> NAZRIN_STICK = ITEMS.register(LibName.NAZRIN_STICK, () -> new ItemNazrinStick(props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> NUE_TRIDENT = ITEMS.register(LibName.NUE_TRIDENT,
			() -> new ItemEffectSword(Tiers.DIAMOND, () -> List.of(new MobEffectInstance(MobEffects.BLINDNESS, 2400, 0),
					new MobEffectInstance(MobEffects.CONFUSION, 2400, 0)), props().rarity(Rarity.UNCOMMON)).enchantability(0));
	public static final RegistryObject<Item> SWORD_OF_KUSANAGI = ITEMS.register(LibName.SWORD_OF_KUSANAGI, () -> new ItemSwordOfKusanagi(props()));
	public static final RegistryObject<Item> SYRINGE = ITEMS.register(LibName.SYRINGE,
			() -> new ItemSyringe(props().durability(1).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> ICHIRIN_RING = ITEMS.register(LibName.ICHIRIN_RING, () -> new ItemIchirinRing(props().stacksTo(1).rarity(Rarity.UNCOMMON)));
	/** 1.12.2 tripled the damage and multiplied the speed by 1.5, so 12 damage in total. */
	public static final RegistryObject<Item> KANAKO_ONBASHIRA = ITEMS.register(LibName.KANAKO_ONBASHIRA,
			() -> new ItemBaseSword(Tiers.STONE, 11, ItemBaseSword.SPEED * 1.5F, props().rarity(Rarity.RARE)).enchantability(0));
	public static final RegistryObject<Item> CATTAIL_PLANT = ITEMS.register(LibName.CATTAIL_PLANT,
			() -> new ItemBaseSword(Tiers.WOOD, props()).noRepair());
	public static final RegistryObject<Item> POPSICLE_STICK = ITEMS.register(LibName.POPSICLE_STICK,
			() -> new ItemBaseSword(Tiers.WOOD, props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> RUMIA_SWORD = ITEMS.register(LibName.RUMIA_SWORD,
			() -> new ItemRumiaSword(props().rarity(Rarity.RARE)));
	public static final RegistryObject<Item> WATERMELON_BLADE = ITEMS.register(LibName.WATERMELON_BLADE,
			() -> new ItemWatermelonBlade(props().durability(14)));
	public static final RegistryObject<Item> WATERMELON_SWORD = ITEMS.register(LibName.WATERMELON_SWORD,
			() -> new ItemWatermelonSword(props().durability(4).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> SACRED_SWORD_OF_TOYOSATOMIMI = ITEMS.register(LibName.SACRED_SWORD_OF_TOYOSATOMIMI, () -> new ItemSacredToyosatomimi(props()));
	public static final RegistryObject<Item> SHINMYOUMARU_NEEDLE = ITEMS.register(LibName.SHINMYOUMARU_NEEDLE, () -> new ItemShinmyoumaruNeedle(props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> KOMACHI_SCYTHE = ITEMS.register(LibName.KOMACHI_SCYTHE,
			() -> new ItemDeathScythe(props()));
	public static final RegistryObject<Item> ROUKANKEN = ITEMS.register(LibName.ROUKANKEN,
			() -> new ItemSwordRoukanken(props().rarity(Rarity.RARE)));
	public static final RegistryObject<Item> ICICLE_SWORD = ITEMS.register(LibName.ICICLE_SWORD, () -> new ItemIcicleSword(props().rarity(Rarity.RARE)));
	public static final RegistryObject<Item> GHOST_ANCHOR = ITEMS.register(LibName.GHOST_ANCHOR,
			() -> new ItemGhostAnchor(props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> HAKUROUKEN = ITEMS.register(LibName.HAKUROUKEN,
			() -> new ItemChargeSword(Tiers.WOOD, 100, props().rarity(Rarity.UNCOMMON)));

	//--------------------------------Danmaku and spellcard items--------------------------------//
	public static final RegistryObject<Item> STOPWATCH = ITEMS.register(LibName.STOPWATCH, () -> new ItemStopWatch(props().stacksTo(1).rarity(Rarity.EPIC)));
	public static final RegistryObject<Item> MIRACLE_MALLET = ITEMS.register(LibName.MIRACLE_MALLET,
			() -> new ItemMiracleMallet(props().stacksTo(1).rarity(Rarity.EPIC)));
	public static final RegistryObject<Item> LUNASA_VIOLIN = ITEMS.register(LibName.LUNASA_VIOLIN, () -> new ItemInstrument(0.5D, 1F, 1D,
			() -> Ingredient.of(Items.STRING), props().durability(50).rarity(Rarity.RARE)));
	public static final RegistryObject<Item> LYRICA_PIANO = ITEMS.register(LibName.LYRICA_PIANO, () -> new ItemInstrument(0.8D, 2F, 2D,
			() -> Ingredient.EMPTY, props().durability(150).rarity(Rarity.RARE)));
	public static final RegistryObject<Item> MERLIN_TRUMPET = ITEMS.register(LibName.MERLIN_TRUMPET, () -> new ItemInstrument(1D, 0.5F, 0.4D,
			() -> Ingredient.of(Items.GOLD_INGOT), props().durability(100).rarity(Rarity.RARE)));
	public static final RegistryObject<Item> TENGU_FAN = ITEMS.register(LibName.TENGU_FAN,
			() -> new ItemTenguFan(props().durability(500).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> LAEVATEIN = ITEMS.register(LibName.LAEVATEIN,
			() -> new ItemLaevatein(props().rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> SHOU_LAMP = ITEMS.register(LibName.SHOU_LAMP,
			() -> new ItemShouLamp(props().stacksTo(1).rarity(Rarity.RARE)));
	public static final RegistryObject<Item> JEWELED_HOURAI = ITEMS.register(LibName.JEWELED_HOURAI,
			() -> new ItemJeweledHourai(props().stacksTo(1).rarity(Rarity.EPIC)));
	public static final RegistryObject<Item> SPELLCARD_POUCH = ITEMS.register(LibName.POUCH,
			() -> new ItemSpellCardPouch(props().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> ELLY_SCYTHE = ITEMS.register(LibName.ELLY_SCYTHE, () -> new ItemEllyScythe(props().rarity(Rarity.RARE)));
	public static final RegistryObject<Item> HISOU_SWORD = ITEMS.register(LibName.HISOU_SWORD,
			() -> new ItemSwordOfHisou(props()));
	public static final RegistryObject<Item> NUCLEAR_ROD = ITEMS.register(LibName.NUCLEAR_ROD,
			() -> new ItemNuclearRod(props().stacksTo(1).rarity(Rarity.RARE)));
	public static final RegistryObject<Item> AYA_CAMERA = ITEMS.register(LibName.AYA_CAMERA,
			() -> new ItemCamera(4, 0F, props().durability(180).rarity(Rarity.UNCOMMON)));
	public static final RegistryObject<Item> HATATE_CAMERA = ITEMS.register(LibName.HATATE_CAMERA,
			() -> new ItemCamera(2, 90F, props().durability(180).rarity(Rarity.UNCOMMON)));

	//--------------------------------Blocks--------------------------------//
	public static final RegistryObject<Item> COMPACT_STONE = blockItem(ModBlocks.COMPACT_STONE);
	public static final RegistryObject<Item> KYOUMARUBOTAN = blockItem(ModBlocks.KYOUMARUBOTAN);
	public static final RegistryObject<Item> ONBASHIRA = blockItem(ModBlocks.ONBASHIRA);
	public static final RegistryObject<Item> SHIDE = blockItem(ModBlocks.SHIDE);
	public static final RegistryObject<Item> SHIMENAWA = blockItem(ModBlocks.SHIMENAWA);
	public static final RegistryObject<Item> CRAFTING_ALTAR = blockItem(ModBlocks.CRAFTING_ALTAR);
	public static final RegistryObject<Item> HIHIIROKANE_ORE = blockItem(ModBlocks.HIHIIROKANE_ORE);
	public static final RegistryObject<Item> DEEPSLATE_HIHIIROKANE_ORE = blockItem(ModBlocks.DEEPSLATE_HIHIIROKANE_ORE);
	public static final RegistryObject<Item> RAW_HIHIIROKANE_BLOCK = blockItem(ModBlocks.RAW_HIHIIROKANE_BLOCK);
	public static final RegistryObject<Item> DRAGON_STONE = blockItem(ModBlocks.DRAGON_STONE);
	public static final RegistryObject<Item> STONE_SPHERE = blockItem(ModBlocks.STONE_SPHERE);
	public static final Map<DyeColor, RegistryObject<Item>> SHROOMS = new EnumMap<>(DyeColor.class);

	static {
		ModBlocks.SHROOMS.forEach((color, block) -> SHROOMS.put(color, ITEMS.register(block.getId().getPath(),
				() -> new ItemBlockShroom((BlockShroom) block.get(), props()))));
	}

	private ModItems() {
	}

	private static Item.Properties props() {
		return new Item.Properties();
	}

	private static Entity youkaiBook(Level level, Player player) {
		EntityYoukaiBook book = new EntityYoukaiBook(ModEntities.YOUKAI_BOOK.get(), level);
		book.setPos(player.getX(), player.getEyeY(), player.getZ());
		return book;
	}

	private static Entity decoyDoll(Level level, Player player) {
		EntityCursedDecoyDoll doll = new EntityCursedDecoyDoll(level, player);
		Vec3 look = player.getLookAngle();
		doll.setPos(player.getX() + look.x * 2F, player.getY(), player.getZ() + look.z * 2F);
		return doll;
	}

	private static Entity talisman(Level level, Player player) {
		EntitySpiritualStrikeTalisman talisman = new EntitySpiritualStrikeTalisman(level, player);
		Vec3 look = player.getLookAngle();
		talisman.setPos(player.getX() + look.x * 2F, player.getEyeY() + look.y * 2F, player.getZ() + look.z * 2F);
		return talisman;
	}

	private static RegistryObject<Item> simple(String name) {
		return ITEMS.register(name, () -> new Item(props()));
	}

	private static RegistryObject<Item> mask(String name, int level, List<Effect> low, List<Effect> high,
											 Predicate<DamageSource> weakness,
											 Rarity rarity) {
		return ITEMS.register(name, () -> new ItemModMask(name, level, low, high, weakness, props().rarity(rarity)));
	}

	private static RegistryObject<Item> blockItem(RegistryObject<? extends Block> block) {
		return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), props()));
	}

	public static void register(IEventBus modBus) {
		ITEMS.register(modBus);
	}

	/** All items of the mod, in registration order. */
	public static List<RegistryObject<Item>> all() {
		return List.copyOf(ITEMS.getEntries());
	}

	public static void init() {
		AliceAPI.registerFlyingItem(JEWELED_HOURAI.get());
		AliceAPI.registerFlyingArmor(UTSUHO_WINGS.get());
		AliceAPI.registerFlyingArmor(KANAKO_SHIMENAWA.get());
	}
}
