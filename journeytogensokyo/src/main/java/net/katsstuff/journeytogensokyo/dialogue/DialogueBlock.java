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
package net.katsstuff.journeytogensokyo.dialogue;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/** One step of a dialogue, shown in a box above the chat. */
public sealed interface DialogueBlock {

    /**
     * Text, shown for {@code displayTimeMs} unless skipped. When it goes away, {@code answerId} (if any) is sent back
     * to the server, which runs its action.
     */
    record Text(Component content, int displayTimeMs, boolean allowSkip, @Nullable UUID answerId)
            implements DialogueBlock {
    }

    /** A question: the player picks one of the options, which runs its action on the server. */
    record Choice(Component header, List<Option> options) implements DialogueBlock {
    }

    record Option(UUID id, Component text) {
    }

    static void write(FriendlyByteBuf buf, DialogueBlock block) {
        if (block instanceof Text text) {
            buf.writeByte(1);
            buf.writeComponent(text.content());
            buf.writeVarInt(text.displayTimeMs());
            buf.writeBoolean(text.allowSkip());
            buf.writeNullable(text.answerId(), FriendlyByteBuf::writeUUID);
        } else if (block instanceof Choice choice) {
            buf.writeByte(0);
            buf.writeComponent(choice.header());
            buf.writeCollection(choice.options(), (b, option) -> {
                b.writeUUID(option.id());
                b.writeComponent(option.text());
            });
        }
    }

    static DialogueBlock read(FriendlyByteBuf buf) {
        if (buf.readByte() == 1) {
            return new Text(buf.readComponent(), buf.readVarInt(), buf.readBoolean(),
                    buf.readNullable(FriendlyByteBuf::readUUID));
        }
        return new Choice(buf.readComponent(), buf.readList(b -> new Option(b.readUUID(), b.readComponent())));
    }
}
