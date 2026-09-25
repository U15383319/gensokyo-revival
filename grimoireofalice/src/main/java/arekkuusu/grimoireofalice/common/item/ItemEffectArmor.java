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
package arekkuusu.grimoireofalice.common.item;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Armor that keeps one effect on its wearer, like the toyosatomimi hat. Replaces {@code ItemToyosatomimiHat}.
 */
public class ItemEffectArmor extends ItemBaseArmor {

	private final MobEffect effect;
	private final int duration;
	private final int amplifier;

	public ItemEffectArmor(ArmorMaterial material, ArmorItem.Type type, String texture, MobEffect effect, int duration,
						   int amplifier, Item.Properties properties) {
		super(material, type, texture, properties);
		this.effect = effect;
		this.duration = duration;
		this.amplifier = amplifier;
	}

	@SuppressWarnings("removal")
	@Override
	public void onArmorTick(ItemStack stack, Level level, Player player) {
		if(!level.isClientSide) {
			player.addEffect(new MobEffectInstance(effect, duration, amplifier));
		}
	}
}
