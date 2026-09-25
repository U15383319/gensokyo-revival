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
package arekkuusu.grimoireofalice.api.recipes;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * What the world must be like for an altar recipe to work. This replaces the 1.12.2 recipe subclasses
 * {@code AltarRecipeMoonPhase}, {@code AltarRecipeDimension}, {@code AltarRecipeRain} and {@code AltarRecipeThunder}.
 */
public record AltarCondition(Type type, @Nullable MoonPhase phase, @Nullable ResourceKey<Level> dimension) {

	public static final AltarCondition NONE = new AltarCondition(Type.NONE, null, null);

	public boolean test(Level level) {
		return switch(type) {
			case NONE -> true;
			case MOON_PHASE -> !level.isDay() && phase != null && phase.ordinal() == level.getMoonPhase();
			case DIMENSION -> level.dimension() == dimension;
			case RAIN -> level.isRaining() || level.isThundering();
			case THUNDER -> level.isThundering();
		};
	}

	/** A short description for JEI, or null when there is no condition. */
	@Nullable
	public Component describe() {
		return switch(type) {
			case NONE -> null;
			case MOON_PHASE -> Component.translatable("grimoire.altar.condition.moon_phase",
					Component.translatable("grimoire.altar.moon_phase." + phase.getName()));
			case DIMENSION -> Component.translatable("grimoire.altar.condition.dimension", dimension.location().toString());
			case RAIN -> Component.translatable("grimoire.altar.condition.rain");
			case THUNDER -> Component.translatable("grimoire.altar.condition.thunder");
		};
	}

	public static AltarCondition fromJson(@Nullable JsonObject json) {
		if(json == null) {
			return NONE;
		}
		String typeName = GsonHelper.getAsString(json, "type");
		Type type;
		try {
			type = Type.valueOf(typeName.toUpperCase(Locale.ROOT));
		} catch(IllegalArgumentException e) {
			throw new JsonParseException("Unknown altar condition " + typeName);
		}
		return switch(type) {
			case MOON_PHASE -> new AltarCondition(type, MoonPhase.byName(GsonHelper.getAsString(json, "phase")), null);
			case DIMENSION -> new AltarCondition(type, null, ResourceKey.create(Registries.DIMENSION,
					ResourceLocation.tryParse(GsonHelper.getAsString(json, "dimension"))));
			default -> new AltarCondition(type, null, null);
		};
	}

	public void toNetwork(FriendlyByteBuf buf) {
		buf.writeEnum(type);
		if(type == Type.MOON_PHASE) {
			buf.writeEnum(phase);
		} else if(type == Type.DIMENSION) {
			buf.writeResourceKey(dimension);
		}
	}

	public static AltarCondition fromNetwork(FriendlyByteBuf buf) {
		Type type = buf.readEnum(Type.class);
		return switch(type) {
			case MOON_PHASE -> new AltarCondition(type, buf.readEnum(MoonPhase.class), null);
			case DIMENSION -> new AltarCondition(type, null, buf.readResourceKey(Registries.DIMENSION));
			default -> new AltarCondition(type, null, null);
		};
	}

	public enum Type {
		NONE,
		MOON_PHASE,
		DIMENSION,
		RAIN,
		THUNDER
	}
}
