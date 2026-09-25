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
package arekkuusu.grimoireofalice.common.entity;

import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The entity ids are the 1.12.2 ones, typo in {@code mirale_circle} included, so the lang keys still match.
 * 1.12.2's fire proof item entity is gone, items have a fire resistant property now.
 */
public final class ModEntities {

	private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, LibMod.MOD_ID);

	public static final RegistryObject<EntityType<EntityNazrinPendulum>> NAZRIN_PENDULUM =
			misc("pendulum", EntityNazrinPendulum::new, 0.4F, 0.4F);
	public static final RegistryObject<EntityType<EntityMagicCircle>> MAGIC_CIRCLE = misc("spell", EntityMagicCircle::new, 0.5F, 0.5F);
	public static final RegistryObject<EntityType<EntityDragonJewel>> DRAGON_JEWEL = misc("jewel", EntityDragonJewel::new, 0.4F, 0.7F);
	public static final RegistryObject<EntityType<EntityUnzanFist>> UNZAN_FIST = misc("fist", EntityUnzanFist::new, 4.25F, 4.25F);
	public static final RegistryObject<EntityType<EntityEllyScythe>> ELLY_SCYTHE = misc("scythe", EntityEllyScythe::new, 2.25F, 2.25F);
	public static final RegistryObject<EntityType<EntityCursedDecoyDoll>> CURSED_DECOY_DOLL =
			misc("doll", EntityCursedDecoyDoll::new, 0.5F, 0.8F);
	public static final RegistryObject<EntityType<EntityHakureiOrb>> HAKUREI_ORB = misc("orb", EntityHakureiOrb::new, 0.25F, 0.25F);
	public static final RegistryObject<EntityType<EntityBarrier>> BARRIER = misc("barrier", EntityBarrier::new, 1F, 1F);
	public static final RegistryObject<EntityType<EntityMiracleLantern>> MIRACLE_LANTERN =
			misc("lantern", EntityMiracleLantern::new, 0.25F, 0.25F);
	public static final RegistryObject<EntityType<EntityNetherSoul>> NETHER_SOUL = misc("soul", EntityNetherSoul::new, 0.75F, 0.75F);
	public static final RegistryObject<EntityType<EntityFierySword>> FIERY_SWORD = misc("fiery_sword", EntityFierySword::new, 0.5F, 0.5F);
	public static final RegistryObject<EntityType<EntityIceBlock>> ICE_BLOCK = misc("ice_block", EntityIceBlock::new, 1F, 1F);
	public static final RegistryObject<EntityType<EntityMiracleCircle>> MIRACLE_CIRCLE =
			misc("mirale_circle", EntityMiracleCircle::new, 0.5F, 0.5F);
	public static final RegistryObject<EntityType<EntitySpiritualStrikeTalisman>> SPIRITUAL_STRIKE_TALISMAN =
			misc("talisman", EntitySpiritualStrikeTalisman::new, 0.5F, 0.5F);
	public static final RegistryObject<EntityType<EntityGap>> GAP = misc("gap", EntityGap::new, 1F, 1F);
	public static final RegistryObject<EntityType<EntityKinkakuJiCeiling>> KINKAKU_JI_CEILING =
			misc("ceiling", EntityKinkakuJiCeiling::new, 4F, 0.1F);
	public static final RegistryObject<EntityType<EntityCameraSquare>> CAMERA_SQUARE = misc("camera", EntityCameraSquare::new, 0.5F, 0.5F);
	public static final RegistryObject<EntityType<EntityStopWatch>> STOP_WATCH = misc("watch", EntityStopWatch::new, 0.5F, 0.5F);
	public static final RegistryObject<EntityType<EntityYoukaiBook>> YOUKAI_BOOK = ENTITIES.register("youkai",
			() -> EntityType.Builder.of(EntityYoukaiBook::new, MobCategory.AMBIENT)
					.sized(0.5F, 0.5F).clientTrackingRange(8).build("youkai"));

	private ModEntities() {
	}

	private static <T extends Entity> RegistryObject<EntityType<T>> misc(String name, EntityType.EntityFactory<T> factory,
																		  float width, float height) {
		return ENTITIES.register(name, () -> EntityType.Builder.of(factory, MobCategory.MISC)
				.sized(width, height).clientTrackingRange(4).updateInterval(1).fireImmune().build(name));
	}

	public static void register(IEventBus modBus) {
		ENTITIES.register(modBus);
		modBus.addListener(ModEntities::registerAttributes);
		modBus.addListener(ModEntities::registerSpawnPlacements);
	}

	private static void registerAttributes(EntityAttributeCreationEvent event) {
		event.put(CURSED_DECOY_DOLL.get(), EntityCursedDecoyDoll.createAttributes().build());
		event.put(YOUKAI_BOOK.get(), EntityYoukaiBook.createAttributes().build());
	}

	private static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
		event.register(YOUKAI_BOOK.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				EntityYoukaiBook::checkBookSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
	}
}
