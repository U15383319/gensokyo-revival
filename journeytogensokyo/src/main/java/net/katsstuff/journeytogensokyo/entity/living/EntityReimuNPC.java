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
package net.katsstuff.journeytogensokyo.entity.living;

import io.github.teamgensouspark.kekkai.character.TouhouSpecies;
import io.github.teamgensouspark.kekkai.entity.living.DanmakuCreature;
import io.github.teamgensouspark.kekkai.entity.living.ai.WanderHoverGoal;
import net.katsstuff.journeytogensokyo.JourneyToGensokyo;
import net.katsstuff.journeytogensokyo.dialogue.DialogueActions;
import net.katsstuff.journeytogensokyo.dialogue.DialogueBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.npc.Npc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.UUID;

/**
 * Reimu, who can't be hurt and only talks. 1.12.2 had just started on her: she asks a test question with two
 * answers, and each answer gets its own reply. {@code /kill} and the void still work on her.
 */
public class EntityReimuNPC extends DanmakuCreature implements Npc {
    private static final String LINES = "dialogue.journeytogensokyo.reimu.";

    public EntityReimuNPC(EntityType<? extends EntityReimuNPC> type, Level level) {
        super(type, level);
        setSpecies(TouhouSpecies.HUMAN);
        setInvulnerable(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return DanmakuCreature.createAttributes()
                .add(Attributes.FLYING_SPEED, 0.3)
                .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(4, new RandomStrollGoal(this, 1D, 120));
        goalSelector.addGoal(4, new WanderHoverGoal(this, 1D, 140));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            askQuestion(serverPlayer);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    private static void askQuestion(ServerPlayer player) {
        UUID yes = DialogueActions.newAction(player, () -> reply(player, "yes"));
        UUID no = DialogueActions.newAction(player, () -> reply(player, "no"));
        DialogueActions.send(player, List.of(
                new DialogueBlock.Text(Component.translatable(LINES + "greeting"), 10000, true, null),
                new DialogueBlock.Choice(Component.translatable(LINES + "question"), List.of(
                        new DialogueBlock.Option(yes, Component.translatable(LINES + "answer.yes")),
                        new DialogueBlock.Option(no, Component.translatable(LINES + "answer.no"))))), false);
    }

    private static void reply(ServerPlayer player, String answer) {
        UUID done = DialogueActions.newAction(player,
                () -> JourneyToGensokyo.LOGGER.info("{} told Reimu {}", player.getName().getString(), answer));
        DialogueActions.send(player, List.of(new DialogueBlock.Text(
                Component.translatable(LINES + "reply." + answer), 5000, true, done)), true);
    }
}
