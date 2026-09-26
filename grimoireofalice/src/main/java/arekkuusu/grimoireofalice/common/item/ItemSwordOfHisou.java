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
import arekkuusu.grimoireofalice.common.ModParticles;
import arekkuusu.grimoireofalice.common.core.handler.ConfigHandler;
import arekkuusu.grimoireofalice.common.core.helper.MiscHelper;
import arekkuusu.grimoireofalice.common.danmaku.GOADanmaku;
import arekkuusu.grimoireofalice.common.entity.EntityMagicCircle;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Tenshi's sword of Hisou. Its owner can charge it to throw suns, or let go early to lock on to the monsters around,
 * which lets its swings strike from afar. Sneaking on the ground shakes it, and high leaves sometimes drop peaches.
 */
public class ItemSwordOfHisou extends ItemSwordOwner {

	public ItemSwordOfHisou(Item.Properties properties) {
		super(ModMaterials.STRONG_GOLD, properties);
		noRepair();
		enchantability(0);
	}

	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
		if(!entity.level().isClientSide && entity instanceof Player player && player.getCooldowns().isOnCooldown(this)) {
			MiscHelper.getEntityLookedAt(player, e -> e != player && e instanceof LivingEntity, 35).ifPresent(e -> {
				LivingEntity target = (LivingEntity) e;
				Vec3 look = player.getLookAngle();
				target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0));
				target.hurt(player.damageSources().magic(), 10);
				target.setDeltaMovement(target.getDeltaMovement().subtract(look.scale(0.5)));
				target.hurtMarked = true;
			});
		}
		return super.onEntitySwing(stack, entity);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void onUseTick(Level level, LivingEntity living, ItemStack stack, int count) {
		if(count > 260 && count % 5 == 0 && level.isClientSide) {
			Vec3 eyes = living.getEyePosition();
			for(Monster monster : level.getEntitiesOfClass(Monster.class, living.getBoundingBox().inflate(20))) {
				Vec3 center = monster.getBoundingBox().getCenter();
				level.addParticle(ModParticles.RED_MIST.get(), center.x, center.y, center.z, eyes.x, eyes.y, eyes.z);
			}
		}
		if(count < 260 && count > 220 && count % 2 == 0) {
			living.playSound(GrimoireSoundEvents.WAVE.get(), 0.2F, 1F);
			if(!level.isClientSide && living instanceof Player player && isOwner(stack, player)) {
				DanmakuTemplate danmaku = DanmakuTemplate.builder()
						.setUser(player)
						.setShot(GOADanmaku.sun().setDamage(5).setSize(1.5F))
						.build();
				DanmakuCreationHelper.createRandomRingShot(danmaku, 2 + player.getRandom().nextInt(3), 5, 0.5D);
			}
		}
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		int timeUsed = getUseDuration(stack) - timeLeft;
		entity.playSound(GrimoireSoundEvents.WAVE.get(), 0.2F, 1F);
		if(!level.isClientSide && entity instanceof Player player && isOwner(stack, player) && timeUsed < 20 && timeUsed > 5) {
			List<Monster> list = level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(20));
			if(!list.isEmpty()) {
				int count = (int) (list.stream().mapToDouble(LivingEntity::getHealth).sum() * 2);
				level.addFreshEntity(new EntityMagicCircle(level, player, EntityMagicCircle.EnumTextures.RED_NORMAL, count));
				player.getCooldowns().addCooldown(this, count);
			}
		}
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if(player == null || !player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}
		Level level = context.getLevel();
		Vec3 hit = context.getClickLocation();
		level.playSound(player, hit.x, hit.y, hit.z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1F, 1F);
		RandomSource rand = player.getRandom();
		for(int t = 0; t < 5; t++) {
			for(int u = 0; u < 10; u++) {
				spawnGround(player, rand.nextDouble(), rand.nextDouble());
				spawnGround(player, -rand.nextDouble(), -rand.nextDouble());
				spawnGround(player, rand.nextDouble(), -rand.nextDouble());
				spawnGround(player, -rand.nextDouble(), rand.nextDouble());
			}
		}
		if(!level.isClientSide) {
			for(Monster mob : level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(10.0D))) {
				mob.hurt(player.damageSources().drown(), 1);
				MiscHelper.pushEntity(player, mob);
			}
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	private static void spawnGround(Player player, double xVelocity, double zVelocity) {
		player.level().addParticle(ParticleTypes.POOF, player.getX(), player.getY(), player.getZ(), xVelocity, 0, zVelocity);
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
		if(ConfigHandler.HEAVENLY_PEACH.get() && entity.getRandom().nextBoolean() && pos.getY() > 100 && state.is(BlockTags.LEAVES)) {
			if(!level.isClientSide) {
				stack.hurtAndBreak(1, entity, e -> e.broadcastBreakEvent(e.getUsedItemHand()));
				level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
						new ItemStack(ModItems.HEAVENLY_PEACH.get())));
			}
			return true;
		}
		return super.mineBlock(stack, level, state, pos, entity);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		return true;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 300;
	}
}
