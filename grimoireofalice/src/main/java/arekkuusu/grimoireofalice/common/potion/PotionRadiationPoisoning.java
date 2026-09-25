/*
 * This class was created by <ArekkuusuJerii>. It's distributed as
 * part of the Grimoire Of Alice Mod. Get the Source Code in github:
 * https://github.com/ArekkuusuJerii/Grimoire-Of-Alice
 *
 * Grimoire Of Alice is Open Source and distributed under the
 * Grimoire Of Alice license: https://github.com/ArekkuusuJerii/Grimoire-Of-Alice/blob/master/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2. See NOTICE.
 */
package arekkuusu.grimoireofalice.common.potion;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class PotionRadiationPoisoning extends MobEffect {

	public PotionRadiationPoisoning() {
		super(MobEffectCategory.HARMFUL, 0xB934E4);
		addAttributeModifier(Attributes.ATTACK_DAMAGE, "22652B89-116E-49DC-9B6B-9971189B5CE5", 0.0D,
				AttributeModifier.Operation.ADDITION);
	}

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
		if(entity.getHealth() > 1.0F) {
			entity.hurt(entity.damageSources().magic(), 2.0F);
		}
		if(entity instanceof Player player) {
			player.causeFoodExhaustion(0.025F * (float) (amplifier + 1));
		}
		entity.setSecondsOnFire(100);
	}

	@Override
	public void removeAttributeModifiers(LivingEntity entity, AttributeMap attributes, int amplifier) {
		super.removeAttributeModifiers(entity, attributes, amplifier);
		entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 500));
	}

	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
		return duration % 4 == 0;
	}

	@Override
	public double getAttributeModifierValue(int amplifier, AttributeModifier modifier) {
		return -4.0D * (double) (amplifier + 1);
	}
}
