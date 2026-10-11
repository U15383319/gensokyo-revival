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

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import io.github.teamgensouspark.kekkai.danmaku.form.Form;
import io.github.teamgensouspark.kekkai.danmaku.subentity.SubEntityType;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.IForgeRegistry;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.Locale;

/**
 * A material for the danmaku crafting table, in the material slot (container slot 0). It changes the danmaku it is
 * crafted onto: form, colors and behavior are replaced when set, the rest is added on. It costs score. 1.12.2 made
 * these in code; now they are data of the type {@code journeytogensokyo:danmaku}:
 * <pre>
 * {
 *   "type": "journeytogensokyo:danmaku",
 *   "ingredient": {"tag": "forge:gems/diamond"},
 *   "score_cost": 3000,
 *   "form": "kekkai:crystal1",           (optional)
 *   "main_color": "saturated_cyan",      (a LibColor name or a number, optional)
 *   "secondary_color": 16777215,         (optional)
 *   "sub_entity": "kekkai:fire",         (optional)
 *   "damage": 1.2, "size": [0, 0, 0], "delay": 0, "end": 0,
 *   "speed": 0, "gravity": [0, -0.03, 0]
 * }
 * </pre>
 */
public class DanmakuRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final Ingredient ingredient;
    private final int scoreCost;
    @Nullable
    private final Form form;
    @Nullable
    private final Integer mainColor;
    @Nullable
    private final Integer secondaryColor;
    @Nullable
    private final SubEntityType subEntity;
    private final float damage;
    private final Vector3 size;
    private final int delay;
    private final int end;
    private final double speed;
    private final Vector3 gravity;

    public DanmakuRecipe(ResourceLocation id, Ingredient ingredient, int scoreCost, @Nullable Form form,
                         @Nullable Integer mainColor, @Nullable Integer secondaryColor,
                         @Nullable SubEntityType subEntity, float damage, Vector3 size, int delay, int end,
                         double speed, Vector3 gravity) {
        this.id = id;
        this.ingredient = ingredient;
        this.scoreCost = scoreCost;
        this.form = form;
        this.mainColor = mainColor;
        this.secondaryColor = secondaryColor;
        this.subEntity = subEntity;
        this.damage = damage;
        this.size = size;
        this.delay = delay;
        this.end = end;
        this.speed = speed;
        this.gravity = gravity;
    }

    public Ingredient ingredient() {
        return ingredient;
    }

    public int scoreCost() {
        return scoreCost;
    }

    @Nullable
    public Form form() {
        return form;
    }

    @Nullable
    public Integer mainColor() {
        return mainColor;
    }

    @Nullable
    public Integer secondaryColor() {
        return secondaryColor;
    }

    @Nullable
    public SubEntityType subEntity() {
        return subEntity;
    }

    public float damage() {
        return damage;
    }

    public Vector3 size() {
        return size;
    }

    public int delay() {
        return delay;
    }

    public int end() {
        return end;
    }

    public double speed() {
        return speed;
    }

    public Vector3 gravity() {
        return gravity;
    }

    /** The material is the first slot of the container. */
    @Override
    public boolean matches(Container container, Level level) {
        return ingredient.test(container.getItem(0));
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return JTGRecipes.DANMAKU_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return JTGRecipes.DANMAKU.get();
    }

    public static class Serializer implements RecipeSerializer<DanmakuRecipe> {

        @Override
        public DanmakuRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new DanmakuRecipe(id,
                    Ingredient.fromJson(GsonHelper.getNonNull(json, "ingredient")),
                    GsonHelper.getAsInt(json, "score_cost"),
                    json.has("form") ? entry(KekkaiRegistries.FORMS.get(), json, "form") : null,
                    json.has("main_color") ? color(json.get("main_color")) : null,
                    json.has("secondary_color") ? color(json.get("secondary_color")) : null,
                    json.has("sub_entity") ? entry(KekkaiRegistries.SUB_ENTITY_TYPES.get(), json, "sub_entity") : null,
                    GsonHelper.getAsFloat(json, "damage", 0F),
                    vector(json, "size"),
                    GsonHelper.getAsInt(json, "delay", 0),
                    GsonHelper.getAsInt(json, "end", 0),
                    GsonHelper.getAsDouble(json, "speed", 0D),
                    vector(json, "gravity"));
        }

        private static <T> T entry(IForgeRegistry<T> registry, JsonObject json, String key) {
            ResourceLocation id = ResourceLocation.tryParse(GsonHelper.getAsString(json, key));
            T value = id == null ? null : registry.getValue(id);
            if (value == null || !registry.containsKey(id)) {
                throw new JsonParseException("Unknown " + key + " " + id);
            }
            return value;
        }

        /** A number, or the name of a LibColor constant without its prefix, like {@code saturated_green}. */
        private static int color(JsonElement element) {
            if (element.getAsJsonPrimitive().isNumber()) {
                return element.getAsInt();
            }
            String name = "COLOR_" + element.getAsString().toUpperCase(Locale.ROOT);
            try {
                Field field = LibColor.class.getField(name);
                return field.getInt(null);
            } catch (ReflectiveOperationException e) {
                throw new JsonParseException("Unknown color " + element.getAsString());
            }
        }

        private static Vector3 vector(JsonObject json, String key) {
            if (!json.has(key)) {
                return Vector3.ZERO;
            }
            JsonArray array = GsonHelper.getAsJsonArray(json, key);
            return new Vector3(array.get(0).getAsDouble(), array.get(1).getAsDouble(), array.get(2).getAsDouble());
        }

        @Nullable
        @Override
        public DanmakuRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            Ingredient ingredient = Ingredient.fromNetwork(buf);
            int scoreCost = buf.readVarInt();
            Form form = buf.readBoolean() ? KekkaiRegistries.FORMS.get().getValue(buf.readResourceLocation()) : null;
            Integer mainColor = buf.readBoolean() ? buf.readInt() : null;
            Integer secondaryColor = buf.readBoolean() ? buf.readInt() : null;
            SubEntityType subEntity = buf.readBoolean()
                    ? KekkaiRegistries.SUB_ENTITY_TYPES.get().getValue(buf.readResourceLocation()) : null;
            return new DanmakuRecipe(id, ingredient, scoreCost, form, mainColor, secondaryColor, subEntity,
                    buf.readFloat(), readVector(buf), buf.readVarInt(), buf.readVarInt(), buf.readDouble(),
                    readVector(buf));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, DanmakuRecipe recipe) {
            recipe.ingredient.toNetwork(buf);
            buf.writeVarInt(recipe.scoreCost);
            buf.writeBoolean(recipe.form != null);
            if (recipe.form != null) {
                buf.writeResourceLocation(KekkaiRegistries.FORMS.get().getKey(recipe.form));
            }
            buf.writeBoolean(recipe.mainColor != null);
            if (recipe.mainColor != null) {
                buf.writeInt(recipe.mainColor);
            }
            buf.writeBoolean(recipe.secondaryColor != null);
            if (recipe.secondaryColor != null) {
                buf.writeInt(recipe.secondaryColor);
            }
            buf.writeBoolean(recipe.subEntity != null);
            if (recipe.subEntity != null) {
                buf.writeResourceLocation(KekkaiRegistries.SUB_ENTITY_TYPES.get().getKey(recipe.subEntity));
            }
            buf.writeFloat(recipe.damage);
            writeVector(buf, recipe.size);
            buf.writeVarInt(recipe.delay);
            buf.writeVarInt(recipe.end);
            buf.writeDouble(recipe.speed);
            writeVector(buf, recipe.gravity);
        }

        private static Vector3 readVector(FriendlyByteBuf buf) {
            return new Vector3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        }

        private static void writeVector(FriendlyByteBuf buf, Vector3 vector) {
            buf.writeDouble(vector.x());
            buf.writeDouble(vector.y());
            buf.writeDouble(vector.z());
        }
    }
}
