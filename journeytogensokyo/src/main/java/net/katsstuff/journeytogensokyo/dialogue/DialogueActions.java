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

import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.katsstuff.journeytogensokyo.network.ClientboundDialoguePacket;
import net.katsstuff.journeytogensokyo.network.JTGNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The server side of dialogues: what to do when a player answers. Each player has their own answers, which go away
 * once one of them is used, or when the player leaves. 1.12.2 kept every answer ever made.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID)
public final class DialogueActions {
    private static final Map<UUID, Map<UUID, Runnable>> ACTIONS = new HashMap<>();

    private DialogueActions() {
    }

    /** An answer for {@code player} that runs {@code action}, to put in a dialogue block. */
    public static UUID newAction(ServerPlayer player, Runnable action) {
        UUID id = UUID.randomUUID();
        ACTIONS.computeIfAbsent(player.getUUID(), p -> new HashMap<>()).put(id, action);
        return id;
    }

    /** The player answered: forgets the other answers of the dialogue, then runs this one. */
    public static void answer(ServerPlayer player, UUID id) {
        Map<UUID, Runnable> actions = ACTIONS.get(player.getUUID());
        Runnable action = actions == null ? null : actions.remove(id);
        if (action != null) {
            actions.clear();
            action.run();
        }
    }

    /** The answers the player can still give. */
    public static Set<UUID> pending(ServerPlayer player) {
        Map<UUID, Runnable> actions = ACTIONS.get(player.getUUID());
        return actions == null ? Set.of() : Set.copyOf(actions.keySet());
    }

    /**
     * Shows blocks to the player.
     *
     * @param nextBlock If what the player sees now should end first.
     */
    public static void send(ServerPlayer player, List<DialogueBlock> blocks, boolean nextBlock) {
        JTGNetwork.sendTo(player, new ClientboundDialoguePacket(blocks, nextBlock));
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIONS.remove(event.getEntity().getUUID());
    }
}
