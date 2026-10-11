// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;

/**
 * A soft glowing mote of a color, Mirror's {@code ParticleGlow}: it shrinks and fades over its life. The size is in
 * Mirror's units, a tenth of a block each.
 */
public record GlowParticleOptions(float red, float green, float blue, float scale, int lifetime)
        implements ParticleOptions {

    public static final Codec<GlowParticleOptions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("red").forGetter(GlowParticleOptions::red),
            Codec.FLOAT.fieldOf("green").forGetter(GlowParticleOptions::green),
            Codec.FLOAT.fieldOf("blue").forGetter(GlowParticleOptions::blue),
            Codec.FLOAT.fieldOf("scale").forGetter(GlowParticleOptions::scale),
            Codec.INT.fieldOf("lifetime").forGetter(GlowParticleOptions::lifetime)
    ).apply(instance, GlowParticleOptions::new));

    @SuppressWarnings("deprecation")
    public static final Deserializer<GlowParticleOptions> DESERIALIZER = new Deserializer<>() {
        @Override
        public GlowParticleOptions fromCommand(ParticleType<GlowParticleOptions> type, StringReader reader)
                throws CommandSyntaxException {
            reader.expect(' ');
            float red = reader.readFloat();
            reader.expect(' ');
            float green = reader.readFloat();
            reader.expect(' ');
            float blue = reader.readFloat();
            reader.expect(' ');
            float scale = reader.readFloat();
            reader.expect(' ');
            return new GlowParticleOptions(red, green, blue, scale, reader.readInt());
        }

        @Override
        public GlowParticleOptions fromNetwork(ParticleType<GlowParticleOptions> type, FriendlyByteBuf buf) {
            return new GlowParticleOptions(buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
                    buf.readVarInt());
        }
    };

    /** A color given as 0xRRGGBB. */
    public static GlowParticleOptions ofColor(int color, float scale, int lifetime) {
        return new GlowParticleOptions((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F,
                scale, lifetime);
    }

    @Override
    public ParticleType<?> getType() {
        return KekkaiParticles.GLOW.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        buf.writeFloat(red);
        buf.writeFloat(green);
        buf.writeFloat(blue);
        buf.writeFloat(scale);
        buf.writeVarInt(lifetime);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.2f %d", ForgeRegistries.PARTICLE_TYPES.getKey(getType()),
                red, green, blue, scale, lifetime);
    }
}
