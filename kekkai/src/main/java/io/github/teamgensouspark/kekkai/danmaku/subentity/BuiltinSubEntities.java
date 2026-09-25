// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.subentity;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.awt.Color;

/**
 * The sub entities that come with kekkai besides the default one.
 */
public final class BuiltinSubEntities {
    private BuiltinSubEntities() {
    }

    @Nullable
    private static Entity cause(Danmaku danmaku) {
        return danmaku.user() != null ? danmaku.user() : danmaku.source();
    }

    /**
     * Sets entities on fire for {@code damage * multiplier} seconds. The multiplier can be changed per shot with the
     * {@code fire_multiplier} sub entity property.
     */
    public static class Fire extends DefaultSubEntity {
        private final float multiplier;

        public Fire(float multiplier) {
            this.multiplier = multiplier;
        }

        @Override
        protected void impactEntity(Danmaku danmaku, Entity entity) {
            super.impactEntity(danmaku, entity);
            double realMultiplier = danmaku.shot().getSubEntityProperty("fire_multiplier", multiplier);
            entity.setSecondsOnFire((int) (danmaku.shot().damage() * realMultiplier));
        }
    }

    /**
     * Explodes when hitting something, without breaking blocks. The strength can be changed per shot with the
     * {@code explosion_strength} sub entity property.
     */
    public static class Explosion extends DefaultSubEntity {
        private final float strength;

        public Explosion(float strength) {
            this.strength = strength;
        }

        private void explode(Danmaku danmaku, Vec3 at) {
            if (!danmaku.level().isClientSide) {
                float realStrength = (float) danmaku.shot().getSubEntityProperty("explosion_strength", strength);
                danmaku.level().explode(cause(danmaku), at.x, at.y, at.z, realStrength, Level.ExplosionInteraction.NONE);
            }
        }

        @Override
        protected void impactBlock(Danmaku danmaku, AABB blockBox, BlockState state) {
            super.impactBlock(danmaku, blockBox, state);
            explode(danmaku, blockBox.getCenter());
        }

        @Override
        protected void impactEntity(Danmaku danmaku, Entity entity) {
            super.impactEntity(danmaku, entity);
            explode(danmaku, entity.position());
        }
    }

    /** Teleports the user to where the danmaku hits. */
    public static class Teleport extends DefaultSubEntity {
        private void teleport(Danmaku danmaku, Vec3 to) {
            LivingEntity user = danmaku.user();
            if (user != null && !danmaku.level().isClientSide) {
                user.setYRot((float) danmaku.orientation().yaw());
                user.setXRot((float) danmaku.orientation().pitch());
                user.teleportTo(to.x, to.y, to.z);
            }
        }

        @Override
        protected void impactBlock(Danmaku danmaku, AABB blockBox, BlockState state) {
            super.impactBlock(danmaku, blockBox, state);
            teleport(danmaku, blockBox.getCenter());
        }

        @Override
        protected void impactEntity(Danmaku danmaku, Entity entity) {
            super.impactEntity(danmaku, entity);
            teleport(danmaku, entity.position());
        }
    }

    /** Bursts into a sphere of danmaku when it hits something or reaches its end time. */
    public static class DanmakuExplosion extends DefaultSubEntity {
        private boolean exploded;

        private void createSphere(Danmaku danmaku) {
            if (danmaku.level().isClientSide || exploded) {
                return;
            }
            exploded = true;
            DanmakuTemplate template = new DanmakuTemplate(
                    danmaku.level(),
                    danmaku.user(),
                    danmaku.source(),
                    danmaku.shot().setSubEntity(KekkaiSubEntities.DEFAULT.get()),
                    danmaku.pos(),
                    danmaku.direction(),
                    Quat.IDENTITY,
                    danmaku.movement(),
                    danmaku.rotation(),
                    danmaku.rawBoundingBoxes());
            DanmakuCreationHelper.createSphereShot(template, 16, 16, 0F, 0D);
        }

        @Override
        public void tick(Danmaku danmaku) {
            super.tick(danmaku);
            if (danmaku.isShotEndTime()) {
                createSphere(danmaku);
            }
        }

        @Override
        protected void impactBlock(Danmaku danmaku, AABB blockBox, BlockState state) {
            super.impactBlock(danmaku, blockBox, state);
            createSphere(danmaku);
        }

        @Override
        protected void impactEntity(Danmaku danmaku, Entity entity) {
            super.impactEntity(danmaku, entity);
            createSphere(danmaku);
        }
    }

    /** Gets a color from the rainbow, depending on when it was created. */
    public static class Rainbow extends DefaultSubEntity {
        @Override
        public void onCreate(Danmaku danmaku) {
            float hue = (danmaku.level().getGameTime() % 50) / 50F;
            danmaku.setShot(danmaku.shot().setMainColor(Color.HSBtoRGB(hue, 1F, 1F) & 0xFFFFFF));
        }
    }

    /** Cycles through the colors of the rainbow, starting from its own color. */
    public static class ShiftingRainbow extends DefaultSubEntity {
        private float originalHue;

        @Override
        public void onCreate(Danmaku danmaku) {
            int color = danmaku.shot().mainColor();
            originalHue = Color.RGBtoHSB((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, null)[0];
        }

        @Override
        public void tick(Danmaku danmaku) {
            float hue = originalHue + (danmaku.ticksExisted() % 50) / 50F;
            danmaku.setShot(danmaku.shot().setMainColor(Color.HSBtoRGB(hue, 1F, 1F) & 0xFFFFFF));
            super.tick(danmaku);
        }

        @Override
        public void writeSyncData(FriendlyByteBuf buf) {
            buf.writeFloat(originalHue);
        }

        @Override
        public void readSyncData(FriendlyByteBuf buf) {
            originalHue = buf.readFloat();
        }
    }

    /**
     * Turns towards a target. The target is the entity whose id is in the {@code homing_target} sub entity property,
     * or else the attack target of the user if it's a mob, or else the entity that last hurt the user. Stops turning
     * within 4 blocks of the target. Turning speed in degrees per tick is the {@code homing_turn} sub entity property,
     * 360 by default (instant).
     */
    public static class Homing extends DefaultSubEntity {
        public static final String TARGET_PROPERTY = "homing_target";
        private static final int RESYNC_INTERVAL = 10;

        /** Sets which entity danmaku with this sub entity chase. */
        public static ShotData withTarget(ShotData shot, Entity target) {
            return shot.addSubEntityProperty(TARGET_PROPERTY, target.getId());
        }

        @Nullable
        public static LivingEntity findTarget(Danmaku danmaku) {
            double targetId = danmaku.shot().getSubEntityProperty(TARGET_PROPERTY, -1);
            if (targetId >= 0 && danmaku.level().getEntity((int) targetId) instanceof LivingEntity living) {
                return living;
            }
            LivingEntity user = danmaku.user();
            if (user instanceof Mob mob && mob.getTarget() != null) {
                return mob.getTarget();
            }
            return user == null ? null : user.getLastHurtByMob();
        }

        @Override
        public void tick(Danmaku danmaku) {
            // The target is only known on the server, so clients are corrected regularly
            if (!danmaku.level().isClientSide && danmaku.shot().delay() == 0) {
                LivingEntity target = findTarget(danmaku);
                if (target != null && target.isAlive()) {
                    Vector3 targetPos = Vector3.entityCenter(target);
                    if (targetPos.distanceSquared(danmaku.pos()) > 4 * 4) {
                        Vector3 wanted = Vector3.directionToPos(danmaku.pos(), targetPos);
                        double maxTurn = Math.toRadians(danmaku.shot().getSubEntityProperty("homing_turn", 360));
                        Vector3 current = danmaku.direction();
                        double angle = current.angle(wanted);
                        Vector3 newDirection = angle <= maxTurn ? wanted : current.slerp(wanted, maxTurn / angle);
                        danmaku.setDirection(newDirection.normalize());
                        danmaku.setMotion(newDirection.multiply(danmaku.currentSpeed()));
                    }
                }
                if (danmaku.ticksExisted() % RESYNC_INTERVAL == 0) {
                    danmaku.markDirty();
                }
            }
            super.tick(danmaku);
        }
    }
}
