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

import com.mojang.authlib.GameProfile;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuDamage;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.entity.FallingDataEntity;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.katsstuff.journeytogensokyo.entity.JTGEntities;
import net.katsstuff.journeytogensokyo.entity.living.EntityFairy;
import net.katsstuff.journeytogensokyo.entity.living.EntityTenguCrow;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

/** The mobs, and the DanmakuCore mob behavior kekkai took over for them. */
@GameTestHolder(LibMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class JTGEntityGameTests {

    private static final String FLOOR = "floor9x9";

    private JTGEntityGameTests() {
    }

    static ServerPlayer mockPlayer(GameTestHelper helper, Vec3 relativePos) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "jtg-test"));
        player.connection = new ServerGamePacketListenerImpl(level.getServer(), new Connection(PacketFlow.SERVERBOUND),
                player);
        Vec3 pos = helper.absoluteVec(relativePos);
        player.moveTo(pos.x, pos.y, pos.z);
        player.setGameMode(GameType.SURVIVAL);
        return player;
    }

    /** The test's own floor and the air above it, so tests next to each other don't see each other's things. */
    static AABB area(GameTestHelper helper) {
        return new AABB(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(9, 8, 9)));
    }

    private static <T extends Mob> T spawn(GameTestHelper helper, EntityType<T> type,
                                                                     Vec3 relativePos) {
        T mob = helper.spawn(type, relativePos);
        mob.setPersistenceRequired();
        return mob;
    }

    @GameTest(template = FLOOR, timeoutTicks = 100)
    public static void fairiesShootAtTheirTarget(GameTestHelper helper) {
        EntityFairy fairy = spawn(helper, JTGEntities.FAIRY.get(), new Vec3(4.5, 2, 1.5));
        Zombie zombie = spawn(helper, EntityType.ZOMBIE, new Vec3(4.5, 2, 7.5));
        zombie.setNoAi(true);
        fairy.setTarget(zombie);
        helper.succeedWhen(() -> helper.assertTrue(DanmakuManager.get(helper.getLevel())
                        .getDanmakuInAABB(area(helper), d -> d.user() == fairy).size() > 0,
                "The fairy shot nothing"));
    }

    @GameTest(template = FLOOR)
    public static void alliesDontHurtEachOther(GameTestHelper helper) {
        EntityFairy shooter = spawn(helper, JTGEntities.FAIRY.get(), new Vec3(4.5, 2, 1.5));
        EntityFairy ally = spawn(helper, JTGEntities.FAIRY.get(), new Vec3(4.5, 2, 4.5));
        Zombie zombie = spawn(helper, EntityType.ZOMBIE, new Vec3(1.5, 2, 4.5));
        shooter.setNoAi(true);
        ally.setNoAi(true);
        zombie.setNoAi(true);
        DanmakuManager manager = DanmakuManager.get(helper.getLevel());
        for (var target : List.of(ally, zombie)) {
            Vector3 from = Vector3.posOf(target).offset(Vector3.UP, 0.5).offset(Vector3.NORTH, 1.5);
            manager.spawn(List.of(manager.create(DanmakuTemplate.builder()
                    .setLevel(helper.getLevel())
                    .setUser(shooter)
                    .setShot(LibShotData.SHOT_MEDIUM.setDamage(4F))
                    .setPos(from)
                    .setDirection(Vector3.SOUTH)
                    .setMovementData(0.3D)
                    .build())));
        }
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(ally.getHealth() == ally.getMaxHealth(), "A fairy hurt another fairy");
            helper.assertTrue(zombie.getHealth() < zombie.getMaxHealth(), "The fairy's danmaku missed the zombie");
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR, timeoutTicks = 60)
    public static void shotDownFairiesExplode(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper, new Vec3(4.5, 2, 8.5));
        EntityFairy dead = spawn(helper, JTGEntities.FAIRY.get(), new Vec3(4.5, 2, 3.5));
        EntityTenguCrow nearby = spawn(helper, JTGEntities.TENGU_CROW.get(), new Vec3(6.5, 2, 3.5));
        dead.setNoAi(true);
        nearby.setNoAi(true);
        dead.hurt(DanmakuDamage.chain(player, player), 100);
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(nearby.getHealth() < nearby.getMaxHealth(), "The explosion didn't hurt the crow tengu");
            List<FallingDataEntity> drops = helper.getLevel().getEntitiesOfClass(FallingDataEntity.class,
                    area(helper));
            helper.assertTrue(drops.stream().anyMatch(d -> d.getDataType() == FallingDataEntity.DataType.POWER),
                    "The fairy dropped no power");
            drops.forEach(FallingDataEntity::discard);
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR)
    public static void fairiesCallForHelp(GameTestHelper helper) {
        EntityFairy hurt = spawn(helper, JTGEntities.FAIRY.get(), new Vec3(2.5, 2, 2.5));
        EntityFairy friend = spawn(helper, JTGEntities.FAIRY.get(), new Vec3(6.5, 2, 6.5));
        Zombie zombie = spawn(helper, EntityType.ZOMBIE, new Vec3(4.5, 2, 4.5));
        zombie.setNoAi(true);
        hurt.hurt(helper.getLevel().damageSources().mobAttack(zombie), 0.5F);
        helper.assertTrue(friend.getTarget() == zombie, "The other fairy didn't come to help");
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void onlyDanmakuHurtFully(GameTestHelper helper) {
        EntityTenguCrow crow = spawn(helper, JTGEntities.TENGU_CROW.get(), new Vec3(4.5, 2, 4.5));
        crow.hurt(helper.getLevel().damageSources().generic(), 5F);
        helper.assertTrue(Math.abs(crow.getHealth() - 4F) < 0.01F, "5 damage left " + crow.getHealth() + " of 6");
        helper.succeed();
    }

    @GameTest(template = FLOOR, timeoutTicks = 60)
    public static void hoveringMobsStayInTheAir(GameTestHelper helper) {
        EntityTenguCrow crow = spawn(helper, JTGEntities.TENGU_CROW.get(), new Vec3(4.5, 6, 4.5));
        // No goals, so nothing moves it: a vanilla mob would fall
        crow.goalSelector.removeAllGoals(goal -> true);
        crow.targetSelector.removeAllGoals(goal -> true);
        crow.setDeltaMovement(Vec3.ZERO);
        double start = crow.getY();
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(!crow.onGround() && crow.getY() > start - 2,
                    "The crow tengu fell from " + start + " to " + crow.getY());
            helper.succeed();
        });
    }
}
