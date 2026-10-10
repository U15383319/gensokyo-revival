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

import arekkuusu.grimoireofalice.common.entity.EntityMiracleCircle;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Sanae's gohei. Holding it down is praying, which gathers charge, see {@link EntityMiracleCircle}. Swinging it
 * performs the selected miracle if there is enough charge. Sneak and use it to pick another miracle.
 */
public class ItemSanaeGohei extends Item {

	public static final int MAX_CHARGE = 30;
	private static final String MODE = "GoheiMode";
	private static final String CHARGE = "GoheiCharge";

	public ItemSanaeGohei(Item.Properties properties) {
		super(properties);
	}

	public static EnumMiracle getMode(ItemStack stack) {
		EnumMiracle[] modes = EnumMiracle.values();
		int index = stack.getTag() == null ? 0 : stack.getTag().getByte(MODE);
		return modes[Math.floorMod(index, modes.length)];
	}

	private static Component modeName(EnumMiracle mode) {
		return Component.translatable("grimoire.tooltip.sanae_gohei_mode_" + mode + ".name");
	}

	public static int getCharge(ItemStack stack) {
		return stack.getTag() == null ? 0 : stack.getTag().getInt(CHARGE);
	}

	public static void setCharge(ItemStack stack, int charge) {
		stack.getOrCreateTag().putInt(CHARGE, charge);
	}

	public static void addCharge(ItemStack stack, int charge) {
		setCharge(stack, Math.min(MAX_CHARGE, getCharge(stack) + charge));
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.translatable(getDescriptionId(stack)).append(" :").append(modeName(getMode(stack)));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if(player.isShiftKeyDown()) {
			stack.getOrCreateTag().putByte(MODE, (byte) ((getMode(stack).ordinal() + 1) % EnumMiracle.values().length));
			if(!level.isClientSide) {
				player.displayClientMessage(Component.translatable("grimoire.tooltip.sanae_gohei_mode_header.name")
						.append(modeName(getMode(stack))), true);
			}
		} else {
			if(!level.isClientSide) {
				level.addFreshEntity(new EntityMiracleCircle(level, player, stack));
			}
			player.startUsingItem(hand);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public void onUseTick(Level level, LivingEntity user, ItemStack stack, int count) {
		for(int i = 0; i < 2; ++i) {
			level.addParticle(DustParticleOptions.REDSTONE,
					user.getX() + (level.random.nextDouble() - 0.5D) * user.getBbWidth(),
					user.getY() + level.random.nextDouble() * user.getBbHeight() - 0.25D,
					user.getZ() + (level.random.nextDouble() - 0.5D) * user.getBbWidth(),
					(level.random.nextDouble() - 0.5D) * 2.0D, -level.random.nextDouble(), (level.random.nextDouble() - 0.5D) * 2.0D);
		}
	}

	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
		if(entity instanceof Player player && !player.level().isClientSide && !player.isShiftKeyDown()
				&& !player.getCooldowns().isOnCooldown(this)) {
			Miracles.Miracle miracle = getMode(stack).behavior;
			int charge = getCharge(stack);
			String blocked = miracle.blocked(player);
			if(charge < miracle.required()) {
				ItemHints.hint(player, "sanae.faith", modeName(getMode(stack)), miracle.required(), charge);
			} else if(blocked != null) {
				ItemHints.hint(player, "sanae." + blocked);
			} else {
				int used = miracle.execute(this, charge, player);
				if(used == 0 && miracle.nothingDone() != null) {
					ItemHints.hint(player, "sanae." + miracle.nothingDone());
				}
				setCharge(stack, charge - used);
			}
		}
		return true;
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(entity instanceof Player player) {
			player.getCooldowns().addCooldown(this, 25);
		}
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.NONE;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 2000;
	}

	/** The charge, which 1.12.2 never showed. */
	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return ItemHints.barWidth(getCharge(stack), MAX_CHARGE);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return 0x7FD4FF;
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}

	public enum EnumMiracle {
		CLEAR(Miracles.CLEAR),
		WIND(Miracles.WIND),
		HEAL(Miracles.HEAL),
		POTIONS(Miracles.POTIONS),
		RAIN(Miracles.RAIN),
		THUNDER(Miracles.THUNDER),
		SOIL(Miracles.SOIL),
		TIME(Miracles.TIME),
		TESTIFICATE(Miracles.TESTIFICATE);

		private final Miracles.Miracle behavior;

		EnumMiracle(Miracles.Miracle behavior) {
			this.behavior = behavior;
		}

		@Override
		public String toString() {
			return behavior.getName();
		}
	}
}
