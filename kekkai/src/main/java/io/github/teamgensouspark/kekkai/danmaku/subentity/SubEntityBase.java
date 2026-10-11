// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.subentity;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuDamage;
import io.github.teamgensouspark.kekkai.danmaku.data.OrientedBoundingBox;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.entity.living.DanmakuAlly;
import io.github.teamgensouspark.kekkai.event.DanmakuHitEntityEvent;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Common helpers for sub entities: collision with entities and blocks, damage, gravity and rotation.
 *
 * <p>Entity hits are only checked on the server. Clients learn about them when the server kills or resends the danmaku.
 * Block hits are checked on both sides, since the result is the same.
 */
public abstract class SubEntityBase extends SubEntity {
    protected final RandomSource rand = RandomSource.create();

    /** Called when the danmaku hits a block. By default, everything except long thin shots dies. */
    protected void impactBlock(Danmaku danmaku, AABB blockBox, BlockState state) {
        ShotData shot = danmaku.shot();
        boolean isLaserLike = shot.sizeZ() > 1F && shot.sizeZ() / shot.sizeX() > 3 && shot.sizeZ() / shot.sizeY() > 3;
        if (!isLaserLike) {
            danmaku.kill();
        }
    }

    /** Called on the server when the danmaku hits an entity. */
    protected void impactEntity(Danmaku danmaku, Entity entity) {
        attackEntity(danmaku, entity);
    }

    /** Damages the entity. Small danmaku die when they hit something. */
    protected void attackEntity(Danmaku danmaku, Entity entity) {
        ShotData shot = danmaku.shot();
        float averageSize = (shot.sizeX() + shot.sizeY() + shot.sizeZ()) / 3F;
        if (averageSize < 0.7F) {
            danmaku.kill();
        }

        if (DanmakuAlly.areAllies(danmaku.user() != null ? danmaku.user() : danmaku.source(), entity)) {
            return;
        }

        DamageSource source = DanmakuDamage.source(danmaku);
        float damage = DanmakuDamage.adjustDamage(danmaku, shot.damage());

        DanmakuHitEntityEvent event = new DanmakuHitEntityEvent(danmaku, entity, source, damage);
        if (MinecraftForge.EVENT_BUS.post(event)) {
            return;
        }

        entity.hurt(source, event.getDamage());
    }

    /** Gravity accumulates with time, like in DanmakuCore. */
    protected Vector3 updateMotionWithGravity(Danmaku danmaku, Vector3 motion) {
        int ticks = danmaku.ticksExisted();
        return motion.add(danmaku.movement().gravity().multiply(ticks * ticks / 2D));
    }

    /** The direction after one tick of rotation. */
    protected Vector3 rotate(Danmaku danmaku) {
        return danmaku.direction().rotate(danmaku.rotation().rotationQuat());
    }

    /**
     * Checks for hits against entities (server only) and blocks.
     *
     * <p>Long boxes are split into segments, and only the space around each segment is searched, so lasers only
     * cost as much as their length.
     *
     * @param canHit Entities that pass are considered for collision.
     */
    protected void hitCheck(Danmaku danmaku, Predicate<Entity> canHit) {
        List<OrientedBoundingBox> segments = new ArrayList<>();
        for (OrientedBoundingBox box : danmaku.boundingBoxes()) {
            segments.addAll(box.segments());
        }

        if (!danmaku.level().isClientSide) {
            Set<Entity> potentialHits = new LinkedHashSet<>();
            for (OrientedBoundingBox segment : segments) {
                potentialHits.addAll(danmaku.level().getEntities((Entity) null, segment.worldBounds(),
                        e -> e.isPickable() && !e.noPhysics && e.isAlive() && canHit.test(e)));
            }
            for (Entity entity : potentialHits) {
                if (danmaku.isDead()) {
                    return;
                }
                AABB entityBox = entity.getBoundingBox();
                if (segments.stream().anyMatch(obb -> obb.intersects(entityBox))) {
                    impactEntity(danmaku, entity);
                }
            }
        }

        Set<AABB> blockBoxes = new LinkedHashSet<>();
        for (OrientedBoundingBox segment : segments) {
            for (VoxelShape shape : danmaku.level().getBlockCollisions(null, segment.worldBounds())) {
                for (AABB blockBox : shape.toAabbs()) {
                    if (segment.intersects(blockBox)) {
                        blockBoxes.add(blockBox);
                    }
                }
            }
        }
        List<AABB> sorted = new ArrayList<>(blockBoxes);
        Vector3 pos = danmaku.pos();
        sorted.sort(Comparator.comparingDouble(b -> Vector3.of(b.getCenter()).distanceSquared(pos)));
        for (AABB blockBox : sorted) {
            if (danmaku.isDead()) {
                return;
            }
            impactBlock(danmaku, blockBox, danmaku.level().getBlockState(BlockPos.containing(blockBox.getCenter())));
        }
    }

    /** Hits anything except the user and the source of the danmaku. */
    protected void hitCheck(Danmaku danmaku) {
        Entity user = danmaku.user();
        Entity source = danmaku.source();
        hitCheck(danmaku, e -> e != user && e != source);
    }
}
