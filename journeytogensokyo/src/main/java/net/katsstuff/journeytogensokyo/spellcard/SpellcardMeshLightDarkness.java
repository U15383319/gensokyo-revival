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
package net.katsstuff.journeytogensokyo.spellcard;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.spellcard.SpellcardEntity;
import net.katsstuff.journeytogensokyo.helper.JTGSounds;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Boundary "Mesh of Light and Darkness": twice, a blue and a red bubble fly out 30 degrees to each side among rings
 * of small danmaku, and leave a trail of cores and short lasers behind them that cross into a mesh. The sides swap
 * the second time.
 */
public class SpellcardMeshLightDarkness extends SpellcardEntity {
    private static final Quat ROT_30 = Quat.fromAxisAngle(Vector3.UP, 30F);
    private static final Quat ROT_M30 = Quat.fromAxisAngle(Vector3.UP, -30F);

    private int laserCounter;

    public SpellcardMeshLightDarkness(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
    }

    private Quat userOrientation() {
        return Quat.orientationOfVec(directionUserToTarget().orElse(Vector3.of(getUser().getLookAngle())));
    }

    @Override
    public void onSpellcardUpdate() {
        if (time == 1 || time == 50) {
            laserCounter = 0;
            JTGSounds.playShotAt(level(), posUser(), 0.2F);
            Quat orientation = userOrientation();
            DanmakuTemplate base = DanmakuTemplate.builder()
                    .setUser(getUser())
                    .setSource(cardEntity)
                    .setPos(posUser())
                    .setMovementData(0.55D)
                    // Each danmaku sets its own shot
                    .setShot(ShotData.defaultShot())
                    .build();
            DanmakuTemplate left = base.toBuilder().setDirection(orientation.multiply(ROT_30).rotate(Vector3.FORWARD))
                    .build();
            DanmakuTemplate right = base.toBuilder()
                    .setDirection(orientation.multiply(ROT_M30).rotate(Vector3.FORWARD)).build();
            if (time == 1) {
                releaseInitial(left, right);
            } else {
                releaseInitial(right, left);
            }
        }
        int every = switch (danmakuLevel) {
            case PEACEFUL -> 10;
            case EASY, NORMAL -> 4;
            case HARD -> 3;
            case LUNATIC, EXTRA -> 2;
            case LAST_SPELL, LAST_WORD -> 1;
        };
        if ((time > 1 && time < 20 || time > 50 && time < 70) && time % every == 0) {
            releaseLasers();
        }
    }

    /** The same danmaku in blue on the left and red on the right. */
    private static List<DanmakuTemplate> withColors(DanmakuTemplate left, DanmakuTemplate right, ShotData shot,
                                                    BiFunction<ShotData, Integer, ShotData> setColor) {
        return List.of(left.toBuilder().setShot(setColor.apply(shot, LibColor.COLOR_SATURATED_BLUE)).build(),
                right.toBuilder().setShot(setColor.apply(shot, LibColor.COLOR_SATURATED_RED)).build());
    }

    private void releaseInitial(DanmakuTemplate left, DanmakuTemplate right) {
        List<Danmaku> bubbles = new ArrayList<>();
        for (DanmakuTemplate bubble : withColors(left, right, LibShotData.SHOT_BUBBLE.setSize(1.5F),
                ShotData::setCoreColor)) {
            bubbles.add(danmakuManager().create(bubble));
        }
        danmakuManager().spawn(bubbles);
        int multiplier = danmakuLevel.getMultiplier();
        for (int i = 1; i <= 4 * multiplier; i++) {
            for (DanmakuTemplate small : withColors(left, right, LibShotData.SHOT_MEDIUM.setSize(0.5F),
                    ShotData::setEdgeColor)) {
                DanmakuCreationHelper.createRandomRingShot(small.toBuilder().setMovementData(0.03D * i).build(), 2,
                        180F / i, 0.2D);
            }
        }
        for (int i = 1; i < multiplier; i++) {
            for (DanmakuTemplate big : withColors(left, right, LibShotData.SHOT_MEDIUM.setSize(1F).setDamage(4F),
                    ShotData::setEdgeColor)) {
                DanmakuCreationHelper.createRandomRingShot(big.toBuilder()
                        .setMovementData(0.3D * i * 0.25, 0.23 * i * 0.25, 0D).build(), 2, 90F / i, 0.2D);
            }
        }
    }

    private void releaseLasers() {
        boolean first = time > 1 && time < 20;
        int timeFromStart = first ? time : time - 50;
        JTGSounds.playShotAt(level(), posUser(), 0.2F);
        Quat orientation = userOrientation();
        boolean odd = laserCounter % 2 == 1;
        laserCounter++;
        Vector3 dirIn = odd ? Vector3.LEFT : Vector3.RIGHT;
        Vector3 dirOut = odd ? Vector3.RIGHT : Vector3.LEFT;
        Quat leftOrientation = orientation.multiply(ROT_30);
        Quat rightOrientation = orientation.multiply(ROT_M30);
        Vector3 leftDirection = leftOrientation.rotate(Vector3.limitRandomDirection(dirIn, 10F));
        Vector3 rightDirection = rightOrientation.rotate(Vector3.limitRandomDirection(dirOut, 10F));
        DanmakuTemplate base = DanmakuTemplate.builder()
                .setUser(getUser())
                .setSource(cardEntity)
                .setMovementData(0D)
                .setShot(ShotData.defaultShot())
                .build();
        DanmakuTemplate left = base.toBuilder()
                .setPos(posUser().offset(leftOrientation.rotate(Vector3.FORWARD), timeFromStart))
                .setDirection(leftDirection).build();
        DanmakuTemplate right = base.toBuilder()
                .setPos(posUser().offset(rightOrientation.rotate(Vector3.FORWARD), timeFromStart))
                .setDirection(rightDirection).build();
        DanmakuTemplate leftLaser = left.toBuilder().setPos(left.pos().offset(leftDirection, -5D)).build();
        DanmakuTemplate rightLaser = right.toBuilder().setPos(right.pos().offset(rightDirection, -5D)).build();

        List<Danmaku> spawned = new ArrayList<>();
        for (DanmakuTemplate core : withColors(first ? left : right, first ? right : left,
                LibShotData.SHOT_MEDIUM.setSize(0.5F).setDamage(8F).setEnd(80), ShotData::setEdgeColor)) {
            spawned.add(danmakuManager().create(core));
        }
        for (DanmakuTemplate laser : withColors(first ? leftLaser : rightLaser, first ? rightLaser : leftLaser,
                LibShotData.SHOT_LASER.setSize(0.5F, 0.5F, 10F).setDamage(8F).setDelay(20).setEnd(60),
                ShotData::setEdgeColor)) {
            spawned.add(danmakuManager().create(laser));
        }
        danmakuManager().spawn(spawned);
    }
}
