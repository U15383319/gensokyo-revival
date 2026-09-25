// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.phase;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.MovementData;
import io.github.teamgensouspark.kekkai.danmaku.data.RotationData;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.shape.Shape;
import io.github.teamgensouspark.kekkai.danmaku.shape.Shapes;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/**
 * Fires a shape at the mob's target every 5 ticks. The kind of shape is decided by the {@link Kind}, which uses
 * {@link #angle} as the wide angle of fans or the opening of rings.
 */
public class ShapePhase extends Phase {
    public enum Kind {
        CIRCLE {
            @Override
            Shape shape(DanmakuTemplate template, ShapePhase phase) {
                return Shapes.circle(template, phase.amount, phase.baseAngle, phase.distance);
            }
        },
        WIDE {
            @Override
            Shape shape(DanmakuTemplate template, ShapePhase phase) {
                return Shapes.wide(template, phase.amount, phase.angle, phase.baseAngle, phase.distance);
            }
        },
        RING {
            @Override
            Shape shape(DanmakuTemplate template, ShapePhase phase) {
                return Shapes.ring(template, phase.amount, phase.angle, phase.baseAngle, phase.distance);
            }
        };

        abstract Shape shape(DanmakuTemplate template, ShapePhase phase);
    }

    public static class Type extends PhaseType {
        private final Kind kind;
        private final float defaultAngle;

        public Type(Kind kind, float defaultAngle) {
            this.kind = kind;
            this.defaultAngle = defaultAngle;
        }

        @Override
        public ShapePhase instantiate(PhaseManager manager) {
            return instantiate(manager, 8, defaultAngle, 0F, 0.5D, ShotData.defaultShot(),
                    MovementData.constant(0.4D), RotationData.NONE);
        }

        public ShapePhase instantiate(PhaseManager manager, int amount, float angle, float baseAngle,
                                      double distance, ShotData shot, MovementData movement,
                                      RotationData rotation) {
            return new ShapePhase(this, manager, amount, angle, baseAngle, distance, shot, movement, rotation);
        }
    }

    private final Type type;
    protected int amount;
    protected float angle;
    protected float baseAngle;
    protected double distance;
    protected ShotData shot;
    protected MovementData movement;
    protected RotationData rotation;

    public ShapePhase(Type type, PhaseManager manager, int amount, float angle, float baseAngle, double distance,
                      ShotData shot, MovementData movement, RotationData rotation) {
        super(manager);
        this.type = type;
        this.amount = amount;
        this.angle = angle;
        this.baseAngle = baseAngle;
        this.distance = distance;
        this.shot = shot;
        this.movement = movement;
        this.rotation = rotation;
    }

    @Override
    public PhaseType phaseType() {
        return type;
    }

    @Override
    public void init() {
        super.init();
        interval = 5;
    }

    @Override
    public void serverUpdate() {
        super.serverUpdate();
        if (!isCounterStart() || !canAttack()) {
            return;
        }
        LivingEntity target = entity().getTarget();
        Vector3 pos = Vector3.of(entity());
        Vector3 forward = Vector3.directionToEntity(pos, target);
        DanmakuTemplate template = DanmakuTemplate.builder()
                .setUser(entity())
                .setShot(shot)
                .setMovementData(movement)
                .setRotationData(rotation)
                .setDirection(forward)
                .build();
        List<Danmaku> created = type.kind.shape(template, this)
                .draw(pos, Quat.lookRotation(forward, Vector3.UP), 0).spawnedDanmaku();
        DanmakuManager.get(entity().level()).spawn(created);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = super.serializeNBT();
        tag.putInt("amount", amount);
        tag.putFloat("angle", angle);
        tag.putFloat("baseAngle", baseAngle);
        tag.putDouble("distance", distance);
        tag.put("shotData", shot.toNbt());
        tag.put("movementData", movement.toNbt());
        tag.put("rotationData", rotation.toNbt());
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        super.deserializeNBT(tag);
        amount = tag.getInt("amount");
        angle = tag.getFloat("angle");
        baseAngle = tag.getFloat("baseAngle");
        distance = tag.getDouble("distance");
        shot = ShotData.fromNbt(tag.getCompound("shotData"));
        movement = MovementData.fromNbt(tag.getCompound("movementData"));
        rotation = RotationData.fromNbt(tag.getCompound("rotationData"));
    }
}
