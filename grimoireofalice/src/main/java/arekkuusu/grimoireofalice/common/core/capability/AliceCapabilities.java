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
package arekkuusu.grimoireofalice.common.core.capability;

import arekkuusu.grimoireofalice.common.Alice;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * The capabilities GoA puts on players.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID)
public final class AliceCapabilities {

	public static final Capability<HouraiCapability> HOURAI = CapabilityManager.get(new CapabilityToken<>() {
	});
	public static final Capability<MalletCapability> MALLET = CapabilityManager.get(new CapabilityToken<>() {
	});

	private AliceCapabilities() {
	}

	public static void register(RegisterCapabilitiesEvent event) {
		event.register(HouraiCapability.class);
		event.register(MalletCapability.class);
	}

	@SubscribeEvent
	public static void attach(AttachCapabilitiesEvent<Entity> event) {
		if(event.getObject() instanceof Player) {
			event.addCapability(Alice.id("hourai"), new Provider<>(HOURAI, HouraiCapability::new));
			event.addCapability(Alice.id("mallet"), new Provider<>(MALLET, MalletCapability::new));
		}
	}

	/** Both capabilities stay with the player through death and coming back from the End. */
	@SubscribeEvent
	public static void onPlayerClone(PlayerEvent.Clone event) {
		Player original = event.getOriginal();
		Player player = event.getEntity();
		original.reviveCaps();
		hourai(original).ifPresent(oldCap -> hourai(player).ifPresent(newCap -> newCap.deserializeNBT(oldCap.serializeNBT())));
		mallet(original).ifPresent(oldCap -> mallet(player).ifPresent(newCap -> newCap.copyFrom(oldCap)));
		original.invalidateCaps();
	}

	public static Optional<HouraiCapability> hourai(Entity entity) {
		return entity.getCapability(HOURAI).resolve();
	}

	public static Optional<MalletCapability> mallet(Entity entity) {
		return entity.getCapability(MALLET).resolve();
	}

	private static final class Provider<T extends INBTSerializable<CompoundTag>> implements ICapabilitySerializable<CompoundTag> {

		private final Capability<T> capability;
		private final T instance;
		private final LazyOptional<T> optional;

		Provider(Capability<T> capability, Supplier<T> factory) {
			this.capability = capability;
			this.instance = factory.get();
			this.optional = LazyOptional.of(() -> instance);
		}

		@Override
		public <C> LazyOptional<C> getCapability(Capability<C> cap, @Nullable Direction side) {
			return capability.orEmpty(cap, optional);
		}

		@Override
		public CompoundTag serializeNBT() {
			return instance.serializeNBT();
		}

		@Override
		public void deserializeNBT(CompoundTag tag) {
			instance.deserializeNBT(tag);
		}
	}
}
