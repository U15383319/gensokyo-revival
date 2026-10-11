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

import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.spellcard.SpellcardEntity;
import net.katsstuff.journeytogensokyo.helper.JTGSounds;
import net.katsstuff.journeytogensokyo.subentity.JTGSubEntities;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Boundary "Curse of Dreams and Reality": twice, two blue bubbles fly 45 degrees out to each side. Where one stops,
 * spheres of rice danmaku burst out and home in on the target; where the other stops, a cube of green scale spheres
 * bursts out. The sides swap the second time.
 */
public class SpellcardCurseDreamsReality extends SpellcardEntity {
    private static final Quat ROT_45 = Quat.fromAxisAngle(Vector3.UP, 45F);
    private static final Quat ROT_M45 = Quat.fromAxisAngle(Vector3.UP, -45F);
    private static final int BIG_END = 15;
    private static final double BIG_SPEED = 0.35D;

    private Vector3 homingEnd = Vector3.ZERO;
    private Vector3 crossEnd = Vector3.ZERO;
    private int bigEndAt = 999;

    public SpellcardCurseDreamsReality(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
    }

    @Override
    public void onSpellcardUpdate() {
        if (time == 1 || time == 50) {
            Quat orientation = Quat.orientationOfVec(directionUserToTarget()
                    .orElse(Vector3.of(getUser().getLookAngle())));
            Vector3 leftDirection = orientation.multiply(ROT_45).rotate(Vector3.FORWARD);
            Vector3 rightDirection = orientation.multiply(ROT_M45).rotate(Vector3.FORWARD);
            DanmakuTemplate base = DanmakuTemplate.builder()
                    .setUser(getUser())
                    .setSource(cardEntity)
                    .setPos(posUser())
                    .setMovementData(BIG_SPEED)
                    .setShot(LibShotData.SHOT_BUBBLE.setCoreColor(LibColor.COLOR_SATURATED_BLUE).setEnd(BIG_END))
                    .build();
            JTGSounds.playShotAt(level(), posUser(), 0.2F);
            danmakuManager().spawn(List.of(
                    danmakuManager().create(base.toBuilder().setDirection(leftDirection).build()),
                    danmakuManager().create(base.toBuilder().setDirection(rightDirection).build())));
            homingEnd = posUser().offset(leftDirection, BIG_SPEED * BIG_END);
            crossEnd = posUser().offset(rightDirection, BIG_SPEED * BIG_END);
            if (time == 50) {
                Vector3 swap = homingEnd;
                homingEnd = crossEnd;
                crossEnd = swap;
            }
            bigEndAt = time + BIG_END - 1;
        }

        int multiplier = danmakuLevel.getMultiplier();
        if (time > bigEndAt && time < bigEndAt + 10 && time % 2 == 0) {
            JTGSounds.playShotAt(level(), homingEnd, 0.2F);
            DanmakuCreationHelper.createSphereShot(DanmakuTemplate.builder()
                    .setUser(getUser())
                    .setSource(cardEntity)
                    .setPos(homingEnd)
                    .setDirection(Quat.fromAxisAngle(Vector3.UP, (time - bigEndAt) * 5).rotate(Vector3.FORWARD))
                    .setMovementData(0.35D)
                    .setShot(LibShotData.SHOT_RICE
                            .setEdgeColor(LibColor.COLOR_SATURATED_CYAN)
                            .setEnd(85)
                            .setSubEntity(JTGSubEntities.DELAYED_HOMING.get())
                            .addSubEntityProperty("delayedHomingWait", 5)
                            .addSubEntityProperty("delayedHomingNewSpeed", 0.4D))
                    .build(), 3 * multiplier, (int) (1.5D * multiplier), 0F, 0.1D);
        }
        if (time == bigEndAt) {
            JTGSounds.playShotAt(level(), crossEnd, 0.2F);
            createCross(new int[]{-1, 1}, LibColor.COLOR_VANILLA_LIME);
        }
        if (time == bigEndAt + 3) {
            JTGSounds.playShotAt(level(), crossEnd, 0.2F);
            createCross(new int[]{-2, 0, 2}, LibColor.COLOR_SATURATED_GREEN);
        }
    }

    private void createCross(int[] offsets, int color) {
        int multiplier = danmakuLevel.getMultiplier();
        for (int x : offsets) {
            for (int y : offsets) {
                for (int z : offsets) {
                    DanmakuCreationHelper.createSphereShot(DanmakuTemplate.builder()
                            .setUser(getUser())
                            .setSource(cardEntity)
                            .setPos(crossEnd.add(x, y, z))
                            .setMovementData(0.2D)
                            .setShot(LibShotData.SHOT_SCALE.setEdgeColor(color).scaleSize(1.5F))
                            .build(), 3 * multiplier, (int) (1.5D * multiplier), 0F, 0.1D);
                }
            }
        }
    }
}
