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

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * A food with something extra after eating, like 1.12.2's {@code onFoodEaten}.
 */
public class ItemModFood extends Item {

	private final UseAnim animation;
	private final Consumer<LivingEntity> onEaten;

	public ItemModFood(UseAnim animation, Consumer<LivingEntity> onEaten, Item.Properties properties) {
		super(properties);
		this.animation = animation;
		this.onEaten = onEaten;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		ItemStack result = super.finishUsingItem(stack, level, entity);
		if(!level.isClientSide) {
			onEaten.accept(entity);
		}
		return result;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return animation;
	}
}
