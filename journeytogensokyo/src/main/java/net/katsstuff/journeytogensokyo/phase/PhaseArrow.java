/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo.phase;

import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.MovementData;
import io.github.teamgensouspark.kekkai.danmaku.data.RotationData;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.shape.Shapes;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.phase.Phase;
import io.github.teamgensouspark.kekkai.phase.PhaseManager;
import io.github.teamgensouspark.kekkai.phase.PhaseType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Mob;

/**
 * An arrow of danmaku at the target four times a second. 1.12.2 only gave it to the end fairy, which was never added
 * to the game.
 */
public class PhaseArrow extends Phase {

    public static class Type extends PhaseType {
        @Override
        public PhaseArrow instantiate(PhaseManager manager) {
            return instantiate(manager, ShotData.defaultShot(), MovementData.constant(0.4D), RotationData.NONE, 5, 1D,
                    1D);
        }

        public PhaseArrow instantiate(PhaseManager manager, ShotData shot, MovementData movement,
                                      RotationData rotation, int amount, double distance, double width) {
            return new PhaseArrow(this, manager, shot, movement, rotation, amount, distance, width);
        }
    }

    private final Type type;
    private ShotData shot;
    private MovementData movement;
    private RotationData rotation;
    private int amount;
    private double distance;
    private double width;

    public PhaseArrow(Type type, PhaseManager manager, ShotData shot, MovementData movement, RotationData rotation,
                      int amount, double distance, double width) {
        super(manager);
        this.type = type;
        this.shot = shot;
        this.movement = movement;
        this.rotation = rotation;
        this.amount = amount;
        this.distance = distance;
        this.width = width;
    }

    @Override
    public PhaseType phaseType() {
        return type;
    }

    @Override
    public void init() {
        super.init();
        interval = 5;
    }

    @Override
    public void serverUpdate() {
        super.serverUpdate();
        if (!isCounterStart() || !canAttack()) {
            return;
        }
        Mob mob = entity();
        Vector3 pos = Vector3.of(mob);
        Vector3 forward = Vector3.directionToEntity(pos, mob.getTarget());
        DanmakuTemplate template = DanmakuTemplate.builder()
                .setUser(mob)
                .setShot(shot)
                .setMovementData(movement)
                .setRotationData(rotation)
                .setDirection(forward)
                .build();
        DanmakuManager.get(mob.level()).spawn(Shapes.arrow(template, amount, distance, width)
                .draw(pos, Quat.lookRotation(forward, Vector3.UP), 0).spawnedDanmaku());
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = super.serializeNBT();
        tag.put("shotData", shot.toNbt());
        tag.put("movementData", movement.toNbt());
        tag.put("rotationData", rotation.toNbt());
        tag.putInt("amount", amount);
        tag.putDouble("distance", distance);
        tag.putDouble("baseAngle", width);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        super.deserializeNBT(tag);
        shot = ShotData.fromNbt(tag.getCompound("shotData"));
        movement = MovementData.fromNbt(tag.getCompound("movementData"));
        rotation = RotationData.fromNbt(tag.getCompound("rotationData"));
        amount = tag.getInt("amount");
        distance = tag.getDouble("distance");
        width = tag.getDouble("baseAngle");
    }
}
