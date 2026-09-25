// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.touhou;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraftforge.common.util.INBTSerializable;

/**
 * Touhou style player stats: power, score, lives and bombs. Attached to players as a capability, see
 * {@link TouhouHelper#getDanmakuCoreData}. Values are clamped to the bounds given at construction.
 */
public class DanmakuCoreData implements INBTSerializable<CompoundTag> {
    private final float powerBound;
    private final int lifeBombBound;

    private float power;
    private int score;
    private int lives;
    private int bombs;

    public DanmakuCoreData(float powerBound, int lifeBombBound) {
        this.powerBound = powerBound;
        this.lifeBombBound = lifeBombBound;
    }

    public float getPower() {
        return power;
    }

    public void setPower(float power) {
        this.power = Mth.clamp(power, 0F, powerBound);
    }

    public void addPower(float power) {
        setPower(this.power + power);
    }

    public float getPowerBound() {
        return powerBound;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void addScore(int score) {
        this.score += score;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = Mth.clamp(lives, 0, lifeBombBound);
    }

    public void addLives(int lives) {
        setLives(this.lives + lives);
    }

    public void addLife() {
        addLives(1);
    }

    public void removeLife() {
        addLives(-1);
    }

    public int getBombs() {
        return bombs;
    }

    public void setBombs(int bombs) {
        this.bombs = Mth.clamp(bombs, 0, lifeBombBound);
    }

    public void addBombs(int bombs) {
        setBombs(this.bombs + bombs);
    }

    public void addBomb() {
        addBombs(1);
    }

    public void removeBomb() {
        addBombs(-1);
    }

    public void copyFrom(DanmakuCoreData other) {
        setPower(other.power);
        setScore(other.score);
        setLives(other.lives);
        setBombs(other.bombs);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeFloat(power);
        buf.writeVarInt(score);
        buf.writeVarInt(lives);
        buf.writeVarInt(bombs);
    }

    public void read(FriendlyByteBuf buf) {
        setPower(buf.readFloat());
        setScore(buf.readVarInt());
        setLives(buf.readVarInt());
        setBombs(buf.readVarInt());
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("power", power);
        tag.putInt("score", score);
        tag.putInt("lives", lives);
        tag.putInt("bombs", bombs);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        setPower(tag.getFloat("power"));
        setScore(tag.getInt("score"));
        setLives(tag.getInt("lives"));
        setBombs(tag.getInt("bombs"));
    }
}
