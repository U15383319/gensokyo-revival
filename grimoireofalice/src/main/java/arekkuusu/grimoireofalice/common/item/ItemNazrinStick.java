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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Nazrin's dowsing rods come in two shapes. Holding one of each, sneaking and using them, and letting go, blows up
 * the ground all around. It costs a piece of coal, or wear on the rods for players above level 30.
 */
public class ItemNazrinStick extends ItemBaseSword {

	public static final String TYPE = "type";

	public ItemNazrinStick(Item.Properties properties) {
		super(Tiers.STONE, properties);
		enchantability(0);
	}

	public static ItemStack withType(Item item, byte type) {
		ItemStack stack = new ItemStack(item);
		stack.getOrCreateTag().putByte(TYPE, type);
		return stack;
	}

	public static byte getType(ItemStack stack) {
		return stack.getTag() == null ? 0 : stack.getTag().getByte(TYPE);
	}

	@Override
	public String getDescriptionId(ItemStack stack) {
		return getDescriptionId() + "." + getType(stack);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		boolean canPay = player.getAbilities().instabuild || player.getInventory().contains(new ItemStack(Items.COAL))
				|| player.experienceLevel > 30;
		if(player.isShiftKeyDown() && isHoldingBothHands(player) && canPay) {
			player.startUsingItem(hand);
			return InteractionResultHolder.consume(stack);
		}
		if(player.isShiftKeyDown()) {
			ItemHints.hint(player, isHoldingBothHands(player) ? "nazrin_stick.cost" : "nazrin_stick.both_hands");
		}
		return InteractionResultHolder.fail(stack);
	}

	@Override
	public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int count) {
		if(!level.isClientSide) {
			entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
		}
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(!(entity instanceof Player player)) {
			return;
		}
		if(!player.getAbilities().instabuild) {
			if(player.experienceLevel > 30) {
				stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
			} else {
				int coal = player.getInventory().findSlotMatchingItem(new ItemStack(Items.COAL));
				if(coal >= 0) {
					player.getInventory().removeItem(coal, 1);
				}
			}
		}
		player.getCooldowns().addCooldown(this, 50);
		if(!level.isClientSide) {
			level.addFreshEntity(new EntityMagicCircle(level, player, EntityMagicCircle.EnumTextures.RED_NORMAL, 50));
			for(int dx = -1; dx <= 1; dx++) {
				for(int dz = -1; dz <= 1; dz++) {
					if(dx != 0 || dz != 0) {
						level.explode(player, player.getX() + dx * 5.0, player.getY(), player.getZ() + dz * 5.0, 2.5F,
								Level.ExplosionInteraction.NONE);
					}
				}
			}
		}
	}

	private static boolean isHoldingBothHands(Player player) {
		ItemStack main = player.getMainHandItem();
		ItemStack off = player.getOffhandItem();
		return main.getItem() instanceof ItemNazrinStick && off.getItem() instanceof ItemNazrinStick && getType(main) != getType(off);
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.NONE;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 72_000;
	}
}
