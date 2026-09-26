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
package arekkuusu.grimoireofalice.common.event;

import arekkuusu.grimoireofalice.common.core.capability.AliceCapabilities;
import arekkuusu.grimoireofalice.common.core.capability.HouraiCapability;
import arekkuusu.grimoireofalice.common.core.handler.ConfigHandler;
import arekkuusu.grimoireofalice.common.entity.EntityMagicCircle;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import arekkuusu.grimoireofalice.common.potion.ModPotions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * What the Hourai elixir does to a player: at level 3 they come back from every death, and above level 1 bad effects
 * do not stay on them. The elixir effect saves them once.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID)
public final class HouraiEvents {

	private HouraiEvents() {
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onDeath(LivingDeathEvent event) {
		if(!ConfigHandler.ALLOW_REVIVE.get() || !(event.getEntity() instanceof Player player)) {
			return;
		}
		Level level = player.level();
		if(level.isClientSide) {
			return;
		}
		int houraiLevel = AliceCapabilities.hourai(player).map(HouraiCapability::getHouraiLevel).orElse((byte) 0);
		if(houraiLevel == HouraiCapability.MAX_LEVEL) {
			player.invulnerableTime = 50;
			player.setHealth(player.getMaxHealth());
			player.getFoodData().eat(100, 100);
			level.playSound(null, player.blockPosition(), SoundEvents.WITHER_DEATH, SoundSource.PLAYERS, 1F, 1F);
			level.addFreshEntity(new EntityMagicCircle(level, player, EntityMagicCircle.EnumTextures.BLUE_NORMAL, player.invulnerableTime));
			event.setCanceled(true);
		} else if(player.hasEffect(ModPotions.ELIXIR.get())) {
			player.invulnerableTime = 100;
			player.setHealth(player.getMaxHealth());
			player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 1000, 0));
			player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 1000, 5));
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		Player player = event.player;
		if(event.phase != TickEvent.Phase.END || player.level().isClientSide) {
			return;
		}
		if(AliceCapabilities.hourai(player).map(HouraiCapability::getHouraiLevel).orElse((byte) 0) > 1) {
			List<MobEffect> bad = player.getActiveEffects().stream()
					.map(MobEffectInstance::getEffect)
					.filter(effect -> effect.getCategory() == MobEffectCategory.HARMFUL)
					.toList();
			bad.forEach(player::removeEffect);
		}
	}
}
