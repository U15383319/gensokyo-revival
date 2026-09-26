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
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * The red stone of Aja focuses sunlight. Charged for half a second, it fires a laser, with rings of light when
 * under the open sky. The more experienced its user, the less it wears.
 */
public class ItemRedStoneofAja extends Item {

	public ItemRedStoneofAja(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.playSound(SoundEvents.ARMOR_EQUIP_LEATHER, 1F, 1F);
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(timeLeft > 90) {
			return;
		}
		if(!level.isClientSide) {
			boolean sky = level.canSeeSky(entity.blockPosition());
			DanmakuManager.get(level).spawn(DanmakuTemplate.builder()
					.setUser(entity)
					.setShot(LibShotData.SHOT_POINTED_LASER.setSizeZ(4))
					.setMovementData(sky ? 3D : 4D)
					.build());
			if(sky) {
				for(int i = 0; i < 4; i++) {
					DanmakuTemplate circle = DanmakuTemplate.builder()
							.setUser(entity)
							.setShot(LibShotData.SHOT_CIRCLE.setSize(1.5F).setDelay(i * 2))
							.setMovementData(3D)
							.build();
					DanmakuCreationHelper.createWideShot(circle, 2, 15, 0, 1F);
				}
			}
			if(entity instanceof Player player) {
				int xp = player.experienceLevel;
				if(xp == 0 || player.getRandom().nextInt(xp) == 0) {
					stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
				}
			}
		}
		entity.playSound(GrimoireSoundEvents.POWER_UP.get(), 0.2F, 1F);
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 100;
	}
}
