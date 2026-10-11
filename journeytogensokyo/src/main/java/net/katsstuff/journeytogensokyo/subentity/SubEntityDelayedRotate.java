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
package net.katsstuff.journeytogensokyo.subentity;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.subentity.DefaultSubEntity;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;

/**
 * Flies on for {@code delayedRotateWait} ticks, then turns by {@code delayedRotateBy} degrees of yaw and goes on at
 * {@code delayedRotateNewSpeed}. With {@code delayedRotateWrongOrder}, the turn is around the world's up axis
 * instead of the danmaku's own, which looks better for spheres. Both sides do the same, so nothing is resent.
 */
public class SubEntityDelayedRotate extends DefaultSubEntity {

    @Override
    public void tick(Danmaku danmaku) {
        int wait = (int) danmaku.shot().getSubEntityProperty("delayedRotateWait", 0);
        if (danmaku.ticksExisted() == wait) {
            double speed = danmaku.shot().getSubEntityProperty("delayedRotateNewSpeed",
                    danmaku.movement().speedOriginal());
            Quat turn = Quat.fromEuler((float) danmaku.shot().getSubEntityProperty("delayedRotateBy", 0), 0F, 0F);
            boolean wrongOrder = danmaku.shot().getSubEntityProperty("delayedRotateWrongOrder", 0) != 0;
            Quat orientation = wrongOrder ? turn.multiply(danmaku.orientation()) : danmaku.orientation().multiply(turn);
            Vector3 direction = orientation.rotate(Vector3.FORWARD);
            danmaku.setDirection(direction);
            danmaku.setMovement(danmaku.movement().setConstant(speed));
            danmaku.setMotion(direction.multiply(speed));
            danmaku.setOrientationNoInterpolation(orientation);
        }
        super.tick(danmaku);
    }
}
