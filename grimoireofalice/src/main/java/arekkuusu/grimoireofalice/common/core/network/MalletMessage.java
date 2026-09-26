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
package arekkuusu.grimoireofalice.common.core.network;

import arekkuusu.grimoireofalice.client.event.MalletClientEvent;
import arekkuusu.grimoireofalice.common.core.capability.MalletCapability;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Tells clients how small a player is. Players are found by entity id now, not by UUID.
 */
public record MalletMessage(int entityId, boolean small, int scaled, boolean animate) {

	public MalletMessage(Entity entity, MalletCapability capability) {
		this(entity.getId(), capability.isSmall(), capability.getScaled(), capability.doAnimation());
	}

	public void applyTo(MalletCapability capability) {
		capability.setSmall(small);
		capability.setScaled(scaled);
		capability.doAnimation(animate);
	}

	public void encode(FriendlyByteBuf buf) {
		buf.writeVarInt(entityId);
		buf.writeBoolean(small);
		buf.writeVarInt(scaled);
		buf.writeBoolean(animate);
	}

	public static MalletMessage decode(FriendlyByteBuf buf) {
		return new MalletMessage(buf.readVarInt(), buf.readBoolean(), buf.readVarInt(), buf.readBoolean());
	}

	public void handle(Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MalletClientEvent.handle(this)));
		ctx.get().setPacketHandled(true);
	}
}
