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
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Shou's lamp. Holding it gathers jewels, up to 500. Letting go while sneaking lights it for as many ticks as it has
 * jewels, then it spends them shooting light around its owner.
 */
public class ItemShouLamp extends ItemJeweled {

	private static final int MAX_LIGHT = 500;

	public ItemShouLamp(Item.Properties properties) {
		super(properties);
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return getJewels(stack) > 0;
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if(!level.isClientSide && entity instanceof Player player && isActive(player, stack)) {
			DanmakuTemplate danmaku = DanmakuTemplate.builder()
					.setUser(player)
					.setMovementData(0.5D, 0.5D, 0.1D)
					.setShot(LibShotData.SHOT_POINTED_LASER_LONG.setMainColor(LibColor.COLOR_SATURATED_YELLOW).setSizeZ(4))
					.build();
			DanmakuCreationHelper.createRandomRingShot(danmaku, 1, 20, 8D);
			player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0));
			addJewels(stack, (short) -1);
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int count) {
		if(!level.isClientSide && getJewels(stack) < MAX_LIGHT && entity instanceof Player) {
			entity.addEffect(new MobEffectInstance(MobEffects.LUCK, 10, 5));
			if(count % 4 == 0) {
				entity.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.1F, 1F);
			}
			addJewels(stack, (short) 1);
		}
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(entity instanceof Player player && !player.isShiftKeyDown() && !isActive(player, stack) && getJewels(stack) > 0) {
			ItemHints.hint(player, "lamp.sneak");
		}
		if(entity instanceof Player player && player.isShiftKeyDown() && !isActive(player, stack)) {
			short jewels = getJewels(stack);
			if(!level.isClientSide) {
				level.addFreshEntity(new EntityMagicCircle(level, player, EntityMagicCircle.EnumTextures.GOLD_STAR_SMALL, jewels));
			}
			player.getCooldowns().addCooldown(this, jewels + 1);
			if(timeLeft < 200) {
				for(LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(4.0D))) {
					mob.addEffect(new MobEffectInstance(MobEffects.LUCK, 125, 5));
					if(!level.isClientSide) {
						level.addFreshEntity(new EntityMagicCircle(level, mob, EntityMagicCircle.EnumTextures.GOLD_STAR_SMALL, jewels * 2));
					}
				}
			}
		}
	}

	/** The light gathered, which 1.12.2 never showed. */
	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return ItemHints.barWidth(getJewels(stack), MAX_LIGHT);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return 0xFFE14D;
	}

	private boolean isActive(Player player, ItemStack stack) {
		return player.getCooldowns().isOnCooldown(this) && getJewels(stack) > 0;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.NONE;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 500;
	}
}
