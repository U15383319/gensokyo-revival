/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo.network;

import net.katsstuff.journeytogensokyo.client.dialogue.ClientDialogue;
import net.katsstuff.journeytogensokyo.dialogue.DialogueBlock;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

/** Dialogue blocks for the player to see, after what they see now, or instead of it with {@code nextBlock}. */
public record ClientboundDialoguePacket(List<DialogueBlock> blocks, boolean nextBlock) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeCollection(blocks, DialogueBlock::write);
        buf.writeBoolean(nextBlock);
    }

    public static ClientboundDialoguePacket decode(FriendlyByteBuf buf) {
        return new ClientboundDialoguePacket(buf.readList(DialogueBlock::read), buf.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientDialogue.INSTANCE.receive(this)));
        ctx.get().setPacketHandled(true);
    }
}
