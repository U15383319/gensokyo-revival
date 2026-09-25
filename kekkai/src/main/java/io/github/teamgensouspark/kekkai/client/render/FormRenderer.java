// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client.render;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;

/**
 * Draws danmaku of a form. Register with {@link FormRenderers#register}.
 */
@FunctionalInterface
public interface FormRenderer {
    FormRenderer NONE = (danmaku, ctx) -> {
    };

    void render(Danmaku danmaku, DanmakuRenderContext ctx);
}
