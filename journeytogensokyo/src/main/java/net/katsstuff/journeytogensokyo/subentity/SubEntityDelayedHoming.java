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
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;

/**
 * Flies on for {@code delayedHomingWait} ticks, then turns once towards the target of its user (or of its
 * spellcard) and goes on at {@code delayedHomingNewSpeed}.
 */
public class SubEntityDelayedHoming extends DefaultSubEntity {

    @Override
    public void tick(Danmaku danmaku) {
        int wait = (int) danmaku.shot().getSubEntityProperty("delayedHomingWait", 0);
        if (danmaku.ticksExisted() == wait && !danmaku.level().isClientSide) {
            LivingEntity target = target(danmaku);
            if (target != null) {
                double speed = danmaku.shot().getSubEntityProperty("delayedHomingNewSpeed",
                        danmaku.movement().speedOriginal());
                Vector3 direction = Vector3.directionToEntity(danmaku.pos(), target);
                Quat orientation = Quat.orientationOfVec(direction);
                danmaku.setDirection(direction);
                danmaku.setMovement(danmaku.movement().setConstant(speed));
                danmaku.setMotion(direction.multiply(speed));
                danmaku.setOrientationNoInterpolation(orientation);
                // Only the server knows the target
                danmaku.markDirty();
            }
        }
        super.tick(danmaku);
    }

    @Nullable
    private static LivingEntity target(Danmaku danmaku) {
        if (danmaku.user() instanceof Mob mob && mob.getTarget() != null) {
            return mob.getTarget();
        }
        if (danmaku.source() instanceof EntitySpellcard card && card.getSpellcardEntity() != null) {
            return card.getSpellcardEntity().getTarget().orElse(null);
        }
        return null;
    }
}
