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
package net.katsstuff.journeytogensokyo.entity;

import io.github.teamgensouspark.kekkai.KekkaiConfig;
import net.katsstuff.journeytogensokyo.entity.living.EntityFairy;
import net.katsstuff.journeytogensokyo.entity.living.EntityHellRaven;
import net.katsstuff.journeytogensokyo.entity.living.EntityPhantom;
import net.katsstuff.journeytogensokyo.entity.living.EntityReimuNPC;
import net.katsstuff.journeytogensokyo.entity.living.EntityTenguCrow;
import net.katsstuff.journeytogensokyo.entity.living.boss.EntityRumiaEasy;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Predicate;

/**
 * The mobs, and where they spawn. The biomes and spawn weights are in the biome modifier
 * {@code journeytogensokyo:spawns}; the block below and the light are checked here, like 1.12.2 did.
 */
public final class JTGEntities {

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, LibMod.MOD_ID);

    public static final RegistryObject<EntityType<EntityFairy>> FAIRY = ENTITIES.register("fairy",
            () -> EntityType.Builder.of(EntityFairy::new, MobCategory.MONSTER).sized(0.5F, 1F)
                    .clientTrackingRange(4).build(LibMod.MOD_ID + ":fairy"));
    public static final RegistryObject<EntityType<EntityTenguCrow>> TENGU_CROW = ENTITIES.register("tengu_crow",
            () -> EntityType.Builder.of(EntityTenguCrow::new, MobCategory.MONSTER).sized(1.3F, 1.2F)
                    .clientTrackingRange(4).build(LibMod.MOD_ID + ":tengu_crow"));
    public static final RegistryObject<EntityType<EntityHellRaven>> HELL_RAVEN = ENTITIES.register("hell_raven",
            () -> EntityType.Builder.of(EntityHellRaven::new, MobCategory.MONSTER).sized(1.3F, 1.2F).fireImmune()
                    .clientTrackingRange(4).build(LibMod.MOD_ID + ":hell_raven"));
    public static final RegistryObject<EntityType<EntityPhantom>> PHANTOM = ENTITIES.register("phantom",
            () -> EntityType.Builder.of(EntityPhantom::new, MobCategory.MONSTER).sized(0.5F, 0.5F)
                    .clientTrackingRange(4).build(LibMod.MOD_ID + ":phantom"));

    public static final RegistryObject<EntityType<EntityRumiaEasy>> RUMIA_EASY = ENTITIES.register("rumia_easy",
            () -> EntityType.Builder.of(EntityRumiaEasy::new, MobCategory.MONSTER).sized(0.5F, 1.2F)
                    .clientTrackingRange(8).build(LibMod.MOD_ID + ":rumia_easy"));

    public static final RegistryObject<EntityType<EntityReimuNPC>> REIMU_NPC = ENTITIES.register("reimu_npc",
            () -> EntityType.Builder.of(EntityReimuNPC::new, MobCategory.CREATURE).sized(0.5F, 1.2F)
                    .clientTrackingRange(8).build(LibMod.MOD_ID + ":reimu_npc"));

    private JTGEntities() {
    }

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        modBus.addListener(JTGEntities::createAttributes);
        modBus.addListener(JTGEntities::registerSpawnPlacements);
    }

    private static void createAttributes(EntityAttributeCreationEvent event) {
        event.put(FAIRY.get(), EntityFairy.createAttributes().build());
        event.put(TENGU_CROW.get(), EntityTenguCrow.createAttributes().build());
        event.put(HELL_RAVEN.get(), EntityHellRaven.createAttributes().build());
        event.put(PHANTOM.get(), EntityPhantom.createAttributes().build());
        event.put(RUMIA_EASY.get(), EntityRumiaEasy.createAttributes().build());
        event.put(REIMU_NPC.get(), EntityReimuNPC.createAttributes().build());
    }

    private static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(FAIRY.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> onBlock(level, pos, JTGEntities::isSoil)
                        && EntityFairy.isBrightEnough(level, pos) && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(TENGU_CROW.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> onBlock(level, pos, state -> isRock(state)
                        || state.is(Blocks.GRASS_BLOCK) && state.getValue(SnowyDirtBlock.SNOWY))
                        && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(HELL_RAVEN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> onBlock(level, pos, JTGEntities::isRock)
                        && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(PHANTOM.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> onBlock(level, pos, state -> isDirt(state) || isRock(state))
                        && Monster.checkMonsterSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        // Rumia doesn't come at the peaceful danmaku level, where she couldn't fight
        event.register(RUMIA_EASY.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> onBlock(level, pos, JTGEntities::isSoil)
                        && KekkaiConfig.COMMON.danmakuLevel.get() != KekkaiConfig.DanmakuLevel.PEACEFUL
                        && Monster.checkMonsterSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(REIMU_NPC.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private static boolean onBlock(ServerLevelAccessor level, BlockPos pos,
                                   Predicate<BlockState> test) {
        return test.test(level.getBlockState(pos.below()));
    }

    /** 1.12.2's grass and ground materials. */
    private static boolean isDirt(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(Blocks.FARMLAND) || state.is(Blocks.CLAY);
    }

    /** Grass, ground and sand. */
    private static boolean isSoil(BlockState state) {
        return isDirt(state) || state.is(BlockTags.SAND) || state.is(Tags.Blocks.GRAVEL);
    }

    /** 1.12.2's rock material. */
    private static boolean isRock(BlockState state) {
        return state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.BASE_STONE_NETHER)
                || state.is(Tags.Blocks.STONE) || state.is(Tags.Blocks.COBBLESTONE) || state.is(Tags.Blocks.SANDSTONE)
                || state.is(Tags.Blocks.ORES) || state.is(Tags.Blocks.NETHERRACK) || state.is(Tags.Blocks.END_STONES);
    }
}
