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

import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Kaguya's jeweled branch of Hourai. It grows up to five jewels, faster the more experience its holder has. Letting
 * go shoots a ring of crystals for one jewel, sneaking fires all of them at once. It also lets its holder fly.
 */
public class ItemJeweledHourai extends ItemJeweled {

	public static final short MAX_JEWELS = 5;

	private static final int[] COLORS = {
			LibColor.COLOR_SATURATED_GREEN,
			LibColor.COLOR_SATURATED_YELLOW,
			LibColor.COLOR_SATURATED_MAGENTA,
			LibColor.COLOR_SATURATED_RED,
			LibColor.COLOR_SATURATED_BLUE
	};

	public ItemJeweledHourai(Item.Properties properties) {
		super(properties);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if(!level.isClientSide && entity instanceof Player player) {
			short jewels = getJewels(stack);
			int i = Mth.clamp(player.experienceLevel * 2, 0, 150);
			if(jewels < MAX_JEWELS && entity.tickCount % (200 - i) == 0) {
				setJewels(stack, (short) Mth.clamp(jewels + 1, 0, MAX_JEWELS));
			}
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		target.hurt(attacker.damageSources().thorns(attacker), 5);
		return true;
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(!level.isClientSide) {
			short jewels = getJewels(stack);
			if(jewels < 1 && entity instanceof Player player) {
				ItemHints.hint(player, "jeweled.no_jewels");
			}
			if(jewels >= 1) {
				int timeUsed = Math.min(getUseDuration(stack) - timeLeft, 30);
				RandomSource rand = entity.getRandom();
				if(!entity.isShiftKeyDown()) {
					DanmakuTemplate danmaku = DanmakuTemplate.builder()
							.setUser(entity)
							.setShot(LibShotData.SHOT_CRYSTAL1.setMainColor(COLORS[rand.nextInt(COLORS.length)]).setDamage(5F))
							.setMovementData(0.8D)
							.build();
					DanmakuCreationHelper.createRingShot(danmaku, timeUsed, timeUsed * 0.5F, 15, 0D);
					addJewels(stack, (short) -1);
				} else {
					for(int i = 0; i < jewels; i++) {
						DanmakuTemplate danmaku = DanmakuTemplate.builder()
								.setUser(entity)
								.setShot(LibShotData.SHOT_CRYSTAL1.setSize(0.4F).setMainColor(COLORS[rand.nextInt(COLORS.length)])
										.setDamage(5F).setDelay(i))
								.setMovementData(0.8D)
								.build();
						DanmakuCreationHelper.createRingShot(danmaku, timeUsed, 1 + timeUsed * 0.75F * ((float) i / (float) jewels), 15F, 0D);
					}
					setJewels(stack, (short) 0);
				}
			}
		}
		level.playSound(null, entity.getX() + 0.5D, entity.getY() + 0.5D, entity.getZ() + 0.5D,
				SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, entity.getRandom().nextFloat() * 0.4F + 0.8F);
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return ItemHints.barWidth(getJewels(stack), MAX_JEWELS);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return 0xFF7FD4;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BLOCK;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 500;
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
