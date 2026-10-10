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

import arekkuusu.grimoireofalice.common.entity.EntityFierySword;
import arekkuusu.grimoireofalice.common.entity.EntityMagicCircle;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

/**
 * Flandre's Laevatein. Held, it keeps its wielder from burning. Using it throws a fiery sword, sneaking it burns a
 * fire charge for a burst of fire danmaku.
 */
public class ItemLaevatein extends ItemBaseSword {

	public ItemLaevatein(Item.Properties properties) {
		super(ModMaterials.NOODLE, properties);
		repairWith(() -> Ingredient.of(Items.BLAZE_ROD));
		enchantability(0);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if(entity instanceof Player player && selected) {
			player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 0, 0));
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		boolean isCreative = player.getAbilities().instabuild;
		if(player.isShiftKeyDown()) {
			int fireCharge = player.getInventory().findSlotMatchingItem(new ItemStack(Items.FIRE_CHARGE));
			if(isCreative || fireCharge >= 0) {
				playShootSound(player);
				if(!level.isClientSide) {
					for(int i = 0; i < 3; i++) {
						DanmakuTemplate danmaku = DanmakuTemplate.builder()
								.setUser(player)
								.setShot(LibShotData.SHOT_SPHERE_DARK.setMainColor(LibColor.COLOR_SATURATED_RED).setSize(2F))
								.setMovementData(0.8D)
								.build();
						DanmakuCreationHelper.createRandomRingShot(danmaku, 5, 10, 5);
					}
					level.addFreshEntity(new EntityMagicCircle(level, player, EntityMagicCircle.EnumTextures.RED_NORMAL, 15));
					if(!isCreative) {
						player.getInventory().removeItem(fireCharge, 1);
					}
					stack.hurtAndBreak(10, player, p -> p.broadcastBreakEvent(hand));
				}
				player.getCooldowns().addCooldown(this, 40);
			} else {
				ItemHints.hint(player, "laevatein.fire_charge");
			}
		} else {
			playShootSound(player);
			if(!level.isClientSide) {
				level.addFreshEntity(new EntityFierySword(level, player));
				stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
			}
			player.getCooldowns().addCooldown(this, 30);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	private static void playShootSound(Player player) {
		player.playSound(SoundEvents.BLAZE_SHOOT, 1F, player.getRandom().nextFloat() * 0.1F + 0.8F);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity user) {
		target.setSecondsOnFire(3 + user.getRandom().nextInt(3));
		return super.hurtEnemy(stack, target, user);
	}
}
