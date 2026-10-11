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
import io.github.teamgensouspark.kekkai.entity.living.CallableMob;
import io.github.teamgensouspark.kekkai.entity.living.DanmakuAlly;
import io.github.teamgensouspark.kekkai.entity.living.DanmakuMob;
import io.github.teamgensouspark.kekkai.entity.living.ai.MoveRangedGoal;
import io.github.teamgensouspark.kekkai.entity.living.ai.WanderHoverGoal;
import net.katsstuff.journeytogensokyo.entity.living.ai.FollowFriendGoal;
import net.katsstuff.journeytogensokyo.entity.living.ai.TemptStackGoal;
import net.katsstuff.journeytogensokyo.handler.JTGConfig;
import net.katsstuff.journeytogensokyo.phase.JTGPhases;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A fairy, in one of four colors. Each likes one flower: a player holding it can lure the fairy, and giving it to the
 * fairy makes it follow that player until it gets bored of the flower and throws it away. Fairies are neutral
 * unless the config says otherwise, and come to help each other.
 */
public class EntityFairy extends DanmakuMob implements CallableMob, DanmakuAlly {

    /** The flowers of 1.12.2. */
    public static final List<Item> FLOWERS = List.of(Items.DANDELION, Items.POPPY, Items.BLUE_ORCHID, Items.ALLIUM,
            Items.AZURE_BLUET, Items.RED_TULIP, Items.ORANGE_TULIP, Items.WHITE_TULIP, Items.PINK_TULIP,
            Items.OXEYE_DAISY);

    private static final EntityDataAccessor<ItemStack> LIKED_FLOWER =
            SynchedEntityData.defineId(EntityFairy.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Boolean> HOLDING_FLOWER =
            SynchedEntityData.defineId(EntityFairy.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Byte> FORM =
            SynchedEntityData.defineId(EntityFairy.class, EntityDataSerializers.BYTE);

    /** The colors take turns, so the fairies around are of different colors. */
    private static int nextForm;

    private TemptStackGoal tempt;
    private NearestAttackableTargetGoal<Player> attackPlayer;
    private FollowFriendGoal followFriend;
    private int throwAwayTime;
    @Nullable
    private Player friend;

    public EntityFairy(EntityType<? extends EntityFairy> type, Level level) {
        super(type, level);
        xpReward = 5;
        if (!level.isClientSide) {
            nextForm = (nextForm + 1) % 4;
            setForm((byte) nextForm);
        }
        phaseManager.addPhase(JTGPhases.STAGE_ENEMY.get().instantiate(phaseManager));
        phaseManager.currentPhase().init();
        setSpecies(TouhouSpecies.FAIRY);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return DanmakuMob.createAttributes()
                .add(Attributes.MAX_HEALTH, 2)
                .add(Attributes.FLYING_SPEED, 0.3)
                .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(LIKED_FLOWER, new ItemStack(FLOWERS.get(random.nextInt(FLOWERS.size()))));
        entityData.define(HOLDING_FLOWER, false);
        entityData.define(FORM, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        tempt = new TemptStackGoal(this, 0.5D, true, () -> getLikedFlower().getItem());
        attackPlayer = new NearestAttackableTargetGoal<>(this, Player.class, true);
        followFriend = new FollowFriendGoal(this, 1.5D, 2F, 16F);
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, tempt);
        goalSelector.addGoal(2, new MoveRangedGoal(this, 1D, 16F, 12F));
        goalSelector.addGoal(4, new RandomStrollGoal(this, 1D, 120));
        goalSelector.addGoal(6, new WanderHoverGoal(this, 1D, 150));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        if (!isNeutral()) {
            targetSelector.addGoal(2, attackPlayer);
        }
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 3;
    }

    public boolean isNeutral() {
        return JTGConfig.NEUTRAL_FAIRIES.get();
    }

    @Override
    public int callDistance() {
        return 30;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (tempt.isTempted()) {
            targetSelector.removeGoal(attackPlayer);
            if (tickCount % 10 == 0 && level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.HEART, getX(), getY(), getZ(), 1 + random.nextInt(2), 0, 0, 0, 0.1);
            }
        } else if (!isHoldingFlower() && !isNeutral()) {
            targetSelector.addGoal(2, attackPlayer);
        }
        if (throwAwayTime > 0 && --throwAwayTime == 0) {
            setHoldingFlower(false);
            spawnAtLocation(getLikedFlower().copy());
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, tag);
        // A group of fairies shares a color
        if (result instanceof FormGroupData group) {
            setForm(group.form());
            return group;
        }
        return new FormGroupData(getForm());
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (tempt.isTempted() && !stack.isEmpty() && stack.is(getLikedFlower().getItem())
                && player.distanceToSqr(this) < 9D) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            if (!level().isClientSide) {
                friend = player;
                setHoldingFlower(true);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    /** Fairies like light: they spawn under the open sky, and prefer bright places. */
    public static boolean isBrightEnough(LevelReader level, BlockPos pos) {
        return level.getBrightness(LightLayer.SKY, pos) > 8;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return super.getWalkTargetValue(pos, level) + level.getPathfindingCostFromLightLevels(pos);
    }

    public boolean isHoldingFlower() {
        return entityData.get(HOLDING_FLOWER);
    }

    public void setHoldingFlower(boolean holding) {
        if (holding) {
            throwAwayTime = 400 + random.nextInt(1201);
            targetSelector.removeGoal(attackPlayer);
            goalSelector.addGoal(3, followFriend);
        } else {
            friend = null;
            if (!isNeutral()) {
                targetSelector.addGoal(2, attackPlayer);
            }
            goalSelector.removeGoal(followFriend);
        }
        entityData.set(HOLDING_FLOWER, holding);
    }

    public ItemStack getLikedFlower() {
        return entityData.get(LIKED_FLOWER);
    }

    public void setLikedFlower(ItemStack flower) {
        entityData.set(LIKED_FLOWER, flower);
    }

    public byte getForm() {
        return entityData.get(FORM);
    }

    public void setForm(byte form) {
        entityData.set(FORM, form);
    }

    @Nullable
    public Player getFriend() {
        return friend;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("likedFlower", String.valueOf(ForgeRegistries.ITEMS.getKey(getLikedFlower().getItem())));
        tag.putByte("form", getForm());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("likedFlower"));
        Item flower = id == null ? null : ForgeRegistries.ITEMS.getValue(id);
        if (flower != null && flower != Items.AIR) {
            setLikedFlower(new ItemStack(flower));
        }
        setForm(tag.getByte("form"));
    }

    public record FormGroupData(byte form) implements SpawnGroupData {
    }
}
