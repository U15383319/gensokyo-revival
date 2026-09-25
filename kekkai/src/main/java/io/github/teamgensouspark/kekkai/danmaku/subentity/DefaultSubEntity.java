// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.subentity;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.data.RotationData;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;

/**
 * Standard danmaku behavior: wait for the delay, then move according to the movement and rotation data, and hit
 * things.
 */
public class DefaultSubEntity extends SubEntityBase {

    @Override
    public void tick(Danmaku danmaku) {
        ShotData shot = danmaku.shot();
        int delay = shot.delay();

        if (delay > 0) {
            if (delay == 1 && shot.end() == 1) {
                danmaku.kill();
                return;
            }
            if (delay == 1) {
                danmaku.setMotion(danmaku.resetMotion());
            }
            danmaku.setShot(shot.setDelay(delay - 1));
            // Keeps the render position still while waiting
            danmaku.teleport(danmaku.pos());
            return;
        }

        RotationData rotation = danmaku.rotation();
        boolean shouldRotate = rotation.enabled() && danmaku.ticksExisted() < rotation.endTime();

        Vector3 newDirection = shouldRotate ? rotate(danmaku) : danmaku.direction();
        Quat newOrientation = shouldRotate
                ? rotation.rotationQuat().multiply(danmaku.orientation())
                : danmaku.orientation();

        Vector3 newMotion = updateMotionWithGravity(danmaku, danmaku.accelerate());
        Vector3 newPos;
        if (shouldRotate && !rotation.pivot().equals(Vector3.ZERO)) {
            Vector3 posWithNewMotion = danmaku.pos().add(newMotion);
            Vector3 dir = newOrientation.rotate(rotation.pivot().negate());
            Vector3 globalPivot = posWithNewMotion.subtract(dir);
            newPos = rotation.rotationQuat().rotate(dir).add(globalPivot);
        } else {
            newPos = danmaku.pos().add(newMotion);
        }

        danmaku.setMotion(newMotion);
        danmaku.setDirection(newDirection);
        if (shouldRotate) {
            danmaku.setOrientation(newOrientation);
        } else {
            danmaku.setOrientationNoInterpolation(danmaku.orientation());
        }
        danmaku.setPos(newPos);
        danmaku.setTicksExisted(danmaku.ticksExisted() + 1);

        hitCheck(danmaku);
    }
}
