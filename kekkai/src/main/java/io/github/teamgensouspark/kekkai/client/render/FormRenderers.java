// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client.render;

import io.github.teamgensouspark.kekkai.danmaku.form.Form;
import io.github.teamgensouspark.kekkai.danmaku.form.KekkaiForms;
import io.github.teamgensouspark.kekkai.danmaku.form.TexturedForm;
import net.minecraftforge.registries.RegistryObject;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Maps forms to how they are drawn. Forms without a registered renderer are drawn as textured cards if they are a
 * {@link TexturedForm}, and as glowing spheres otherwise.
 *
 * <p>Register renderers during {@code FMLClientSetupEvent}.
 */
public final class FormRenderers {
    private static final Map<Form, FormRenderer> RENDERERS = new ConcurrentHashMap<>();
    private static final FormRenderer GLOW = new GlowFormRenderer();
    private static final FormRenderer TEXTURED = new TexturedFormRenderer();

    private FormRenderers() {
    }

    public static void register(Form form, FormRenderer renderer) {
        RENDERERS.put(form, renderer);
    }

    public static void register(RegistryObject<? extends Form> form, FormRenderer renderer) {
        register(form.get(), renderer);
    }

    public static FormRenderer get(Form form) {
        FormRenderer renderer = RENDERERS.get(form);
        if (renderer != null) {
            return renderer;
        }
        return form instanceof TexturedForm ? TEXTURED : GLOW;
    }

    static void registerDefaults() {
        register(KekkaiForms.CONTROL, FormRenderer.NONE);
    }
}
