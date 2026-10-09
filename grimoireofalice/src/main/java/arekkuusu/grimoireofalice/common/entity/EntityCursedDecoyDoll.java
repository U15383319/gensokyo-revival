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

import arekkuusu.grimoireofalice.common.core.helper.MiscHelper;
import arekkuusu.grimoireofalice.common.item.ModItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Seija's decoy doll. Monsters around attack it instead of anyone else. After 25 seconds it goes back to its user.
 */
public class EntityCursedDecoyDoll extends LivingEntity {

	@Nullable
	private Player user;

	public EntityCursedDecoyDoll(EntityType<? extends EntityCursedDecoyDoll> type, Level level) {
		super(type, level);
	}

	public EntityCursedDecoyDoll(Level level, Player user) {
		this(ModEntities.CURSED_DECOY_DOLL.get(), level);
		this.user = user;
		setYRot(user.getYRot());
		setHealth(20);
		setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH, 20);
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide) {
			return;
		}
		if(tickCount > 500) {
			stopEntity();
		}
		stealAgroAround();
		setDeltaMovement(Vec3.ZERO);
	}

	private void stealAgroAround() {
		MiscHelper.enemiesIn(level(), new AABB(blockPosition()).inflate(20.0D)).forEach(mob -> {
			mob.setTarget(this);
			mob.setLastHurtByMob(this);
		});
	}

	@Override
	public void die(DamageSource cause) {
		super.die(cause);
		discard();
	}

	private void stopEntity() {
		if(user != null) {
			if(!user.getAbilities().instabuild) {
				ItemHandlerHelper.giveItemToPlayer(user, new ItemStack(ModItems.CURSED_DECOY_DOLL.get()));
			}
		} else {
			spawnAtLocation(ModItems.CURSED_DECOY_DOLL.get());
		}
		discard();
	}

	@Override
	public HumanoidArm getMainArm() {
		return HumanoidArm.RIGHT;
	}

	@Override
	public Iterable<ItemStack> getArmorSlots() {
		return List.of();
	}

	@Override
	public ItemStack getItemBySlot(EquipmentSlot slot) {
		return ItemStack.EMPTY;
	}

	@Override
	public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
	}
}
