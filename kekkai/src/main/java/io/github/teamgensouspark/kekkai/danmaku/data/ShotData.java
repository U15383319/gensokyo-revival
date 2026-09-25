// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.data;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.danmaku.form.Form;
import io.github.teamgensouspark.kekkai.danmaku.form.KekkaiForms;
import io.github.teamgensouspark.kekkai.danmaku.subentity.KekkaiSubEntities;
import io.github.teamgensouspark.kekkai.danmaku.subentity.SubEntityType;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * The visual and gameplay properties of a danmaku shot. Immutable: every {@code setX} method returns a new instance,
 * same as DanmakuCore's {@code ShotData}.
 *
 * <p>The edge color is the "main" color seen from afar, the core color is the color at the center.
 *
 * @param form                The shape of the danmaku.
 * @param renderProperties    Extra per-shot values used by the form's renderer.
 * @param edgeColor           RGB color of the edge.
 * @param coreColor           RGB color of the core.
 * @param damage              Damage done to entities hit.
 * @param sizeX               Width in blocks.
 * @param sizeY               Height in blocks.
 * @param sizeZ               Length in blocks, along the direction of travel.
 * @param delay               Ticks the danmaku stays still before it starts moving.
 * @param end                 Ticks until the danmaku disappears.
 * @param subEntity           The behavior of the danmaku.
 * @param subEntityProperties Extra values read by the sub entity.
 */
public record ShotData(
        Form form,
        Map<String, Float> renderProperties,
        int edgeColor,
        int coreColor,
        float damage,
        float sizeX,
        float sizeY,
        float sizeZ,
        int delay,
        int end,
        SubEntityType subEntity,
        Map<String, Double> subEntityProperties
) {
    public static final String NBT_SHOT_DATA = "shotData";

    public ShotData {
        Objects.requireNonNull(form, "form");
        Objects.requireNonNull(subEntity, "subEntity");
        renderProperties = Map.copyOf(renderProperties);
        subEntityProperties = Map.copyOf(subEntityProperties);
    }

    /** A red sphere with a white core, 0.5 blocks big, lasting 80 ticks. Registries must be loaded. */
    public static ShotData defaultShot() {
        return new ShotData(
                KekkaiForms.SPHERE.get(),
                Map.of(),
                LibColor.COLOR_SATURATED_RED,
                0xFFFFFF,
                0.5F,
                0.5F,
                0.5F,
                0.5F,
                0,
                80,
                KekkaiSubEntities.DEFAULT.get(),
                Map.of());
    }

    /* ============================== Derived ============================== */

    /** The color the danmaku is known by. White and black edges are treated as the core being the main color. */
    public int mainColor() {
        return edgeColor == 0xFFFFFF || edgeColor == 0x000000 ? coreColor : edgeColor;
    }

    public int secondaryColor() {
        return edgeColor == 0xFFFFFF || edgeColor == 0x000000 ? edgeColor : coreColor;
    }

    public float getRenderProperty(String name, float defaultValue) {
        return renderProperties.getOrDefault(name, defaultValue);
    }

    public double getSubEntityProperty(String name, double defaultValue) {
        return subEntityProperties.getOrDefault(name, defaultValue);
    }

    /* ============================== Copy setters ============================== */

    public ShotData setForm(Form form) {
        return new ShotData(form, renderProperties, edgeColor, coreColor, damage, sizeX, sizeY, sizeZ, delay, end,
                subEntity, subEntityProperties);
    }

    public ShotData setRenderProperties(Map<String, Float> renderProperties) {
        return new ShotData(form, renderProperties, edgeColor, coreColor, damage, sizeX, sizeY, sizeZ, delay, end,
                subEntity, subEntityProperties);
    }

    public ShotData addRenderProperty(String name, float value) {
        Map<String, Float> props = new HashMap<>(renderProperties);
        props.put(name, value);
        return setRenderProperties(props);
    }

    public ShotData setEdgeColor(int edgeColor) {
        return new ShotData(form, renderProperties, edgeColor, coreColor, damage, sizeX, sizeY, sizeZ, delay, end,
                subEntity, subEntityProperties);
    }

    public ShotData setCoreColor(int coreColor) {
        return new ShotData(form, renderProperties, edgeColor, coreColor, damage, sizeX, sizeY, sizeZ, delay, end,
                subEntity, subEntityProperties);
    }

    /** Sets whichever of the edge and core colors counts as the main color. */
    public ShotData setMainColor(int color) {
        return edgeColor == 0xFFFFFF || edgeColor == 0x000000 ? setCoreColor(color) : setEdgeColor(color);
    }

    public ShotData setSecondaryColor(int color) {
        return edgeColor == 0xFFFFFF || edgeColor == 0x000000 ? setEdgeColor(color) : setCoreColor(color);
    }

    public ShotData setDamage(float damage) {
        return new ShotData(form, renderProperties, edgeColor, coreColor, damage, sizeX, sizeY, sizeZ, delay, end,
                subEntity, subEntityProperties);
    }

    public ShotData setSize(float sizeX, float sizeY, float sizeZ) {
        return new ShotData(form, renderProperties, edgeColor, coreColor, damage, sizeX, sizeY, sizeZ, delay, end,
                subEntity, subEntityProperties);
    }

    public ShotData setSize(float size) {
        return setSize(size, size, size);
    }

    public ShotData setSizeX(float sizeX) {
        return setSize(sizeX, sizeY, sizeZ);
    }

    public ShotData setSizeY(float sizeY) {
        return setSize(sizeX, sizeY, sizeZ);
    }

    public ShotData setSizeZ(float sizeZ) {
        return setSize(sizeX, sizeY, sizeZ);
    }

    public ShotData scaleSize(float scale) {
        return scaleSize(scale, scale, scale);
    }

    public ShotData scaleSize(float scaleX, float scaleY, float scaleZ) {
        return setSize(sizeX * scaleX, sizeY * scaleY, sizeZ * scaleZ);
    }

    public ShotData setDelay(int delay) {
        return new ShotData(form, renderProperties, edgeColor, coreColor, damage, sizeX, sizeY, sizeZ, delay, end,
                subEntity, subEntityProperties);
    }

    public ShotData setEnd(int end) {
        return new ShotData(form, renderProperties, edgeColor, coreColor, damage, sizeX, sizeY, sizeZ, delay, end,
                subEntity, subEntityProperties);
    }

    public ShotData setSubEntity(SubEntityType subEntity) {
        return new ShotData(form, renderProperties, edgeColor, coreColor, damage, sizeX, sizeY, sizeZ, delay, end,
                subEntity, subEntityProperties);
    }

    public ShotData setSubEntityProperties(Map<String, Double> subEntityProperties) {
        return new ShotData(form, renderProperties, edgeColor, coreColor, damage, sizeX, sizeY, sizeZ, delay, end,
                subEntity, subEntityProperties);
    }

    public ShotData addSubEntityProperty(String name, double value) {
        Map<String, Double> props = new HashMap<>(subEntityProperties);
        props.put(name, value);
        return setSubEntityProperties(props);
    }

    /* ============================== Serialization ============================== */

    public void write(FriendlyByteBuf buf) {
        buf.writeRegistryId(KekkaiRegistries.FORMS.get(), form);
        buf.writeMap(renderProperties, FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeFloat);
        buf.writeInt(edgeColor);
        buf.writeInt(coreColor);
        buf.writeFloat(damage);
        buf.writeFloat(sizeX);
        buf.writeFloat(sizeY);
        buf.writeFloat(sizeZ);
        buf.writeVarInt(delay);
        buf.writeVarInt(end);
        buf.writeRegistryId(KekkaiRegistries.SUB_ENTITY_TYPES.get(), subEntity);
        buf.writeMap(subEntityProperties, FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeDouble);
    }

    public static ShotData read(FriendlyByteBuf buf) {
        Form form = buf.readRegistryIdSafe(Form.class);
        Map<String, Float> renderProperties = buf.readMap(FriendlyByteBuf::readUtf, FriendlyByteBuf::readFloat);
        int edgeColor = buf.readInt();
        int coreColor = buf.readInt();
        float damage = buf.readFloat();
        float sizeX = buf.readFloat();
        float sizeY = buf.readFloat();
        float sizeZ = buf.readFloat();
        int delay = buf.readVarInt();
        int end = buf.readVarInt();
        SubEntityType subEntity = buf.readRegistryIdSafe(SubEntityType.class);
        Map<String, Double> subEntityProperties = buf.readMap(FriendlyByteBuf::readUtf, FriendlyByteBuf::readDouble);
        return new ShotData(form, renderProperties, edgeColor, coreColor, damage, sizeX, sizeY, sizeZ, delay, end,
                subEntity, subEntityProperties);
    }

    public CompoundTag toNbt() {
        CompoundTag tag = new CompoundTag();
        tag.putString("form", String.valueOf(KekkaiRegistries.FORMS.get().getKey(form)));
        CompoundTag renderTag = new CompoundTag();
        renderProperties.forEach(renderTag::putFloat);
        tag.put("renderProperties", renderTag);
        tag.putInt("color", edgeColor);
        tag.putInt("coreColor", coreColor);
        tag.putFloat("damage", damage);
        tag.putFloat("sizeX", sizeX);
        tag.putFloat("sizeY", sizeY);
        tag.putFloat("sizeZ", sizeZ);
        tag.putInt("delay", delay);
        tag.putInt("end", end);
        tag.putString("subEntity", String.valueOf(KekkaiRegistries.SUB_ENTITY_TYPES.get().getKey(subEntity)));
        CompoundTag subTag = new CompoundTag();
        subEntityProperties.forEach(subTag::putDouble);
        tag.put("subEntityProperties", subTag);
        return tag;
    }

    public static ShotData fromNbt(CompoundTag tag) {
        ShotData defaults = defaultShot();

        Form form = KekkaiRegistries.FORMS.get().getValue(ResourceLocation.tryParse(tag.getString("form")));
        if (form == null) {
            Kekkai.LOGGER.warn("Found unknown form {}. Using default", tag.getString("form"));
            form = defaults.form();
        }
        SubEntityType subEntity =
                KekkaiRegistries.SUB_ENTITY_TYPES.get().getValue(ResourceLocation.tryParse(tag.getString("subEntity")));
        if (subEntity == null) {
            Kekkai.LOGGER.warn("Found unknown sub entity {}. Using default", tag.getString("subEntity"));
            subEntity = defaults.subEntity();
        }

        Map<String, Float> renderProperties = new HashMap<>();
        CompoundTag renderTag = tag.getCompound("renderProperties");
        renderTag.getAllKeys().forEach(k -> renderProperties.put(k, renderTag.getFloat(k)));

        Map<String, Double> subEntityProperties = new HashMap<>();
        CompoundTag subTag = tag.getCompound("subEntityProperties");
        subTag.getAllKeys().forEach(k -> subEntityProperties.put(k, subTag.getDouble(k)));

        return new ShotData(
                form,
                renderProperties,
                tag.getInt("color"),
                tag.getInt("coreColor"),
                tag.getFloat("damage"),
                tag.getFloat("sizeX"),
                tag.getFloat("sizeY"),
                tag.getFloat("sizeZ"),
                tag.getInt("delay"),
                tag.getInt("end"),
                subEntity,
                subEntityProperties);
    }

    public static ShotData fromItemStack(ItemStack stack) {
        CompoundTag tag = stack.getTagElement(NBT_SHOT_DATA);
        return tag == null ? defaultShot() : fromNbt(tag);
    }

    public ItemStack writeToItemStack(ItemStack stack) {
        stack.getOrCreateTag().put(NBT_SHOT_DATA, toNbt());
        return stack;
    }
}
