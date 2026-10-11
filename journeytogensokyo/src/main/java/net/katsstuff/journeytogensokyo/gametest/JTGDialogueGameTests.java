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
package net.katsstuff.journeytogensokyo.gametest;

import net.katsstuff.journeytogensokyo.dialogue.DialogueActions;
import net.katsstuff.journeytogensokyo.entity.JTGEntities;
import net.katsstuff.journeytogensokyo.entity.living.EntityReimuNPC;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Set;
import java.util.UUID;

/** Reimu and the dialogues. */
@GameTestHolder(LibMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class JTGDialogueGameTests {

    private static final String FLOOR = "floor9x9";

    private JTGDialogueGameTests() {
    }

    @GameTest(template = FLOOR)
    public static void reimuCantBeHurtButCanBeKilled(GameTestHelper helper) {
        EntityReimuNPC reimu = helper.spawn(JTGEntities.REIMU_NPC.get(), new Vec3(4.5, 2, 4.5));
        reimu.hurt(helper.getLevel().damageSources().generic(), 100);
        helper.assertTrue(reimu.getHealth() == reimu.getMaxHealth(), "Reimu was hurt");
        reimu.kill();
        helper.assertTrue(reimu.isDeadOrDying() || reimu.isRemoved(), "/kill didn't work on Reimu");
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void reimuAsksAndForgetsTheOtherAnswer(GameTestHelper helper) {
        ServerPlayer player = JTGEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 2.5));
        EntityReimuNPC reimu = helper.spawn(JTGEntities.REIMU_NPC.get(), new Vec3(4.5, 2, 4.5));
        reimu.interact(player, InteractionHand.MAIN_HAND);
        Set<UUID> answers = DialogueActions.pending(player);
        helper.assertTrue(answers.size() == 2, "Reimu's question has " + answers.size() + " answers");

        DialogueActions.answer(player, answers.iterator().next());
        Set<UUID> after = DialogueActions.pending(player);
        helper.assertTrue(after.size() == 1 && answers.stream().noneMatch(after::contains),
                "Answering didn't leave just the reply's own action");
        DialogueActions.answer(player, after.iterator().next());
        helper.assertTrue(DialogueActions.pending(player).isEmpty(), "Answers were left over");
        helper.succeed();
    }
}
