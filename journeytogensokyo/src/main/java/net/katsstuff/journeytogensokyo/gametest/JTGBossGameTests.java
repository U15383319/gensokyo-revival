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
package net.katsstuff.journeytogensokyo.gametest;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuDamage;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.entity.FallingDataEntity;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.katsstuff.journeytogensokyo.JourneyToGensokyo;
import net.katsstuff.journeytogensokyo.entity.JTGEntities;
import net.katsstuff.journeytogensokyo.entity.living.boss.EntityRumiaEasy;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.katsstuff.journeytogensokyo.spellcard.JTGSpellcards;
import net.katsstuff.journeytogensokyo.subentity.JTGSubEntities;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Rumia, the spellcards and the danmaku behaviors they use. */
@GameTestHolder(LibMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class JTGBossGameTests {

    private static final String FLOOR = "floor9x9";

    private JTGBossGameTests() {
    }

    /** Every spellcard, declared by a zombie at a pig, fires danmaku and ends on time. */
    @GameTestGenerator
    public static Collection<TestFunction> spellcardsFire() {
        List<TestFunction> tests = new ArrayList<>();
        for (RegistryObject<Spellcard> entry : List.of(JTGSpellcards.MOONLIGHT_RAY, JTGSpellcards.NIGHT_BIRD,
                JTGSpellcards.DEMARCATION, JTGSpellcards.MESH_LIGHT_DARKNESS, JTGSpellcards.CURSE_DREAMS_REALITY)) {
            String name = entry.getId().getPath();
            tests.add(new TestFunction("spellcard_" + name, "spellcardfires." + name, LibMod.MOD_ID + ":" + FLOOR,
                    300, 0, true, helper -> spellcardFires(helper, entry.get())));
        }
        return tests;
    }

    private static void spellcardFires(GameTestHelper helper, Spellcard spellcard) {
        Zombie user = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(4.5, 2, 1.5));
        Pig target = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4.5, 2, 7.5));
        user.setInvulnerable(true);
        target.setInvulnerable(true);
        EntitySpellcard card = TouhouHelper.declareSpellcard(user, target, spellcard, false, false)
                .orElseThrow(() -> new IllegalStateException("Spellcard was not declared"));
        List<Danmaku> seen = new ArrayList<>();
        helper.onEachTick(() -> DanmakuManager.get(helper.getLevel()).all().stream()
                .filter(d -> d.user() == user && !seen.contains(d)).forEach(seen::add));
        helper.runAfterDelay(spellcard.endTime() + 5, () -> {
            helper.assertFalse(seen.isEmpty(), spellcard + " never fired");
            helper.assertTrue(card.isRemoved(), spellcard + " did not end");
            JourneyToGensokyo.LOGGER.info("Test: {} fired {} danmaku", spellcard.getRegistryName(), seen.size());
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR)
    public static void rumiaFightsOnePhasePerHealthBar(GameTestHelper helper) {
        ServerPlayer player = JTGEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 8.5));
        EntityRumiaEasy rumia = helper.spawn(JTGEntities.RUMIA_EASY.get(), new Vec3(4.5, 2, 2.5));
        rumia.setNoAi(true);
        int phases = rumia.getPhaseManager().getPhaseList().size();
        // Normal danmaku level: two warm-ups, Night Bird, a warm-up and Demarcation
        helper.assertTrue(phases == 5, "Rumia has " + phases + " phases");
        helper.assertTrue(rumia.remainingSpellcards() == 2, "Rumia has " + rumia.remainingSpellcards() + " spellcards");
        for (int phase = 1; phase < phases; phase++) {
            rumia.invulnerableTime = 0;
            rumia.hurt(DanmakuDamage.chain(player, player), 1000);
            helper.assertTrue(rumia.isAlive() && rumia.getHealth() == rumia.getMaxHealth(),
                    "Rumia didn't move on to her next health bar");
            helper.assertTrue(rumia.getPhaseManager().currentPhaseIndex() == phase,
                    "Rumia is in phase " + rumia.getPhaseManager().currentPhaseIndex());
        }
        List<FallingDataEntity> drops = helper.getLevel().getEntitiesOfClass(FallingDataEntity.class,
                new AABB(rumia.blockPosition()).inflate(16));
        helper.assertTrue(drops.stream().filter(d -> d.getDataType() == FallingDataEntity.DataType.POWER).count()
                >= 4 * 3, "Not enough power from four health bars");
        drops.forEach(FallingDataEntity::discard);
        rumia.invulnerableTime = 0;
        rumia.hurt(DanmakuDamage.chain(player, player), 1000);
        helper.assertTrue(rumia.isDeadOrDying(), "Rumia survived her last health bar");
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void delayedHomingTurnsToTheTarget(GameTestHelper helper) {
        Zombie user = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(1.5, 2, 1.5));
        Pig target = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(7.5, 2, 7.5));
        user.setTarget(target);
        DanmakuManager manager = DanmakuManager.get(helper.getLevel());
        Danmaku danmaku = manager.create(DanmakuTemplate.builder()
                .setLevel(helper.getLevel())
                .setUser(user)
                .setPos(Vector3.of(helper.absoluteVec(new Vec3(4.5, 3, 4.5))))
                .setDirection(Vector3.UP)
                .setMovementData(0.05D)
                .setShot(LibShotData.SHOT_SMALL.setSubEntity(JTGSubEntities.DELAYED_HOMING.get())
                        .addSubEntityProperty("delayedHomingWait", 5)
                        .addSubEntityProperty("delayedHomingNewSpeed", 0.1D))
                .build());
        manager.spawn(List.of(danmaku));
        helper.runAfterDelay(8, () -> {
            Vector3 wanted = Vector3.directionToEntity(danmaku.pos(), target);
            helper.assertTrue(danmaku.direction().dot(wanted) > 0.9, "The danmaku didn't turn to the pig");
            danmaku.kill();
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR)
    public static void delayedRotateTurns(GameTestHelper helper) {
        DanmakuManager manager = DanmakuManager.get(helper.getLevel());
        Danmaku danmaku = manager.create(DanmakuTemplate.builder()
                .setLevel(helper.getLevel())
                .setPos(Vector3.of(helper.absoluteVec(new Vec3(4.5, 3, 4.5))))
                .setDirection(Vector3.FORWARD)
                .setMovementData(0.01D)
                .setShot(LibShotData.SHOT_SMALL.setSubEntity(JTGSubEntities.DELAYED_ROTATE.get())
                        .addSubEntityProperty("delayedRotateWait", 3)
                        .addSubEntityProperty("delayedRotateBy", 90)
                        .addSubEntityProperty("delayedRotateNewSpeed", 0.02D))
                .build());
        manager.spawn(List.of(danmaku));
        helper.runAfterDelay(6, () -> {
            helper.assertTrue(Math.abs(danmaku.direction().dot(Vector3.FORWARD)) < 0.05,
                    "The danmaku didn't turn by 90 degrees: " + danmaku.direction());
            helper.assertTrue(Math.abs(danmaku.movement().speedOriginal() - 0.02D) < 1E-6, "The speed didn't change");
            danmaku.kill();
            helper.succeed();
        });
    }
}
