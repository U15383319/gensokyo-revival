// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.form;

import net.minecraft.resources.ResourceLocation;

/**
 * A form drawn as a flat textured card, like talismans and kunai. {@code width} and {@code length} scale the card
 * relative to the shot size.
 */
public class TexturedForm extends Form {
    private final ResourceLocation texture;
    private final float width;
    private final float length;

    public TexturedForm(ResourceLocation texture, float width, float length) {
        this.texture = texture;
        this.width = width;
        this.length = length;
    }

    /** Full path to the texture, including {@code textures/} and {@code .png}. */
    public ResourceLocation texture() {
        return texture;
    }

    public float width() {
        return width;
    }

    public float length() {
        return length;
    }
}
