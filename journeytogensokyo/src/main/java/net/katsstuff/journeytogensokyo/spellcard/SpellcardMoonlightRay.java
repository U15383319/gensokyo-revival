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

import java.util.List;

/**
 * Moon Sign "Moonlight Ray": two blue lasers start 50 degrees to each side of the target and slowly close in on it,
 * while spheres of slowly accelerating pellets burst out now and then.
 */
public class SpellcardMoonlightRay extends SpellcardEntity {
    private static final int LASER_END = 75;
    private static final float ROTATED_AWAY = 50F;

    public SpellcardMoonlightRay(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
    }

    @Override
    public void onSpellcardUpdate() {
        if (time == 1) {
            spawnLasers();
        }
        // 1.12.2 divided by 0 here at the peaceful danmaku level
        int sphereInterval = 50 / Math.max(1, danmakuLevel.getMultiplier());
        if (time % sphereInterval == 0) {
            DanmakuTemplate pellets = DanmakuTemplate.builder()
                    .setUser(getUser())
                    .setSource(cardEntity)
                    .setMovementData(0.001D, 0.2D, 0.005D * 2)
                    .setShot(LibShotData.pellet(LibColor.COLOR_SATURATED_BLUE).scaleSize(2F).setEnd(100))
                    .build();
            DanmakuCreationHelper.createSphereShot(pellets, 48, 24, 0F, 0.025D);
            JTGSounds.playShotAt(level(), posUser(), 0.2F);
        }
    }

    /** Each turns towards the target, until it is 15 degrees past it when it ends. */
    private void spawnLasers() {
        float rotateIncrement = ROTATED_AWAY / (LASER_END + 15F);
        ShotData shot = LibShotData.SHOT_LASER.setEdgeColor(LibColor.COLOR_SATURATED_BLUE).setDelay(5)
                .setEnd(LASER_END);
        Vector3 forward = directionUserToTarget().orElse(Vector3.of(getUser().getLookAngle()));
        Quat userOrientation = Quat.orientationOfVec(forward);
        Vector3 pivot = Vector3.BACKWARD.multiply(shot.sizeZ() / 2)
                .add(Vector3.UP.multiply(shot.sizeY() / 2))
                .add(Vector3.RIGHT.multiply(shot.sizeX() * 1.3));
        Quat orientation1 = userOrientation.multiply(Quat.fromEuler(ROTATED_AWAY, 0F, 0F));
        Quat orientation2 = userOrientation.multiply(Quat.fromEuler(-ROTATED_AWAY, 0F, 0F));
        danmakuManager().spawn(List.of(
                laser(shot, orientation1, rotateIncrement, pivot),
                laser(shot, orientation2, -rotateIncrement, pivot)));
    }

    private Danmaku laser(ShotData shot, Quat orientation, float rotation, Vector3 pivot) {
        Vector3 direction = orientation.rotate(Vector3.FORWARD);
        return danmakuManager().create(DanmakuTemplate.builder()
                .setUser(getUser())
                .setSource(cardEntity)
                .setMovementData(0D)
                .setShot(shot)
                .setPos(posCard().offset(direction, 8D))
                .setDirection(direction)
                .setOrientation(orientation)
                .setRotationData(orientation.rotate(Vector3.UP), rotation, 9999, pivot)
                .build());
    }
}
