// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.shape;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Draws shapes over several ticks, spawning the danmaku they create. Shapes can follow an entity, in which case they
 * are centered on it and face where it looks, or where a mob's target is.
 */
@Mod.EventBusSubscriber(modid = Kekkai.MOD_ID)
public final class ShapeHandler {
    private static final Map<Level, List<Entry>> ENTRIES = Collections.synchronizedMap(new IdentityHashMap<>());

    private ShapeHandler() {
    }

    /** A running shape. */
    public static final class Entry {
        private final Shape shape;
        private final Supplier<Vector3> pos;
        private final Supplier<Quat> orientation;
        private final boolean spawnDanmaku;
        @Nullable
        private final Consumer<ShapeResult> onDraw;
        @Nullable
        private final Entity anchor;
        private final List<ShapeResult> allResults = new ArrayList<>();
        private int tick;
        private boolean done;

        private Entry(Shape shape, Supplier<Vector3> pos, Supplier<Quat> orientation, boolean spawnDanmaku,
                      @Nullable Consumer<ShapeResult> onDraw, @Nullable Entity anchor) {
            this.shape = shape;
            this.pos = pos;
            this.orientation = orientation;
            this.spawnDanmaku = spawnDanmaku;
            this.onDraw = onDraw;
            this.anchor = anchor;
        }

        public boolean isDone() {
            return done;
        }

        /** Stops drawing the shape. */
        public void cancel() {
            done = true;
        }

        private void draw(Level level) {
            if (anchor != null && anchor.isRemoved()) {
                done = true;
                return;
            }
            Vector3 currentPos = pos.get();
            Quat currentOrientation = orientation.get();
            ShapeResult result = shape.draw(currentPos, currentOrientation, tick);
            if (spawnDanmaku && !result.spawnedDanmaku().isEmpty()) {
                DanmakuManager.get(level).spawn(result.spawnedDanmaku());
            }
            shape.doEffects(currentPos, currentOrientation, tick, result, Collections.unmodifiableList(allResults));
            allResults.add(result);
            if (onDraw != null) {
                onDraw.accept(result);
            }
            tick++;
            done |= result.done();
        }
    }

    /** Draws the shape at a fixed place. */
    public static Entry createShape(Level level, Shape shape, Vector3 pos, Quat orientation, boolean spawnDanmaku,
                                    @Nullable Consumer<ShapeResult> onDraw) {
        return add(level, new Entry(shape, () -> pos, () -> orientation, spawnDanmaku, onDraw, null));
    }

    public static Entry createShape(Level level, Shape shape, Vector3 pos, Quat orientation) {
        return createShape(level, shape, pos, orientation, true, null);
    }

    /**
     * Draws the shape following an entity. Living entities are followed from their eyes. Mobs face their target if
     * they have one, other entities face where they look.
     */
    public static Entry createShape(Shape shape, Entity anchor, boolean spawnDanmaku,
                                    @Nullable Consumer<ShapeResult> onDraw) {
        Supplier<Quat> orientation = anchor instanceof LivingEntity living
                ? () -> facingTarget(living)
                : () -> Quat.orientationOf(anchor);
        return add(anchor.level(),
                new Entry(shape, () -> Vector3.of(anchor), orientation, spawnDanmaku, onDraw, anchor));
    }

    public static Entry createShape(Shape shape, Entity anchor) {
        return createShape(shape, anchor, true, null);
    }

    private static Quat facingTarget(LivingEntity living) {
        LivingEntity target = living instanceof Mob mob && mob.getTarget() != null
                ? mob.getTarget()
                : living.getLastHurtByMob();
        return target == null
                ? Quat.orientationOf(living)
                : Quat.orientationOfVec(Vector3.directionToEntity(living, target));
    }

    private static Entry add(Level level, Entry entry) {
        ENTRIES.computeIfAbsent(level, l -> new ArrayList<>()).add(entry);
        return entry;
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        List<Entry> entries = ENTRIES.get(event.level);
        if (entries == null || entries.isEmpty()) {
            return;
        }
        // Shapes may start other shapes while drawing
        for (Entry entry : List.copyOf(entries)) {
            if (!entry.done) {
                entry.draw(event.level);
            }
        }
        entries.removeIf(Entry::isDone);
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level) {
            ENTRIES.remove(level);
        }
    }
}
