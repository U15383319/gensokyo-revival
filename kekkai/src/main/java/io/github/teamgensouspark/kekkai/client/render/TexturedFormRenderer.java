// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.form.TexturedForm;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import org.joml.Vector3f;

/**
 * Draws a {@link TexturedForm} as a flat card lying in the danmaku's local horizontal plane, pointing in the direction
 * of travel. The grayscale texture is colorized with the shot's colors.
 */
public class TexturedFormRenderer implements FormRenderer {

    @Override
    public void render(Danmaku danmaku, DanmakuRenderContext ctx) {
        if (!(danmaku.shot().form() instanceof TexturedForm form)) {
            return;
        }
        ShotData shot = danmaku.shot();
        BufferBuilder bb = ctx.buffer(DanmakuRenderTypes.textured(form.texture()));
        Quat orientation = ctx.orientation(danmaku);

        Vector3f a = orientation.rotate(Vector3.RIGHT).toVector3f().mul(form.width() * shot.sizeX());
        Vector3f b = orientation.rotate(Vector3.FORWARD).toVector3f().mul(form.length() * shot.sizeZ());

        DanmakuRenderContext.quad(bb, ctx.relativePos(danmaku), a, b, shot.edgeColor(), 255, shot.coreColor(),
                0, 0, 0, 0);
    }
}
