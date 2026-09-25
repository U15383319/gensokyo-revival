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

import arekkuusu.grimoireofalice.common.entity.EntityEllyScythe;
import arekkuusu.grimoireofalice.common.entity.EntityMagicCircle;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Elly's scythe. Charge it and let go while sneaking to throw it, see {@link EntityEllyScythe}. Without sneaking,
 * scales of danmaku burst out of the ground all around.
 */
public class ItemEllyScythe extends ItemBaseSword {

	public ItemEllyScythe(Item.Properties properties) {
		super(ModMaterials.NOODLE, properties);
		noRepair().enchantability(0);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity user) {
		target.hurt(user.damageSources().thorns(user), 5);
		stack.hurtAndBreak(1, user, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		return true;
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
		if(player.isShiftKeyDown()) {
			float seconds = (getUseDuration(stack) - timeLeft) / 20F;
			seconds = (seconds * seconds + seconds * 2.0F) / 3F;
			if(seconds < 0.1F) {
				return;
			}
			boolean critical = false;
			if(seconds > 1.5F) {
				seconds = 1.5F;
				critical = true;
			}
			seconds *= 1.5F;
			if(!level.isClientSide) {
				EntityEllyScythe scythe = new EntityEllyScythe(level, player, stack, seconds);
				scythe.setCritical(critical);
				Vec3 look = player.getLookAngle();
				scythe.setPos(player.getX() + look.x * 1.5F, player.getY() + 1.5, player.getZ() + look.z * 1.5F);
				level.addFreshEntity(scythe);
			}
			if(!player.getAbilities().instabuild) {
				player.setItemInHand(player.getUsedItemHand(), ItemStack.EMPTY);
			}
		} else if(!level.isClientSide) {
			for(int i = 0; i < 25; i++) {
				spawnGroundDanmaku(player);
			}
			level.addFreshEntity(new EntityMagicCircle(level, player, EntityMagicCircle.EnumTextures.RED_NORMAL, 50));
			player.getCooldowns().addCooldown(this, 50);
		}
	}

	private static void spawnGroundDanmaku(Player player) {
		Level level = player.level();
		double angle = level.random.nextDouble() * Math.PI * 2;
		double distance = level.random.nextDouble() * 16;
		Vec3 source = player.position().add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance);
		Vec3 reach = source.add(0, -16, 0);
		BlockHitResult hit = level.clip(new ClipContext(source, reach, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		Vec3 spawn = hit.getType() != HitResult.Type.MISS ? hit.getLocation() : reach;
		DanmakuManager.get(level).spawn(DanmakuTemplate.builder()
				.setUser(player)
				.setDirection(Vector3.UP)
				.setMovementData(0.2D)
				.setPos(Vector3.of(spawn))
				.setShot(LibShotData.SHOT_SCALE.setMainColor(LibColor.COLOR_SATURATED_RED))
				.build());
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 72_000;
	}
}
