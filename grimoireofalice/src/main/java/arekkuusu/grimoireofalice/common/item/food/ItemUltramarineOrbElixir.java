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

import arekkuusu.grimoireofalice.common.entity.EntityMagicCircle;
import arekkuusu.grimoireofalice.common.potion.ModPotions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * The ultramarine orb elixir brings its drinker back from death once while it lasts, see the elixir effect.
 */
public class ItemUltramarineOrbElixir extends Item {

	public static final FoodProperties FOOD = new FoodProperties.Builder().nutrition(0).saturationMod(0).alwaysEat().build();

	public ItemUltramarineOrbElixir(Item.Properties properties) {
		super(properties.food(FOOD));
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		ItemStack result = super.finishUsingItem(stack, level, entity);
		if(entity instanceof Player player) {
			player.playSound(SoundEvents.PLAYER_BURP, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
			if(!level.isClientSide) {
				player.addEffect(new MobEffectInstance(ModPotions.ELIXIR.get(), 1000, 0));
				level.addFreshEntity(new EntityMagicCircle(level, player, EntityMagicCircle.EnumTextures.RED_NORMAL, 1000));
			}
			player.getCooldowns().addCooldown(this, 50);
		}
		return result;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.DRINK;
	}
}
