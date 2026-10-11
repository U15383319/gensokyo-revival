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
package net.katsstuff.journeytogensokyo.shape;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.shape.Shape;
import io.github.teamgensouspark.kekkai.danmaku.shape.ShapeResult;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.katsstuff.journeytogensokyo.helper.JTGSounds;

import java.util.ArrayList;
import java.util.List;

/**
 * A wide shot drawn over {@code time} ticks instead of at once, sweeping from one side to the other, the other way
 * round with {@code reverseDirection}. It plays a quiet shot sound each tick.
 */
public class ShapeWideSlow implements Shape {
    private final DanmakuTemplate template;
    private final int time;
    private final double distance;
    private final double amountPerTick;
    private final double lastTickExtraAmount;
    private final double stepSize;
    private double partialAccumulator;
    private double rotateAngle;

    public ShapeWideSlow(DanmakuTemplate template, int amount, float wideAngle, float baseAngle, double distance,
                         int time, boolean reverseDirection) {
        this.template = template;
        this.time = time;
        this.distance = distance;
        this.amountPerTick = (double) amount / time;
        this.lastTickExtraAmount = (double) amount % time;
        double step = wideAngle / (amount - 1D);
        this.stepSize = reverseDirection ? -step : step;
        double half = wideAngle / 2D;
        this.rotateAngle = reverseDirection ? half + baseAngle : -half - baseAngle;
    }

    @Override
    public ShapeResult draw(Vector3 pos, Quat orientation, int tick) {
        if (template.level().isClientSide) {
            return ShapeResult.done(List.of());
        }
        JTGSounds.playShotAt(template.level(), template.pos(), 0.05F);
        boolean lastTick = tick + 1 >= time;
        double toSpawnDouble = lastTick ? amountPerTick + lastTickExtraAmount : amountPerTick;
        partialAccumulator += toSpawnDouble - (int) toSpawnDouble;
        int toSpawn = (int) toSpawnDouble + (int) partialAccumulator;
        partialAccumulator -= (int) partialAccumulator;

        DanmakuManager manager = DanmakuManager.get(template.level());
        DanmakuTemplate.Builder builder = template.toBuilder();
        List<Danmaku> spawned = new ArrayList<>(toSpawn);
        for (int i = 0; i < toSpawn; i++) {
            Quat rotate = orientation.multiply(template.orientation())
                    .multiply(Quat.fromAxisAngle(Vector3.UP, rotateAngle));
            Vector3 direction = rotate.rotate(Vector3.FORWARD);
            builder.setDirection(direction).setPos(pos.offset(direction, distance)).setOrientation(rotate);
            spawned.add(manager.create(builder.build()));
            rotateAngle += stepSize;
        }
        return lastTick ? ShapeResult.done(spawned) : ShapeResult.notDone(spawned);
    }
}
