// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku;

import io.github.teamgensouspark.kekkai.danmaku.data.MovementData;
import io.github.teamgensouspark.kekkai.danmaku.data.OrientedBoundingBox;
import io.github.teamgensouspark.kekkai.danmaku.data.RotationData;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.subentity.SubEntity;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A single danmaku. Danmaku are not entities, they are ticked in bulk by the {@link DanmakuManager} of their level,
 * on both the server and the client.
 *
 * <p>Plain setters change the local state only. Both sides run the same simulation, so this is usually what you want.
 * When the server changes a danmaku in a way the client cannot predict, call {@link #markDirty()} to resend it.
 */
public final class Danmaku {
    private final int id;
    private final Level level;

    private int ticksExisted;
    private Vector3 pos;
    private Vector3 prevPos;
    private Quat orientation;
    private Quat prevOrientation;
    private Vector3 motion;
    private Vector3 direction;

    private ShotData shot;
    private MovementData movement;
    private RotationData rotation;

    private List<OrientedBoundingBox> rawBoundingBoxes;
    private AABB rawEncompassingAABB;
    @Nullable
    private List<OrientedBoundingBox> boundingBoxesCache;

    @Nullable
    private LivingEntity user;
    @Nullable
    private Entity source;

    private SubEntity subEntity;

    private boolean dead;
    private boolean dirty;
    // Counted down on the server, clients only know whether it's frozen
    private int frozenTicks;

    // Server side tracking
    final Set<ServerPlayer> trackingPlayers = new HashSet<>();
    long lastTrackedChunk = Long.MIN_VALUE;

    Danmaku(int id, Level level, Vector3 pos, Quat orientation, Vector3 motion, Vector3 direction, ShotData shot,
            MovementData movement, RotationData rotation, List<OrientedBoundingBox> rawBoundingBoxes,
            @Nullable LivingEntity user, @Nullable Entity source) {
        this.id = id;
        this.level = level;
        this.pos = pos;
        this.prevPos = pos;
        this.orientation = orientation;
        this.prevOrientation = orientation;
        this.motion = motion;
        this.direction = direction;
        this.shot = shot;
        this.movement = movement;
        this.rotation = rotation;
        setRawBoundingBoxes(rawBoundingBoxes);
        this.user = user;
        this.source = source;
        this.subEntity = shot.subEntity().instantiate();
    }

    /* ============================== Simulation ============================== */

    void tick() {
        if (dead) {
            return;
        }
        if (frozenTicks > 0) {
            if (!level.isClientSide && --frozenTicks == 0) {
                markDirty();
            }
            // Keeps the render position still
            teleport(pos);
            setOrientationNoInterpolation(orientation);
            return;
        }
        if (ticksExisted > shot.end()) {
            kill();
            return;
        }

        subEntity.tick(this);
        if (!dead) {
            shot.form().onTick(this);
        }
    }

    /**
     * Stops time for this danmaku: for the given ticks it doesn't move, hit anything or age. Renew it each tick to keep
     * it stopped, like a time stop area does. Only works on the server, clients are told when it starts and ends.
     */
    public void freeze(int ticks) {
        if (level.isClientSide || ticks <= 0) {
            return;
        }
        if (frozenTicks <= 0) {
            markDirty();
        }
        frozenTicks = Math.max(frozenTicks, ticks);
    }

    public boolean isFrozen() {
        return frozenTicks > 0;
    }

    // Used when applying a snapshot from the server
    void setFrozen(boolean frozen) {
        frozenTicks = frozen ? Integer.MAX_VALUE : 0;
    }

    /** Marks the danmaku as dead. It is removed at the end of the tick, and the server tells clients about it. */
    public void kill() {
        dead = true;
    }

    public boolean isDead() {
        return dead;
    }

    /** Resends the full state of this danmaku to clients at the end of the tick. No-op on the client. */
    public void markDirty() {
        dirty = true;
    }

    boolean consumeDirty() {
        boolean wasDirty = dirty;
        dirty = false;
        return wasDirty;
    }

    public double currentSpeed() {
        return motion.length();
    }

    /** Motion after applying speed acceleration and the speed limits of the movement data. */
    public Vector3 accelerate() {
        double speedAccel = movement.speedAcceleration();
        double upper = movement.upperSpeedLimit();
        double lower = movement.lowerSpeedLimit();
        double speed = currentSpeed();

        if (speed >= upper - 1e-9 && speedAccel >= 0) {
            return withSpeed(upper);
        } else if (speed <= lower + 1e-9 && speedAccel <= 0) {
            return withSpeed(lower);
        }

        Vector3 newMotion = motion.add(direction.multiply(speedAccel));
        double newSpeed = newMotion.length();
        if (newSpeed > upper) {
            return withSpeed(upper);
        } else if (newSpeed < lower) {
            return withSpeed(lower);
        }
        return newMotion;
    }

    public Vector3 withSpeed(double speed) {
        return direction.multiply(speed);
    }

    public Vector3 resetMotion() {
        return withSpeed(movement.speedOriginal());
    }

    public boolean isShotEndTime() {
        return shot.end() == ticksExisted;
    }

    /* ============================== Bounding boxes ============================== */

    /** Bounding boxes in world space. */
    public List<OrientedBoundingBox> boundingBoxes() {
        if (boundingBoxesCache == null) {
            List<OrientedBoundingBox> boxes = new ArrayList<>(rawBoundingBoxes.size());
            for (OrientedBoundingBox raw : rawBoundingBoxes) {
                boxes.add(raw.offset(pos, orientation));
            }
            boundingBoxesCache = boxes;
        }
        return boundingBoxesCache;
    }

    /** An axis aligned box that contains all the bounding boxes, in world space. */
    public AABB encompassingAABB() {
        return rawEncompassingAABB.move(pos.x(), pos.y(), pos.z());
    }

    public static AABB createRawBoundingBox(ShotData shot) {
        float x = shot.sizeX() / 2F;
        float y = shot.sizeY() / 2F;
        float z = shot.sizeZ() / 2F;
        return new AABB(-x, -y, -z, x, y, z);
    }

    /** A box which contains the raw boxes in any orientation. */
    public static AABB createRawEncompassingAABB(List<OrientedBoundingBox> boxes) {
        double max = 0;
        for (OrientedBoundingBox obb : boxes) {
            AABB aabb = obb.aabb().move(-obb.pos().x(), -obb.pos().y(), -obb.pos().z());
            double furthest = Math.max(
                    Math.max(Math.abs(aabb.minX), Math.abs(aabb.maxX)),
                    Math.max(Math.max(Math.abs(aabb.minY), Math.abs(aabb.maxY)),
                            Math.max(Math.abs(aabb.minZ), Math.abs(aabb.maxZ))));
            double reach = obb.pos().length() + Math.sqrt(3) * furthest;
            max = Math.max(max, reach);
        }
        return new AABB(-max, -max, -max, max, max, max);
    }

    /* ============================== Accessors ============================== */

    public int id() {
        return id;
    }

    public Level level() {
        return level;
    }

    public int ticksExisted() {
        return ticksExisted;
    }

    public void setTicksExisted(int ticksExisted) {
        this.ticksExisted = ticksExisted;
    }

    public Vector3 pos() {
        return pos;
    }

    /** Moves the danmaku. The previous position is updated so rendering interpolates from where it was. */
    public void setPos(Vector3 pos) {
        this.prevPos = this.pos;
        this.pos = pos;
        this.boundingBoxesCache = null;
    }

    /** Moves the danmaku without interpolation. */
    public void teleport(Vector3 pos) {
        this.prevPos = pos;
        this.pos = pos;
        this.boundingBoxesCache = null;
    }

    public Vector3 prevPos() {
        return prevPos;
    }

    public Quat orientation() {
        return orientation;
    }

    public void setOrientation(Quat orientation) {
        this.prevOrientation = this.orientation;
        this.orientation = orientation;
        this.boundingBoxesCache = null;
    }

    public Quat prevOrientation() {
        return prevOrientation;
    }

    /** Sets the previous orientation too, so that no rotation is interpolated. */
    public void setOrientationNoInterpolation(Quat orientation) {
        this.prevOrientation = orientation;
        this.orientation = orientation;
        this.boundingBoxesCache = null;
    }

    public Vector3 motion() {
        return motion;
    }

    public void setMotion(Vector3 motion) {
        this.motion = motion;
    }

    public Vector3 direction() {
        return direction;
    }

    public void setDirection(Vector3 direction) {
        this.direction = direction;
    }

    public ShotData shot() {
        return shot;
    }

    /** Sets the shot data, letting the form and the sub entity adjust it first. */
    public void setShot(ShotData newShot) {
        if (newShot.equals(shot)) {
            return;
        }
        ShotData formOpinion = shot.form().onShotDataChange(shot, newShot);
        ShotData used = subEntity.onShotDataChange(shot, formOpinion, newShot);
        boolean subEntityChanged = used.subEntity() != shot.subEntity();
        this.shot = used;
        if (subEntityChanged) {
            this.subEntity = used.subEntity().instantiate();
            this.subEntity.onInstantiate(this);
        }
    }

    public MovementData movement() {
        return movement;
    }

    public void setMovement(MovementData newMovement) {
        if (newMovement.equals(movement)) {
            return;
        }
        MovementData formOpinion = shot.form().onMovementDataChange(movement, newMovement);
        this.movement = subEntity.onMovementDataChange(movement, formOpinion, newMovement);
    }

    public RotationData rotation() {
        return rotation;
    }

    public void setRotation(RotationData newRotation) {
        if (newRotation.equals(rotation)) {
            return;
        }
        RotationData formOpinion = shot.form().onRotationDataChange(rotation, newRotation);
        this.rotation = subEntity.onRotationDataChange(rotation, formOpinion, newRotation);
    }

    public List<OrientedBoundingBox> rawBoundingBoxes() {
        return rawBoundingBoxes;
    }

    public void setRawBoundingBoxes(List<OrientedBoundingBox> rawBoundingBoxes) {
        this.rawBoundingBoxes = List.copyOf(rawBoundingBoxes);
        this.rawEncompassingAABB = createRawEncompassingAABB(this.rawBoundingBoxes);
        this.boundingBoxesCache = null;
    }

    @Nullable
    public LivingEntity user() {
        return user;
    }

    public void setUser(@Nullable LivingEntity user) {
        this.user = user;
    }

    @Nullable
    public Entity source() {
        return source;
    }

    public void setSource(@Nullable Entity source) {
        this.source = source;
    }

    public SubEntity subEntity() {
        return subEntity;
    }

    void setSubEntity(SubEntity subEntity) {
        this.subEntity = subEntity;
    }

    // Used when applying a snapshot from the server
    void setRawState(int ticksExisted, Vector3 pos, Vector3 prevPos, Quat orientation, Quat prevOrientation,
                     Vector3 motion, Vector3 direction, ShotData shot, MovementData movement, RotationData rotation) {
        this.ticksExisted = ticksExisted;
        this.pos = pos;
        this.prevPos = prevPos;
        this.orientation = orientation;
        this.prevOrientation = prevOrientation;
        this.motion = motion;
        this.direction = direction;
        this.movement = movement;
        this.rotation = rotation;
        if (shot.subEntity() != this.shot.subEntity()) {
            this.subEntity = shot.subEntity().instantiate();
        }
        this.shot = shot;
        this.boundingBoxesCache = null;
    }

    @Override
    public String toString() {
        return "Danmaku[id=" + id + ", pos=" + pos + ", form=" + shot.form() + ", ticks=" + ticksExisted + "]";
    }
}
