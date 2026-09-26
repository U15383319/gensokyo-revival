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
package arekkuusu.grimoireofalice.client.render.model;

import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

/**
 * The models of 1.12.2, made with Tabula. Generated from the old model classes: the part names are their field names
 * in snake case. For armor, the part that replaced a part of the player model is named like that part.
 */
@SuppressWarnings("unused")
public final class AliceModelLayers {

	public static final ModelLayerLocation BOOK = layer("book");
	public static final ModelLayerLocation DOLL = layer("doll");
	public static final ModelLayerLocation FIERY_SWORD = layer("fiery_sword");
	public static final ModelLayerLocation FIRE_ROBE = layer("fire_robe");
	public static final ModelLayerLocation FLAT = layer("flat");
	public static final ModelLayerLocation ICHIRIN_UNZAN = layer("ichirin_unzan");
	public static final ModelLayerLocation KANAKO_SHIMENAWA = layer("kanako_shimenawa");
	public static final ModelLayerLocation KAPPA_HAT = layer("kappa_hat");
	public static final ModelLayerLocation KINKAKU_JI_CEILING = layer("kinkaku_ji_ceiling");
	public static final ModelLayerLocation KOKOROS_MASKS = layer("kokoros_masks");
	public static final ModelLayerLocation MARISA_HAT = layer("marisa_hat");
	public static final ModelLayerLocation MASK = layer("mask");
	public static final ModelLayerLocation MIRACLE_LANTERN = layer("miracle_lantern");
	public static final ModelLayerLocation NAZRIN_PENDULUM = layer("nazrin_pendulum");
	public static final ModelLayerLocation NUCLEAR_BOOTS = layer("nuclear_boots");
	public static final ModelLayerLocation SATORI_EYE = layer("satori_eye");
	public static final ModelLayerLocation SHINMYOUMARU_HAT = layer("shinmyoumaru_hat");
	public static final ModelLayerLocation STOP_WATCH = layer("stop_watch");
	public static final ModelLayerLocation SUWAKO_HAT = layer("suwako_hat");
	public static final ModelLayerLocation TENSHI_HAT = layer("tenshi_hat");
	public static final ModelLayerLocation TOYOSATOMIMI_CLOACK = layer("toyosatomimi_cloack");
	public static final ModelLayerLocation TOYOSATOMIMI_HAT = layer("toyosatomimi_hat");
	public static final ModelLayerLocation UNZAN_FIST = layer("unzan_fist");
	public static final ModelLayerLocation UTSUHO_WINGS = layer("utsuho_wings");

	private AliceModelLayers() {
	}

	private static ModelLayerLocation layer(String name) {
		return new ModelLayerLocation(ResourceLocation.tryBuild(LibMod.MOD_ID, name), "main");
	}

	public static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(BOOK, AliceModelLayers::createBook);
		event.registerLayerDefinition(DOLL, AliceModelLayers::createDoll);
		event.registerLayerDefinition(FIERY_SWORD, AliceModelLayers::createFierySword);
		event.registerLayerDefinition(FIRE_ROBE, AliceModelLayers::createFireRobe);
		event.registerLayerDefinition(FLAT, AliceModelLayers::createFlat);
		event.registerLayerDefinition(ICHIRIN_UNZAN, AliceModelLayers::createIchirinUnzan);
		event.registerLayerDefinition(KANAKO_SHIMENAWA, AliceModelLayers::createKanakoShimenawa);
		event.registerLayerDefinition(KAPPA_HAT, AliceModelLayers::createKappaHat);
		event.registerLayerDefinition(KINKAKU_JI_CEILING, AliceModelLayers::createKinkakuJiCeiling);
		event.registerLayerDefinition(KOKOROS_MASKS, AliceModelLayers::createKokorosMasks);
		event.registerLayerDefinition(MARISA_HAT, AliceModelLayers::createMarisaHat);
		event.registerLayerDefinition(MASK, AliceModelLayers::createMask);
		event.registerLayerDefinition(MIRACLE_LANTERN, AliceModelLayers::createMiracleLantern);
		event.registerLayerDefinition(NAZRIN_PENDULUM, AliceModelLayers::createNazrinPendulum);
		event.registerLayerDefinition(NUCLEAR_BOOTS, AliceModelLayers::createNuclearBoots);
		event.registerLayerDefinition(SATORI_EYE, AliceModelLayers::createSatoriEye);
		event.registerLayerDefinition(SHINMYOUMARU_HAT, AliceModelLayers::createShinmyoumaruHat);
		event.registerLayerDefinition(STOP_WATCH, AliceModelLayers::createStopWatch);
		event.registerLayerDefinition(SUWAKO_HAT, AliceModelLayers::createSuwakoHat);
		event.registerLayerDefinition(TENSHI_HAT, AliceModelLayers::createTenshiHat);
		event.registerLayerDefinition(TOYOSATOMIMI_CLOACK, AliceModelLayers::createToyosatomimiCloack);
		event.registerLayerDefinition(TOYOSATOMIMI_HAT, AliceModelLayers::createToyosatomimiHat);
		event.registerLayerDefinition(UNZAN_FIST, AliceModelLayers::createUnzanFist);
		event.registerLayerDefinition(UTSUHO_WINGS, AliceModelLayers::createUtsuhoWings);
	}

	public static LayerDefinition createBook() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_small_paper_south = root.addOrReplaceChild("small_paper_south", CubeListBuilder.create().texOffs(17, 16).addBox(-4.0F, -5.0F, 0.0F, 8.0F, 5.0F, 0.0F),
				PartPose.ZERO);
		PartDefinition p_book_cover_north = root.addOrReplaceChild("book_cover_north", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -6.0F, 0.0F, 10.0F, 6.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, -3.141592653589793F, 0.0F));
		PartDefinition p_small_paper_north = root.addOrReplaceChild("small_paper_north", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, -5.0F, 0.0F, 8.0F, 5.0F, 0.0F),
				PartPose.ZERO);
		PartDefinition p_big_paper_south = root.addOrReplaceChild("big_paper_south", CubeListBuilder.create().texOffs(19, 8).addBox(-4.0F, -5.0F, -0.01F, 8.0F, 5.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_book_base = root.addOrReplaceChild("book_base", CubeListBuilder.create().texOffs(0, 22).addBox(-1.0F, 0.01F, -5.0F, 2.0F, 0.0F, 10.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5707963267948966F, 0.0F));
		PartDefinition p_book_cover_south = root.addOrReplaceChild("book_cover_south", CubeListBuilder.create().texOffs(21, 0).addBox(-5.0F, -6.0F, 0.0F, 10.0F, 6.0F, 0.0F),
				PartPose.offset(0.0F, 0.0F, 1.0F));
		PartDefinition p_big_paper_north = root.addOrReplaceChild("big_paper_north", CubeListBuilder.create().texOffs(0, 8).addBox(-4.0F, -5.0F, -0.99F, 8.0F, 5.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_small_paper_south_middle = root.addOrReplaceChild("small_paper_south_middle", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, -5.0F, 0.0F, 8.0F, 5.0F, 0.0F),
				PartPose.ZERO);
		PartDefinition p_small_paper_south_bottom = root.addOrReplaceChild("small_paper_south_bottom", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, -5.0F, 0.0F, 8.0F, 5.0F, 0.0F),
				PartPose.ZERO);
		PartDefinition p_small_paper_north_middle = root.addOrReplaceChild("small_paper_north_middle", CubeListBuilder.create().texOffs(17, 16).addBox(-4.0F, -5.0F, 0.0F, 8.0F, 5.0F, 0.0F),
				PartPose.ZERO);
		PartDefinition p_small_paper_north_bottom = root.addOrReplaceChild("small_paper_north_bottom", CubeListBuilder.create().texOffs(17, 16).addBox(-4.0F, -5.0F, 0.0F, 8.0F, 5.0F, 0.0F),
				PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 32);
	}

	public static LayerDefinition createDoll() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F),
				PartPose.ZERO);
		PartDefinition p_head_bottom = p_head.addOrReplaceChild("head_bottom", CubeListBuilder.create().texOffs(0, 10).addBox(-1.5F, 1.5F, -1.5F, 3.0F, 1.0F, 3.0F),
				PartPose.ZERO);
		PartDefinition p_neck_right_bottom = p_head_bottom.addOrReplaceChild("neck_right_bottom", CubeListBuilder.create().texOffs(16, 3).addBox(-2.5F, 2.0F, -1.0F, 1.0F, 1.0F, 2.0F),
				PartPose.ZERO);
		PartDefinition p_neck_left_bottom = p_head_bottom.addOrReplaceChild("neck_left_bottom", CubeListBuilder.create().texOffs(22, 3).addBox(1.5F, 2.0F, -1.0F, 1.0F, 1.0F, 2.0F),
				PartPose.ZERO);
		PartDefinition p_neck_right_top = p_head_bottom.addOrReplaceChild("neck_right_top", CubeListBuilder.create().texOffs(16, 0).addBox(-2.0F, 1.5F, -1.0F, 1.0F, 1.0F, 2.0F),
				PartPose.ZERO);
		PartDefinition p_neck_left_top = p_head_bottom.addOrReplaceChild("neck_left_top", CubeListBuilder.create().texOffs(22, 0).addBox(1.0F, 1.5F, -1.0F, 1.0F, 1.0F, 2.0F),
				PartPose.ZERO);
		PartDefinition p_head_top = p_head.addOrReplaceChild("head_top", CubeListBuilder.create().texOffs(0, 6).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 1.0F, 3.0F),
				PartPose.ZERO);
		PartDefinition p_ribbon0_top = root.addOrReplaceChild("ribbon0_top", CubeListBuilder.create().texOffs(9, 36).addBox(-2.5F, -4.5F, -0.5F, 2.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 14).addBox(-3.5F, 2.5F, -1.5F, 7.0F, 8.0F, 3.0F),
				PartPose.ZERO);
		PartDefinition p_feet_right = p_body.addOrReplaceChild("feet_right", CubeListBuilder.create().texOffs(12, 6).addBox(-3.5F, 10.5F, -1.5F, 2.0F, 1.0F, 3.0F),
				PartPose.ZERO);
		PartDefinition p_body_left = p_body.addOrReplaceChild("body_left", CubeListBuilder.create().texOffs(0, 25).addBox(3.5F, 3.5F, -1.5F, 1.0F, 7.0F, 3.0F),
				PartPose.ZERO);
		PartDefinition p_feet_left = p_body.addOrReplaceChild("feet_left", CubeListBuilder.create().texOffs(22, 6).addBox(1.5F, 10.5F, -1.5F, 2.0F, 1.0F, 3.0F),
				PartPose.ZERO);
		PartDefinition p_hand_left = p_body.addOrReplaceChild("hand_left", CubeListBuilder.create().texOffs(16, 25).addBox(4.5F, 4.5F, -1.5F, 1.0F, 2.0F, 3.0F),
				PartPose.ZERO);
		PartDefinition p_hand_right = p_body.addOrReplaceChild("hand_right", CubeListBuilder.create().texOffs(8, 25).addBox(-5.5F, 4.5F, -1.5F, 1.0F, 2.0F, 3.0F),
				PartPose.ZERO);
		PartDefinition p_body_right = p_body.addOrReplaceChild("body_right", CubeListBuilder.create().texOffs(22, 15).addBox(-4.5F, 3.5F, -1.5F, 1.0F, 7.0F, 3.0F),
				PartPose.ZERO);
		PartDefinition p_ribbon0_bottom = root.addOrReplaceChild("ribbon0_bottom", CubeListBuilder.create().texOffs(0, 36).addBox(-2.5F, -3.5F, -0.5F, 3.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_ribbon1_top = root.addOrReplaceChild("ribbon1_top", CubeListBuilder.create().texOffs(0, 41).addBox(-4.5F, -2.5F, -0.5F, 3.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_ribbon1_middle = root.addOrReplaceChild("ribbon1_middle", CubeListBuilder.create().texOffs(9, 41).addBox(-4.5F, -1.5F, -0.5F, 2.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_ribbon1_bottom = root.addOrReplaceChild("ribbon1_bottom", CubeListBuilder.create().texOffs(16, 41).addBox(-3.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		return LayerDefinition.create(mesh, 32, 48);
	}

	public static LayerDefinition createFierySword() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_base = root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(51, 12).addBox(-10.0F, -10.0F, 28.0F, 20.0F, 20.0F, 12.0F),
				PartPose.ZERO);
		PartDefinition p_big = p_base.addOrReplaceChild("big", CubeListBuilder.create().texOffs(0, 0).addBox(-30.0F, -12.0F, 40.0F, 60.0F, 24.0F, 24.0F),
				PartPose.ZERO);
		PartDefinition p_longer = p_base.addOrReplaceChild("longer", CubeListBuilder.create().texOffs(0, 38).addBox(-10.0F, -10.0F, 64.0F, 20.0F, 20.0F, 70.0F),
				PartPose.ZERO);
		PartDefinition p_flat = p_base.addOrReplaceChild("flat", CubeListBuilder.create().texOffs(0, 0).addBox(-25.0F, -5.0F, 80.0F, 50.0F, 10.0F, 24.0F),
				PartPose.ZERO);
		PartDefinition p_base_trs = root.addOrReplaceChild("base_trs", CubeListBuilder.create().texOffs(51, 12).addBox(-8.5F, -8.5F, 29.5F, 17.0F, 17.0F, 9.0F),
				PartPose.ZERO);
		PartDefinition p_big_trs = p_base_trs.addOrReplaceChild("big_trs", CubeListBuilder.create().texOffs(0, 0).addBox(-28.5F, -10.5F, 41.5F, 57.0F, 21.0F, 21.0F),
				PartPose.ZERO);
		PartDefinition p_flat_trs = p_base_trs.addOrReplaceChild("flat_trs", CubeListBuilder.create().texOffs(0, 0).addBox(-23.5F, -3.5F, 81.0F, 47.0F, 7.0F, 21.0F),
				PartPose.ZERO);
		PartDefinition p_long_trs = p_base_trs.addOrReplaceChild("long_trs", CubeListBuilder.create().texOffs(7, 43).addBox(-8.5F, -8.5F, 65.5F, 17.0F, 17.0F, 67.0F),
				PartPose.ZERO);
		return LayerDefinition.create(mesh, 192, 128);
	}

	public static LayerDefinition createFireRobe() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(24, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 14.0F, 4.0F, new CubeDeformation(0.25F)),
				PartPose.ZERO);
		PartDefinition p_chest = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 14.0F, 4.0F, new CubeDeformation(0.25F)),
				PartPose.ZERO);
		PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 14.0F, 4.0F, new CubeDeformation(0.25F)),
				PartPose.ZERO);
		PartDefinition p_std_head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 32);
	}

	public static LayerDefinition createFlat() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_flat = root.addOrReplaceChild("flat", CubeListBuilder.create().texOffs(-32, 0).addBox(-16.0F, 0.0F, -16.0F, 32.0F, 0.0F, 32.0F),
				PartPose.ZERO);
		return LayerDefinition.create(mesh, 32, 32);
	}

	public static LayerDefinition createIchirinUnzan() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_std_head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_head = root.addOrReplaceChild("custom_head", CubeListBuilder.create().texOffs(0, 0).addBox(-30.0F, -30.0F, 0.0F, 60.0F, 60.0F, 60.0F),
				PartPose.offset(0.0F, -30.0F, 7.0F));
		PartDefinition p_square1 = root.addOrReplaceChild("square1", CubeListBuilder.create().texOffs(0, 122).addBox(-49.0F, 9.1F, 15.0F, 38.0F, 38.0F, 38.0F),
				PartPose.offset(0.0F, -30.0F, 7.0F));
		PartDefinition p_square6 = root.addOrReplaceChild("square6", CubeListBuilder.create().texOffs(204, 130).addBox(33.0F, -36.0F, -9.0F, 12.0F, 12.0F, 12.0F),
				PartPose.offset(0.0F, -30.0F, 7.0F));
		PartDefinition p_jewel = root.addOrReplaceChild("jewel", CubeListBuilder.create().texOffs(137, 359).addBox(-1.0F, 1.5F, -4.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.25F)),
				PartPose.ZERO);
		PartDefinition p_square9 = root.addOrReplaceChild("square9", CubeListBuilder.create().texOffs(0, 265).addBox(15.0F, 20.0F, 40.0F, 30.0F, 30.0F, 30.0F),
				PartPose.offset(0.0F, -35.0F, 7.0F));
		PartDefinition p_square4 = root.addOrReplaceChild("square4", CubeListBuilder.create().texOffs(0, 200).addBox(-35.0F, -29.0F, 33.0F, 30.0F, 30.0F, 30.0F),
				PartPose.offset(0.0F, -35.0F, 7.0F));
		PartDefinition p_square2 = root.addOrReplaceChild("square2", CubeListBuilder.create().texOffs(125, 270).addBox(-60.0F, 0.0F, 25.0F, 20.0F, 20.0F, 20.0F),
				PartPose.offset(0.0F, -30.0F, 7.0F));
		PartDefinition p_square3 = root.addOrReplaceChild("square3", CubeListBuilder.create().texOffs(181, 4).addBox(-60.0F, -5.0F, 22.0F, 10.0F, 10.0F, 10.0F),
				PartPose.offset(0.0F, -30.0F, 7.0F));
		PartDefinition p_square10 = root.addOrReplaceChild("square10", CubeListBuilder.create().texOffs(0, 330).addBox(15.0F, 20.0F, 40.0F, 25.0F, 25.0F, 25.0F),
				PartPose.offset(0.0F, -35.0F, -15.0F));
		PartDefinition p_square8 = root.addOrReplaceChild("square8", CubeListBuilder.create().texOffs(130, 200).addBox(15.0F, -35.0F, 20.0F, 30.0F, 30.0F, 30.0F),
				PartPose.offset(0.0F, -35.0F, 7.0F));
		PartDefinition p_square7 = root.addOrReplaceChild("square7", CubeListBuilder.create().texOffs(222, 0).addBox(40.0F, -25.0F, -14.0F, 8.0F, 8.0F, 8.0F),
				PartPose.offset(0.0F, -30.0F, 7.0F));
		PartDefinition p_square5 = root.addOrReplaceChild("square5", CubeListBuilder.create().texOffs(181, 25).addBox(23.0F, -33.0F, -3.0F, 16.0F, 16.0F, 16.0F),
				PartPose.offset(0.0F, -30.0F, 7.0F));
		PartDefinition p_fist_left = root.addOrReplaceChild("fist_left", CubeListBuilder.create().texOffs(0, 0).addBox(9.0F, 0.0F, -7.0F, 10.0F, 10.0F, 10.0F, new CubeDeformation(0.25F)),
				PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.3490658503988659F, 0.0F, -0.10000736613927509F));
		PartDefinition p_fist_right = root.addOrReplaceChild("fist_right", CubeListBuilder.create().texOffs(0, 21).addBox(-19.0F, 0.0F, -7.0F, 10.0F, 10.0F, 10.0F, new CubeDeformation(0.25F)),
				PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.3490658503988659F, 0.0F, 0.10000736613927509F));
		return LayerDefinition.create(mesh, 256, 384);
	}

	public static LayerDefinition createKanakoShimenawa() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_chest = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(40, 48).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)),
				PartPose.ZERO);
		PartDefinition p_std_head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_rope32 = p_chest.addOrReplaceChild("rope32", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 2.7317893452215247F));
		PartDefinition p_rope7 = p_chest.addOrReplaceChild("rope7", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -1.2747884856566583F));
		PartDefinition p_rope1 = p_chest.addOrReplaceChild("rope1", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -0.18203784098300857F));
		PartDefinition p_rope17 = p_chest.addOrReplaceChild("rope17", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -3.096039560112741F));
		PartDefinition p_rope23 = p_chest.addOrReplaceChild("rope23", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 1.0927506446736497F));
		PartDefinition p_rope31 = p_chest.addOrReplaceChild("rope31", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 2.5497515042385164F));
		PartDefinition p_paper = p_chest.addOrReplaceChild("paper", CubeListBuilder.create().texOffs(11, 11).addBox(10.0F, -23.7F, 3.2F, 5.0F, 25.0F, 0.0F),
				PartPose.offset(0.0F, -15.0F, 8.0F));
		PartDefinition p_rope14 = p_chest.addOrReplaceChild("rope14", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -2.5497515042385164F));
		PartDefinition p_rope26 = p_chest.addOrReplaceChild("rope26", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 1.6390387005478748F));
		PartDefinition p_rope11 = p_chest.addOrReplaceChild("rope11", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -2.0032889154390916F));
		PartDefinition p_rope = p_chest.addOrReplaceChild("rope", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 0.0F));
		PartDefinition p_rope13 = p_chest.addOrReplaceChild("rope13", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -2.367539130330308F));
		PartDefinition p_rope15 = p_chest.addOrReplaceChild("rope15", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -2.7317893452215247F));
		PartDefinition p_rope21 = p_chest.addOrReplaceChild("rope21", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 0.7285004297824331F));
		PartDefinition p_paper1 = p_chest.addOrReplaceChild("paper1", CubeListBuilder.create().texOffs(22, 11).addBox(21.9F, -12.6F, 6.0F, 5.0F, 37.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.045553093477052F, 0.0F, 0.0F));
		PartDefinition p_rope19 = p_chest.addOrReplaceChild("rope19", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 0.36425021489121656F));
		PartDefinition p_rope10 = p_chest.addOrReplaceChild("rope10", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -1.8212510744560826F));
		PartDefinition p_rope33 = p_chest.addOrReplaceChild("rope33", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 2.9140017191297325F));
		PartDefinition p_rope25 = p_chest.addOrReplaceChild("rope25", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 1.4570008595648662F));
		PartDefinition p_rope2 = p_chest.addOrReplaceChild("rope2", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -0.36425021489121656F));
		PartDefinition p_rope22 = p_chest.addOrReplaceChild("rope22", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 0.9105382707654417F));
		PartDefinition p_rope12 = p_chest.addOrReplaceChild("rope12", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -2.1855012893472994F));
		PartDefinition p_rope18 = p_chest.addOrReplaceChild("rope18", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 0.18203784098300857F));
		PartDefinition p_rope34 = p_chest.addOrReplaceChild("rope34", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 3.050486466635689F));
		PartDefinition p_rope8 = p_chest.addOrReplaceChild("rope8", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -1.4570008595648662F));
		PartDefinition p_paper2 = p_chest.addOrReplaceChild("paper2", CubeListBuilder.create().texOffs(11, 11).addBox(-15.5F, -23.7F, 3.2F, 5.0F, 25.0F, 0.0F),
				PartPose.offset(0.0F, -15.0F, 8.0F));
		PartDefinition p_rope5 = p_chest.addOrReplaceChild("rope5", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -0.9105382707654417F));
		PartDefinition p_rope20 = p_chest.addOrReplaceChild("rope20", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 0.5462880558742251F));
		PartDefinition p_rope6 = p_chest.addOrReplaceChild("rope6", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -1.0927506446736497F));
		PartDefinition p_rope4 = p_chest.addOrReplaceChild("rope4", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -0.7285004297824331F));
		PartDefinition p_rope9 = p_chest.addOrReplaceChild("rope9", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -1.6390387005478748F));
		PartDefinition p_rope30 = p_chest.addOrReplaceChild("rope30", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 2.367539130330308F));
		PartDefinition p_paper3 = p_chest.addOrReplaceChild("paper3", CubeListBuilder.create().texOffs(0, 11).addBox(-2.5F, -28.0F, 3.2F, 5.0F, 21.0F, 0.0F),
				PartPose.offset(0.0F, -15.0F, 8.0F));
		PartDefinition p_rope29 = p_chest.addOrReplaceChild("rope29", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 2.1855012893472994F));
		PartDefinition p_paper4 = p_chest.addOrReplaceChild("paper4", CubeListBuilder.create().texOffs(22, 11).addBox(-27.7F, -12.6F, 6.0F, 5.0F, 37.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.045553093477052F, 0.0F, 0.0F));
		PartDefinition p_rope24 = p_chest.addOrReplaceChild("rope24", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 1.2747884856566583F));
		PartDefinition p_rope16 = p_chest.addOrReplaceChild("rope16", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -2.9140017191297325F));
		PartDefinition p_rope27 = p_chest.addOrReplaceChild("rope27", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 1.8212510744560826F));
		PartDefinition p_rope28 = p_chest.addOrReplaceChild("rope28", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, 2.0032889154390916F));
		PartDefinition p_rope3 = p_chest.addOrReplaceChild("rope3", CubeListBuilder.create().texOffs(22, 0).addBox(-2.5F, -30.0F, 0.0F, 5.0F, 5.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, -15.0F, 8.0F, 0.0F, -0.3490658503988659F, -0.5462880558742251F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createKappaHat() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_hat = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)),
				PartPose.ZERO);
		PartDefinition p_cherry3 = p_hat.addOrReplaceChild("cherry3", CubeListBuilder.create().texOffs(0, 0).addBox(4.5F, -3.5F, -0.6F, 1.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_hat0 = p_hat.addOrReplaceChild("hat0", CubeListBuilder.create().texOffs(0, 17).addBox(-4.5F, -4.5F, -9.5F, 9.0F, 1.0F, 5.0F),
				PartPose.ZERO);
		PartDefinition p_cherry1 = p_hat.addOrReplaceChild("cherry1", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -5.5F, -0.8F, 1.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_cherry0 = p_hat.addOrReplaceChild("cherry0", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -4.5F, 0.4F, 1.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_cherry2 = p_hat.addOrReplaceChild("cherry2", CubeListBuilder.create().texOffs(0, 0).addBox(4.5F, -4.5F, 0.5F, 1.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		return LayerDefinition.create(mesh, 32, 32);
	}

	public static LayerDefinition createKinkakuJiCeiling() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_ceiling = root.addOrReplaceChild("ceiling", CubeListBuilder.create().texOffs(0, 0).addBox(-16.0F, 0.0F, -16.0F, 32.0F, 1.0F, 32.0F),
				PartPose.ZERO);
		return LayerDefinition.create(mesh, 128, 48);
	}

	public static LayerDefinition createKokorosMasks() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_std_head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_mask1 = root.addOrReplaceChild("mask1", CubeListBuilder.create().texOffs(0, 0).addBox(-10.5F, -5.0F, -31.0F, 21.0F, 21.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_mask2 = root.addOrReplaceChild("mask2", CubeListBuilder.create().texOffs(0, 24).addBox(-10.5F, -5.0F, 31.0F, 21.0F, 21.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_mask3 = root.addOrReplaceChild("mask3", CubeListBuilder.create().texOffs(48, 0).addBox(31.0F, -5.0F, -10.5F, 1.0F, 21.0F, 21.0F),
				PartPose.ZERO);
		PartDefinition p_mask4 = root.addOrReplaceChild("mask4", CubeListBuilder.create().texOffs(95, 0).addBox(-31.0F, -5.0F, -10.5F, 1.0F, 21.0F, 21.0F),
				PartPose.ZERO);
		PartDefinition p_mask5 = root.addOrReplaceChild("mask5", CubeListBuilder.create().texOffs(96, 88).addBox(30.5F, -5.0F, -9.5F, 1.0F, 21.0F, 21.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7941248F, 0.0F));
		PartDefinition p_mask6 = root.addOrReplaceChild("mask6", CubeListBuilder.create().texOffs(48, 88).addBox(-31.5F, -5.0F, -10.0F, 1.0F, 21.0F, 21.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7853982F, 0.0F));
		PartDefinition p_mask7 = root.addOrReplaceChild("mask7", CubeListBuilder.create().texOffs(96, 44).addBox(-31.0F, -5.0F, -10.5F, 1.0F, 21.0F, 21.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7853982F, 0.0F));
		PartDefinition p_mask8 = root.addOrReplaceChild("mask8", CubeListBuilder.create().texOffs(48, 44).addBox(31.0F, -5.0F, -10.5F, 1.0F, 21.0F, 21.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7853982F, 0.0F));
		PartDefinition p_mask9 = root.addOrReplaceChild("mask9", CubeListBuilder.create().texOffs(142, 0).addBox(12.0F, -15.0F, -5.0F, 1.0F, 21.0F, 21.0F),
				PartPose.offsetAndRotation(0.0F, -16.0F, 0.0F, 0.0F, 0.3490659F, 0.0F));
		return LayerDefinition.create(mesh, 256, 256);
	}

	public static LayerDefinition createMarisaHat() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_hat = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 16).addBox(-7.0F, -9.0F, -7.0F, 14.0F, 1.0F, 14.0F),
				PartPose.ZERO);
		PartDefinition p_hat0 = p_hat.addOrReplaceChild("hat0", CubeListBuilder.create().texOffs(0, 42).addBox(-4.0F, -12.0F, -4.0F, 8.0F, 3.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.091106186954104F, 0.0F, 0.0F));
		PartDefinition p_hat_west = p_hat.addOrReplaceChild("hat_west", CubeListBuilder.create().texOffs(34, 33).addBox(6.5F, -8.0F, -7.0F, 1.0F, 1.0F, 14.0F),
				PartPose.ZERO);
		PartDefinition p_hat_east = p_hat.addOrReplaceChild("hat_east", CubeListBuilder.create().texOffs(34, 0).addBox(-7.5F, -8.0F, -7.0F, 1.0F, 1.0F, 14.0F),
				PartPose.ZERO);
		PartDefinition p_hat_top = p_hat.addOrReplaceChild("hat_top", CubeListBuilder.create().texOffs(0, 61).addBox(-0.5F, -15.9F, -1.3F, 2.0F, 1.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.22759093446006054F, -0.12217304763960307F, 0.0F));
		PartDefinition p_hat_south = p_hat.addOrReplaceChild("hat_south", CubeListBuilder.create().texOffs(34, 52).addBox(-7.0F, -8.0F, 6.5F, 14.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_ribbon_golden = p_hat.addOrReplaceChild("ribbon_golden", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -10.0F, -5.5F, 2.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_ribbon_base = p_hat.addOrReplaceChild("ribbon_base", CubeListBuilder.create().texOffs(0, 31).addBox(-5.0F, -10.0F, -4.5F, 10.0F, 1.0F, 10.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.05759586531581287F, 0.0F));
		PartDefinition p_hat1 = p_hat.addOrReplaceChild("hat1", CubeListBuilder.create().texOffs(0, 52).addBox(-3.0F, -13.8F, -3.0F, 6.0F, 2.0F, 6.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.136659280431156F, 0.06981317007977318F, 0.0F));
		PartDefinition p_ribbon_white_right = p_hat.addOrReplaceChild("ribbon_white_right", CubeListBuilder.create().texOffs(0, 4).addBox(-5.3F, -12.3F, -5.4F, 4.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.091106186954104F));
		PartDefinition p_hat2 = p_hat.addOrReplaceChild("hat2", CubeListBuilder.create().texOffs(21, 58).addBox(-1.5F, -15.0F, -2.4F, 4.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.18203784098300857F, -0.08552113334772216F, 0.0F));
		PartDefinition p_ribbon_white_left = p_hat.addOrReplaceChild("ribbon_white_left", CubeListBuilder.create().texOffs(0, 4).addBox(1.3F, -12.3F, -5.4F, 4.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.091106186954104F));
		PartDefinition p_hat_north = p_hat.addOrReplaceChild("hat_north", CubeListBuilder.create().texOffs(34, 49).addBox(-7.0F, -8.0F, -7.5F, 14.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createMask() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_std_head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_mask = root.addOrReplaceChild("mask", CubeListBuilder.create().texOffs(0, 8).addBox(-4.0F, -8.0F, -8.0F, 8.0F, 8.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.18203784098300857F, 0.5918411493512771F, 0.0F));
		PartDefinition p_mask_right = p_mask.addOrReplaceChild("mask_right", CubeListBuilder.create().texOffs(0, -8).addBox(-7.3F, -8.0F, -5.2F, 0.0F, 8.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4904375198104066F, 0.0F));
		PartDefinition p_mask_left = p_mask.addOrReplaceChild("mask_left", CubeListBuilder.create().texOffs(0, 8).addBox(7.3F, -8.0F, -5.2F, 0.0F, 8.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4904375198104066F, 0.0F));
		PartDefinition p_mask_left1 = p_mask_left.addOrReplaceChild("mask_left1", CubeListBuilder.create().texOffs(0, 16).addBox(6.4F, -8.0F, -4.48F, 0.0F, 8.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9754645189396307F, 0.0F));
		return LayerDefinition.create(mesh, 32, 32);
	}

	public static LayerDefinition createMiracleLantern() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_outside = root.addOrReplaceChild("outside", CubeListBuilder.create().texOffs(0, 14).addBox(-3.5F, -5.0F, -3.5F, 7.0F, 10.0F, 7.0F),
				PartPose.ZERO);
		PartDefinition p_inside = root.addOrReplaceChild("inside", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -4.0F, -2.5F, 5.0F, 8.0F, 5.0F),
				PartPose.ZERO);
		return LayerDefinition.create(mesh, 32, 32);
	}

	public static LayerDefinition createNazrinPendulum() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_prism6 = root.addOrReplaceChild("prism6", CubeListBuilder.create().texOffs(49, 0).addBox(-12.0F, -17.5F, -14.2F, 24.0F, 20.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.767944870877505F, 1.5707963267948966F, 0.0F));
		PartDefinition p_prism3 = root.addOrReplaceChild("prism3", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -12.0F, -8.0F, 24.0F, 32.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3839724354387525F, 3.141592653589793F, 0.0F));
		PartDefinition p_prism8 = root.addOrReplaceChild("prism8", CubeListBuilder.create().texOffs(49, 0).addBox(-12.0F, -17.5F, -14.2F, 24.0F, 20.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.767944870877505F, -1.5707963267948966F, 0.0F));
		PartDefinition p_prism1 = root.addOrReplaceChild("prism1", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -12.0F, -8.0F, 24.0F, 32.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3839724354387525F, 0.0F, 0.0F));
		PartDefinition p_top = root.addOrReplaceChild("top", CubeListBuilder.create().texOffs(100, 0).addBox(-5.0F, -30.0F, 0.0F, 10.0F, 10.0F, 0.0F),
				PartPose.ZERO);
		PartDefinition p_prism5 = root.addOrReplaceChild("prism5", CubeListBuilder.create().texOffs(49, 0).addBox(-12.0F, -17.5F, -14.2F, 24.0F, 20.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.767944870877505F, 0.0F, 0.0F));
		PartDefinition p_prism7 = root.addOrReplaceChild("prism7", CubeListBuilder.create().texOffs(49, 0).addBox(-12.0F, -17.5F, -14.2F, 24.0F, 20.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.767944870877505F, 3.141592653589793F, 0.0F));
		PartDefinition p_prism2 = root.addOrReplaceChild("prism2", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -12.0F, -8.0F, 24.0F, 32.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3839724354387525F, 1.5707963267948966F, 0.0F));
		PartDefinition p_prism4 = root.addOrReplaceChild("prism4", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -12.0F, -8.0F, 24.0F, 32.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3839724354387525F, -1.5707963267948966F, 0.0F));
		return LayerDefinition.create(mesh, 128, 32);
	}

	public static LayerDefinition createNuclearBoots() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_boot_left = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)),
				PartPose.ZERO);
		PartDefinition p_atom_ring1 = p_boot_left.addOrReplaceChild("atom_ring1", CubeListBuilder.create().texOffs(8, 16).addBox(-9.4F, -1.5F, -4.5F, 9.0F, 0.0F, 9.0F),
				PartPose.offsetAndRotation(1.9F, 12.0F, 0.1F, 0.0F, 0.0F, 0.8726646259971648F));
		PartDefinition p_atom_ring0 = p_boot_left.addOrReplaceChild("atom_ring0", CubeListBuilder.create().texOffs(8, 0).addBox(-2.0F, -4.6F, -4.5F, 9.0F, 0.0F, 9.0F),
				PartPose.offsetAndRotation(1.9F, 12.0F, 0.1F, 0.0F, 0.0F, -0.8726646259971648F));
		PartDefinition p_boot_right = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)),
				PartPose.ZERO);
		PartDefinition p_std_head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		return LayerDefinition.create(mesh, 48, 32);
	}

	public static LayerDefinition createSatoriEye() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_std_head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_eye = root.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(0, 0).addBox(1.2F, 4.5F, -8.0F, 3.0F, 3.0F, 3.0F),
				PartPose.ZERO);
		PartDefinition p_left_0 = p_eye.addOrReplaceChild("left_0", CubeListBuilder.create().texOffs(17, 0).addBox(-6.1F, 5.2F, -6.5F, 10.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.18203784098300857F, 0.22759093446006054F));
		PartDefinition p_left_1 = p_left_0.addOrReplaceChild("left_1", CubeListBuilder.create().texOffs(42, 7).addBox(-6.8F, 7.4F, -6.8F, 6.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.18203784098300857F, 0.5462880558742251F));
		PartDefinition p_left_2 = p_left_1.addOrReplaceChild("left_2", CubeListBuilder.create().texOffs(0, 8).addBox(-4.2F, 9.5F, -6.9F, 6.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.5462880558742251F, 0.5009094953223726F));
		PartDefinition p_left_3 = p_left_2.addOrReplaceChild("left_3", CubeListBuilder.create().texOffs(14, 8).addBox(-5.2F, 10.3F, -6.9F, 6.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.22759093446006054F, 0.31869712141416456F));
		PartDefinition p_left_4 = p_left_3.addOrReplaceChild("left_4", CubeListBuilder.create().texOffs(28, 8).addBox(-3.3F, 11.4F, -6.7F, 5.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.31869712141416456F, 0.40980330836826856F));
		PartDefinition p_left_5 = p_left_4.addOrReplaceChild("left_5", CubeListBuilder.create().texOffs(39, 9).addBox(-0.3F, 11.7F, -5.8F, 4.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.31869712141416456F, 0.40980330836826856F));
		PartDefinition p_left_6 = p_left_5.addOrReplaceChild("left_6", CubeListBuilder.create().texOffs(49, 9).addBox(2.1F, 10.8F, -4.1F, 4.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.31869712141416456F, 0.40980330836826856F));
		PartDefinition p_left_7 = p_left_6.addOrReplaceChild("left_7", CubeListBuilder.create().texOffs(0, 10).addBox(3.3F, 9.0F, -1.9F, 4.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.31869712141416456F, 0.40980330836826856F));
		PartDefinition p_left_8 = p_left_7.addOrReplaceChild("left_8", CubeListBuilder.create().texOffs(10, 10).addBox(3.1F, 6.8F, 0.3F, 4.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.31869712141416456F, 0.40980330836826856F));
		PartDefinition p_left_9 = p_left_8.addOrReplaceChild("left_9", CubeListBuilder.create().texOffs(19, 11).addBox(-7.5F, 6.6F, 0.3F, 11.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.045553093477052F));
		PartDefinition p_shape31 = p_eye.addOrReplaceChild("shape31", CubeListBuilder.create().texOffs(19, 0).addBox(-5.5F, 8.9F, -3.0F, 9.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.05235987755982988F));
		PartDefinition p_shape31_3 = p_eye.addOrReplaceChild("shape31_3", CubeListBuilder.create().texOffs(1, 6).addBox(-5.0F, 9.3F, -1.7F, 1.0F, 1.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.03490658503988659F, 0.0F, 0.0F));
		PartDefinition p_shape31_1 = p_eye.addOrReplaceChild("shape31_1", CubeListBuilder.create().texOffs(1, 6).addBox(-8.3F, 1.6F, 6.4F, 5.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.8203047484373349F, -0.0767944870877505F, -0.4991641660703782F));
		PartDefinition p_right_0 = p_eye.addOrReplaceChild("right_0", CubeListBuilder.create().texOffs(12, 4).addBox(1.1F, 6.5F, -7.3F, 3.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.136659280431156F, -0.31869712141416456F));
		PartDefinition p_right_1 = p_right_0.addOrReplaceChild("right_1", CubeListBuilder.create().texOffs(0, 8).addBox(-0.3F, 7.5F, -7.5F, 3.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.136659280431156F, -0.4363323129985824F));
		PartDefinition p_right_2 = p_right_1.addOrReplaceChild("right_2", CubeListBuilder.create().texOffs(2, 7).addBox(-1.0F, 7.9F, -7.5F, 3.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.136659280431156F, -0.31869712141416456F));
		PartDefinition p_right_3 = p_right_2.addOrReplaceChild("right_3", CubeListBuilder.create().texOffs(24, 14).addBox(-1.7F, 8.1F, -7.3F, 3.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.136659280431156F, -0.31869712141416456F));
		PartDefinition p_right_4 = p_right_3.addOrReplaceChild("right_4", CubeListBuilder.create().texOffs(0, 12).addBox(-2.7F, 8.2F, -6.7F, 6.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.45378560551852565F, -0.09529497715889039F));
		PartDefinition p_right_5 = p_right_4.addOrReplaceChild("right_5", CubeListBuilder.create().texOffs(0, 14).addBox(-9.0F, 8.2F, -0.5F, 6.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5009831567151235F, -0.09529497715889039F));
		PartDefinition p_right_5_1 = p_right_5.addOrReplaceChild("right_5_1", CubeListBuilder.create().texOffs(1, 12).addBox(-10.0F, 8.2F, -3.1F, 1.0F, 1.0F, 3.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.07330382858376185F, 0.0F, 0.0F));
		PartDefinition p_right_5_2 = p_right_5.addOrReplaceChild("right_5_2", CubeListBuilder.create().texOffs(0, 14).addBox(-9.0F, 8.4F, -2.9F, 1.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_right_6 = p_right_5.addOrReplaceChild("right_6", CubeListBuilder.create().texOffs(15, 14).addBox(-4.9F, 7.4F, -0.1F, 3.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.06981317007977318F, -0.20943951023931953F));
		PartDefinition p_right_7 = p_right_6.addOrReplaceChild("right_7", CubeListBuilder.create().texOffs(9, 0).addBox(-4.3F, 6.5F, 0.2F, 3.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.06981317007977318F, -0.296705972839036F));
		PartDefinition p_right_8 = p_right_7.addOrReplaceChild("right_8", CubeListBuilder.create().texOffs(0, 6).addBox(-3.4F, 5.7F, 0.6F, 3.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.10471975511965977F, -0.3141592653589793F));
		PartDefinition p_right_9 = p_right_8.addOrReplaceChild("right_9", CubeListBuilder.create().texOffs(12, 2).addBox(-0.3F, 5.7F, 0.6F, 5.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1954768762233649F, 0.0F));
		PartDefinition p_right_5_0 = p_right_5.addOrReplaceChild("right_5_0", CubeListBuilder.create().texOffs(0, 14).addBox(-8.5F, 8.5F, -3.9F, 3.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape31_2 = p_eye.addOrReplaceChild("shape31_2", CubeListBuilder.create().texOffs(8, 0).addBox(4.0F, 8.5F, -3.5F, 1.0F, 1.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.06981317007977318F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 16);
	}

	public static LayerDefinition createShinmyoumaruHat() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_hat_base = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(-14, 0).addBox(-7.0F, -8.0F, -7.5F, 14.0F, 0.0F, 14.0F, new CubeDeformation(0.5F)),
				PartPose.ZERO);
		PartDefinition p_hat_base1 = p_hat_base.addOrReplaceChild("hat_base1", CubeListBuilder.create().texOffs(0, 15).addBox(-7.6F, -8.6F, -8.0F, 1.0F, 4.0F, 15.0F),
				PartPose.ZERO);
		PartDefinition p_hat_mid = p_hat_base.addOrReplaceChild("hat_mid", CubeListBuilder.create().texOffs(0, 51).addBox(-5.0F, -11.0F, -5.5F, 10.0F, 1.0F, 10.0F),
				PartPose.ZERO);
		PartDefinition p_hat_top = p_hat_base.addOrReplaceChild("hat_top", CubeListBuilder.create().texOffs(39, 37).addBox(-3.0F, -12.5F, -3.5F, 6.0F, 2.0F, 6.0F),
				PartPose.ZERO);
		PartDefinition p_hat_base2 = p_hat_base.addOrReplaceChild("hat_base2", CubeListBuilder.create().texOffs(32, 15).addBox(6.6F, -8.6F, -8.0F, 1.0F, 4.0F, 15.0F),
				PartPose.ZERO);
		PartDefinition p_hat_base3 = p_hat_base.addOrReplaceChild("hat_base3", CubeListBuilder.create().texOffs(32, 6).addBox(-7.5F, -8.6F, 6.1F, 15.0F, 4.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_hat_bottom = p_hat_base.addOrReplaceChild("hat_bottom", CubeListBuilder.create().texOffs(0, 35).addBox(-6.0F, -10.0F, -6.5F, 12.0F, 2.0F, 12.0F),
				PartPose.ZERO);
		PartDefinition p_hat_base0 = p_hat_base.addOrReplaceChild("hat_base0", CubeListBuilder.create().texOffs(32, 0).addBox(-7.5F, -8.6F, -8.1F, 15.0F, 4.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createStopWatch() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_shape1_1 = root.addOrReplaceChild("shape1_1", CubeListBuilder.create().texOffs(60, 23).addBox(-8.5F, 8.1F, -2.0F, 17.0F, 1.0F, 17.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.7756979809790308F, 0.0F, 0.0F));
		PartDefinition p_shape1_27 = p_shape1_1.addOrReplaceChild("shape1_27", CubeListBuilder.create().texOffs(18, 37).addBox(-10.5F, 8.1F, 0.1F, 1.0F, 1.0F, 13.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_28 = p_shape1_1.addOrReplaceChild("shape1_28", CubeListBuilder.create().texOffs(34, 35).addBox(9.5F, 8.1F, 0.1F, 1.0F, 1.0F, 13.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_32 = p_shape1_1.addOrReplaceChild("shape1_32", CubeListBuilder.create().texOffs(21, 54).addBox(10.5F, 8.1F, 2.1F, 1.0F, 1.0F, 9.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_22 = p_shape1_1.addOrReplaceChild("shape1_22", CubeListBuilder.create().texOffs(18, 19).addBox(-7.5F, 8.1F, 15.0F, 15.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_39 = p_shape1_1.addOrReplaceChild("shape1_39", CubeListBuilder.create().texOffs(101, 61).addBox(-1.5F, 8.5F, -20.5F, 3.0F, 0.0F, 3.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.0821041362364843F, 0.0F, 0.0F));
		PartDefinition p_shape1_24 = p_shape1_1.addOrReplaceChild("shape1_24", CubeListBuilder.create().texOffs(18, 22).addBox(-7.5F, 8.1F, -2.9F, 15.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_36 = p_shape1_1.addOrReplaceChild("shape1_36", CubeListBuilder.create().texOffs(18, 22).addBox(-7.5F, 8.6F, -2.9F, 15.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_35 = p_shape1_1.addOrReplaceChild("shape1_35", CubeListBuilder.create().texOffs(0, 18).addBox(-9.5F, 8.6F, -1.0F, 1.0F, 1.0F, 15.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_38 = p_shape1_1.addOrReplaceChild("shape1_38", CubeListBuilder.create().texOffs(60, 42).addBox(-7.5F, 9.8F, -1.0F, 15.0F, 1.0F, 15.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_26 = p_shape1_1.addOrReplaceChild("shape1_26", CubeListBuilder.create().texOffs(18, 29).addBox(-6.5F, 8.1F, 16.0F, 13.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_30 = p_shape1_1.addOrReplaceChild("shape1_30", CubeListBuilder.create().texOffs(56, 7).addBox(-4.5F, 8.1F, 17.0F, 9.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_23 = p_shape1_1.addOrReplaceChild("shape1_23", CubeListBuilder.create().texOffs(0, 37).addBox(8.5F, 8.1F, -1.0F, 1.0F, 1.0F, 15.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_31 = p_shape1_1.addOrReplaceChild("shape1_31", CubeListBuilder.create().texOffs(0, 54).addBox(-11.5F, 8.1F, 2.1F, 1.0F, 1.0F, 9.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_29 = p_shape1_1.addOrReplaceChild("shape1_29", CubeListBuilder.create().texOffs(64, 2).addBox(-2.5F, 8.1F, -4.8F, 5.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_37 = p_shape1_1.addOrReplaceChild("shape1_37", CubeListBuilder.create().texOffs(18, 19).addBox(-7.5F, 8.6F, 15.0F, 15.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_33 = p_shape1_1.addOrReplaceChild("shape1_33", CubeListBuilder.create().texOffs(60, 0).addBox(-8.5F, 8.9F, -2.0F, 17.0F, 1.0F, 17.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_25 = p_shape1_1.addOrReplaceChild("shape1_25", CubeListBuilder.create().texOffs(56, 12).addBox(-4.5F, 8.1F, -3.9F, 9.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_21 = p_shape1_1.addOrReplaceChild("shape1_21", CubeListBuilder.create().texOffs(0, 18).addBox(-9.5F, 8.1F, -1.0F, 1.0F, 1.0F, 15.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_34 = p_shape1_1.addOrReplaceChild("shape1_34", CubeListBuilder.create().texOffs(0, 37).addBox(8.5F, 8.6F, -1.0F, 1.0F, 1.0F, 15.0F),
				PartPose.ZERO);
		PartDefinition p_shape1 = root.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 0).addBox(-8.5F, 8.1F, -14.6F, 17.0F, 1.0F, 17.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6829473363053812F, 0.0F, 0.0F));
		PartDefinition p_shape1_13 = p_shape1.addOrReplaceChild("shape1_13", CubeListBuilder.create().texOffs(21, 54).addBox(10.5F, 8.1F, -10.5F, 1.0F, 1.0F, 9.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_17 = p_shape1.addOrReplaceChild("shape1_17", CubeListBuilder.create().texOffs(18, 22).addBox(-7.5F, 8.6F, -15.5F, 15.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_5 = p_shape1.addOrReplaceChild("shape1_5", CubeListBuilder.create().texOffs(18, 22).addBox(-7.5F, 8.1F, -15.5F, 15.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_14 = p_shape1.addOrReplaceChild("shape1_14", CubeListBuilder.create().texOffs(60, 0).addBox(-8.5F, 8.9F, -14.6F, 17.0F, 1.0F, 17.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_20 = p_shape1.addOrReplaceChild("shape1_20", CubeListBuilder.create().texOffs(104, 58).addBox(-4.5F, 8.6F, 18.0F, 9.0F, 0.0F, 6.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.0927506446736497F, 0.0F, 0.0F));
		PartDefinition p_shape1_19 = p_shape1.addOrReplaceChild("shape1_19", CubeListBuilder.create().texOffs(60, 42).addBox(-7.5F, 9.7F, -13.5F, 15.0F, 1.0F, 15.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_15 = p_shape1.addOrReplaceChild("shape1_15", CubeListBuilder.create().texOffs(0, 37).addBox(8.5F, 8.6F, -13.6F, 1.0F, 1.0F, 15.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_2 = p_shape1.addOrReplaceChild("shape1_2", CubeListBuilder.create().texOffs(0, 18).addBox(-9.5F, 8.1F, -13.6F, 1.0F, 1.0F, 15.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_12 = p_shape1.addOrReplaceChild("shape1_12", CubeListBuilder.create().texOffs(0, 54).addBox(-11.5F, 8.1F, -10.5F, 1.0F, 1.0F, 9.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_4 = p_shape1.addOrReplaceChild("shape1_4", CubeListBuilder.create().texOffs(0, 37).addBox(8.5F, 8.1F, -13.6F, 1.0F, 1.0F, 15.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_10 = p_shape1.addOrReplaceChild("shape1_10", CubeListBuilder.create().texOffs(64, 2).addBox(-2.5F, 8.1F, -17.5F, 5.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_3 = p_shape1.addOrReplaceChild("shape1_3", CubeListBuilder.create().texOffs(18, 19).addBox(-7.5F, 8.1F, 2.4F, 15.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_6 = p_shape1.addOrReplaceChild("shape1_6", CubeListBuilder.create().texOffs(56, 12).addBox(-4.5F, 8.1F, -16.5F, 9.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_7 = p_shape1.addOrReplaceChild("shape1_7", CubeListBuilder.create().texOffs(18, 29).addBox(-6.5F, 8.1F, 3.4F, 13.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_18 = p_shape1.addOrReplaceChild("shape1_18", CubeListBuilder.create().texOffs(18, 19).addBox(-7.5F, 8.6F, 2.4F, 15.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_16 = p_shape1.addOrReplaceChild("shape1_16", CubeListBuilder.create().texOffs(0, 18).addBox(-9.5F, 8.6F, -13.6F, 1.0F, 1.0F, 15.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_9 = p_shape1.addOrReplaceChild("shape1_9", CubeListBuilder.create().texOffs(34, 35).addBox(9.5F, 8.1F, -12.5F, 1.0F, 1.0F, 13.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_11 = p_shape1.addOrReplaceChild("shape1_11", CubeListBuilder.create().texOffs(56, 7).addBox(-4.5F, 8.1F, 4.4F, 9.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_shape1_8 = p_shape1.addOrReplaceChild("shape1_8", CubeListBuilder.create().texOffs(18, 37).addBox(-10.5F, 8.1F, -12.5F, 1.0F, 1.0F, 13.0F),
				PartPose.ZERO);
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition createSuwakoHat() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_hat = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -13.0F, -4.0F, 8.0F, 5.0F, 8.0F),
				PartPose.ZERO);
		PartDefinition p_eyes = p_hat.addOrReplaceChild("eyes", CubeListBuilder.create().texOffs(32, 32).addBox(-4.0F, -16.0F, -4.0F, 8.0F, 3.0F, 0.0F),
				PartPose.ZERO);
		PartDefinition p_side3 = p_hat.addOrReplaceChild("side3", CubeListBuilder.create().texOffs(0, 35).addBox(6.0F, -8.1F, -7.0F, 1.0F, 1.0F, 14.0F),
				PartPose.ZERO);
		PartDefinition p_side2 = p_hat.addOrReplaceChild("side2", CubeListBuilder.create().texOffs(0, 32).addBox(-7.0F, -8.1F, 6.0F, 14.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_hatbase = p_hat.addOrReplaceChild("hatbase", CubeListBuilder.create().texOffs(19, 0).addBox(-7.0F, -8.0F, -7.0F, 14.0F, 0.0F, 14.0F),
				PartPose.ZERO);
		PartDefinition p_side1 = p_hat.addOrReplaceChild("side1", CubeListBuilder.create().texOffs(0, 32).addBox(-7.0F, -8.1F, -7.0F, 14.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_side0 = p_hat.addOrReplaceChild("side0", CubeListBuilder.create().texOffs(0, 14).addBox(-7.0F, -8.1F, -7.0F, 1.0F, 1.0F, 14.0F),
				PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createTenshiHat() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_hat = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -8.0F, -7.0F, 14.0F, 0.0F, 14.0F, new CubeDeformation(0.5F)),
				PartPose.ZERO);
		PartDefinition p_fruit_small = p_hat.addOrReplaceChild("fruit_small", CubeListBuilder.create().texOffs(0, 6).addBox(-6.7F, -10.5F, -2.0F, 2.0F, 2.0F, 2.0F),
				PartPose.ZERO);
		PartDefinition p_leave01 = p_hat.addOrReplaceChild("leave01", CubeListBuilder.create().texOffs(45, 2).addBox(5.2F, -10.2F, -0.7F, 0.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.20943951023931953F, 0.20943951023931953F, 0.0F));
		PartDefinition p_leave11 = p_leave01.addOrReplaceChild("leave11", CubeListBuilder.create().texOffs(45, 5).addBox(5.2F, -9.3F, 3.2F, 0.0F, 2.0F, 3.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3490658503988659F, 0.20943951023931953F, 0.0F));
		PartDefinition p_hat_top = p_hat.addOrReplaceChild("hat_top", CubeListBuilder.create().texOffs(9, 5).addBox(-4.5F, -10.5F, -4.5F, 9.0F, 2.0F, 9.0F),
				PartPose.ZERO);
		PartDefinition p_leave0 = p_hat.addOrReplaceChild("leave0", CubeListBuilder.create().texOffs(45, 0).addBox(-3.8F, -9.4F, 5.4F, 0.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.20943951023931953F, -0.20943951023931953F, 0.0F));
		PartDefinition p_leave1 = p_leave0.addOrReplaceChild("leave1", CubeListBuilder.create().texOffs(45, 6).addBox(-2.6F, -7.2F, 8.4F, 0.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3490658503988659F, -0.20943951023931953F, 0.0F));
		PartDefinition p_fruit_big = p_hat.addOrReplaceChild("fruit_big", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -11.3F, -0.1F, 3.0F, 3.0F, 3.0F),
				PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 16);
	}

	public static LayerDefinition createToyosatomimiCloack() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_cape_base = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(46, 0).addBox(-2.0F, 0.0F, 3.0F, 4.0F, 2.0F, 0.0F),
				PartPose.ZERO);
		PartDefinition p_cape0 = p_cape_base.addOrReplaceChild("cape0", CubeListBuilder.create().texOffs(0, 2).addBox(-10.0F, 0.4F, 2.5F, 11.0F, 20.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.08726646259971647F, 0.22689280275926282F, 0.17453292519943295F));
		PartDefinition p_cape4 = p_cape0.addOrReplaceChild("cape4", CubeListBuilder.create().texOffs(27, 23).addBox(-10.0F, 0.4F, -5.5F, 7.0F, 0.0F, 8.0F),
				PartPose.ZERO);
		PartDefinition p_cape6 = p_cape4.addOrReplaceChild("cape6", CubeListBuilder.create().texOffs(32, 41).addBox(-7.0F, 2.9F, -5.7F, 5.0F, 0.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8651597102135892F));
		PartDefinition p_cape3 = p_cape0.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(0, 23).addBox(-5.5F, 0.4F, 10.0F, 8.0F, 20.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.08726646259971647F, -1.5707963267948966F, -0.08726646259971647F));
		PartDefinition p_cape5 = p_cape3.addOrReplaceChild("cape5", CubeListBuilder.create().texOffs(0, 35).addBox(5.5F, 0.4F, -10.0F, 0.0F, 20.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -3.141592653589793F, 0.0F));
		PartDefinition p_cape2 = p_cape_base.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(46, 6).addBox(-3.0F, 0.7F, -5.0F, 6.0F, 1.0F, 1.0F),
				PartPose.ZERO);
		PartDefinition p_cape1 = p_cape_base.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(23, 2).addBox(-1.0F, 0.4F, 2.5F, 11.0F, 20.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.08726646259971647F, -0.22689280275926282F, -0.17453292519943295F));
		PartDefinition p_cape8 = p_cape1.addOrReplaceChild("cape8", CubeListBuilder.create().texOffs(27, 32).addBox(3.0F, 0.4F, -5.6F, 7.0F, 0.0F, 8.0F),
				PartPose.ZERO);
		PartDefinition p_cape10 = p_cape8.addOrReplaceChild("cape10", CubeListBuilder.create().texOffs(43, 41).addBox(2.0F, 2.9F, -5.7F, 5.0F, 0.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8651597102135892F));
		PartDefinition p_cape7 = p_cape1.addOrReplaceChild("cape7", CubeListBuilder.create().texOffs(17, 23).addBox(-5.5F, 0.4F, -10.0F, 8.0F, 20.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.08726646259971647F, -1.5707963267948966F, -0.08726646259971647F));
		PartDefinition p_cape9 = p_cape7.addOrReplaceChild("cape9", CubeListBuilder.create().texOffs(19, 35).addBox(5.5F, 0.4F, 1.0F, 0.0F, 20.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -3.141592653589793F, 0.0F));
		PartDefinition p_std_head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createToyosatomimiHat() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_hat = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)),
				PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		return LayerDefinition.create(mesh, 32, 16);
	}

	public static LayerDefinition createUnzanFist() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_finger3 = root.addOrReplaceChild("finger3", CubeListBuilder.create().texOffs(90, 35).addBox(-3.0F, -10.0F, -11.0F, 6.0F, 22.0F, 6.0F),
				PartPose.ZERO);
		PartDefinition p_fist = root.addOrReplaceChild("fist", CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, -8.0F, -10.0F, 20.0F, 18.0F, 20.0F),
				PartPose.ZERO);
		PartDefinition p_finger6 = root.addOrReplaceChild("finger6", CubeListBuilder.create().texOffs(81, 0).addBox(-10.0F, 10.0F, -11.0F, 6.0F, 2.0F, 17.0F),
				PartPose.ZERO);
		PartDefinition p_finger1 = root.addOrReplaceChild("finger1", CubeListBuilder.create().texOffs(90, 35).addBox(4.0F, -10.0F, -11.0F, 6.0F, 22.0F, 6.0F),
				PartPose.ZERO);
		PartDefinition p_finger5 = root.addOrReplaceChild("finger5", CubeListBuilder.create().texOffs(90, 35).addBox(-10.0F, -10.0F, -11.0F, 6.0F, 22.0F, 6.0F),
				PartPose.ZERO);
		PartDefinition p_finger7 = root.addOrReplaceChild("finger7", CubeListBuilder.create().texOffs(0, 40).addBox(-11.0F, 4.0F, -8.0F, 6.0F, 6.0F, 18.0F),
				PartPose.ZERO);
		PartDefinition p_finger2 = root.addOrReplaceChild("finger2", CubeListBuilder.create().texOffs(81, 0).addBox(4.0F, 10.0F, -11.0F, 6.0F, 2.0F, 17.0F),
				PartPose.ZERO);
		PartDefinition p_finger4 = root.addOrReplaceChild("finger4", CubeListBuilder.create().texOffs(81, 0).addBox(-3.0F, 10.0F, -11.0F, 6.0F, 2.0F, 17.0F),
				PartPose.ZERO);
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition createUtsuhoWings() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_chest = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(104, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)),
				PartPose.ZERO);
		PartDefinition p_cape = p_chest.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(0, 0).addBox(-20.0F, 0.5F, 2.5F, 40.0F, 19.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.24434609527920614F, 0.0F, 0.0F));
		PartDefinition p_wing_right = p_chest.addOrReplaceChild("wing_right", CubeListBuilder.create().texOffs(0, 20).addBox(0.0F, -10.5F, 2.0F, 30.0F, 21.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.17453292519943295F, 0.0F, 0.12217304763960307F));
		PartDefinition p_wing_left = p_chest.addOrReplaceChild("wing_left", CubeListBuilder.create().texOffs(0, 42).addBox(-30.0F, -10.5F, 2.0F, 30.0F, 21.0F, 0.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.17453292519943295F, 0.0F, -0.12217304763960307F));
		PartDefinition p_std_head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition p_std_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
		return LayerDefinition.create(mesh, 128, 64);
	}
}
