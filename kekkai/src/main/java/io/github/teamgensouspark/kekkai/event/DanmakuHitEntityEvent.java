// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.event;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

/**
 * Fired on the Forge bus, on the server, before a danmaku damages an entity. Cancel to prevent the damage, or change
 * the damage amount. Replaces DanmakuCore's {@code DanmakuHitBehavior} capability.
 */
@Cancelable
public class DanmakuHitEntityEvent extends Event {
    private final Danmaku danmaku;
    private final Entity target;
    private final DamageSource source;
    private float damage;

    public DanmakuHitEntityEvent(Danmaku danmaku, Entity target, DamageSource source, float damage) {
        this.danmaku = danmaku;
        this.target = target;
        this.source = source;
        this.damage = damage;
    }

    public Danmaku getDanmaku() {
        return danmaku;
    }

    public Entity getTarget() {
        return target;
    }

    public DamageSource getSource() {
        return source;
    }

    public float getDamage() {
        return damage;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }
}
