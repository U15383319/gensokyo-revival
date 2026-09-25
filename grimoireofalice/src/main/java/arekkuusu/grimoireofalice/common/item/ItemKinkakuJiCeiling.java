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
package arekkuusu.grimoireofalice.common.item;

import arekkuusu.grimoireofalice.common.core.helper.MiscHelper;
import arekkuusu.grimoireofalice.common.entity.EntityKinkakuJiCeiling;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * Drops the golden ceiling of Kinkaku-ji on the looked at creature, or 15 blocks ahead.
 */
public class ItemKinkakuJiCeiling extends Item {

	public ItemKinkakuJiCeiling(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if(!level.isClientSide) {
			Optional<Entity> target = MiscHelper.getEntityLookedAt(player, Entity::isPickable, 50D);
			EntityKinkakuJiCeiling ceiling;
			if(target.isPresent()) {
				ceiling = new EntityKinkakuJiCeiling(level, target.get());
			} else {
				Vec3 at = player.getEyePosition().add(player.getLookAngle().scale(15F));
				if(!level.getBlockState(BlockPos.containing(at)).isAir()) {
					return InteractionResultHolder.fail(stack);
				}
				ceiling = new EntityKinkakuJiCeiling(level, at.x, at.y, at.z, player.getYRot());
			}
			level.addFreshEntity(ceiling);
			stack.shrink(1);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
		if(!player.level().isClientSide) {
			player.level().addFreshEntity(new EntityKinkakuJiCeiling(player.level(), target));
		}
		return InteractionResult.sidedSuccess(player.level().isClientSide);
	}
}
