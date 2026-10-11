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
import io.github.teamgensouspark.kekkai.entity.living.ai.WanderHoverGoal;
import net.katsstuff.journeytogensokyo.entity.living.ai.MoveRangedTenguGoal;
import net.katsstuff.journeytogensokyo.phase.JTGPhases;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A crow tengu, fast in the air. It lives in the mountains, also on snowy grass. */
public class EntityTenguCrow extends EntityBigBird {

    public EntityTenguCrow(EntityType<? extends EntityTenguCrow> type, Level level) {
        super(type, level);
        phaseManager.addPhase(JTGPhases.TENGU.get().instantiate(phaseManager));
        phaseManager.currentPhase().init();
        setSpecies(TouhouSpecies.YOUKAI_TENGU_CROW);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityBigBird.createAttributes().add(Attributes.FLYING_SPEED, 1);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MoveRangedTenguGoal(this, 1D, 24F));
        goalSelector.addGoal(4, new WanderHoverGoal(this, 1D, 120));
        goalSelector.addGoal(6, new RandomStrollGoal(this, 1D, 200));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 24F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }
}
