// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.touhou;

import io.github.teamgensouspark.kekkai.danmaku.DanmakuHelper;
import io.github.teamgensouspark.kekkai.danmaku.RemoveMode;
import io.github.teamgensouspark.kekkai.entity.FallingDataEntity;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.network.ClientboundChargeSpherePacket;
import io.github.teamgensouspark.kekkai.network.ClientboundCoreDataPacket;
import io.github.teamgensouspark.kekkai.network.KekkaiNetwork;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * Helpers for Touhou gameplay: player stats, items and declaring spellcards.
 */
public final class TouhouHelper {
    private TouhouHelper() {
    }

    /* ============================== Player data ============================== */

    public static Optional<DanmakuCoreData> getDanmakuCoreData(Entity entity) {
        return entity.getCapability(DanmakuCoreDataHandler.CORE_DATA).resolve();
    }

    /** Sends the entity's data to itself, if it's a player. */
    public static void syncPlayerData(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            getDanmakuCoreData(player).ifPresent(data ->
                    KekkaiNetwork.sendTo(serverPlayer, new ClientboundCoreDataPacket(player.getId(), data)));
        }
    }

    /** Changes a player's data on the server, and sends it to the player. */
    public static void changeAndSyncPlayerData(Consumer<DanmakuCoreData> change, Player player) {
        getDanmakuCoreData(player).ifPresent(data -> {
            change.accept(data);
            syncPlayerData(player);
        });
    }

    /** Changes an entity's data on the server, and sends it to everyone tracking the entity. */
    public static void changeAndSyncEntityData(Consumer<DanmakuCoreData> change, Entity entity) {
        getDanmakuCoreData(entity).ifPresent(data -> {
            change.accept(data);
            if (entity.level() instanceof ServerLevel serverLevel) {
                ClientboundCoreDataPacket packet = new ClientboundCoreDataPacket(entity.getId(), data);
                for (ServerPlayer player : serverLevel.getChunkSource().chunkMap.getPlayers(entity.chunkPosition(), false)) {
                    KekkaiNetwork.sendTo(player, packet);
                }
                if (entity instanceof ServerPlayer self) {
                    KekkaiNetwork.sendTo(self, packet);
                }
            }
        });
    }

    /* ============================== Items ============================== */

    public static Vector3 fuzzPosition(Vector3 pos) {
        return fuzzPosition(pos, 1);
    }

    public static Vector3 fuzzPosition(Vector3 pos, double amount) {
        return pos.offset(Vector3.randomDirection(), amount);
    }

    /**
     * An item of any type and amount near {@code pos}. It flies to {@code target} if there is one, otherwise along
     * {@code direction}, and adds its amount to the player who touches it.
     */
    public static FallingDataEntity createFallingData(Level level, FallingDataEntity.DataType type, Vector3 pos,
                                                      Vector3 direction, @Nullable Entity target, float amount) {
        return new FallingDataEntity(level, type, fuzzPosition(pos), Vector3.limitRandomDirection(direction, 7.5F),
                target, amount);
    }

    public static FallingDataEntity createPower(Level level, Vector3 pos, Vector3 direction) {
        return createFallingData(level, FallingDataEntity.DataType.POWER, pos, direction, null, 0.05F);
    }

    public static FallingDataEntity createBigPower(Level level, Vector3 pos, Vector3 direction) {
        return createFallingData(level, FallingDataEntity.DataType.BIG_POWER, pos, direction, null, 1F);
    }

    public static FallingDataEntity createLife(Level level, Vector3 pos, Vector3 direction) {
        return createFallingData(level, FallingDataEntity.DataType.LIFE, pos, direction, null, 1);
    }

    public static FallingDataEntity createBomb(Level level, Vector3 pos, Vector3 direction) {
        return createFallingData(level, FallingDataEntity.DataType.BOMB, pos, direction, null, 1);
    }

    public static FallingDataEntity createScoreGreen(Level level, @Nullable Entity target, Vector3 pos,
                                                     Vector3 direction) {
        return createFallingData(level, FallingDataEntity.DataType.SCORE_GREEN, pos, direction, target, 10);
    }

    public static FallingDataEntity createScoreBlue(Level level, @Nullable Entity target, Vector3 pos,
                                                    Vector3 direction) {
        return createFallingData(level, FallingDataEntity.DataType.SCORE_BLUE, pos, direction, target, 100);
    }

    /* ============================== Effects ============================== */

    /**
     * {@code amount} motes of a color gathering into {@code entity} from {@code offset} blocks around, at
     * {@code 1 / divSpeed} blocks a tick, seen by the players within 32 blocks. Mobs show it while they charge up.
     */
    public static void chargeSphere(Entity entity, int amount, double offset, double divSpeed, float red, float green,
                                    float blue, int lifetime) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.BEACON_POWER_SELECT,
                SoundSource.HOSTILE, 0.5F, 1.5F);
        ClientboundChargeSpherePacket packet = new ClientboundChargeSpherePacket(entity.getId(), amount, offset,
                divSpeed, red, green, blue, lifetime);
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(entity) < 32 * 32) {
                KekkaiNetwork.sendTo(player, packet);
            }
        }
    }

    /* ============================== Spellcards ============================== */

    /** The living entity the player is looking at, within 32 blocks and not blocked by blocks. */
    public static Optional<LivingEntity> getEntityLookedAt(Player player, double reach) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1F);
        Vec3 end = eye.add(look.scale(reach));
        HitResult blockHit = player.level().clip(
                new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getLocation();
        }
        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(reach)).inflate(1);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, eye, end, searchBox,
                e -> e instanceof LivingEntity && !(e instanceof AgeableMob) && e.isPickable() && e.isAlive());
        return hit == null ? Optional.empty() : Optional.of((LivingEntity) hit.getEntity());
    }

    /**
     * The target a player would declare a spellcard at. Players need to look at a target, have enough bombs unless in
     * creative, and not already have a spellcard active.
     */
    public static Optional<LivingEntity> getSpellcardTarget(Player player, Spellcard spellcard) {
        boolean alreadyUsing = !player.level().getEntitiesOfClass(EntitySpellcard.class,
                player.getBoundingBox().inflate(32), card -> card.getUser() == player).isEmpty();
        if (alreadyUsing) {
            return Optional.empty();
        }
        return getEntityLookedAt(player, 32).filter(target -> player.getAbilities().instabuild
                || getDanmakuCoreData(player).map(DanmakuCoreData::getBombs).orElse(0) >= spellcard.level());
    }

    /** Declares a spellcard for a player, using up bombs. */
    public static Optional<EntitySpellcard> declareSpellcardPlayer(Player player, Spellcard spellcard,
                                                                   boolean firstAttack) {
        return getSpellcardTarget(player, spellcard).flatMap(target -> {
            if (!player.getAbilities().instabuild) {
                changeAndSyncPlayerData(data -> data.addBombs(-spellcard.level()), player);
            }
            return declareSpellcard(player, target, spellcard, firstAttack, true);
        });
    }

    /**
     * Declares a spellcard.
     *
     * @param firstAttack      If the danmaku of enemies around the user should be cleared first.
     * @param addSpellcardName If players should see the name of the spellcard.
     */
    public static Optional<EntitySpellcard> declareSpellcard(LivingEntity user, @Nullable LivingEntity target,
                                                             Spellcard spellcard, boolean firstAttack,
                                                             boolean addSpellcardName) {
        if (user.level().isClientSide || !spellcard.beforeDeclare(user, target, firstAttack)) {
            return Optional.empty();
        }
        EntitySpellcard card = new EntitySpellcard(user, target, spellcard, addSpellcardName);
        user.level().addFreshEntity(card);
        if (firstAttack) {
            DanmakuHelper.removeDanmaku(user, 40, RemoveMode.ENEMY, true);
        }
        return Optional.of(card);
    }

    /** The target of a non-player user: its attack target if it's a mob, or who last hurt it. */
    @Nullable
    public static LivingEntity targetOf(LivingEntity user) {
        if (user instanceof Mob mob && mob.getTarget() != null) {
            return mob.getTarget();
        }
        return user.getLastHurtByMob();
    }
}
