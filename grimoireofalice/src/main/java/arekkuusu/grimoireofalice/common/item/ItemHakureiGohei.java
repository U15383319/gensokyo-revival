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

import arekkuusu.grimoireofalice.api.items.GoheiMode;
import arekkuusu.grimoireofalice.api.sound.GrimoireSoundEvents;
import arekkuusu.grimoireofalice.common.entity.EntityBarrier;
import arekkuusu.grimoireofalice.common.entity.EntityHakureiOrb;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Reimu's gohei. Sneak and use it to switch between its modes:
 * <ul>
 *     <li>Passive: flying while held down, no fall damage, and swings teleport a few blocks ahead.</li>
 *     <li>Aura manipulation: holding it down keeps everything around at bay.</li>
 *     <li>Yin-yang orbs: holding it down grows an orb above, see {@link EntityHakureiOrb}.</li>
 *     <li>Exploding and motion barriers: see {@link EntityBarrier}.</li>
 *     <li>Offensive: strong against undead and arthropods.</li>
 * </ul>
 */
public class ItemHakureiGohei extends Item {

	private static final String MODE = "GoheiMode";
	private static final double AURA_RADIUS = 4;
	private static final int AURA_POINTS = 24;
	private static final DustParticleOptions AURA_RED = new DustParticleOptions(new Vector3f(0.9F, 0.1F, 0.1F), 1.2F);
	private static final DustParticleOptions AURA_WHITE = new DustParticleOptions(new Vector3f(1F, 1F, 1F), 1.2F);

	public ItemHakureiGohei(Item.Properties properties) {
		super(properties);
	}

	/**
	 * Offensive until the mode is first switched. 1.12.2 checked for a missing tag, but damageable items in 1.20 always
	 * carry one for their damage, and a missing byte reads as 0, which is passive.
	 */
	public static GoheiMode getMode(ItemStack stack) {
		CompoundTag tag = stack.getTag();
		return tag == null || !tag.contains(MODE) ? GoheiMode.OFFENSIVE : GoheiMode.fromType(tag.getByte(MODE));
	}

	private static void nextMode(ItemStack stack) {
		GoheiMode[] modes = GoheiMode.values();
		stack.getOrCreateTag().putByte(MODE, modes[(getMode(stack).ordinal() + 1) % modes.length].getType());
	}

	private static Component modeName(GoheiMode mode) {
		return Component.translatable("grimoire.tooltip.hakurei_gohei_mode_" + mode + ".name");
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.translatable(getDescriptionId(stack)).append(" :").append(modeName(getMode(stack)));
	}

	@Override
	public boolean onDroppedByPlayer(ItemStack stack, Player player) {
		return false;
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if(entity instanceof Player player && getMode(stack) == GoheiMode.PASSIVE) {
			if(!player.isShiftKeyDown() && player.isUsingItem()) {
				Vec3 look = player.getLookAngle();
				Vec3 motion = player.getDeltaMovement();
				player.setDeltaMovement(
						Math.abs(motion.x) < 0.5 ? 0.5 * look.x : motion.x,
						Math.abs(motion.y) < 0.5 ? 0.5 * look.y : motion.y,
						Math.abs(motion.z) < 0.5 ? 0.5 * look.z : motion.z);
			} else if(!player.isShiftKeyDown()) {
				player.setDeltaMovement(player.getDeltaMovement().multiply(1, 0.09, 1));
			}
			player.fallDistance = 0.0F;
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if(player.isShiftKeyDown()) {
			nextMode(stack);
			if(!level.isClientSide) {
				player.displayClientMessage(Component.translatable("grimoire.tooltip.hakurei_gohei_mode_header.name")
						.append(modeName(getMode(stack))), true);
			}
		} else {
			player.startUsingItem(hand);
			GoheiMode mode = getMode(stack);
			if(mode == GoheiMode.YING_YANG_ORB) {
				player.playSound(GrimoireSoundEvents.POWER_UP.get(), 0.1F, level.random.nextFloat() * 0.1F + 0.8F);
				if(!level.isClientSide) {
					level.addFreshEntity(new EntityHakureiOrb(level, player));
				}
			} else if((mode == GoheiMode.BARRIER_EXPLODE || mode == GoheiMode.BARRIER_MOTION) && !level.isClientSide) {
				level.addFreshEntity(new EntityBarrier(level, player, mode));
			}
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public void onUseTick(Level level, LivingEntity user, ItemStack stack, int count) {
		if(getMode(stack) != GoheiMode.AURA_MANIPULATION) {
			return;
		}
		ServerLevel server = level instanceof ServerLevel s ? s : null;
		for(LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, user.getBoundingBox().inflate(4.0D), e -> e != user)) {
			Vec3 away = user.position().subtract(mob.position());
			double scaling = 1 - away.length() / 4;
			mob.setDeltaMovement(away.scale(-scaling * 1.2));
			mob.fallDistance = 0.0F;
			if(server != null && count % 4 == 0) {
				server.sendParticles(ParticleTypes.ENCHANTED_HIT, mob.getX(), mob.getY(0.5), mob.getZ(), 4,
						mob.getBbWidth() * 0.5, mob.getBbHeight() * 0.5, mob.getBbWidth() * 0.5, 0.2);
			}
		}
		if(server != null) {
			auraEffects(server, user, count);
		}
	}

	/**
	 * A red and white ring at the edge of the aura, which 1.12.2 never drew, and a gust now and then. The pushing is
	 * unchanged.
	 */
	private static void auraEffects(ServerLevel level, LivingEntity user, int count) {
		if(count % 2 == 0) {
			double turn = count * 0.05;
			for(int i = 0; i < AURA_POINTS; i++) {
				double angle = turn + Math.PI * 2 * i / AURA_POINTS;
				level.sendParticles(i % 2 == 0 ? AURA_RED : AURA_WHITE,
						user.getX() + Math.cos(angle) * AURA_RADIUS, user.getY() + 0.2, user.getZ() + Math.sin(angle) * AURA_RADIUS,
						1, 0, 0.1, 0, 0);
			}
		}
		if(count % 20 == 0) {
			level.playSound(null, user.getX(), user.getY(), user.getZ(), GrimoireSoundEvents.WIND.get(), SoundSource.PLAYERS, 0.4F, 1.2F);
		}
	}

	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
		if(entity instanceof Player player && !player.isShiftKeyDown()) {
			if(getMode(stack) == GoheiMode.PASSIVE) {
				Vec3 target = player.position().add(0, 1, 0).add(player.getLookAngle().scale(5F));
				if(isSafe(player.level(), target)) {
					if(player instanceof ServerPlayer serverPlayer) {
						serverPlayer.teleportTo(target.x, target.y, target.z);
					}
					stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
				}
			}
			player.getCooldowns().addCooldown(this, 10);
		}
		return super.onEntitySwing(stack, entity);
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(entity instanceof Player player && !player.isShiftKeyDown() && getMode(stack) != GoheiMode.PASSIVE) {
			player.swing(player.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
			player.getCooldowns().addCooldown(this, 10);
		}
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if(getMode(stack) == GoheiMode.OFFENSIVE) {
			ParticleOptions particle;
			if(target.getMobType() == MobType.UNDEAD) {
				particle = ParticleTypes.ENCHANTED_HIT;
				target.hurt(attacker.damageSources().thorns(attacker), 20);
			} else if(target.getMobType() == MobType.ARTHROPOD) {
				particle = ParticleTypes.LARGE_SMOKE;
				target.hurt(attacker.damageSources().thorns(attacker), 10);
			} else {
				particle = ParticleTypes.HEART;
				target.hurt(attacker.damageSources().magic(), 5);
			}
			if(attacker.level() instanceof ServerLevel server) {
				server.sendParticles(particle, target.getX(), target.getY() + 1, target.getZ(), 1, 0, 0, 0, 0);
			}
		} else {
			stack.hurtAndBreak(1, attacker, e -> e.broadcastBreakEvent(e.getUsedItemHand()));
		}
		return true;
	}

	private static boolean isSafe(Level level, Vec3 pos) {
		if(pos.y < level.getMinBuildHeight()) {
			return false;
		}
		BlockState state = level.getBlockState(BlockPos.containing(pos));
		return state.isAir() || state.canBeReplaced();
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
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
