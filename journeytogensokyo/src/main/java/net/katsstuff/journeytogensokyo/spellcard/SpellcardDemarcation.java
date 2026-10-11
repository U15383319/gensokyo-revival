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

import io.github.teamgensouspark.kekkai.KekkaiConfig;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.MovementData;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.shape.ShapeHandler;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.spellcard.SpellcardEntity;
import net.katsstuff.journeytogensokyo.helper.JTGSounds;
import net.katsstuff.journeytogensokyo.shape.ShapeWideSlow;
import net.katsstuff.journeytogensokyo.subentity.JTGSubEntities;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Darkness Sign "Demarcation": three pairs of crystal spheres, blue, green then red, that slow down and then turn
 * sharply left and right into a criss-cross, followed by slow fans of circles that home in on the target.
 */
public class SpellcardDemarcation extends SpellcardEntity {

    public SpellcardDemarcation(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
    }

    @Override
    public void onSpellcardUpdate() {
        danmakuLevel = KekkaiConfig.DanmakuLevel.NORMAL;
        switch (time) {
            case 1 -> spawnCrissCross(LibColor.COLOR_SATURATED_BLUE, 0F);
            case 20 -> spawnCrissCross(LibColor.COLOR_SATURATED_GREEN, 5F);
            case 40 -> spawnCrissCross(LibColor.COLOR_SATURATED_RED, 10F);
            case 50, 70 -> spawnSlowHoming(false);
            case 60, 80 -> spawnSlowHoming(true);
            default -> {
            }
        }
    }

    private void spawnCrissCross(int color, float baseAnglePlus) {
        JTGSounds.playShotAt(level(), posUser(), 0.2F);
        // Turning around the world's up axis looks better, since these are spheres
        ShotData shot = LibShotData.SHOT_CRYSTAL1
                .setEdgeColor(color)
                .setSubEntity(JTGSubEntities.DELAYED_ROTATE.get())
                .addSubEntityProperty("delayedRotateWait", 20)
                .addSubEntityProperty("delayedRotateWrongOrder", 1)
                .setEnd(120);
        DanmakuTemplate template = DanmakuTemplate.builder()
                .setUser(getUser())
                .setSource(cardEntity)
                .setShot(shot)
                .setMovementData(0.2D, 5D, -0.02D)
                .build();
        int amount = danmakuLevel.getMultiplier() * 8;
        makeSphere(template, amount, 110D, baseAnglePlus, 1D, 1.1D);
        makeSphere(template, amount, -110D, 2.5F + baseAnglePlus, 1D, 1.1D);
        makeSphere(template, amount, 110D, baseAnglePlus, 1.5D, 1D);
        makeSphere(template, amount, -110D, 2.5F + baseAnglePlus, 1.5D, 1D);
    }

    private static void makeSphere(DanmakuTemplate template, int amount, double rotateBy, float baseAngle,
                                   double speedBefore, double speedAfter) {
        MovementData movement = template.movement();
        DanmakuCreationHelper.createSphereShot(template.toBuilder()
                .setShot(template.shot()
                        .addSubEntityProperty("delayedRotateBy", rotateBy)
                        .addSubEntityProperty("delayedRotateNewSpeed", 0.25D * speedAfter))
                .setMovementData(new MovementData(movement.speedOriginal() * speedBefore, movement.lowerSpeedLimit(),
                        movement.upperSpeedLimit(), movement.speedAcceleration(), movement.gravity()))
                .build(), amount, amount / 2, baseAngle, 0.5D);
    }

    private void spawnSlowHoming(boolean reverse) {
        int waves = (danmakuLevel.getMultiplier() + 1) / 2;
        int height = danmakuLevel.getMultiplier() + 1;
        Vector3 look = directionUserToTarget().orElse(Vector3.of(getUser().getLookAngle()));
        for (int i = 1; i <= waves; i++) {
            for (int j = -height / 2; j <= height / 2; j++) {
                DanmakuTemplate template = DanmakuTemplate.builder()
                        .setUser(getUser())
                        .setSource(cardEntity)
                        .setDirection(look.rotate(Quat.fromEuler(5 * j, 0F, 0F)))
                        .setShot(LibShotData.SHOT_CIRCLE
                                .setEdgeColor(LibColor.COLOR_SATURATED_BLUE)
                                .setSubEntity(JTGSubEntities.DELAYED_HOMING.get())
                                .addSubEntityProperty("delayedHomingWait", 20)
                                .addSubEntityProperty("delayedHomingNewSpeed", 0.4D))
                        .setMovementData(0.2D + 0.025D * i, 10D, -0.025D)
                        .setOrientation(Quat.IDENTITY)
                        .build();
                ShapeHandler.createShape(new ShapeWideSlow(template, 8, 45F, 0F, i * 0.5D, 4, reverse), getUser());
            }
        }
    }
}
