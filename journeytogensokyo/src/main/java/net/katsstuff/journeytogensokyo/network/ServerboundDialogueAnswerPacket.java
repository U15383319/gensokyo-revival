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

import net.katsstuff.journeytogensokyo.dialogue.DialogueActions;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/** The player picked an answer, or a text with an answer ended. */
public record ServerboundDialogueAnswerPacket(UUID id) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(id);
    }

    public static ServerboundDialogueAnswerPacket decode(FriendlyByteBuf buf) {
        return new ServerboundDialogueAnswerPacket(buf.readUUID());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null) {
            ctx.get().enqueueWork(() -> DialogueActions.answer(player, id));
        }
        ctx.get().setPacketHandled(true);
    }
}
