// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.KekkaiConfig;
import io.github.teamgensouspark.kekkai.network.ClientboundDanmakuRemovePacket;
import io.github.teamgensouspark.kekkai.network.ClientboundDanmakuSpawnPacket;
import io.github.teamgensouspark.kekkai.network.KekkaiNetwork;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;

/**
 * Holds and ticks all the danmaku of a level. Each server and client level has its own manager.
 *
 * <p>On the server, the manager also decides which players see which danmaku, and sends them what they need.
 */
@Mod.EventBusSubscriber(modid = Kekkai.MOD_ID)
public final class DanmakuManager {
    /** The largest distance from a danmaku's position to the edge of its bounding boxes, used for area queries. */
    public static double maxDanmakuRadius = 3;

    private static final Map<Level, DanmakuManager> MANAGERS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final AtomicInteger SERVER_IDS = new AtomicInteger();
    // Client only danmaku use negative ids so they never collide with server ones
    private static final AtomicInteger CLIENT_IDS = new AtomicInteger(-1);

    private static final int MAX_SNAPSHOTS_PER_PACKET = 256;
    private static final int TRACKING_UPDATE_INTERVAL = 10;

    private final Level level;
    private final Int2ObjectLinkedOpenHashMap<Danmaku> danmaku = new Int2ObjectLinkedOpenHashMap<>();
    private final List<Danmaku> pending = new ArrayList<>();
    private boolean ticking;

    // Spatial index, rebuilt lazily after each tick
    private final Long2ObjectOpenHashMap<List<Danmaku>> chunkIndex = new Long2ObjectOpenHashMap<>();
    private boolean chunkIndexValid;

    private DanmakuManager(Level level) {
        this.level = level;
    }

    public static DanmakuManager get(Level level) {
        return MANAGERS.computeIfAbsent(level, DanmakuManager::new);
    }

    public Level level() {
        return level;
    }

    /* ============================== Spawning ============================== */

    public Danmaku spawn(DanmakuTemplate template) {
        Danmaku created = create(template);
        spawn(List.of(created));
        return created;
    }

    /** Creates a danmaku with a fresh id, without spawning it. Spawn it later with {@link #spawn(Collection)}. */
    public Danmaku create(DanmakuTemplate template) {
        return template.asDanmaku(nextId());
    }

    public List<Danmaku> spawnAll(Collection<DanmakuTemplate> templates) {
        List<Danmaku> created = new ArrayList<>(templates.size());
        for (DanmakuTemplate template : templates) {
            created.add(template.asDanmaku(nextId()));
        }
        spawn(created);
        return created;
    }

    /**
     * Adds already created danmaku. On the client, danmaku spawned this way are purely visual and never synced.
     */
    public void spawn(Collection<Danmaku> toSpawn) {
        for (Danmaku d : toSpawn) {
            if (d.level() != level) {
                throw new IllegalArgumentException("Tried to spawn " + d + " in the wrong level");
            }
        }
        pending.addAll(toSpawn);
    }

    private int nextId() {
        return level.isClientSide ? CLIENT_IDS.getAndDecrement() : SERVER_IDS.getAndIncrement();
    }

    /* ============================== Queries ============================== */

    public int count() {
        return danmaku.size();
    }

    public Collection<Danmaku> all() {
        return Collections.unmodifiableCollection(danmaku.values());
    }

    public Danmaku byId(int id) {
        return danmaku.get(id);
    }

    /** All live danmaku whose bounding boxes intersect the box. */
    public List<Danmaku> getDanmakuInAABB(AABB aabb, Predicate<Danmaku> filter) {
        if (!chunkIndexValid) {
            rebuildChunkIndex();
        }
        List<Danmaku> res = new ArrayList<>();
        int minX = Mth.floor((aabb.minX - maxDanmakuRadius) / 16D);
        int maxX = Mth.floor((aabb.maxX + maxDanmakuRadius) / 16D);
        int minZ = Mth.floor((aabb.minZ - maxDanmakuRadius) / 16D);
        int maxZ = Mth.floor((aabb.maxZ + maxDanmakuRadius) / 16D);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                List<Danmaku> inChunk = chunkIndex.get(ChunkPos.asLong(x, z));
                if (inChunk == null) {
                    continue;
                }
                for (Danmaku d : inChunk) {
                    if (!d.isDead() && d.encompassingAABB().intersects(aabb) && filter.test(d)
                            && d.boundingBoxes().stream().anyMatch(obb -> obb.intersects(aabb))) {
                        res.add(d);
                    }
                }
            }
        }
        return res;
    }

    private void rebuildChunkIndex() {
        chunkIndex.clear();
        for (Danmaku d : danmaku.values()) {
            long key = ChunkPos.asLong(Mth.floor(d.pos().x()) >> 4, Mth.floor(d.pos().z()) >> 4);
            chunkIndex.computeIfAbsent(key, k -> new ArrayList<>()).add(d);
        }
        chunkIndexValid = true;
    }

    /* ============================== Ticking ============================== */

    private void tick() {
        ticking = true;
        try {
            List<Danmaku> spawned = new ArrayList<>(pending);
            pending.clear();
            for (Danmaku d : spawned) {
                danmaku.put(d.id(), d);
            }

            for (Danmaku d : danmaku.values()) {
                d.tick();
            }

            IntArrayList removed = new IntArrayList();
            Map<ServerPlayer, IntArrayList> removedPerPlayer = new HashMap<>();
            var iterator = danmaku.values().iterator();
            while (iterator.hasNext()) {
                Danmaku d = iterator.next();
                if (d.isDead()) {
                    iterator.remove();
                    removed.add(d.id());
                    for (ServerPlayer player : d.trackingPlayers) {
                        removedPerPlayer.computeIfAbsent(player, p -> new IntArrayList()).add(d.id());
                    }
                }
            }
            chunkIndexValid = false;

            if (level instanceof ServerLevel serverLevel) {
                removedPerPlayer.forEach((player, ids) ->
                        KekkaiNetwork.sendTo(player, new ClientboundDanmakuRemovePacket(level.dimension(), ids.toIntArray())));
                syncToClients(serverLevel);
            } else {
                for (Danmaku d : danmaku.values()) {
                    d.consumeDirty();
                }
            }
        } finally {
            ticking = false;
        }
    }

    private void syncToClients(ServerLevel serverLevel) {
        long gameTime = serverLevel.getGameTime();
        int resyncInterval = KekkaiConfig.COMMON.resyncInterval.get();
        Map<ServerPlayer, List<DanmakuSnapshot>> toSend = new HashMap<>();
        Map<ServerPlayer, IntArrayList> toRemove = new HashMap<>();

        for (Danmaku d : danmaku.values()) {
            ChunkPos chunk = new ChunkPos(d.pos().toBlockPos());
            long chunkKey = chunk.toLong();
            boolean newDanmaku = d.lastTrackedChunk == Long.MIN_VALUE;
            boolean updateTracking = newDanmaku
                    || chunkKey != d.lastTrackedChunk
                    || (gameTime + d.id()) % TRACKING_UPDATE_INTERVAL == 0;

            Set<ServerPlayer> added = Set.of();
            if (updateTracking) {
                d.lastTrackedChunk = chunkKey;
                Set<ServerPlayer> nowTracking =
                        new HashSet<>(serverLevel.getChunkSource().chunkMap.getPlayers(chunk, false));

                added = new HashSet<>(nowTracking);
                added.removeAll(d.trackingPlayers);

                for (ServerPlayer player : d.trackingPlayers) {
                    if (!nowTracking.contains(player)) {
                        toRemove.computeIfAbsent(player, p -> new IntArrayList()).add(d.id());
                    }
                }
                d.trackingPlayers.clear();
                d.trackingPlayers.addAll(nowTracking);
            }

            boolean resync = resyncInterval > 0 && d.ticksExisted() > 0
                    && (gameTime + d.id()) % resyncInterval == 0;
            Collection<ServerPlayer> receivers = d.consumeDirty() || resync ? d.trackingPlayers : added;
            if (!receivers.isEmpty()) {
                DanmakuSnapshot snapshot = DanmakuSnapshot.of(d);
                for (ServerPlayer player : receivers) {
                    toSend.computeIfAbsent(player, p -> new ArrayList<>()).add(snapshot);
                }
            }
        }

        toRemove.forEach((player, ids) ->
                KekkaiNetwork.sendTo(player, new ClientboundDanmakuRemovePacket(level.dimension(), ids.toIntArray())));
        toSend.forEach((player, snapshots) -> {
            for (int i = 0; i < snapshots.size(); i += MAX_SNAPSHOTS_PER_PACKET) {
                List<DanmakuSnapshot> part = snapshots.subList(i, Math.min(snapshots.size(), i + MAX_SNAPSHOTS_PER_PACKET));
                KekkaiNetwork.sendTo(player, new ClientboundDanmakuSpawnPacket(level.dimension(), List.copyOf(part)));
            }
        });
    }

    /* ============================== Client sync ============================== */

    /** Applies snapshots received from the server. */
    public void applySnapshots(List<DanmakuSnapshot> snapshots) {
        for (DanmakuSnapshot snapshot : snapshots) {
            Danmaku existing = danmaku.get(snapshot.id());
            if (existing != null) {
                snapshot.applyTo(existing);
            } else {
                danmaku.put(snapshot.id(), snapshot.create(level));
            }
        }
        chunkIndexValid = false;
    }

    public void removeByIds(int[] ids) {
        for (int id : ids) {
            danmaku.remove(id);
        }
        chunkIndexValid = false;
    }

    public void clear() {
        danmaku.clear();
        pending.clear();
        chunkIndex.clear();
        chunkIndexValid = false;
    }

    /* ============================== Events ============================== */

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        DanmakuManager manager = MANAGERS.get(event.level);
        if (manager != null && !manager.ticking) {
            manager.tick();
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level) {
            DanmakuManager manager = MANAGERS.remove(level);
            if (manager != null) {
                manager.clear();
            }
        }
    }
}
