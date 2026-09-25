// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.block;

import io.github.teamgensouspark.grimoireofpatchouli.util.GoPTooltips;
import io.github.teamgensouspark.kekkai.item.ItemSpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Using a spellcard on the stage uses it up, and declares it from the top of the stage at the player. Good for
 * practicing against spellcards.
 */
public class SpellcardStageBlock extends Block {
    /** Persistent data key on the invisible armor stand that declares the spellcard. */
    public static final String LIFESPAN_KEY = "grimoireofpatchouli_lifespan";

    public SpellcardStageBlock(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof ItemSpellcard)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            Spellcard spellcard = ItemSpellcard.getSpellcard(held);
            ArmorStand caster = new ArmorStand(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
            caster.setInvisible(true);
            caster.setNoGravity(true);
            caster.getPersistentData().putInt(LIFESPAN_KEY, spellcard.endTime());
            level.addFreshEntity(caster);
            TouhouHelper.declareSpellcard(caster, player, spellcard, false, false);
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip,
                                TooltipFlag flag) {
        GoPTooltips.append(getDescriptionId(), tooltip);
    }
}
