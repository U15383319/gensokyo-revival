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
package arekkuusu.grimoireofalice.common.item.masks;

import arekkuusu.grimoireofalice.common.item.ISpecialArmor;
import arekkuusu.grimoireofalice.common.item.ItemBaseArmor;
import arekkuusu.grimoireofalice.common.item.ModMaterials;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Predicate;

/**
 * One of Kokoro's masks. Wearing it gives effects, and better ones for players above a level. Each mask has a
 * weakness: damage of that kind hurts the wearer ten times more, and the mask too.
 *
 * <p>In 1.12.2 each mask was its own class, they only differed in these numbers.
 */
public class ItemModMask extends ItemBaseArmor implements ISpecialArmor {

	public static final Predicate<DamageSource> MAGIC = s -> s.is(DamageTypes.MAGIC) || s.is(DamageTypes.INDIRECT_MAGIC);
	public static final Predicate<DamageSource> FIRE = s -> s.is(DamageTypeTags.IS_FIRE);
	public static final Predicate<DamageSource> EXPLOSION = s -> s.is(DamageTypeTags.IS_EXPLOSION);
	public static final Predicate<DamageSource> PROJECTILE_OR_EXPLOSION =
			s -> s.is(DamageTypeTags.IS_PROJECTILE) || s.is(DamageTypeTags.IS_EXPLOSION);
	public static final Predicate<DamageSource> WITHER = s -> s.is(DamageTypes.WITHER);
	public static final Predicate<DamageSource> NONE = s -> false;

	private final int level;
	private final List<Effect> lowLevel;
	private final List<Effect> highLevel;
	private final Predicate<DamageSource> weakness;

	/**
	 * @param level Players above this level get the {@code highLevel} effects.
	 */
	public ItemModMask(String texture, int level, List<Effect> lowLevel, List<Effect> highLevel, Predicate<DamageSource> weakness,
					   Item.Properties properties) {
		super(ModMaterials.Armor.MASK, ArmorItem.Type.HELMET, texture, properties);
		this.level = level;
		this.lowLevel = lowLevel;
		this.highLevel = highLevel;
		this.weakness = weakness;
	}

	@SuppressWarnings("removal")
	@Override
	public void onArmorTick(ItemStack stack, Level world, Player player) {
		if(!world.isClientSide) {
			(player.experienceLevel <= level ? lowLevel : highLevel).forEach(e -> e.apply(player));
		}
	}

	@Override
	public float onWearerHurt(LivingEntity wearer, ItemStack armor, DamageSource source, float damage) {
		if(weakness.test(source)) {
			wearer.hurt(wearer.damageSources().generic(), damage * 10);
			armor.hurtAndBreak((int) (damage * 10), wearer, e -> e.broadcastBreakEvent(getEquipmentSlot()));
		}
		return damage;
	}

	@Override
	public boolean isRepairable(ItemStack stack) {
		return false;
	}

	@Override
	public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
		return false;
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}

	/** An effect given each tick. A duration of 0 lasts until the next tick, like in 1.12.2. */
	public record Effect(MobEffect effect, int duration, int amplifier) {

		public void apply(LivingEntity entity) {
			entity.addEffect(new MobEffectInstance(effect, duration, amplifier));
		}
	}
}
