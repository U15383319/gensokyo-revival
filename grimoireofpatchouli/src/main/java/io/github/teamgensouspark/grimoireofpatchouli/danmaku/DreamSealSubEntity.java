// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.danmaku;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.subentity.BuiltinSubEntities;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Reimu's Fantasy Seal orbs. They chase their target, leave a red trail, and explode on impact, blinding and slowing
 * what they hit.
 */
public class DreamSealSubEntity extends BuiltinSubEntities.Homing {

    @Override
    public void tick(Danmaku danmaku) {
        if (danmaku.level().isClientSide && danmaku.ticksExisted() % 5 == 0) {
            danmaku.level().addParticle(DustParticleOptions.REDSTONE, danmaku.pos().x(), danmaku.pos().y(),
                    danmaku.pos().z(), 0, 0, 0);
        }
        super.tick(danmaku);
    }

    private static void explode(Danmaku danmaku, float strength) {
        if (!danmaku.level().isClientSide) {
            danmaku.level().explode(null, danmaku.pos().x(), danmaku.pos().y(), danmaku.pos().z(), strength,
                    Level.ExplosionInteraction.NONE);
        }
    }

    @Override
    protected void impactBlock(Danmaku danmaku, AABB blockBox, BlockState state) {
        super.impactBlock(danmaku, blockBox, state);
        explode(danmaku, 1 + rand.nextFloat());
    }

    @Override
    protected void impactEntity(Danmaku danmaku, Entity entity) {
        super.impactEntity(danmaku, entity);
        explode(danmaku, 1);
        if (entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 160));
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 2));
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 2));
        }
    }
}
