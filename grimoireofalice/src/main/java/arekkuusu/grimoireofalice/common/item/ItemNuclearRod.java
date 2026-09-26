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

import arekkuusu.grimoireofalice.api.sound.GrimoireSoundEvents;
import arekkuusu.grimoireofalice.common.danmaku.GOADanmaku;
import arekkuusu.grimoireofalice.common.potion.ModPotions;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Utsuho's control rod. Holding it with her boots and wings on poisons everything around with radiation. Letting go
 * shoots a big sun that pushes its user back, sneaking fires a circle of them, or a sphere with the full set.
 */
public class ItemNuclearRod extends Item {

	public ItemNuclearRod(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void onUseTick(Level level, LivingEntity living, ItemStack stack, int count) {
		if(!level.isClientSide && hasFullSet(living)) {
			for(LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(5), e -> e != living)) {
				entity.addEffect(new MobEffectInstance(ModPotions.RADIATION_POISONING.get(), 100));
			}
		}
		if(count % 50 == 0) {
			living.playSound(GrimoireSoundEvents.CAUTION.get(), 0.2F, 0F);
		}
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(entity instanceof Player player) {
			player.getCooldowns().addCooldown(this, 15);
		}
		int timeUsed = getUseDuration(stack) - timeLeft;
		if(timeUsed < 20) {
			return;
		}
		entity.playSound(GrimoireSoundEvents.WAVE.get(), 0.2F, 1F);
		if(!level.isClientSide) {
			ShotData sun = GOADanmaku.sun().setMainColor(LibColor.COLOR_SATURATED_RED).setSize(5);
			if(entity.isShiftKeyDown()) {
				DanmakuTemplate danmaku = DanmakuTemplate.builder()
						.setUser(entity)
						.setMovementData(0.5F)
						.setShot(sun)
						.build();
				if(hasFullSet(entity)) {
					DanmakuCreationHelper.createSphereShot(danmaku, 4, 5, entity.getXRot(), 1D);
				} else {
					DanmakuCreationHelper.createCircleShot(danmaku, 5, entity.getXRot(), 1D);
				}
			} else {
				DanmakuManager.get(level).spawn(DanmakuTemplate.builder()
						.setUser(entity)
						.setShot(sun)
						.setMovementData(1F)
						.build());
				entity.setDeltaMovement(entity.getDeltaMovement().subtract(entity.getLookAngle()));
				entity.hurtMarked = true;
			}
		}
	}

	private static boolean hasFullSet(LivingEntity entity) {
		return entity.getItemBySlot(EquipmentSlot.FEET).is(ModItems.NUCLEAR_BOOTS.get())
				&& entity.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.UTSUHO_WINGS.get());
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 50;
	}
}
