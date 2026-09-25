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

import arekkuusu.grimoireofalice.common.entity.EntityDragonJewel;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * The jewel from a dragon's neck. Using it fires a spinning ring of crystals for six seconds. Sneak and use it to set
 * the jewel free, see {@link EntityDragonJewel}.
 */
public class ItemDragonJewel extends Item {

	public static final int[] COLORS = {
			LibColor.COLOR_SATURATED_GREEN,
			LibColor.COLOR_SATURATED_YELLOW,
			LibColor.COLOR_SATURATED_MAGENTA,
			LibColor.COLOR_SATURATED_RED,
			LibColor.COLOR_SATURATED_BLUE
	};

	public ItemDragonJewel(Item.Properties properties) {
		super(properties);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if(entity instanceof Player player && player.getCooldowns().isOnCooldown(this) && player.tickCount % 2 == 0) {
			if(!level.isClientSide) {
				int color = COLORS[level.random.nextInt(COLORS.length)];
				DanmakuTemplate template = DanmakuTemplate.builder()
						.setUser(player)
						.setShot(LibShotData.SHOT_CRYSTAL1.setMainColor(color).setDelay(40))
						.setMovementData(0.5F)
						.build();
				float cooldown = player.getCooldowns().getCooldownPercent(this, 0);
				DanmakuCreationHelper.createWideShot(template, 6, 360, 360 * 2 * cooldown, 2);
			} else {
				level.playSound(player, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.1F, 1F);
			}
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if(player.isShiftKeyDown()) {
			spawnJewel(stack, level, player);
		} else {
			player.getCooldowns().addCooldown(this, 120);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if(context.getPlayer() == null) {
			return InteractionResult.PASS;
		}
		spawnJewel(context.getItemInHand(), context.getLevel(), context.getPlayer());
		return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
	}

	private static void spawnJewel(ItemStack stack, Level level, Player player) {
		level.playSound(player, player.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.PLAYERS, 1F, 1F);
		if(!level.isClientSide) {
			level.addFreshEntity(new EntityDragonJewel(level, player));
		}
		if(!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 100;
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}
}
