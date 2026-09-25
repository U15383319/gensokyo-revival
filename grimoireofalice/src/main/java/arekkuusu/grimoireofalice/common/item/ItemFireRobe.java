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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * The robe of the fire rat. It puts out fires on its wearer and absorbs up to 10 damage per hit, without wearing
 * out. A glowing wearer is exposed though: the robe does not protect and wears out ten times as fast.
 *
 * <p>It does not burn as a dropped item, that is the fire resistant item property now.
 */
public class ItemFireRobe extends ItemBaseArmor implements ISpecialArmor {

	public ItemFireRobe(Item.Properties properties) {
		super(ModMaterials.Armor.FIRE_LEATHER, ArmorItem.Type.CHESTPLATE, "fire_robe", properties);
	}

	private static void extinguishEffect(LivingEntity target) {
		target.clearFire();
		if(target.level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.LARGE_SMOKE, target.getX(), target.getY(), target.getZ(), 8, 0.5, 1, 0.5, 0);
		}
	}

	private static boolean isActive(LivingEntity target) {
		return target.hasEffect(MobEffects.GLOWING);
	}

	@SuppressWarnings("removal")
	@Override
	public void onArmorTick(ItemStack stack, Level level, Player player) {
		if(!level.isClientSide && player.isOnFire() && !isActive(player)) {
			extinguishEffect(player);
		}
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity user) {
		if(target instanceof Player) {
			extinguishEffect(target);
		} else {
			target.setSecondsOnFire(10);
		}
		return true;
	}

	@Override
	public float onWearerHurt(LivingEntity wearer, ItemStack armor, DamageSource source, float damage) {
		if(isActive(wearer)) {
			// Directly, since damageItem blocks the normal armor damage
			armor.setDamageValue(armor.getDamageValue() + (int) Math.max(1, damage * 10));
			if(armor.getDamageValue() >= armor.getMaxDamage()) {
				wearer.broadcastBreakEvent(getEquipmentSlot());
				armor.shrink(1);
			}
			return damage;
		}
		return Math.max(0, damage - 10);
	}

	/** The normal armor damage only happens through {@link #onWearerHurt}. */
	@Override
	public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<T> onBroken) {
		return 0;
	}

	@Override
	public boolean isRepairable(ItemStack stack) {
		return false;
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}
}
