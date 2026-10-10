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

import arekkuusu.grimoireofalice.common.entity.EntityNazrinPendulum;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Hangs Nazrin's pendulum in front of the player, or on the used block. Charging it briefly while holding an ore in
 * the off hand makes it look for that ore only; charging it with an empty off hand looks for all ores again.
 */
public class ItemNazrinPendulum extends Item {

	private static final String ORE = "oreBlock";

	public ItemNazrinPendulum(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(!(entity instanceof Player player)) {
			return;
		}
		if(timeLeft < 40) {
			ItemStack offhand = player.getOffhandItem();
			String ore = offhand.getTags()
					.filter(tag -> tag.location().getNamespace().equals("forge") && tag.location().getPath().startsWith("ores/"))
					.map(tag -> tag.location().toString())
					.findFirst()
					.orElse("");
			stack.getOrCreateTag().putString(ORE, offhand.isEmpty() ? "" : ore);
			if(offhand.isEmpty()) {
				ItemHints.hint(player, "pendulum.everything");
			} else if(ore.isEmpty()) {
				ItemHints.hint(player, "pendulum.not_ore", offhand.getHoverName());
			} else {
				ItemHints.hint(player, "pendulum.tuned", ore);
			}
			return;
		}
		if(!level.isClientSide) {
			level.addFreshEntity(new EntityNazrinPendulum(level, player, stack, getOre(stack), !player.isShiftKeyDown()));
		}
		player.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1F, level.random.nextFloat() * 0.4F + 0.8F);
		if(!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if(player == null) {
			return InteractionResult.PASS;
		}
		ItemStack stack = context.getItemInHand();
		Level level = context.getLevel();
		if(!level.isClientSide) {
			BlockPos pos = context.getClickedPos();
			EntityNazrinPendulum pendulum = new EntityNazrinPendulum(level, player, stack, getOre(stack), false);
			pendulum.setPos(pos.getX() + 0.5, pos.getY() + 2D, pos.getZ() + 0.5);
			level.addFreshEntity(pendulum);
		}
		player.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1F, level.random.nextFloat() * 0.4F + 0.8F);
		stack.shrink(1);
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	/** Which ore it looks for, which 1.12.2 never showed. */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		String ore = getOre(stack);
		tooltip.add((ore.isEmpty() ? Component.translatable("grimoire.tooltip.pendulum.any")
				: Component.translatable("grimoire.tooltip.pendulum.target", ore)).withStyle(ChatFormatting.GOLD));
	}

	private static String getOre(ItemStack stack) {
		return stack.getTag() == null ? "" : stack.getTag().getString(ORE);
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 80;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}
}
