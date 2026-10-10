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
import arekkuusu.grimoireofalice.common.Alice;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The miracles of the Sanae gohei. Each costs some of the charge gathered by praying.
 */
public final class Miracles {

	/**
	 * A miracle: a name, and what it needs and does.
	 */
	public interface Miracle {

		String getName();

		/** The charge needed to work it. */
		int required();

		/**
		 * Why the miracle can't be worked now, besides the charge: the end of a {@code grimoire.hint.sanae.} key, or
		 * null if it can.
		 */
		@Nullable
		default String blocked(Player player) {
			return null;
		}

		/** Why it did nothing when {@link #execute} uses no charge, like {@link #blocked}. */
		@Nullable
		default String nothingDone() {
			return null;
		}

		/** Tests if the miracle can be used, without side effects. */
		default boolean canUse(int charge, Player player) {
			return charge >= required() && blocked(player) == null;
		}

		/**
		 * @return The charge used up.
		 */
		int execute(Item item, int charge, Player player);
	}

	private Miracles() {
	}

	private static ServerLevel level(Player player) {
		return (ServerLevel) player.level();
	}

	public static final Miracle WIND = new Miracle() {
		@Override
		public String getName() {
			return "wind";
		}

		@Override
		public int required() {
			return 1;
		}

		@Override
		public String blocked(Player player) {
			return player.isInWater() ? "in_water" : null;
		}

		@Override
		public int execute(Item item, int charge, Player player) {
			ServerLevel level = level(player);
			level.playSound(null, player.blockPosition(), GrimoireSoundEvents.WIND.get(), SoundSource.PLAYERS, 1F, 1F);
			Vec3 look = player.getLookAngle();
			float yaw = (float) Math.toRadians(player.getYRot());
			float pitch = (float) Math.toRadians(player.getXRot());
			level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().move(look.x * 2, look.y * 2, look.z * 2).inflate(3D),
					e -> e != player).forEach(entity -> {
				level.sendParticles(ParticleTypes.CLOUD, entity.getX(), entity.getY(), entity.getZ(), 5, 0, 0, 0, 0.1D);
				entity.setDeltaMovement(-Mth.sin(yaw) * 4, -Mth.sin(pitch) * 4, Mth.cos(yaw) * 4);
				entity.hurtMarked = true;
			});
			level.playSound(null, player.blockPosition(), SoundEvents.WITCH_THROW, SoundSource.PLAYERS, 1F, 1F);
			return 1;
		}
	};

	public static final Miracle HEAL = new Miracle() {
		@Override
		public String getName() {
			return "heal";
		}

		@Override
		public int required() {
			return 2;
		}

		@Override
		public String blocked(Player player) {
			return player.isHurt() ? null : "not_hurt";
		}

		@Override
		public int execute(Item item, int charge, Player player) {
			ServerLevel level = level(player);
			player.heal((player.getMaxHealth() - player.getHealth()) * player.getRandom().nextFloat());
			level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 2, player.getZ(), 20, 0D, 0D, 0D, 0D);
			level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1F, 1F);
			return 2;
		}
	};

	/** Drinks every potion in the inventory at once. */
	public static final Miracle POTIONS = new Miracle() {
		@Override
		public String getName() {
			return "potions";
		}

		@Override
		public int required() {
			return 3;
		}

		@Override
		public String nothingDone() {
			return "no_potions";
		}

		@Override
		public int execute(Item item, int charge, Player player) {
			List<MobEffectInstance> effects = new ArrayList<>();
			for(int i = 0; i < player.getInventory().getContainerSize(); ++i) {
				ItemStack stack = player.getInventory().getItem(i);
				if(!stack.isEmpty() && stack.is(Items.POTION) && PotionUtils.getPotion(stack) != Potions.WATER) {
					effects.addAll(PotionUtils.getMobEffects(stack));
					if(!player.getAbilities().instabuild) {
						stack.shrink(1);
					}
				}
			}
			if(effects.isEmpty()) {
				return 0;
			}
			effects.forEach(effect -> player.addEffect(new MobEffectInstance(effect)));
			player.getCooldowns().addCooldown(item, 15);
			player.level().playSound(null, player.blockPosition(), SoundEvents.WITCH_DRINK, SoundSource.PLAYERS, 1F, 1F);
			return 3;
		}
	};

	/**
	 * @param clearTime How long it stays clear, or random if -1.
	 * @param weatherTime How long it rains, or random if -1.
	 */
	private record WeatherMiracle(String name, int chargeCost, int clearTime, int weatherTime, boolean raining,
								  boolean thundering) implements Miracle {

		@Override
		public String getName() {
			return name;
		}

		@Override
		public int required() {
			return chargeCost;
		}

		@Override
		public int execute(Item item, int charge, Player player) {
			ServerLevel level = level(player);
			int randTime = 400 + player.getRandom().nextInt(1000) * 20;
			level.setWeatherParameters(clearTime == -1 ? randTime : clearTime, weatherTime == -1 ? randTime : weatherTime,
					raining, thundering);
			level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1F, 1F);
			return chargeCost;
		}
	}

	public static final Miracle RAIN = new WeatherMiracle("rain", 4, 0, -1, true, false);
	public static final Miracle THUNDER = new WeatherMiracle("thunder", 5, 0, -1, true, true);
	public static final Miracle CLEAR = new WeatherMiracle("clear", 1, -1, 0, false, false);

	/** Bone meal around the player. */
	public static final Miracle SOIL = new Miracle() {
		@Override
		public String getName() {
			return "soil";
		}

		@Override
		public int required() {
			return 8;
		}

		@Override
		public int execute(Item item, int charge, Player player) {
			ServerLevel level = level(player);
			RandomSource rand = player.getRandom();
			BlockPos from = player.blockPosition().offset(-4 + rand.nextInt(4), -4 + rand.nextInt(4), -4 + rand.nextInt(4));
			BlockPos to = player.blockPosition().offset(4 + rand.nextInt(4), 4 + rand.nextInt(4), 4 + rand.nextInt(4));
			for(BlockPos pos : BlockPos.betweenClosed(from, to)) {
				if(rand.nextBoolean() && BoneMealItem.applyBonemeal(new ItemStack(Items.BONE_MEAL), level, pos.immutable(), player)) {
					level.levelEvent(1505, pos, 0);
				}
			}
			level.playSound(null, player.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1F, 1F);
			return 6;
		}
	};

	/** Skips to night, or to the next morning. The day count is kept. */
	public static final Miracle TIME = new Miracle() {
		@Override
		public String getName() {
			return "time";
		}

		@Override
		public int required() {
			return 15;
		}

		@Override
		public int execute(Item item, int charge, Player player) {
			ServerLevel level = level(player);
			long day = level.getDayTime() / 24000L * 24000L;
			level.setDayTime(level.isDay() ? day + 14_000 : day + 24_000);
			player.getCooldowns().addCooldown(item, 5);
			level.playSound(null, player.blockPosition(), SoundEvents.AMBIENT_CAVE.get(), SoundSource.PLAYERS, 1F, 1F);
			return 10;
		}
	};

	/** Cures the zombie villagers around. */
	public static final Miracle TESTIFICATE = new Miracle() {
		private final Method startConverting = ObfuscationReflectionHelper.findMethod(ZombieVillager.class, "m_34383_",
				UUID.class, int.class);

		@Override
		public String getName() {
			return "testificate";
		}

		@Override
		public int required() {
			return 15;
		}

		@Override
		public String nothingDone() {
			return "no_zombies";
		}

		@Override
		public int execute(Item item, int charge, Player player) {
			List<ZombieVillager> zombies = player.level().getEntitiesOfClass(ZombieVillager.class, player.getBoundingBox().inflate(10));
			zombies.forEach(zombie -> {
				try {
					startConverting.invoke(zombie, player.getUUID(), 3600 + player.getRandom().nextInt(2401));
				} catch(ReflectiveOperationException e) {
					Alice.LOGGER.error("Could not cure a zombie villager", e);
				}
			});
			if(zombies.isEmpty()) {
				return 0;
			}
			player.level().playSound(null, player.blockPosition(), SoundEvents.WITCH_AMBIENT, SoundSource.PLAYERS, 1F, 1F);
			return 15;
		}
	};
}
