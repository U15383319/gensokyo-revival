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

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.item.ItemDanmaku;
import io.github.teamgensouspark.kekkai.item.KekkaiItems;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.phase.Phase;
import io.github.teamgensouspark.kekkai.phase.PhaseManager;
import io.github.teamgensouspark.kekkai.phase.PhaseType;
import net.katsstuff.journeytogensokyo.helper.JTGSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * The hell raven fights in one of two ways, picked when it is made. A "star" raven fires a sphere of blue kunai every
 * four seconds, in the last second of each; the other fires a line of blue danmaku every half second. Both swerve to
 * a side now and then.
 */
public class PhaseHellRaven extends Phase {

    public static class Type extends PhaseType {
        @Override
        public PhaseHellRaven instantiate(PhaseManager manager) {
            return new PhaseHellRaven(this, manager, manager.entity().getRandom().nextBoolean());
        }
    }

    private static final ShotData STAR_SHOT = LibShotData.SHOT_KUNAI.setEdgeColor(LibColor.COLOR_SATURATED_BLUE)
            .setEnd(60);
    private static final ShotData OTHER_SHOT = LibShotData.SHOT_SMALL.setEdgeColor(LibColor.COLOR_SATURATED_BLUE);

    private final Type type;
    private boolean star;

    public PhaseHellRaven(Type type, PhaseManager manager, boolean star) {
        super(manager);
        this.type = type;
        this.star = star;
    }

    @Override
    public PhaseType phaseType() {
        return type;
    }

    @Override
    public void init() {
        super.init();
        interval = star ? 81 : 45;
    }

    @Override
    public void serverUpdate() {
        super.serverUpdate();
        Mob mob = entity();
        LivingEntity target = mob.getTarget();
        if (isFrozen() || target == null || !mob.getSensing().hasLineOfSight(target)) {
            return;
        }
        Vector3 forward = Vector3.directionToEntity(Vector3.of(mob), target);
        if (star) {
            if (counter >= 20) {
                DanmakuTemplate template = DanmakuTemplate.builder()
                        .setUser(mob)
                        .setShot(STAR_SHOT)
                        .setDirection(forward)
                        .setOrientation(Quat.lookRotation(forward, Vector3.UP))
                        .setMovementData(0.3D * level.getMultiplier())
                        .build();
                // 1.12.2 meant to use the star shape, which didn't work at the time
                DanmakuCreationHelper.createSphereShot(template, 4, Math.max(8, 2 * level.getMultiplier()), 0F, 0.5D);
                JTGSounds.playShot(mob);
            }
            if (isCounterStart()) {
                swerve(mob);
            }
        } else {
            if (counter % 10 == 0) {
                int amount = (int) ((1 + level.getMultiplier()) * 1.3);
                DanmakuManager manager = DanmakuManager.get(mob.level());
                List<Danmaku> line = new ArrayList<>();
                for (int i = 1; i < amount; i++) {
                    line.add(manager.create(DanmakuTemplate.builder()
                            .setUser(mob)
                            .setShot(OTHER_SHOT)
                            .setDirection(forward)
                            .setMovementData(0.3D * i)
                            .build()));
                }
                manager.spawn(line);
                JTGSounds.playShot(mob);
            }
            if (counter == 31) {
                swerve(mob);
            }
        }
    }

    /** Half a block a tick 45 degrees to the left or right of where it looks. */
    private static void swerve(Mob mob) {
        int side = mob.getRandom().nextBoolean() ? 1 : -1;
        Vector3 look = Vector3.of(mob.getLookAngle());
        Vector3 push = look.rotate(Quat.fromEuler(side * 45F, 0F, 0F)).divide(2);
        mob.setDeltaMovement(mob.getDeltaMovement().add(push.x(), push.y(), push.z()));
        mob.hurtMarked = true;
    }

    @Override
    public void dropLoot(DamageSource source) {
        Mob mob = entity();
        ItemStack stack = new ItemStack(KekkaiItems.DANMAKU.get(), mob.getRandom().nextInt(5) + 1);
        if (star) {
            ItemDanmaku.setAmount(stack, Math.max(5, mob.getRandom().nextInt(8) + 1));
            ItemDanmaku.setSpeed(stack, 0.5D);
            ItemDanmaku.setPattern(stack, ItemDanmaku.Pattern.SPHERE);
            STAR_SHOT.writeToItemStack(stack);
        } else {
            ItemDanmaku.setAmount(stack, mob.getRandom().nextInt(5) + 1);
            ItemDanmaku.setSpeed(stack, 0.3D);
            ItemDanmaku.setPattern(stack, ItemDanmaku.Pattern.LINE);
            OTHER_SHOT.writeToItemStack(stack);
        }
        ItemDanmaku.setCustom(stack, true);
        mob.spawnAtLocation(stack);
    }

    /** 1.12.2 didn't save which kind it was, so a raven could change after a reload. */
    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = super.serializeNBT();
        tag.putBoolean("star", star);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        super.deserializeNBT(tag);
        if (tag.contains("star")) {
            star = tag.getBoolean("star");
        }
    }
}
