// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku;

import io.github.teamgensouspark.kekkai.danmaku.data.MovementData;
import io.github.teamgensouspark.kekkai.danmaku.data.OrientedBoundingBox;
import io.github.teamgensouspark.kekkai.danmaku.data.RotationData;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

/**
 * Everything needed to spawn a danmaku. Create one with {@link #builder()}, and spawn it with
 * {@link DanmakuManager#spawn}.
 */
public record DanmakuTemplate(
        Level level,
        @Nullable LivingEntity user,
        @Nullable Entity source,
        ShotData shot,
        Vector3 pos,
        Vector3 direction,
        Quat orientation,
        MovementData movement,
        RotationData rotation,
        List<OrientedBoundingBox> rawBoundingBoxes
) {
    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder()
                .setLevel(level)
                .setUser(user)
                .setSource(source)
                .setShot(shot)
                .setPos(pos)
                .setDirection(direction)
                .setOrientation(orientation)
                .setMovementData(movement)
                .setRotationData(rotation)
                .setRawBoundingBoxes(rawBoundingBoxes);
    }

    /** Creates a new danmaku from this template. It still has to be spawned. */
    public Danmaku asDanmaku(int id) {
        Danmaku danmaku = new Danmaku(
                id,
                level,
                pos,
                orientation,
                direction.multiply(movement.speedOriginal()),
                direction,
                shot,
                movement,
                rotation,
                rawBoundingBoxes,
                user,
                source);
        danmaku.subEntity().onCreate(danmaku);
        danmaku.subEntity().onInstantiate(danmaku);
        return danmaku;
    }

    public static final class Builder {
        private Level level;
        @Nullable
        private LivingEntity user;
        @Nullable
        private Entity source;
        private ShotData shot;
        private Vector3 pos;
        private Vector3 direction;
        private Quat orientation;
        private MovementData movement = MovementData.constant(0.4);
        private RotationData rotation = RotationData.NONE;
        @Nullable
        private List<OrientedBoundingBox> rawBoundingBoxes;

        /**
         * Fills in missing values from the user and source, then creates the template.
         *
         * @throws IllegalArgumentException if the shot is missing, or a value could not be inferred.
         */
        public DanmakuTemplate build() {
            Objects.requireNonNull(shot, "Make sure that shot is set");

            Entity entity = source != null ? source : user;
            if (source == null) {
                source = user;
            }
            if (level == null) {
                if (entity == null) {
                    throw new IllegalArgumentException("Could not find a level, and neither source or user is set");
                }
                level = entity.level();
            }
            if (pos == null) {
                if (entity == null) {
                    throw new IllegalArgumentException("Could not find a pos, and neither source or user is set");
                }
                pos = Vector3.of(user != null ? user : entity);
            }
            if (orientation == null) {
                if (direction != null) {
                    orientation = Quat.orientationOfVec(direction);
                } else if (entity != null) {
                    orientation = Quat.orientationOf(user != null ? user : entity);
                } else {
                    throw new IllegalArgumentException(
                            "Could not find an orientation, and neither source, user or direction is set");
                }
            }
            if (direction == null) {
                if (entity == null) {
                    throw new IllegalArgumentException("Could not find a direction, and neither source or user is set");
                }
                direction = Vector3.directionEntity(user != null ? user : entity);
            }
            if (rawBoundingBoxes == null) {
                rawBoundingBoxes = List.of(
                        new OrientedBoundingBox(Danmaku.createRawBoundingBox(shot), Vector3.ZERO, Quat.IDENTITY));
            }

            return new DanmakuTemplate(level, user, source, shot, pos, direction.normalize(), orientation, movement,
                    rotation, rawBoundingBoxes);
        }

        public Builder setLevel(Level level) {
            this.level = level;
            return this;
        }

        public Builder setUser(@Nullable LivingEntity user) {
            this.user = user;
            return this;
        }

        public Builder setSource(@Nullable Entity source) {
            this.source = source;
            return this;
        }

        public Builder setShot(ShotData shot) {
            this.shot = shot;
            return this;
        }

        public Builder setPos(Vector3 pos) {
            this.pos = pos;
            return this;
        }

        public Builder setDirection(Vector3 direction) {
            this.direction = direction;
            return this;
        }

        public Builder setOrientation(Quat orientation) {
            this.orientation = orientation;
            return this;
        }

        public Builder setMovementData(MovementData movement) {
            this.movement = movement;
            return this;
        }

        public Builder setMovementData(Vector3 gravity) {
            return setMovementData(movement.setGravity(gravity));
        }

        /** Constant speed, keeping the current gravity. */
        public Builder setMovementData(double speed) {
            return setMovementData(new MovementData(speed, speed, speed, 0, movement.gravity()));
        }

        public Builder setMovementData(double speed, Vector3 gravity) {
            return setMovementData(new MovementData(speed, speed, speed, 0, gravity));
        }

        public Builder setMovementData(double speed, double speedLimit, double speedAcceleration) {
            return setMovementData(new MovementData(speed, 0, speedLimit, speedAcceleration, movement.gravity()));
        }

        public Builder setMovementData(double speed, double lowerSpeedLimit, double upperSpeedLimit,
                                       double speedAcceleration) {
            return setMovementData(
                    new MovementData(speed, lowerSpeedLimit, upperSpeedLimit, speedAcceleration, movement.gravity()));
        }

        public Builder setMovementData(double speed, double lowerSpeedLimit, double upperSpeedLimit,
                                       double speedAcceleration, Vector3 gravity) {
            return setMovementData(new MovementData(speed, lowerSpeedLimit, upperSpeedLimit, speedAcceleration, gravity));
        }

        public Builder setRotationData(RotationData rotation) {
            this.rotation = rotation;
            return this;
        }

        public Builder setRotationData(Quat rotation) {
            return setRotationData(RotationData.of(rotation));
        }

        public Builder setRotationData(Vector3 axis, float angle) {
            return setRotationData(RotationData.of(axis, angle));
        }

        public Builder setRotationData(Vector3 axis, float angle, int endTime) {
            return setRotationData(RotationData.of(axis, angle, endTime));
        }

        public Builder setRotationData(Vector3 axis, float angle, int endTime, Vector3 pivot) {
            return setRotationData(RotationData.of(axis, angle, endTime, pivot));
        }

        public Builder setRawBoundingBoxes(@Nullable List<OrientedBoundingBox> rawBoundingBoxes) {
            this.rawBoundingBoxes = rawBoundingBoxes;
            return this;
        }

        /** Resets the bounding boxes, so they will be created from the shot size. */
        public Builder clearBoundingBoxes() {
            this.rawBoundingBoxes = null;
            return this;
        }
    }
}
