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
package net.katsstuff.journeytogensokyo.entity.living;

import io.github.teamgensouspark.kekkai.character.TouhouSpecies;
import io.github.teamgensouspark.kekkai.entity.living.DanmakuAlly;
import io.github.teamgensouspark.kekkai.entity.living.DanmakuMob;
import io.github.teamgensouspark.kekkai.entity.living.ai.MoveRangedGoal;
import io.github.teamgensouspark.kekkai.entity.living.ai.WanderHoverGoal;
import io.github.teamgensouspark.kekkai.particle.GlowParticleOptions;
import net.katsstuff.journeytogensokyo.phase.JTGPhases;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/**
 * A phantom: a small glowing ghost in one of five colors, trailing motes. It is undead, burns in daylight like a
 * skeleton, and spawns up to two blocks above the ground.
 */
public class EntityPhantom extends DanmakuMob implements DanmakuAlly {

    private static final EntityDataAccessor<Byte> FORM =
            SynchedEntityData.defineId(EntityPhantom.class, EntityDataSerializers.BYTE);

    private static int nextForm;

    public EntityPhantom(EntityType<? extends EntityPhantom> type, Level level) {
        super(type, level);
        xpReward = 3;
        if (!level.isClientSide) {
            nextForm = (nextForm + 1) % 5;
            setForm((byte) nextForm);
        }
        phaseManager.addPhase(JTGPhases.STAGE_ENEMY.get().instantiate(phaseManager));
        phaseManager.currentPhase().init();
        setSpecies(TouhouSpecies.PHANTOM);
    }

    /** 1.12.2 set the flying speed twice, to 0.2 then 0.1. */
    public static AttributeSupplier.Builder createAttributes() {
        return DanmakuMob.createAttributes()
                .add(Attributes.MAX_HEALTH, 2)
                .add(Attributes.FLYING_SPEED, 0.1);
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 2;
    }

    public static int formToColor(byte form) {
        return switch (form) {
            case 0 -> 0xA0A0A0;
            case 1 -> 0xFF1818;
            case 2 -> 0x18FF18;
            case 3 -> 0x180FFF;
            default -> 0xFFFFFF;
        };
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(FORM, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(3, new FleeSunGoal(this, 1D));
        goalSelector.addGoal(4, new MoveRangedGoal(this, 1D, 16F, 12F));
        goalSelector.addGoal(5, new WanderHoverGoal(this, 1D, 120));
        goalSelector.addGoal(6, new RandomStrollGoal(this, 1D, 150));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            burnInDaylight();
            return;
        }
        int color = formToColor(getForm());
        GlowParticleOptions mote = GlowParticleOptions.ofColor(color, 0.4F * 15F, 40);
        for (int i = 0; i < 2; i++) {
            double t = i / 2D;
            level().addParticle(mote, xo + (getX() - xo) * t, 0.2 + yo + (getY() - yo) * t, zo + (getZ() - zo) * t,
                    0.0125 * (random.nextFloat() - 0.5), 0.075 * random.nextFloat(),
                    0.0125 * (random.nextFloat() - 0.5));
        }
    }

    /** Like a skeleton's. */
    private void burnInDaylight() {
        if (!level().isDay()) {
            return;
        }
        float brightness = getLightLevelDependentMagicValue();
        BlockPos pos = BlockPos.containing(getX(), Math.round(getY()), getZ());
        if (brightness > 0.5F && random.nextFloat() * 30F < (brightness - 0.4F) * 2F && level().canSeeSky(pos)) {
            setSecondsOnFire(8);
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, tag);
        SpawnGroupData group;
        if (result instanceof EntityFairy.FormGroupData shared) {
            setForm(shared.form());
            group = shared;
        } else {
            group = new EntityFairy.FormGroupData(getForm());
        }
        BlockPos pos = blockPosition();
        if (level.isEmptyBlock(pos.above(2))) {
            moveTo(getX(), getY() + 2, getZ());
        } else if (level.isEmptyBlock(pos.above())) {
            moveTo(getX(), getY() + 1, getZ());
        }
        return group;
    }

    public byte getForm() {
        return entityData.get(FORM);
    }

    public void setForm(byte form) {
        entityData.set(FORM, form);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("form", getForm());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setForm(tag.getByte("form"));
    }
}
