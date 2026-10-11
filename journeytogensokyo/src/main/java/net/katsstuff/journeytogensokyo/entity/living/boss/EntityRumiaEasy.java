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
package net.katsstuff.journeytogensokyo.entity.living.boss;

import io.github.teamgensouspark.kekkai.KekkaiConfig;
import io.github.teamgensouspark.kekkai.character.TouhouCharacter;
import io.github.teamgensouspark.kekkai.character.TouhouSpecies;
import io.github.teamgensouspark.kekkai.entity.living.DanmakuBoss;
import io.github.teamgensouspark.kekkai.entity.living.DanmakuMob;
import io.github.teamgensouspark.kekkai.entity.living.ai.MoveRangedGoal;
import io.github.teamgensouspark.kekkai.entity.living.ai.WanderHoverGoal;
import io.github.teamgensouspark.kekkai.phase.KekkaiPhases;
import io.github.teamgensouspark.kekkai.phase.Phase;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import net.katsstuff.journeytogensokyo.phase.JTGPhases;
import net.katsstuff.journeytogensokyo.spellcard.JTGSpellcards;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Rumia, the easy version of her fight. She hides from the sun, and goes through her warm-ups and spellcards one
 * health bar each: Night Bird and Demarcation, and on hard and lunatic also Moonlight Ray.
 */
public class EntityRumiaEasy extends DanmakuBoss {

    public EntityRumiaEasy(EntityType<? extends EntityRumiaEasy> type, Level level) {
        super(type, level);
        setSpecies(TouhouSpecies.YOUKAI);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return DanmakuMob.createAttributes()
                .add(Attributes.MAX_HEALTH, 40)
                .add(Attributes.FLYING_SPEED, 0.3)
                .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    @Override
    protected List<Phase> createPhases() {
        Phase warmup1 = JTGPhases.RUMIA_EASY_WARMUP_1.get().instantiate(phaseManager);
        Phase warmup2 = JTGPhases.RUMIA_EASY_WARMUP_2.get().instantiate(phaseManager);
        Phase warmup3 = JTGPhases.RUMIA_EASY_WARMUP_3.get().instantiate(phaseManager);
        Phase nightBird = spellcard(JTGSpellcards.NIGHT_BIRD.get());
        Phase demarcation = spellcard(JTGSpellcards.DEMARCATION.get());
        return switch (KekkaiConfig.COMMON.danmakuLevel.get()) {
            case EASY, NORMAL -> List.of(warmup1, warmup2, nightBird, warmup3, demarcation);
            default -> List.of(warmup1, spellcard(JTGSpellcards.MOONLIGHT_RAY.get()), warmup2, nightBird, warmup3,
                    demarcation);
        };
    }

    private Phase spellcard(Spellcard spellcard) {
        return KekkaiPhases.SPELLCARD.get().instantiate(phaseManager, spellcard);
    }

    @Override
    public TouhouCharacter character() {
        return TouhouCharacter.RUMIA;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FleeSunGoal(this, 1D));
        goalSelector.addGoal(2, new MoveRangedGoal(this, 1D, 24F, 16F));
        goalSelector.addGoal(4, new WanderHoverGoal(this, 1D, 120));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 1D, 150));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 24F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }
}
