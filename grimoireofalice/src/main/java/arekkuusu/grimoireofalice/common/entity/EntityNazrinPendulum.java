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
package arekkuusu.grimoireofalice.common.entity;

import arekkuusu.grimoireofalice.common.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/**
 * Nazrin's pendulum. It sparkles when there are ores or chests below it, the more of them the more it sparkles. It can
 * look for one kind of ore only, which used to be an ore dictionary name and is now a block tag.
 */
public class EntityNazrinPendulum extends EntityOwned {

	private ItemStack stack = ItemStack.EMPTY;
	@Nullable
	private TagKey<Block> ore;
	private boolean follow;

	public EntityNazrinPendulum(EntityType<? extends EntityNazrinPendulum> type, Level level) {
		super(type, level);
		noPhysics = true;
	}

	/**
	 * @param ore A block tag like {@code forge:ores/iron}, or empty for all ores.
	 * @param follow If the pendulum hangs in front of the player, or stays where it was placed.
	 */
	public EntityNazrinPendulum(Level level, Player player, ItemStack stack, String ore, boolean follow) {
		super(ModEntities.NAZRIN_PENDULUM.get(), level, player);
		noPhysics = true;
		this.stack = stack.copy();
		this.follow = follow;
		ResourceLocation tag = ore.isEmpty() ? null : ResourceLocation.tryParse(ore);
		this.ore = tag == null ? null : TagKey.create(Registries.BLOCK, tag);
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide) {
			return;
		}
		LivingEntity user = getOwner();
		if(user == null || isInWall() || tickCount > 10 && user.isShiftKeyDown() || user.hurtTime > 0) {
			stopEntity(user);
			return;
		}
		followPlayer(user);
		surveyArea();
	}

	public void followPlayer(LivingEntity user) {
		if(follow) {
			Vec3 look = user.getLookAngle();
			float distance = 1.25F;
			setPos(user.getX() + look.x * distance, user.getEyeY() + look.y * distance, user.getZ() + look.z * distance);
		}
	}

	private void surveyArea() {
		int count = 0;
		BlockPos pos = blockPosition();
		for(int i = 1; i < 20; i++) {
			BlockState state = level().getBlockState(pos.below(i));
			if(state.is(ore != null ? ore : Tags.Blocks.ORES) || state.is(Blocks.CHEST)) {
				count++;
			}
		}
		for(int i = 0; i < count; i++) {
			if(random.nextInt(8) == 2 && level() instanceof ServerLevel server) {
				server.sendParticles(ParticleTypes.ENCHANTED_HIT, getX(), getY(), getZ(), 1, 0D, random.nextDouble(), 0D, 0.1D);
			}
		}
	}

	private void stopEntity(@Nullable LivingEntity user) {
		if(user instanceof Player player) {
			if(!player.getAbilities().instabuild) {
				ItemHandlerHelper.giveItemToPlayer(player, stack);
			}
		} else {
			spawnAtLocation(stack.isEmpty() ? new ItemStack(ModItems.NAZRIN_PENDULUM.get()) : stack);
		}
		discard();
	}

	@Override
	public boolean isInvulnerable() {
		return true;
	}

	@Override
	public boolean isPushable() {
		return false;
	}
}
