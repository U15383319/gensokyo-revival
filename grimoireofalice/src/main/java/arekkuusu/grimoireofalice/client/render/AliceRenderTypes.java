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
package arekkuusu.grimoireofalice.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

/**
 * The blending of the 1.12.2 renderers, which set up GL state by hand:
 * <ul>
 *     <li>{@link #additive}: {@code GL_SRC_ALPHA, GL_ONE}, for glowing things.</li>
 *     <li>{@link #screen}: {@code GL_ONE, GL_ONE_MINUS_SRC_COLOR}, used by the orb, the ice block and some circles.</li>
 * </ul>
 * Both draw both sides and do not hide what is behind them. The old "bright" shader, which only ignored lighting,
 * is full bright light now.
 */
public final class AliceRenderTypes extends RenderType {

	private static final TransparencyStateShard SCREEN_TRANSPARENCY = new TransparencyStateShard("grimoireofalice_screen", () -> {
		RenderSystem.enableBlend();
		RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR);
	}, () -> {
		RenderSystem.disableBlend();
		RenderSystem.defaultBlendFunc();
	});

	private static final Function<ResourceLocation, RenderType> ADDITIVE = Util.memoize(texture ->
			create("grimoireofalice_additive", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, true,
					CompositeState.builder()
							.setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
							.setTextureState(new TextureStateShard(texture, false, false))
							.setTransparencyState(LIGHTNING_TRANSPARENCY)
							.setCullState(NO_CULL)
							.setWriteMaskState(COLOR_WRITE)
							.setOverlayState(OVERLAY)
							.createCompositeState(false)));

	private static final Function<ResourceLocation, RenderType> SCREEN = Util.memoize(texture ->
			create("grimoireofalice_screen", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, true,
					CompositeState.builder()
							.setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
							.setTextureState(new TextureStateShard(texture, false, false))
							.setTransparencyState(SCREEN_TRANSPARENCY)
							.setCullState(NO_CULL)
							.setWriteMaskState(COLOR_WRITE)
							.setOverlayState(OVERLAY)
							.createCompositeState(false)));

	/** Colored triangles blended normally, like the beams of the mini shrine. Not sorted, the sorting expects quads. */
	private static final RenderType RAYS = create("grimoireofalice_rays", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLES,
			256, false, false, CompositeState.builder()
					.setShaderState(RENDERTYPE_LIGHTNING_SHADER)
					.setTransparencyState(TRANSLUCENT_TRANSPARENCY)
					.setCullState(NO_CULL)
					.setWriteMaskState(COLOR_WRITE)
					.createCompositeState(false));

	private AliceRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean crumbling,
							 boolean sort, Runnable setup, Runnable clear) {
		super(name, format, mode, bufferSize, crumbling, sort, setup, clear);
	}

	public static RenderType additive(ResourceLocation texture) {
		return ADDITIVE.apply(texture);
	}

	public static RenderType screen(ResourceLocation texture) {
		return SCREEN.apply(texture);
	}

	public static RenderType rays() {
		return RAYS;
	}
}
