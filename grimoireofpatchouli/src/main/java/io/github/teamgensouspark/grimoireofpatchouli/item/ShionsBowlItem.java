// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.item;

import io.github.teamgensouspark.kekkai.character.TouhouCharacter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The bowl of the poverty god Shion. Touching a villager with it leaves behind an emerald, and the villager loses
 * its profession.
 */
public class ShionsBowlItem extends GoPItem {
    public ShionsBowlItem(Properties properties) {
        super(properties, TouhouCharacter.SHION_YORIGAMI);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
                                                  InteractionHand hand) {
        if (!(target instanceof Villager villager)
                || villager.getVillagerData().getProfession() == VillagerProfession.NITWIT) {
            return InteractionResult.PASS;
        }
        if (!villager.level().isClientSide) {
            villager.spawnAtLocation(new ItemStack(Items.EMERALD));
            villager.setVillagerData(villager.getVillagerData().setProfession(VillagerProfession.NITWIT));
            villager.setVillagerXp(0);
            villager.setOffers(null);
            player.getCooldowns().addCooldown(this, 30);
        }
        return InteractionResult.sidedSuccess(villager.level().isClientSide);
    }
}
