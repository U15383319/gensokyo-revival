// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.item;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuVariant;
import io.github.teamgensouspark.kekkai.danmaku.KekkaiDanmakuVariants;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.subentity.KekkaiSubEntities;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A stack of danmaku that can be thrown. Each stack is a {@link DanmakuVariant}, or a custom shot if {@code custom}
 * is set, fired in a {@link Pattern}. Stacks are used up unless they are infinite, which creative players make them.
 *
 * <p>NBT: {@code variant}, {@code amount}, {@code speed}, {@code pattern}, {@code gravityX/Y/Z}, {@code infinity},
 * {@code custom}, and {@code shotData}.
 */
public class ItemDanmaku extends Item {
    public static final String NBT_VARIANT = "variant";
    public static final String NBT_AMOUNT = "amount";
    public static final String NBT_SPEED = "speed";
    public static final String NBT_PATTERN = "pattern";
    public static final String NBT_INFINITY = "infinity";
    public static final String NBT_CUSTOM = "custom";

    public ItemDanmaku(Properties properties) {
        super(properties);
    }

    /** How the danmaku of a stack are spread. Shift using gives a narrower spread. */
    public enum Pattern {
        LINE {
            @Override
            List<Danmaku> make(DanmakuTemplate template, int amount, double speed, boolean alternate, double offset) {
                DanmakuTemplate.Builder builder = template.toBuilder()
                        .setPos(template.pos().offset(template.direction(), offset));
                DanmakuManager manager = DanmakuManager.get(template.level());
                List<Danmaku> res = new ArrayList<>(amount);
                for (int i = 1; i <= amount; i++) {
                    builder.setMovementData(speed / amount * i, template.movement().gravity());
                    res.add(manager.create(builder.build()));
                }
                manager.spawn(res);
                return res;
            }
        },
        RANDOM_RING {
            @Override
            List<Danmaku> make(DanmakuTemplate template, int amount, double speed, boolean alternate, double offset) {
                return DanmakuCreationHelper.createRandomRingShot(template, amount, alternate ? 60F : 120F, offset);
            }
        },
        WIDE {
            @Override
            List<Danmaku> make(DanmakuTemplate template, int amount, double speed, boolean alternate, double offset) {
                return DanmakuCreationHelper.createWideShot(template, amount, amount * (alternate ? 4F : 8F), 0F,
                        offset);
            }
        },
        CIRCLE {
            @Override
            List<Danmaku> make(DanmakuTemplate template, int amount, double speed, boolean alternate, double offset) {
                return DanmakuCreationHelper.createCircleShot(template, amount, 0F, offset);
            }
        },
        RING {
            @Override
            List<Danmaku> make(DanmakuTemplate template, int amount, double speed, boolean alternate, double offset) {
                return DanmakuCreationHelper.createRingShot(template, amount, alternate ? 7.5F : 15F,
                        template.level().random.nextFloat() * 360F, offset);
            }
        },
        SPHERE {
            @Override
            List<Danmaku> make(DanmakuTemplate template, int amount, double speed, boolean alternate, double offset) {
                return DanmakuCreationHelper.createSphereShot(template, amount, amount / 2, 0F, offset);
            }
        };

        abstract List<Danmaku> make(DanmakuTemplate template, int amount, double speed, boolean alternate,
                                    double offset);

        public String getDescriptionId() {
            return "item.kekkai.danmaku.pattern." + name().toLowerCase(Locale.ROOT);
        }

        static Pattern byId(int id) {
            Pattern[] values = values();
            return id >= 0 && id < values.length ? values[id] : LINE;
        }
    }

    /* ============================== Stack data ============================== */

    private static CompoundTag tag(ItemStack stack) {
        return stack.getOrCreateTag();
    }

    public static DanmakuVariant getVariant(ItemStack stack) {
        ResourceLocation id = ResourceLocation.tryParse(tag(stack).getString(NBT_VARIANT));
        DanmakuVariant variant = id == null ? null : KekkaiRegistries.DANMAKU_VARIANTS.get().getValue(id);
        return variant == null ? KekkaiDanmakuVariants.DEFAULT.get() : variant;
    }

    public static int getAmount(ItemStack stack) {
        return tag(stack).contains(NBT_AMOUNT) ? tag(stack).getInt(NBT_AMOUNT) : 1;
    }

    public static void setAmount(ItemStack stack, int amount) {
        tag(stack).putInt(NBT_AMOUNT, amount);
    }

    public static double getSpeed(ItemStack stack) {
        return tag(stack).contains(NBT_SPEED) ? tag(stack).getDouble(NBT_SPEED) : 0.4;
    }

    public static void setSpeed(ItemStack stack, double speed) {
        tag(stack).putDouble(NBT_SPEED, speed);
    }

    public static Pattern getPattern(ItemStack stack) {
        return Pattern.byId(tag(stack).getByte(NBT_PATTERN));
    }

    public static void setPattern(ItemStack stack, Pattern pattern) {
        tag(stack).putByte(NBT_PATTERN, (byte) pattern.ordinal());
    }

    public static Vector3 getGravity(ItemStack stack) {
        CompoundTag tag = tag(stack);
        return new Vector3(tag.getDouble("gravityX"), tag.getDouble("gravityY"), tag.getDouble("gravityZ"));
    }

    public static void setGravity(ItemStack stack, Vector3 gravity) {
        CompoundTag tag = tag(stack);
        tag.putDouble("gravityX", gravity.x());
        tag.putDouble("gravityY", gravity.y());
        tag.putDouble("gravityZ", gravity.z());
    }

    public static boolean isInfinite(ItemStack stack) {
        return tag(stack).getBoolean(NBT_INFINITY);
    }

    public static void setInfinite(ItemStack stack, boolean infinite) {
        tag(stack).putBoolean(NBT_INFINITY, infinite);
    }

    /** Custom stacks use their own shot data directly, instead of the variant. */
    public static boolean isCustom(ItemStack stack) {
        return tag(stack).getBoolean(NBT_CUSTOM);
    }

    public static void setCustom(ItemStack stack, boolean custom) {
        tag(stack).putBoolean(NBT_CUSTOM, custom);
    }

    /** A stack of a variant, with a random color. */
    public static ItemStack createStack(DanmakuVariant variant) {
        ItemStack stack = new ItemStack(KekkaiItems.DANMAKU.get());
        tag(stack).putString(NBT_VARIANT, variant.getRegistryName().toString());
        setGravity(stack, variant.getMovementData().gravity());
        setSpeed(stack, variant.getMovementData().speedOriginal());
        setCustom(stack, false);
        return variant.getShotData().setMainColor(LibColor.randomSaturatedColor()).writeToItemStack(stack);
    }

    /* ============================== Shooting ============================== */

    /**
     * Fires the danmaku of a stack.
     *
     * @param alternateMode Narrower spread, used when sneaking.
     * @param offset        How far in front of {@code pos} the danmaku start.
     * @return The created danmaku. Empty on the client.
     */
    public static List<Danmaku> shootDanmaku(ItemStack stack, Level level, @Nullable LivingEntity user,
                                             boolean alternateMode, Vector3 pos, Vector3 direction, double offset) {
        if (level.isClientSide) {
            return List.of();
        }
        int amount = getAmount(stack);
        double speed = getSpeed(stack);
        Vector3 gravity = getGravity(stack);
        ShotData shot = ShotData.fromItemStack(stack);
        Quat orientation = user == null ? Quat.orientationOfVec(direction) : Quat.orientationOf(user);

        DanmakuTemplate template;
        if (isCustom(stack)) {
            template = DanmakuTemplate.builder()
                    .setLevel(level)
                    .setUser(user)
                    .setShot(shot)
                    .setMovementData(speed, gravity)
                    .setPos(pos)
                    .setDirection(direction)
                    .setOrientation(orientation)
                    .build();
        } else {
            template = getVariant(stack).create(level, user, alternateMode, pos, direction).toBuilder()
                    .clearBoundingBoxes()
                    .setShot(shot)
                    .setMovementData(speed, gravity)
                    .build();
        }
        return getPattern(stack).make(template, amount, speed, alternateMode, offset);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ShotData shot = ShotData.fromItemStack(stack);
        if (!level.isClientSide) {
            if (player.getAbilities().instabuild) {
                setInfinite(stack, true);
            }
            Vector3 pos = new Vector3(player.getX(), player.getEyeY() - shot.sizeY() / 2, player.getZ());
            List<Danmaku> fired = shootDanmaku(stack, level, player, player.isShiftKeyDown(), pos,
                    Vector3.of(player.getLookAngle()), shot.sizeZ() / 3 * 2);
            if (fired.isEmpty()) {
                return InteractionResultHolder.fail(stack);
            }
            if (!isInfinite(stack)) {
                stack.shrink(1);
            }
            shot.form().playShotSound(player, shot);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isInfinite(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        Component controller = isCustom(stack)
                ? ShotData.fromItemStack(stack).form().getName()
                : getVariant(stack).getName();
        return Component.translatable("item.kekkai.danmaku.named", controller);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        ShotData shot = ShotData.fromItemStack(stack);
        Vector3 gravity = getGravity(stack);
        String prefix = "item.kekkai.danmaku.";
        tooltip.add(line(prefix + "damage", String.format(Locale.ROOT, "%.1f", shot.damage())));
        tooltip.add(line(prefix + "size",
                String.format(Locale.ROOT, "%.2f %.2f %.2f", shot.sizeX(), shot.sizeY(), shot.sizeZ())));
        tooltip.add(line(prefix + "amount", getAmount(stack)));
        if (isCustom(stack)) {
            tooltip.add(line(prefix + "form", shot.form().getName()));
        }
        tooltip.add(line(prefix + "pattern", Component.translatable(getPattern(stack).getDescriptionId())));
        tooltip.add(line(prefix + "speed", String.format(Locale.ROOT, "%.2f", getSpeed(stack))));
        tooltip.add(line(prefix + "gravity", gravity.equals(Vector3.ZERO)
                ? Component.translatable(prefix + "no_gravity")
                : Component.literal(String.format(Locale.ROOT, "%.2f %.2f %.2f", gravity.x(), gravity.y(),
                gravity.z()))));
        tooltip.add(line(prefix + "edge_color", String.format("#%06X", shot.edgeColor())));
        tooltip.add(line(prefix + "core_color", String.format("#%06X", shot.coreColor())));
        if (shot.subEntity() != KekkaiSubEntities.DEFAULT.get()) {
            tooltip.add(line(prefix + "sub_entity", shot.subEntity().getName()));
        }
        if (isInfinite(stack)) {
            tooltip.add(Component.translatable(prefix + "infinity").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    private static MutableComponent line(String key, Object value) {
        return Component.translatable(key, value).withStyle(ChatFormatting.GRAY);
    }

    /** The model of a stack: the form model for custom stacks, the variant model otherwise. */
    public static ResourceLocation getModelLocation(ItemStack stack) {
        if (isCustom(stack)) {
            ResourceLocation form = ShotData.fromItemStack(stack).form().getRegistryName();
            return ResourceLocation.tryBuild(form.getNamespace(), "item/danmaku/form/" + form.getPath());
        }
        ResourceLocation variant = getVariant(stack).getRegistryName();
        return ResourceLocation.tryBuild(variant.getNamespace(), "item/danmaku/variant/" + variant.getPath());
    }
}
