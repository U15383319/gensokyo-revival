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
package net.katsstuff.journeytogensokyo.crafting;

import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.item.ItemDanmaku;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;

/**
 * What the danmaku crafting table makes of a danmaku stack: bullet cores in the copy slot add to the stack, those in
 * the amount slot add danmaku to each shot, the material changes the shot, and bullet cores laid out in the grid pick
 * a pattern. The rules and limits are those of 1.12.2.
 */
public final class DanmakuCrafting {
    /** At most this many danmaku a shot, DanmakuCore's default. */
    public static final int MAX_AMOUNT = 32;

    private static final Map<ItemDanmaku.Pattern, Integer> PATTERN_COSTS = Map.of(
            ItemDanmaku.Pattern.LINE, 10,
            ItemDanmaku.Pattern.RANDOM_RING, 20,
            ItemDanmaku.Pattern.WIDE, 30,
            ItemDanmaku.Pattern.CIRCLE, 35,
            ItemDanmaku.Pattern.SPHERE, 2000,
            ItemDanmaku.Pattern.RING, 35);

    private final ItemStack danmaku;
    private final ItemStack copies;
    private final ItemStack amount;
    @Nullable
    private final DanmakuRecipe recipe;
    private final IntFunction<Optional<ItemDanmaku.Pattern>> patternFor;

    /**
     * @param patternFor The pattern the grid makes for a number of danmaku a shot, since some need a few.
     */
    public DanmakuCrafting(ItemStack danmaku, ItemStack copies, ItemStack amount, @Nullable DanmakuRecipe recipe,
                           IntFunction<Optional<ItemDanmaku.Pattern>> patternFor) {
        this.danmaku = danmaku;
        this.copies = copies;
        this.amount = amount;
        this.recipe = recipe;
        this.patternFor = patternFor;
    }

    @Nullable
    public DanmakuRecipe recipe() {
        return recipe;
    }

    public Optional<ItemDanmaku.Pattern> pattern() {
        return patternFor.apply(amountCombined());
    }

    public int requiredScore() {
        return (recipe == null ? 0 : recipe.scoreCost()) + pattern().map(PATTERN_COSTS::get).orElse(0);
    }

    /** The crafted danmaku, or nothing if the player doesn't have the score. */
    public ItemStack createOutput(int score) {
        if (requiredScore() > score) {
            return ItemStack.EMPTY;
        }
        ItemStack result = danmaku.copy();
        if (recipe != null) {
            shotCombined().writeToItemStack(result);
            ItemDanmaku.setSpeed(result, speedCombined());
            ItemDanmaku.setGravity(result, gravityCombined());
            ItemDanmaku.setCustom(result, true);
        }
        pattern().ifPresent(pattern -> ItemDanmaku.setPattern(result, pattern));
        result.setCount(stackSizeCombined());
        if (amountCombined() != 1) {
            ItemDanmaku.setAmount(result, amountCombined());
        }
        return result;
    }

    public ShotData shotCurrent() {
        return ShotData.fromItemStack(danmaku);
    }

    /** The shot after the material, or the current one without. */
    public ShotData shotCombined() {
        ShotData current = shotCurrent();
        if (recipe == null) {
            return current;
        }
        ShotData shot = current
                .setDamage(Mth.clamp(round(current.damage() + recipe.damage()), 0F, 6F))
                .setSize(Mth.clamp(round(current.sizeX() + (float) recipe.size().x()), 0.01F, 2F),
                        Mth.clamp(round(current.sizeY() + (float) recipe.size().y()), 0.01F, 2F),
                        Mth.clamp(round(current.sizeZ() + (float) recipe.size().z()), 0.01F, 2F))
                .setDelay(Mth.clamp(current.delay() + recipe.delay(), 0, 100))
                .setEnd(Mth.clamp(current.end() + recipe.end(), 1, 120));
        if (recipe.form() != null) {
            shot = shot.setForm(recipe.form());
        }
        if (recipe.subEntity() != null) {
            shot = shot.setSubEntity(recipe.subEntity());
        }
        if (recipe.mainColor() != null) {
            shot = shot.setMainColor(recipe.mainColor());
        }
        if (recipe.secondaryColor() != null) {
            shot = shot.setSecondaryColor(recipe.secondaryColor());
        }
        return shot;
    }

    private static float round(float value) {
        return Math.round(value * 100F) / 100F;
    }

    public double speedCurrent() {
        return ItemDanmaku.getSpeed(danmaku);
    }

    public double speedCombined() {
        return recipe == null ? speedCurrent() : Mth.clamp(speedCurrent() + recipe.speed(), 0D, 2D);
    }

    public Vector3 gravityCurrent() {
        return ItemDanmaku.getGravity(danmaku);
    }

    public Vector3 gravityCombined() {
        Vector3 current = gravityCurrent();
        if (recipe == null) {
            return current;
        }
        Vector3 added = recipe.gravity();
        return new Vector3(Mth.clamp(current.x() + added.x(), -0.5D, 0.5D),
                Mth.clamp(current.y() + added.y(), -0.5D, 0.5D), Mth.clamp(current.z() + added.z(), -0.5D, 0.5D));
    }

    public ItemDanmaku.Pattern patternCurrent() {
        return ItemDanmaku.getPattern(danmaku);
    }

    public int stackSizeCombined() {
        return Math.min(danmaku.getCount() + copies.getCount(), 64);
    }

    public int amountCurrent() {
        return ItemDanmaku.getAmount(danmaku);
    }

    public int amountCombined() {
        return Math.min(amountCurrent() + amount.getCount(), MAX_AMOUNT);
    }
}
