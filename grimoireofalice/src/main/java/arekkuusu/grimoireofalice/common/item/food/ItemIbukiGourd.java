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
package arekkuusu.grimoireofalice.common.item.food;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Suika's gourd never runs out of sake. Yuugi's sake works the same, only stronger.
 */
public class ItemIbukiGourd extends ItemDrink {

	private final int strength;
	private final boolean nausea;

	/**
	 * @param strength The strength amplifier, 1 for the gourd and 5 for Yuugi's sake.
	 * @param nausea If drinking also makes dizzy.
	 */
	public ItemIbukiGourd(int strength, boolean nausea, Item.Properties properties) {
		super(properties);
		this.strength = strength;
		this.nausea = nausea;
	}

	@Override
	protected ItemStack onDrunk(ItemStack stack, Level level, LivingEntity entity) {
		if(entity instanceof Player player) {
			player.playSound(SoundEvents.PLAYER_BURP, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
			if(!level.isClientSide) {
				if(nausea) {
					player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 4800, 0));
				}
				player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 4800, strength));
			}
			player.getCooldowns().addCooldown(this, 50);
		}
		return stack;
	}
}
