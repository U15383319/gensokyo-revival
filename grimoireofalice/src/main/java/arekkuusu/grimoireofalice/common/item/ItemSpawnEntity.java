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

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;

/**
 * An item that is used up to put an entity into the world, like the youkai book, the decoy doll or the spiritual
 * strike talisman. Replaces the 1.12.2 classes of these items, which only differed in the entity.
 */
public class ItemSpawnEntity extends Item {

	private final BiFunction<Level, Player, Entity> factory;
	@Nullable
	private final SoundEvent sound;
	private final int cooldown;
	private final boolean onBlocks;
	private final boolean creativeKeeps;

	/**
	 * @param onBlocks If using it on a block works too.
	 * @param creativeKeeps If creative players keep the item.
	 */
	public ItemSpawnEntity(BiFunction<Level, Player, Entity> factory, @Nullable SoundEvent sound, int cooldown, boolean onBlocks,
						   boolean creativeKeeps, Item.Properties properties) {
		super(properties);
		this.factory = factory;
		this.sound = sound;
		this.cooldown = cooldown;
		this.onBlocks = onBlocks;
		this.creativeKeeps = creativeKeeps;
	}

	private void spawn(ItemStack stack, Level level, Player player) {
		if(!level.isClientSide) {
			level.addFreshEntity(factory.apply(level, player));
		}
		if(sound != null) {
			player.playSound(sound, 1F, level.random.nextFloat() * 0.4F + 0.8F);
		}
		if(cooldown > 0) {
			player.getCooldowns().addCooldown(this, cooldown);
		}
		if(!creativeKeeps || !player.getAbilities().instabuild) {
			stack.shrink(1);
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		spawn(stack, level, player);
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if(!onBlocks || context.getPlayer() == null) {
			return InteractionResult.PASS;
		}
		spawn(context.getItemInHand(), context.getLevel(), context.getPlayer());
		return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
	}
}
