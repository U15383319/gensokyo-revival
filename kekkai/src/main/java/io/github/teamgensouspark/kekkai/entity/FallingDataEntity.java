// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.danmaku.data.NetworkCodecs;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Touhou style items (score, power, lives, bombs) that fly out and are picked up by touching them. If they have a
 * target, they fly towards it.
 */
public class FallingDataEntity extends Entity {
    private static final EntityDataAccessor<Byte> DATA_TYPE =
            SynchedEntityData.defineId(FallingDataEntity.class, EntityDataSerializers.BYTE);
    private static final int MAX_AGE = 20 * 60;

    public enum DataType {
        SCORE_GREEN("score_green"),
        SCORE_BLUE("point_blue"),
        POWER("power_small"),
        BIG_POWER("power_big"),
        LIFE("life"),
        BOMB("bomb");

        private final ResourceLocation texture;

        DataType(String texture) {
            this.texture = Kekkai.id("textures/entity/falling/" + texture + ".png");
        }

        public ResourceLocation texture() {
            return texture;
        }

        static DataType byId(int id) {
            DataType[] values = values();
            return id >= 0 && id < values.length ? values[id] : SCORE_GREEN;
        }
    }

    private Vector3 direction = Vector3.DOWN;
    @Nullable
    private UUID targetId;
    @Nullable
    private Entity target;
    private float amount;

    public FallingDataEntity(EntityType<? extends FallingDataEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public FallingDataEntity(Level level, DataType dataType, Vector3 pos, Vector3 direction, @Nullable Entity target,
                             float amount) {
        this(KekkaiEntities.FALLING_DATA.get(), level);
        setDataType(dataType);
        this.direction = direction.normalize();
        this.target = target;
        this.targetId = target == null ? null : target.getUUID();
        this.amount = amount;
        moveTo(pos.x(), pos.y(), pos.z(), (float) direction.yaw(), (float) direction.pitch());
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(DATA_TYPE, (byte) 0);
    }

    public DataType getDataType() {
        return DataType.byId(entityData.get(DATA_TYPE));
    }

    public void setDataType(DataType dataType) {
        entityData.set(DATA_TYPE, (byte) dataType.ordinal());
    }

    public float getAmount() {
        return amount;
    }

    @Nullable
    private Entity target() {
        if (target == null && targetId != null && level() instanceof ServerLevel serverLevel) {
            target = serverLevel.getEntity(targetId);
        }
        return target != null && target.isAlive() ? target : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (tickCount > MAX_AGE) {
            discard();
            return;
        }

        Entity currentTarget = target();
        Vector3 motion = currentTarget != null
                ? Vector3.directionToPos(Vector3.posOf(this), Vector3.entityCenter(currentTarget)).multiply(0.5)
                : direction.multiply(0.25);
        Vec3 next = position().add(motion.x(), motion.y(), motion.z());
        if (!level().getBlockState(BlockPos.containing(next)).isAir()) {
            discard();
            return;
        }
        setDeltaMovement(motion.toVec3());
        setPos(next);
    }

    @Override
    public void playerTouch(Player player) {
        if (level().isClientSide || isRemoved()) {
            return;
        }
        switch (getDataType()) {
            case SCORE_GREEN, SCORE_BLUE -> {
                TouhouHelper.changeAndSyncPlayerData(d -> d.addScore((int) amount), player);
                player.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, player.getSoundSource(), 0.3F, 1.5F);
            }
            case POWER, BIG_POWER -> {
                TouhouHelper.changeAndSyncPlayerData(d -> d.addPower(amount), player);
                player.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, player.getSoundSource(), 0.3F, 1F);
            }
            case LIFE -> {
                TouhouHelper.changeAndSyncPlayerData(d -> d.addLives((int) amount), player);
                player.playNotifySound(SoundEvents.PLAYER_LEVELUP, player.getSoundSource(), 0.6F, 1.2F);
            }
            case BOMB -> {
                TouhouHelper.changeAndSyncPlayerData(d -> d.addBombs((int) amount), player);
                player.playNotifySound(SoundEvents.PLAYER_LEVELUP, player.getSoundSource(), 0.6F, 0.8F);
            }
        }
        discard();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setDataType(DataType.byId(tag.getByte("dataType")));
        direction = NetworkCodecs.vector3FromNbt(tag.getList("direction", CompoundTag.TAG_DOUBLE));
        amount = tag.getFloat("amount");
        targetId = tag.hasUUID("target") ? tag.getUUID("target") : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putByte("dataType", (byte) getDataType().ordinal());
        tag.put("direction", NetworkCodecs.vector3ToNbt(direction));
        tag.putFloat("amount", amount);
        if (targetId != null) {
            tag.putUUID("target", targetId);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
