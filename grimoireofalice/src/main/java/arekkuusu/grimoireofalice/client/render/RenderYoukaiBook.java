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

import arekkuusu.grimoireofalice.client.render.model.AliceModelLayers;
import arekkuusu.grimoireofalice.common.entity.EntityYoukaiBook;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * A flying book, flapping its covers and pages.
 */
public class RenderYoukaiBook extends MobRenderer<EntityYoukaiBook, RenderYoukaiBook.BookModel> {

	private static final ResourceLocation TEXTURE = AliceEntityRenderers.texture("entity/youkai_book");

	public RenderYoukaiBook(EntityRendererProvider.Context context) {
		super(context, new BookModel(context.bakeLayer(AliceModelLayers.BOOK)), 0.25F);
	}

	@Override
	public ResourceLocation getTextureLocation(EntityYoukaiBook entity) {
		return TEXTURE;
	}

	@Override
	protected void scale(EntityYoukaiBook entity, PoseStack pose, float partialTicks) {
		pose.scale(0.8F, 0.8F, 0.8F);
	}

	@Override
	protected void setupRotations(EntityYoukaiBook entity, PoseStack pose, float age, float yaw, float partialTicks) {
		pose.translate(0.0F, -1F, 0.0F);
		pose.translate(0.0F, entity.isBookLaying() ? -0.1F : Mth.cos(age * 0.3F) * 0.1F, 0.0F);
		super.setupRotations(entity, pose, age, yaw, partialTicks);
	}

	public static class BookModel extends EntityModel<EntityYoukaiBook> {

		private final ModelPart root;
		private final ModelPart coverNorth;
		private final ModelPart coverSouth;
		private final ModelPart[] pagesNorth;
		private final ModelPart[] pagesSouth;
		/** How far each pair of pages opens, from the cover inwards. */
		private static final float[] OPENING = {15, 12, 13, 14};

		public BookModel(ModelPart root) {
			this.root = root;
			coverNorth = root.getChild("book_cover_north");
			coverSouth = root.getChild("book_cover_south");
			pagesNorth = new ModelPart[]{root.getChild("big_paper_north"), root.getChild("small_paper_north"),
					root.getChild("small_paper_north_middle"), root.getChild("small_paper_north_bottom")};
			pagesSouth = new ModelPart[]{root.getChild("big_paper_south"), root.getChild("small_paper_south"),
					root.getChild("small_paper_south_middle"), root.getChild("small_paper_south_bottom")};
		}

		@Override
		public void setupAnim(EntityYoukaiBook entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
			if(entity.isBookLaying()) {
				coverNorth.xRot = 0;
				coverSouth.xRot = 0;
				for(int i = 0; i < pagesNorth.length; i++) {
					pagesNorth[i].xRot = 0;
					pagesSouth[i].xRot = 0;
				}
				return;
			}
			float angle = Mth.cos(age * 0.8F) * Mth.PI * 0.25F;
			coverNorth.xRot = (16 - angle) * 0.5F;
			coverSouth.xRot = coverNorth.xRot;
			for(int i = 0; i < pagesNorth.length; i++) {
				pagesNorth[i].xRot = (OPENING[i] - angle) * 0.5F;
				pagesSouth[i].xRot = -pagesNorth[i].xRot;
			}
		}

		@Override
		public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
			root.render(pose, buffer, light, overlay, r, g, b, a);
		}
	}
}
