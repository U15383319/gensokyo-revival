// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.spellcard;

import io.github.teamgensouspark.kekkai.KekkaiConfig;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.INBTSerializable;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * The running logic of one declared spellcard. Subclass this and put the pattern in {@link #onSpellcardUpdate()},
 * which is called once per tick on the server. {@link #time} counts ticks since the declaration, starting at 1.
 *
 * <p>Same name and role as in DanmakuCore. The actual entity in the world is {@link EntitySpellcard}.
 */
public abstract class SpellcardEntity implements INBTSerializable<CompoundTag> {
    protected final Spellcard spellcard;
    protected final EntitySpellcard cardEntity;
    @Nullable
    protected LivingEntity target;
    protected final RandomSource rng = RandomSource.create();
    protected int time;
    protected KekkaiConfig.DanmakuLevel danmakuLevel = KekkaiConfig.COMMON.danmakuLevel.get();

    protected SpellcardEntity(Spellcard spellcard, EntitySpellcard cardEntity, @Nullable LivingEntity target) {
        this.spellcard = spellcard;
        this.cardEntity = cardEntity;
        this.target = target;
    }

    void onUpdate() {
        time++;
        onSpellcardUpdate();
    }

    /** Called each tick on the server. */
    public abstract void onSpellcardUpdate();

    public Spellcard getSpellcard() {
        return spellcard;
    }

    public EntitySpellcard getCard() {
        return cardEntity;
    }

    public LivingEntity getUser() {
        return cardEntity.getUser();
    }

    public Optional<LivingEntity> getTarget() {
        return Optional.ofNullable(target);
    }

    public void setTarget(@Nullable LivingEntity target) {
        this.target = target;
    }

    public int getTime() {
        return time;
    }

    public RandomSource getRng() {
        return rng;
    }

    public KekkaiConfig.DanmakuLevel getDanmakuLevel() {
        return danmakuLevel;
    }

    public void setDanmakuLevel(KekkaiConfig.DanmakuLevel danmakuLevel) {
        this.danmakuLevel = danmakuLevel;
    }

    public Component getName() {
        return spellcard.getName();
    }

    public Level level() {
        return cardEntity.level();
    }

    public DanmakuManager danmakuManager() {
        return DanmakuManager.get(level());
    }

    /** The eye position of the user. */
    public Vector3 posUser() {
        return Vector3.of(getUser());
    }

    public Vector3 posCard() {
        return Vector3.posOf(cardEntity);
    }

    public Optional<Vector3> posTarget() {
        return getTarget().map(Vector3::of);
    }

    public Optional<Vector3> directionUserToTarget() {
        return posTarget().map(targetPos -> Vector3.directionToPos(posUser(), targetPos));
    }

    /**
     * A danmaku builder with the user and card filled in, fired from the user towards the target if there is one, or
     * where the user looks otherwise.
     */
    public DanmakuTemplate.Builder danmakuBuilder() {
        DanmakuTemplate.Builder builder = DanmakuTemplate.builder().setUser(getUser()).setSource(cardEntity);
        directionUserToTarget().ifPresent(builder::setDirection);
        return builder;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("time", time);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        time = tag.getInt("time");
    }
}
