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
package arekkuusu.grimoireofalice.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

/**
 * A short lived effect entity that belongs to someone, like a barrier or a magic circle. It only works on the server
 * while its owner is around, and is not saved: in 1.12.2 these kept the owner in a field and died after a reload.
 */
public abstract class EntityOwned extends Entity {

	@Nullable
	private LivingEntity owner;

	protected EntityOwned(EntityType<?> type, Level level) {
		super(type, level);
	}

	protected EntityOwned(EntityType<?> type, Level level, LivingEntity owner) {
		this(type, level);
		this.owner = owner;
	}

	/** Null on the client, and on the server when the owner is gone. */
	@Nullable
	public LivingEntity getOwner() {
		return owner != null && owner.isAlive() && owner.level() == level() ? owner : null;
	}

	@Override
	protected void defineSynchedData() {
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
	}

	@Override
	public boolean shouldBeSaved() {
		return false;
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}
}
