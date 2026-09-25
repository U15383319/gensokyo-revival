// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.subentity;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.data.MovementData;
import io.github.teamgensouspark.kekkai.danmaku.data.RotationData;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import net.minecraft.network.FriendlyByteBuf;

/**
 * The behavior of a single danmaku. Each danmaku owns its own instance, so sub entities may keep state in fields.
 *
 * <p>The same logic runs on both the server and the client, so that clients can predict danmaku movement without
 * constant updates. Decisions that only the server can make (like hitting entities) should call
 * {@link Danmaku#markDirty()} or {@link Danmaku#kill()} so clients are told about them. State kept in fields
 * must be sent with {@link #writeSyncData(FriendlyByteBuf)} for this to work.
 */
public abstract class SubEntity {

    /** Called once when the danmaku is first created from a template, on the side that spawned it. */
    public void onCreate(Danmaku danmaku) {
    }

    /**
     * Called after the sub entity is instantiated, both when the danmaku is created and when it is received over the
     * network.
     */
    public void onInstantiate(Danmaku danmaku) {
    }

    /** Called each tick while the danmaku is alive. */
    public abstract void tick(Danmaku danmaku);

    /**
     * Called when shot data is set on the danmaku.
     *
     * @param formOpinion The shot data the form wants to use.
     * @return The shot data that will be used.
     */
    public ShotData onShotDataChange(ShotData oldShot, ShotData formOpinion, ShotData newShot) {
        return formOpinion;
    }

    public MovementData onMovementDataChange(MovementData oldMovement, MovementData formOpinion,
                                             MovementData newMovement) {
        return formOpinion;
    }

    public RotationData onRotationDataChange(RotationData oldRotation, RotationData formOpinion,
                                             RotationData newRotation) {
        return formOpinion;
    }

    /** Writes extra state kept by this sub entity, sent to clients together with the danmaku. */
    public void writeSyncData(FriendlyByteBuf buf) {
    }

    public void readSyncData(FriendlyByteBuf buf) {
    }
}
