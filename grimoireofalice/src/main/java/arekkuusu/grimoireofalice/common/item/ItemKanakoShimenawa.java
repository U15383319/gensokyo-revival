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

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Never wears out and absorbs up to 6 damage per hit. It also lets the wearer fly, see the flying armor.
 */
public class ItemKanakoShimenawa extends ItemBaseArmor implements ISpecialArmor {

	public ItemKanakoShimenawa(Item.Properties properties) {
		super(ModMaterials.Armor.ENSHRINED_SHIMENAWA, ArmorItem.Type.CHESTPLATE, "kanako_shimenawa", properties);
	}

	@SuppressWarnings("removal")
	@Override
	public void onArmorTick(ItemStack stack, Level level, Player player) {
		if(level.isClientSide && player.isInWaterRainOrBubble() && player.tickCount % 4 == 0) {
			RandomSource rand = player.getRandom();
			level.addParticle(ParticleTypes.ENCHANTED_HIT,
					player.getX() + (rand.nextDouble() - 0.5D) * player.getBbWidth(),
					player.getY() + rand.nextDouble() * player.getBbHeight() - 0.25D,
					player.getZ() + (rand.nextDouble() - 0.5D) * player.getBbWidth(),
					(rand.nextFloat() - 0.5D) * 0.2, -rand.nextFloat(), (rand.nextFloat() - 0.5D) * 0.2);
		}
	}

	@Override
	public float onWearerHurt(LivingEntity wearer, ItemStack armor, DamageSource source, float damage) {
		return Math.max(0, damage - 6);
	}

	@Override
	public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<T> onBroken) {
		return 0;
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}
}
