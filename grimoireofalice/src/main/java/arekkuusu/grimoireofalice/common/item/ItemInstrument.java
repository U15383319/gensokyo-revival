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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/**
 * The instruments of the Prismriver sisters. Playing them fills the air with notes. The violin, piano and trumpet
 * were subclasses, now they differ by the numbers given here.
 *
 * @param velocity How fast the notes fly.
 * @param size     How wide the notes spread, in degrees.
 * @param distance How far from the player the notes appear.
 */
public class ItemInstrument extends Item {

	private static final int[] COLORS = {
			LibColor.COLOR_SATURATED_GREEN,
			LibColor.COLOR_SATURATED_YELLOW,
			LibColor.COLOR_SATURATED_RED,
			LibColor.COLOR_SATURATED_BLUE,
			LibColor.COLOR_SATURATED_CYAN
	};

	private final double velocity;
	private final float size;
	private final double distance;
	private final Supplier<Ingredient> repair;

	public ItemInstrument(double velocity, float size, double distance, Supplier<Ingredient> repair, Item.Properties properties) {
		super(properties);
		this.velocity = velocity;
		this.size = size;
		this.distance = distance;
		this.repair = repair;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int count) {
		if(entity instanceof Player && count % 2 == 0) {
			level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.NOTE_BLOCK_HARP.get(),
					SoundSource.RECORDS, 0.5F, 1F);
			if(!level.isClientSide) {
				int color = COLORS[entity.getRandom().nextInt(COLORS.length)];
				DanmakuTemplate danmaku = DanmakuTemplate.builder()
						.setUser(entity)
						.setMovementData(velocity)
						.setShot(LibShotData.SHOT_NOTE1.setMainColor(color))
						.build();
				DanmakuCreationHelper.createRandomRingShot(danmaku, 1, size, distance);
			}
		}
		if(count % 10 == 0 && !level.isClientSide) {
			stack.hurtAndBreak(1, entity, e -> e.broadcastBreakEvent(e.getUsedItemHand()));
		}
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(entity instanceof Player player && !player.getAbilities().instabuild) {
			player.getCooldowns().addCooldown(this, 15);
		}
	}

	@Override
	public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
		return this.repair.get().test(repair);
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.NONE;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 500;
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}
}
