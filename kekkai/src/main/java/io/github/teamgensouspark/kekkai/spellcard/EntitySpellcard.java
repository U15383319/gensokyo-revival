// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.spellcard;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuHelper;
import io.github.teamgensouspark.kekkai.danmaku.RemoveMode;
import io.github.teamgensouspark.kekkai.entity.KekkaiEntities;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * The entity of a declared spellcard. It follows nothing, it just sits where it was declared and runs its
 * {@link SpellcardEntity} each tick on the server until the spellcard ends or the user dies.
 */
public class EntitySpellcard extends Entity {
    private static final EntityDataAccessor<String> SPELLCARD_ID =
            SynchedEntityData.defineId(EntitySpellcard.class, EntityDataSerializers.STRING);
    /** How long to wait for the user to load after the entity is loaded from disk. */
    private static final int USER_LOAD_GRACE = 40;

    @Nullable
    private LivingEntity user;
    @Nullable
    private UUID userId;
    @Nullable
    private SpellcardEntity spellcardEntity;
    @Nullable
    private CompoundTag pendingSpellcardData;
    @Nullable
    private SpellcardInfoServer spellcardInfo;
    private boolean sendNamePacket = true;

    public EntitySpellcard(EntityType<? extends EntitySpellcard> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public EntitySpellcard(LivingEntity user, @Nullable LivingEntity target, Spellcard spellcard,
                           boolean sendNamePacket) {
        this(KekkaiEntities.SPELLCARD.get(), user.level());
        this.user = user;
        this.userId = user.getUUID();
        this.sendNamePacket = sendNamePacket;
        setSpellcardType(spellcard);
        this.spellcardEntity = spellcard.instantiate(this, target);
        moveTo(user.getX(), user.getEyeY(), user.getZ(), user.getYRot(), user.getXRot());
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(SPELLCARD_ID, "");
    }

    private void setSpellcardType(Spellcard spellcard) {
        entityData.set(SPELLCARD_ID, spellcard.getRegistryName().toString());
    }

    /** The kind of spellcard. Available on both sides. */
    @Nullable
    public Spellcard getSpellcardType() {
        ResourceLocation id = ResourceLocation.tryParse(entityData.get(SPELLCARD_ID));
        return id == null ? null : KekkaiRegistries.SPELLCARDS.get().getValue(id);
    }

    /** The user of the spellcard. Only available on the server. */
    @Nullable
    public LivingEntity getUser() {
        if (user == null && userId != null && level() instanceof ServerLevel serverLevel
                && serverLevel.getEntity(userId) instanceof LivingEntity living) {
            user = living;
        }
        return user;
    }

    /** The running spellcard logic. Only available on the server. */
    @Nullable
    public SpellcardEntity getSpellcardEntity() {
        return spellcardEntity;
    }

    @Nullable
    private SpellcardInfoServer spellcardInfo() {
        if (spellcardInfo == null && sendNamePacket && spellcardEntity != null) {
            spellcardInfo = new SpellcardInfoServer(spellcardEntity.getName());
        }
        return spellcardInfo;
    }

    /** Resends the name of the spellcard, for spellcards that change their name. */
    public void updateName() {
        SpellcardInfoServer info = spellcardInfo();
        if (info != null && spellcardEntity != null) {
            info.setName(spellcardEntity.getName());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }

        Spellcard type = getSpellcardType();
        LivingEntity currentUser = getUser();
        if (type == null || (currentUser == null && tickCount > USER_LOAD_GRACE)) {
            discard();
            return;
        }
        if (currentUser == null) {
            return;
        }
        if (spellcardEntity == null) {
            spellcardEntity = type.instantiate(this, null);
            if (pendingSpellcardData != null) {
                spellcardEntity.deserializeNBT(pendingSpellcardData);
                pendingSpellcardData = null;
            }
        }
        if (spellcardEntity.getTime() >= type.endTime()) {
            discard();
            return;
        }

        SpellcardInfoServer info = spellcardInfo();
        if (info != null) {
            info.tick();
        }

        if (!currentUser.isAlive()) {
            DanmakuHelper.removeDanmaku(currentUser, 40, RemoveMode.ENEMY, true);
            discard();
        } else {
            spellcardEntity.onUpdate();
            if (currentUser instanceof Player && spellcardEntity.getTime() < type.removeTime()) {
                DanmakuHelper.removeDanmaku(currentUser, 40, RemoveMode.OTHER, true);
            }
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        SpellcardInfoServer info = spellcardInfo();
        if (info != null) {
            info.addPlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (spellcardInfo != null) {
            spellcardInfo.removePlayer(player);
        }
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
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("spellcardType"));
        Spellcard type = id == null ? null : KekkaiRegistries.SPELLCARDS.get().getValue(id);
        if (type == null) {
            Kekkai.LOGGER.warn("Removing spellcard entity with unknown spellcard {}", tag.getString("spellcardType"));
            discard();
            return;
        }
        setSpellcardType(type);
        userId = tag.hasUUID("user") ? tag.getUUID("user") : null;
        pendingSpellcardData = tag.getCompound("spellcardData");
        sendNamePacket = !tag.contains("sendName") || tag.getBoolean("sendName");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        Spellcard type = getSpellcardType();
        if (type != null) {
            tag.putString("spellcardType", type.getRegistryName().toString());
        }
        if (spellcardEntity != null) {
            tag.put("spellcardData", spellcardEntity.serializeNBT());
        } else if (pendingSpellcardData != null) {
            tag.put("spellcardData", pendingSpellcardData);
        }
        if (userId != null) {
            tag.putUUID("user", userId);
        }
        tag.putBoolean("sendName", sendNamePacket);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
