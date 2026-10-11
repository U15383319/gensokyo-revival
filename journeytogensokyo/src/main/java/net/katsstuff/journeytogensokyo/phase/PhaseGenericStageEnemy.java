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
package net.katsstuff.journeytogensokyo.phase;

import io.github.teamgensouspark.kekkai.KekkaiConfig;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuVariant;
import io.github.teamgensouspark.kekkai.danmaku.KekkaiDanmakuVariants;
import io.github.teamgensouspark.kekkai.danmaku.data.MovementData;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.shape.Shape;
import io.github.teamgensouspark.kekkai.danmaku.shape.Shapes;
import io.github.teamgensouspark.kekkai.item.ItemDanmaku;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.phase.Phase;
import io.github.teamgensouspark.kekkai.phase.PhaseManager;
import io.github.teamgensouspark.kekkai.phase.PhaseType;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.katsstuff.journeytogensokyo.helper.JTGSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * The attack of plain stage enemies: every second and a half, a random pattern of a random danmaku variant at the
 * target. Picked when the mob is made, so each mob keeps its own. It drops a stack of that danmaku.
 */
public class PhaseGenericStageEnemy extends Phase {

    public static class Type extends PhaseType {
        @Override
        public PhaseGenericStageEnemy instantiate(PhaseManager manager) {
            List<DanmakuVariant> variants = List.copyOf(KekkaiRegistries.DANMAKU_VARIANTS.get().getValues());
            RandomSource random = manager.entity().getRandom();
            return instantiate(manager, variants.get(random.nextInt(variants.size())));
        }

        public PhaseGenericStageEnemy instantiate(PhaseManager manager, DanmakuVariant variant) {
            RandomSource random = manager.entity().getRandom();
            ShotData shot = variant.getShotData().setMainColor(LibColor.randomSaturatedColor());
            ItemDanmaku.Pattern[] patterns = ItemDanmaku.Pattern.values();
            ItemDanmaku.Pattern pattern = patterns[random.nextInt(patterns.length)];
            // 1.12.2 crashed here at the peaceful level, where the multiplier is 0
            int multiplier = KekkaiConfig.COMMON.danmakuLevel.get().getMultiplier();
            int amount = random.nextInt(Math.max(1, multiplier * 4)) + 1;
            float width = Math.min(10F, random.nextFloat() * 90F);
            return new PhaseGenericStageEnemy(this, manager, variant, shot, variant.getMovementData(), pattern, amount,
                    width);
        }
    }

    private static final double DISTANCE = 0.1D;

    private final Type type;
    private DanmakuVariant variant;
    private ShotData shot;
    private MovementData movement;
    private ItemDanmaku.Pattern pattern;
    private int amount;
    private float width;

    public PhaseGenericStageEnemy(Type type, PhaseManager manager, DanmakuVariant variant, ShotData shot,
                                  MovementData movement, ItemDanmaku.Pattern pattern, int amount, float width) {
        super(manager);
        this.type = type;
        this.variant = variant;
        this.shot = shot;
        this.movement = movement;
        this.pattern = pattern;
        this.amount = amount;
        this.width = width;
    }

    @Override
    public PhaseType phaseType() {
        return type;
    }

    @Override
    public void init() {
        super.init();
        interval = 30;
    }

    private Shape shape(DanmakuTemplate template) {
        return switch (pattern) {
            case LINE -> Shapes.arrow(template, amount, DISTANCE, width);
            case CIRCLE -> Shapes.circle(template, amount, 0F, DISTANCE);
            case RANDOM_RING -> Shapes.randomRing(template, amount, width, DISTANCE);
            case RING -> Shapes.ring(template, amount, width, 0F, DISTANCE);
            case WIDE -> Shapes.wide(template, amount, width, 0F, DISTANCE);
            case SPHERE -> Shapes.sphere(template, amount, amount / 2, 0F, DISTANCE);
        };
    }

    @Override
    public void serverUpdate() {
        super.serverUpdate();
        if (!isCounterStart() || !canAttack()) {
            return;
        }
        Mob mob = entity();
        LivingEntity target = mob.getTarget();
        mob.lookAt(target, 30F, 30F);
        Vector3 pos = Vector3.of(mob);
        Vector3 forward = Vector3.directionToEntity(pos, target);
        DanmakuTemplate template = DanmakuTemplate.builder()
                .setUser(mob)
                .setShot(shot)
                .setMovementData(movement)
                .setDirection(forward)
                .build();
        JTGSounds.playShot(mob);
        DanmakuManager.get(mob.level()).spawn(shape(template)
                .draw(pos, Quat.lookRotation(forward, Vector3.UP), 0).spawnedDanmaku());
    }

    @Override
    public void dropLoot(DamageSource source) {
        Mob mob = entity();
        ItemStack stack = ItemDanmaku.createStack(variant);
        stack.setCount(mob.getRandom().nextInt(5) + 2);
        ItemDanmaku.setAmount(stack, amount);
        ItemDanmaku.setSpeed(stack, movement.speedOriginal());
        ItemDanmaku.setGravity(stack, movement.gravity());
        ItemDanmaku.setPattern(stack, pattern);
        shot.writeToItemStack(stack);
        mob.spawnAtLocation(stack);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = super.serializeNBT();
        tag.putString("variant", variant.getRegistryName().toString());
        tag.put("speed", movement.toNbt());
        tag.putByte("shape", (byte) pattern.ordinal());
        tag.putInt("amount", amount);
        tag.putFloat("width", width);
        tag.put("shotData", shot.toNbt());
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        super.deserializeNBT(tag);
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("variant"));
        DanmakuVariant saved = id == null ? null : KekkaiRegistries.DANMAKU_VARIANTS.get().getValue(id);
        variant = saved != null ? saved : KekkaiDanmakuVariants.DEFAULT.get();
        ItemDanmaku.Pattern[] patterns = ItemDanmaku.Pattern.values();
        int patternId = tag.getByte("shape");
        pattern = patternId >= 0 && patternId < patterns.length ? patterns[patternId] : ItemDanmaku.Pattern.LINE;
        amount = tag.getInt("amount");
        width = tag.getFloat("width");
        shot = ShotData.fromNbt(tag.getCompound("shotData"));
        movement = MovementData.fromNbt(tag.getCompound("speed"));
    }
}
