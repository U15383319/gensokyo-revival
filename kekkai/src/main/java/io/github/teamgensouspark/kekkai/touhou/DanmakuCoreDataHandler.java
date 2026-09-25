// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.touhou;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.KekkaiConfig;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuDamage;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Attaches {@link DanmakuCoreData} to players, keeps it synced, and handles lives: a player killed by danmaku with a
 * life left loses the life instead of dying.
 */
@Mod.EventBusSubscriber(modid = Kekkai.MOD_ID)
public final class DanmakuCoreDataHandler {
    public static final Capability<DanmakuCoreData> CORE_DATA = CapabilityManager.get(new CapabilityToken<>() {
    });

    private DanmakuCoreDataHandler() {
    }

    private static final class Provider implements ICapabilitySerializable<CompoundTag> {
        private final DanmakuCoreData data = new DanmakuCoreData(4F, 9);
        private final LazyOptional<DanmakuCoreData> optional = LazyOptional.of(() -> data);

        Provider() {
            data.setLives(KekkaiConfig.COMMON.defaultLives.get());
            data.setBombs(KekkaiConfig.COMMON.defaultBombs.get());
        }

        @Override
        public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return CORE_DATA.orEmpty(cap, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            return data.serializeNBT();
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            data.deserializeNBT(tag);
        }
    }

    @Mod.EventBusSubscriber(modid = Kekkai.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        private ModEvents() {
        }

        @SubscribeEvent
        public static void registerCapabilities(RegisterCapabilitiesEvent event) {
            event.register(DanmakuCoreData.class);
        }
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(Kekkai.id("core_data"), new Provider());
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        TouhouHelper.syncPlayerData(event.getEntity());
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        TouhouHelper.syncPlayerData(event.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        TouhouHelper.syncPlayerData(event.getEntity());
    }

    /** Keeps the data when the player respawns or comes back from the End. */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        original.reviveCaps();
        TouhouHelper.getDanmakuCoreData(original).ifPresent(oldData ->
                TouhouHelper.getDanmakuCoreData(event.getEntity()).ifPresent(newData -> newData.copyFrom(oldData)));
        original.invalidateCaps();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !event.getSource().is(DanmakuDamage.DANMAKU)) {
            return;
        }
        DanmakuCoreData data = TouhouHelper.getDanmakuCoreData(player).orElse(null);
        if (data == null || data.getLives() < 1) {
            return;
        }
        event.setCanceled(true);
        TouhouHelper.changeAndSyncPlayerData(d -> {
            if (KekkaiConfig.COMMON.resetBombsOnDeath.get()) {
                d.setBombs(KekkaiConfig.COMMON.defaultBombs.get());
            }
            d.removeLife();
        }, player);
        player.setHealth(player.getMaxHealth());
        player.invulnerableTime = 50;
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GLASS_BREAK,
                SoundSource.PLAYERS, 3F, 1F);
    }
}
