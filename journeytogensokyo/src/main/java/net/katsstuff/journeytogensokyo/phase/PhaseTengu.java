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

import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.entity.living.ai.FlyingRandomPos;
import io.github.teamgensouspark.kekkai.item.ItemDanmaku;
import io.github.teamgensouspark.kekkai.item.KekkaiItems;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.phase.Phase;
import io.github.teamgensouspark.kekkai.phase.PhaseManager;
import io.github.teamgensouspark.kekkai.phase.PhaseType;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.katsstuff.journeytogensokyo.helper.JTGSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * The crow tengu: a ring of yellow danmaku every 12 ticks while it hops around its target. Now and then it charges
 * up instead, three times with a growing red sphere of motes, then dashes at the target behind a big red shot.
 */
public class PhaseTengu extends Phase {

    public static class Type extends PhaseType {
        @Override
        public PhaseTengu instantiate(PhaseManager manager) {
            return new PhaseTengu(this, manager);
        }
    }

    private static final ShotData SHOT = LibShotData.SHOT_SMALL.setEdgeColor(LibColor.COLOR_SATURATED_YELLOW);

    private final Type type;
    private int cooldown;
    private int charge;

    public PhaseTengu(Type type, PhaseManager manager) {
        super(manager);
        this.type = type;
    }

    @Override
    public PhaseType phaseType() {
        return type;
    }

    @Override
    public void init() {
        super.init();
        interval = 24;
    }

    @Override
    protected boolean useFreeze() {
        return false;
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
        mob.lookAt(target, 30F, 30F);
        if (counter % 12 == 0) {
            DanmakuTemplate template = DanmakuTemplate.builder()
                    .setUser(mob)
                    .setDirection(forward)
                    .setShot(SHOT)
                    .setOrientation(Quat.lookRotation(forward, Vector3.UP))
                    .setMovementData(0.4D)
                    .build();
            DanmakuCreationHelper.createRandomRingShot(template, 3 * level.getMultiplier(), 40F, 0.5D);
            JTGSounds.playShot(mob);
        }
        if (charge > 0) {
            doCharge(mob, target, forward);
        } else {
            moveAround(mob);
        }
    }

    private void doCharge(Mob mob, LivingEntity target, Vector3 forward) {
        if (counter % 12 != 0) {
            return;
        }
        if (charge < 3) {
            charge++;
            chargeSphere(mob);
            return;
        }
        double flyingSpeed = mob.getAttributeBaseValue(Attributes.FLYING_SPEED);
        Vector3 dash = forward.multiply(flyingSpeed * 3.5D);
        Vec3 motion = mob.getDeltaMovement().add(dash.x(), dash.y(), dash.z());
        if (mob.onGround()) {
            motion = motion.add(0, 0.35, 0);
        }
        mob.setDeltaMovement(motion);
        mob.hurtMarked = true;
        DanmakuTemplate template = DanmakuTemplate.builder()
                .setUser(mob)
                .setDirection(forward)
                .setShot(SHOT.setMainColor(LibColor.COLOR_SATURATED_RED).scaleSize(3F))
                .setMovementData(flyingSpeed * 1.2D)
                .build();
        DanmakuManager manager = DanmakuManager.get(mob.level());
        manager.spawn(List.of(manager.create(template)));
        charge = 0;
    }

    private void moveAround(Mob mob) {
        if (!isCounterStart()) {
            return;
        }
        if (cooldown > 0) {
            cooldown--;
        }
        if (cooldown != 0) {
            return;
        }
        if (mob.getRandom().nextInt(3) == 0) {
            cooldown = 3;
            charge = 1;
            chargeSphere(mob);
        } else if (mob instanceof PathfinderMob pathfinder) {
            Vec3 wanted = FlyingRandomPos.getPos(pathfinder, 4, 1);
            if (wanted != null) {
                Path path = mob.getNavigation().createPath(wanted.x, wanted.y, wanted.z, 0);
                if (path != null && mob.getNavigation().moveTo(path, 1D)) {
                    cooldown = 2;
                }
            }
        }
    }

    private void chargeSphere(Mob mob) {
        TouhouHelper.chargeSphere(mob, 150 * charge, 2D, 5D, 1F, 0.1F, 0.1F, 40);
    }

    @Override
    public void dropLoot(DamageSource source) {
        Mob mob = entity();
        ItemStack stack = new ItemStack(KekkaiItems.DANMAKU.get(), mob.getRandom().nextInt(5) + 1);
        ItemDanmaku.setAmount(stack, mob.getRandom().nextInt(5) + 1);
        ItemDanmaku.setSpeed(stack, 0.4D);
        ItemDanmaku.setPattern(stack, ItemDanmaku.Pattern.RANDOM_RING);
        SHOT.writeToItemStack(stack);
        ItemDanmaku.setCustom(stack, true);
        mob.spawnAtLocation(stack);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = super.serializeNBT();
        tag.putInt("cooldown", cooldown);
        tag.putInt("charge", charge);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        super.deserializeNBT(tag);
        cooldown = tag.getInt("cooldown");
        charge = tag.getInt("charge");
    }
}
