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
package net.katsstuff.journeytogensokyo.client.dialogue;

import net.katsstuff.journeytogensokyo.dialogue.DialogueBlock;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.katsstuff.journeytogensokyo.network.ClientboundDialoguePacket;
import net.katsstuff.journeytogensokyo.network.JTGNetwork;
import net.katsstuff.journeytogensokyo.network.ServerboundDialogueAnswerPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.UUID;

/**
 * Shows dialogues in a box above the chat. A text stays for its time, or until the attack key skips it; holding
 * Ctrl runs through the skippable ones. In a question, the forward and back keys pick an option and the attack key
 * answers. While a dialogue is shown, the attack key doesn't also attack.
 */
public final class ClientDialogue implements IGuiOverlay {
    public static final ClientDialogue INSTANCE = new ClientDialogue();
    private static final int WRAP_WIDTH = 384;
    private static final long SKIP_EVERY_MS = 33;

    private final Deque<DialogueBlock> queue = new ArrayDeque<>();
    @Nullable
    private DialogueBlock current;
    private List<FormattedCharSequence> lines = List.of();
    private long startTime;
    private long pauseStart;
    private long lastSkip;
    private int selected;

    private ClientDialogue() {
    }

    @Nullable
    public DialogueBlock current() {
        return current;
    }

    public void receive(ClientboundDialoguePacket packet) {
        packet.blocks().forEach(this::add);
        if (packet.nextBlock()) {
            next();
        }
    }

    private void add(DialogueBlock block) {
        queue.add(block);
        if (current == null) {
            next();
        }
    }

    /** Ends the current block, answering for it if it has an answer, and shows the next one. */
    public void next() {
        if (current instanceof DialogueBlock.Text text && text.answerId() != null) {
            answer(text.answerId());
        }
        current = queue.poll();
        selected = 0;
        pauseStart = 0;
        startTime = System.currentTimeMillis();
        lines = current instanceof DialogueBlock.Text text
                ? Minecraft.getInstance().font.split(text.content(), WRAP_WIDTH) : List.of();
    }

    /** Picks the selected option of a question. */
    public void choose() {
        if (current instanceof DialogueBlock.Choice choice && !choice.options().isEmpty()) {
            answer(choice.options().get(Math.floorMod(selected, choice.options().size())).id());
        }
    }

    public void select(int change) {
        selected += change;
    }

    private static void answer(UUID id) {
        JTGNetwork.CHANNEL.sendToServer(new ServerboundDialogueAnswerPacket(id));
    }

    public void clear() {
        queue.clear();
        current = null;
        lines = List.of();
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        if (current == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        graphics.pose().pushPose();
        graphics.pose().translate(32F, height - 96F, 0F);
        graphics.fill(0, 0, width - 64, 4 + 4 * font.lineHeight, 0xC0000000);
        if (current instanceof DialogueBlock.Choice choice) {
            graphics.drawString(font, choice.header(), 4, 2, 0xFFFFFF);
            for (int i = 0; i < choice.options().size(); i++) {
                int color = Math.floorMod(selected, choice.options().size()) == i ? 0xFF00FF : 0x808080;
                graphics.drawString(font, choice.options().get(i).text(), 4, (i + 1) * 9 + 2, color);
            }
        } else if (current instanceof DialogueBlock.Text text) {
            for (int i = 0; i < lines.size(); i++) {
                graphics.drawString(font, lines.get(i), 4, i * 9 + 2, 0xFFFFFF);
            }
            tickText(mc, text);
        }
        graphics.pose().popPose();
    }

    /** The time a text has been shown doesn't count while the game is paused. */
    private void tickText(Minecraft mc, DialogueBlock.Text text) {
        long now = System.currentTimeMillis();
        if (mc.isPaused()) {
            if (pauseStart == 0) {
                pauseStart = now;
            }
            return;
        }
        if (pauseStart != 0) {
            startTime += now - pauseStart;
            pauseStart = 0;
        }
        if (startTime + text.displayTimeMs() < now) {
            next();
        } else if (text.allowSkip() && Screen.hasControlDown() && now - lastSkip >= SKIP_EVERY_MS) {
            lastSkip = now;
            next();
        }
    }

    @Mod.EventBusSubscriber(modid = LibMod.MOD_ID, value = Dist.CLIENT)
    public static final class Events {
        private Events() {
        }

        @SubscribeEvent
        public static void onKey(InputEvent.Key event) {
            Minecraft mc = Minecraft.getInstance();
            if (INSTANCE.current instanceof DialogueBlock.Choice && event.getAction() == GLFW.GLFW_PRESS
                    && mc.screen == null) {
                if (mc.options.keyUp.matches(event.getKey(), event.getScanCode())) {
                    INSTANCE.select(-1);
                } else if (mc.options.keyDown.matches(event.getKey(), event.getScanCode())) {
                    INSTANCE.select(1);
                }
            }
        }

        @SubscribeEvent
        public static void onAttack(InputEvent.InteractionKeyMappingTriggered event) {
            if (!event.isAttack() || INSTANCE.current == null) {
                return;
            }
            if (INSTANCE.current instanceof DialogueBlock.Choice) {
                INSTANCE.choose();
            } else {
                INSTANCE.next();
            }
            event.setSwingHand(false);
            event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            INSTANCE.clear();
        }
    }

    @Mod.EventBusSubscriber(modid = LibMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Setup {
        private Setup() {
        }

        @SubscribeEvent
        public static void registerOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAbove(VanillaGuiOverlay.CHAT_PANEL.id(), "dialogue", INSTANCE);
        }
    }
}
