// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.gametest;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuSnapshot;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.OrientedBoundingBox;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Server side checks of the danmaku simulation. Run with {@code gradlew :kekkai:runGameTestServer}.
 */
@GameTestHolder(Kekkai.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DanmakuGameTests {
    // The floor of the structure is at relative y = 1, so things standing on it are at y = 2
    private static final String FLOOR = "floor9x9";

    private DanmakuGameTests() {
    }

    private static Danmaku spawn(GameTestHelper helper, Vec3 relativePos, Vector3 direction, double speed,
                                 ShotData shot) {
        DanmakuTemplate template = DanmakuTemplate.builder()
                .setLevel(helper.getLevel())
                .setShot(shot)
                .setPos(Vector3.of(helper.absoluteVec(relativePos)))
                .setDirection(direction)
                .setMovementData(speed)
                .build();
        return DanmakuManager.get(helper.getLevel()).spawn(template);
    }

    private static boolean isAlive(GameTestHelper helper, Danmaku danmaku) {
        return DanmakuManager.get(helper.getLevel()).byId(danmaku.id()) != null;
    }

    @GameTest(template = FLOOR)
    public static void danmakuMovesInDirection(GameTestHelper helper) {
        Vec3 start = new Vec3(1.5, 3.5, 4.5);
        Danmaku danmaku = spawn(helper, start, Vector3.EAST, 0.25, LibShotData.SHOT_SMALL.setEnd(200));
        Vector3 startAbs = Vector3.of(helper.absoluteVec(start));

        helper.runAfterDelay(10, () -> {
            helper.assertTrue(isAlive(helper, danmaku), "Danmaku died early");
            double movedX = danmaku.pos().x() - startAbs.x();
            helper.assertTrue(movedX > 0.25 * 8 && movedX < 0.25 * 12, "Danmaku moved " + movedX + " blocks");
            helper.assertTrue(Math.abs(danmaku.pos().y() - startAbs.y()) < 1e-6, "Danmaku moved vertically");
            helper.assertTrue(Math.abs(danmaku.pos().z() - startAbs.z()) < 1e-6, "Danmaku moved sideways");
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR)
    public static void danmakuDiesAtEndTime(GameTestHelper helper) {
        Danmaku danmaku = spawn(helper, new Vec3(4.5, 3.5, 4.5), Vector3.UP, 0, LibShotData.SHOT_SMALL.setEnd(5));
        helper.runAfterDelay(3, () -> helper.assertTrue(isAlive(helper, danmaku), "Danmaku died before end time"));
        helper.succeedWhen(() -> helper.assertFalse(isAlive(helper, danmaku), "Danmaku still alive"));
    }

    @GameTest(template = FLOOR)
    public static void danmakuDelayKeepsItStill(GameTestHelper helper) {
        Vec3 start = new Vec3(1.5, 3.5, 4.5);
        Danmaku danmaku = spawn(helper, start, Vector3.EAST, 0.25, LibShotData.SHOT_SMALL.setDelay(10).setEnd(200));
        Vector3 startAbs = Vector3.of(helper.absoluteVec(start));

        helper.runAfterDelay(5, () -> helper.assertTrue(danmaku.pos().equals(startAbs), "Danmaku moved while delayed"));
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(danmaku.pos().x() > startAbs.x() + 1, "Danmaku didn't start moving after delay");
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR)
    public static void danmakuDamagesEntities(GameTestHelper helper) {
        Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(6.5, 2, 4.5));
        Danmaku danmaku = spawn(helper, new Vec3(1.5, 2.5, 4.5), Vector3.EAST, 0.3,
                LibShotData.SHOT_SMALL.setDamage(3).setEnd(100));
        double pigX = helper.absoluteVec(new Vec3(6.5, 2, 4.5)).x;

        helper.succeedWhen(() -> {
            helper.assertTrue(Math.abs(pig.getHealth() - (pig.getMaxHealth() - 3)) < 1e-4,
                    "Pig has " + pig.getHealth() + " health, expected 3 damage");
            helper.assertFalse(isAlive(helper, danmaku), "Small danmaku should die when hitting");
            helper.assertTrue(Math.abs(danmaku.pos().x() - pigX) < 1, "Danmaku died away from the pig");
        });
    }

    @GameTest(template = FLOOR)
    public static void danmakuStopsAtBlocks(GameTestHelper helper) {
        BlockPos wall = new BlockPos(6, 3, 4);
        helper.setBlock(wall, Blocks.STONE);
        Danmaku danmaku = spawn(helper, new Vec3(1.5, 3.5, 4.5), Vector3.EAST, 0.3, LibShotData.SHOT_SMALL.setEnd(200));
        double wallX = helper.absolutePos(wall).getX();

        helper.succeedWhen(() -> {
            helper.assertFalse(isAlive(helper, danmaku), "Danmaku didn't hit the wall");
            helper.assertTrue(danmaku.pos().x() < wallX + 1, "Danmaku went through the wall");
        });
    }

    /** Frozen danmaku neither move nor age, and carry on where they were once the freeze ends. */
    @GameTest(template = FLOOR)
    public static void frozenDanmakuStandStill(GameTestHelper helper) {
        Danmaku danmaku = spawn(helper, new Vec3(1.5, 3.5, 4.5), Vector3.EAST, 0.25, LibShotData.SHOT_SMALL.setEnd(200));
        Vector3[] frozenAt = new Vector3[1];
        int[] frozenAge = new int[1];
        helper.runAfterDelay(2, () -> {
            danmaku.freeze(10);
            helper.assertTrue(danmaku.isFrozen(), "Not frozen");
            frozenAt[0] = danmaku.pos();
            frozenAge[0] = danmaku.ticksExisted();
        });
        helper.runAfterDelay(8, () -> {
            helper.assertTrue(danmaku.pos().equals(frozenAt[0]), "Moved while frozen");
            helper.assertTrue(danmaku.ticksExisted() == frozenAge[0], "Aged while frozen");
            helper.assertTrue(danmaku.pos().equals(danmaku.prevPos()), "Render position moves while frozen");
        });
        helper.runAfterDelay(18, () -> {
            helper.assertFalse(danmaku.isFrozen(), "Still frozen");
            helper.assertTrue(danmaku.pos().x() > frozenAt[0].x(), "Did not move on after the freeze");
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR)
    public static void snapshotRoundTrips(GameTestHelper helper) {
        ShotData shot = LibShotData.SHOT_TALISMAN.setEdgeColor(0x123456).addRenderProperty("coreSize", 2F)
                .addSubEntityProperty("foo", 3.5);
        Danmaku danmaku = spawn(helper, new Vec3(4.5, 3.5, 4.5), Vector3.NORTH, 0.1, shot);

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        DanmakuSnapshot snapshot = DanmakuSnapshot.of(danmaku);
        snapshot.write(buf);
        DanmakuSnapshot read = DanmakuSnapshot.read(buf);

        helper.assertTrue(buf.readableBytes() == 0, "Snapshot left " + buf.readableBytes() + " bytes unread");
        helper.assertTrue(read.shot().equals(shot), "Shot data changed: " + read.shot());
        helper.assertTrue(read.pos().equals(snapshot.pos()), "Position changed");
        helper.assertTrue(read.orientation().equals(snapshot.orientation()), "Orientation changed");
        helper.assertTrue(read.movement().equals(snapshot.movement()), "Movement changed");
        helper.assertTrue(read.rawBoundingBoxes().equals(snapshot.rawBoundingBoxes()), "Bounding boxes changed");
        helper.assertFalse(read.frozen(), "Became frozen");
        danmaku.freeze(5);
        FriendlyByteBuf frozenBuf = new FriendlyByteBuf(Unpooled.buffer());
        DanmakuSnapshot.of(danmaku).write(frozenBuf);
        helper.assertTrue(DanmakuSnapshot.read(frozenBuf).frozen(), "Frozen state lost");
        helper.assertTrue(ShotData.fromNbt(shot.toNbt()).equals(shot), "Shot data NBT round trip failed");
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void longBoxesAreSearchedInSegments(GameTestHelper helper) {
        ShotData laser = LibShotData.SHOT_LASER.setDelay(0).setSize(0.5F, 0.5F, 200F).setEnd(20);
        Danmaku danmaku = spawn(helper, new Vec3(4.5, 5, 4.5), new Vector3(1, 1, 1).normalize(), 0, laser);
        double segmentVolume = 0;
        int segments = 0;
        for (OrientedBoundingBox box : danmaku.boundingBoxes()) {
            for (OrientedBoundingBox segment : box.segments()) {
                AABB bounds = segment.worldBounds();
                segmentVolume += bounds.getXsize() * bounds.getYsize() * bounds.getZsize();
                segments++;
            }
        }
        AABB whole = danmaku.encompassingAABB();
        double wholeVolume = whole.getXsize() * whole.getYsize() * whole.getZsize();
        helper.assertTrue(segments == 200, "Split into " + segments + " segments");
        helper.assertTrue(segmentVolume < 10_000, "Segments cover " + segmentVolume + " blocks");
        helper.assertTrue(segmentVolume * 1000 < wholeVolume, "Segments are not much smaller than the whole box");
        helper.succeed();
    }
}
