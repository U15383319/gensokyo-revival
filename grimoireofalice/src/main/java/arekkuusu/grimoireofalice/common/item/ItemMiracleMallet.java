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
import arekkuusu.grimoireofalice.common.entity.EntityMiracleLantern;
import arekkuusu.grimoireofalice.common.event.MalletServerEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Shinmyoumaru's miracle mallet. Using it makes its user, or the player it is used on, small or big again, as long
 * as they are not hungry. Swinging it hits what is in front and throws lanterns.
 */
public class ItemMiracleMallet extends Item {

	public ItemMiracleMallet(Item.Properties properties) {
		super(properties);
	}

	private void useMallet(Player player) {
		if(!player.level().isClientSide) {
			if(!player.getFoodData().needsFood() || player.getAbilities().instabuild) {
				MalletServerEvent.toggle(player);
			} else {
				ItemHints.hint(player, "mallet.hungry");
			}
		}
		// No swing here: the client would send it before the use, and the server would take it for an attacking
		// swing first. The use swings the arm by itself afterwards.
		player.getCooldowns().addCooldown(this, 50);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		useMallet(player);
		return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
		if(target instanceof Player targetPlayer) {
			useMallet(targetPlayer);
		}
		return InteractionResult.sidedSuccess(player.level().isClientSide);
	}

	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
		if(entity instanceof Player player) {
			Level level = player.level();
			level.playSound(player, player.blockPosition(), GrimoireSoundEvents.SIMPLE_BELL.get(), SoundSource.PLAYERS, 1F, 1F);
			if(!player.isShiftKeyDown() && !level.isClientSide && !player.getCooldowns().isOnCooldown(this)) {
				RandomSource rand = player.getRandom();
				Vec3 look = player.getLookAngle();
				level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().move(look.x * 4, 0, look.z * 4).inflate(3D),
						e -> e != player).forEach(e -> e.hurt(player.damageSources().playerAttack(player), 10F + rand.nextInt(10)));
				for(int i = 0; i < 4; i++) {
					EntityMiracleLantern lantern = new EntityMiracleLantern(level, player);
					lantern.shootFromRotation(player, player.getXRot() - (25 + rand.nextInt(20)), player.getYRot(), 0F,
							0.2F + 0.1F * rand.nextInt(3), 3F);
					level.addFreshEntity(lantern);
				}
				player.getCooldowns().addCooldown(this, 15);
			}
		}
		return super.onEntitySwing(stack, entity);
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
