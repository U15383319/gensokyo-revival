/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo.client.model;

import net.katsstuff.journeytogensokyo.JourneyToGensokyo;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraftforge.client.event.EntityRenderersEvent;

/**
 * The 1.12.2 models, generated from their ModelRenderer constructors by a script. The parts are named after the
 * fields, in snake case, and keep their hierarchy.
 */
@SuppressWarnings("unused")
public final class JTGModelLayers {

    public static final ModelLayerLocation FAIRY_RED = layer("fairy_red");
    public static final ModelLayerLocation FAIRY_BLUE = layer("fairy_blue");
    public static final ModelLayerLocation FAIRY_GREEN = layer("fairy_green");
    public static final ModelLayerLocation FAIRY_YELLOW = layer("fairy_yellow");
    public static final ModelLayerLocation TENGU_CROW = layer("tengu_crow");
    public static final ModelLayerLocation HELL_RAVEN = layer("hell_raven");
    public static final ModelLayerLocation RUMIA = layer("rumia");
    public static final ModelLayerLocation REIMU = layer("reimu");

    private JTGModelLayers() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(JourneyToGensokyo.id(name), "main");
    }

    public static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FAIRY_RED, JTGModelLayers::createFairyRed);
        event.registerLayerDefinition(FAIRY_BLUE, JTGModelLayers::createFairyBlue);
        event.registerLayerDefinition(FAIRY_GREEN, JTGModelLayers::createFairyGreen);
        event.registerLayerDefinition(FAIRY_YELLOW, JTGModelLayers::createFairyYellow);
        event.registerLayerDefinition(TENGU_CROW, JTGModelLayers::createTenguCrow);
        event.registerLayerDefinition(HELL_RAVEN, JTGModelLayers::createHellRaven);
        event.registerLayerDefinition(RUMIA, JTGModelLayers::createRumia);
        event.registerLayerDefinition(REIMU, JTGModelLayers::createReimu);
    }

    public static LayerDefinition createFairyRed() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 7).addBox(-2F, 0F, -2F, 4F, 6F, 4F),
                PartPose.offset(0F, 13F, 0F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 20).addBox(-3F, -6F, -3F, 6F, 6F, 6F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition p_hair = p_head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(24, 18).addBox(-3.5F, -6F, -3.5F, 7F, 7F, 7F),
                PartPose.offset(0F, -0.5F, 0F));
        PartDefinition p_ribbon = p_head.addOrReplaceChild("ribbon", CubeListBuilder.create().texOffs(46, 18).addBox(-4F, -5F, 3.5F, 8F, 5F, 1F),
                PartPose.offset(0F, -5.5F, -1.5F));
        PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(16, 10).addBox(-1F, 0F, -1F, 1F, 5F, 2F),
                PartPose.offsetAndRotation(-1.5F, 1F, 0F, 0F, 0F, 0.5061454830783556F));
        PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(16, 10).addBox(0F, 0F, -1F, 1F, 5F, 2F),
                PartPose.offsetAndRotation(1.5F, 1F, 0F, 0F, 0F, -0.5061454830783556F));
        PartDefinition p_right_leg = p_body.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-1F, 6F, 0F));
        PartDefinition p_left_leg = p_body.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(1F, 6F, 0F));
        PartDefinition p_dress1 = p_body.addOrReplaceChild("dress1", CubeListBuilder.create().texOffs(8, 0).addBox(-2.5F, 0F, -0.5F, 5F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 3.5F, -2F, -0.2617993877991494F, 0F, 0F));
        PartDefinition p_dress2 = p_body.addOrReplaceChild("dress2", CubeListBuilder.create().texOffs(20, 0).addBox(-0.5F, 0F, -2.5F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(2F, 3.5F, 0F, 0F, 0F, -0.2617993877991494F));
        PartDefinition p_dress3 = p_body.addOrReplaceChild("dress3", CubeListBuilder.create().texOffs(8, 0).addBox(-2.5F, 0F, -0.5F, 5F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 3.5F, 2F, 0.2617993877991494F, 0F, 0F));
        PartDefinition p_dress4 = p_body.addOrReplaceChild("dress4", CubeListBuilder.create().texOffs(20, 0).addBox(-0.5F, 0F, -2.5F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(-2F, 3.5F, 0F, 0F, 0F, 0.2617993877991494F));
        PartDefinition p_left_wing = p_body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(32, 0).addBox(0F, -4F, 0F, 1F, 8F, 8F),
                PartPose.offsetAndRotation(1F, -0.5F, 2F, 0F, 0.7853981633974483F, 0F));
        PartDefinition p_right_wing = p_body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(32, 0).addBox(0F, -4F, 0F, 1F, 8F, 8F),
                PartPose.offsetAndRotation(-1F, -0.5F, 2F, 0F, -0.7853981633974483F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition createFairyBlue() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 7).addBox(-2F, 0F, -2F, 4F, 6F, 4F),
                PartPose.offset(0F, 13F, 0F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 20).addBox(-3F, -6F, -3F, 6F, 6F, 6F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition p_hair = p_head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(24, 18).addBox(-3.5F, -6F, -3.5F, 7F, 7F, 7F),
                PartPose.offset(0F, -0.5F, 0F));
        PartDefinition p_ribbon = p_head.addOrReplaceChild("ribbon", CubeListBuilder.create().texOffs(42, 14).addBox(-4F, -5F, 3.5F, 8F, 10F, 1F),
                PartPose.offset(0F, -2F, -0.7F));
        PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(16, 10).addBox(-1F, 0F, -1F, 1F, 5F, 2F),
                PartPose.offsetAndRotation(-1.5F, 1F, 0F, 0F, 0F, 0.5061454830783556F));
        PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(16, 10).addBox(0F, 0F, -1F, 1F, 5F, 2F),
                PartPose.offsetAndRotation(1.5F, 1F, 0F, 0F, 0F, -0.5061454830783556F));
        PartDefinition p_right_leg = p_body.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-1F, 6F, 0F));
        PartDefinition p_left_leg = p_body.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(1F, 6F, 0F));
        PartDefinition p_dress1 = p_body.addOrReplaceChild("dress1", CubeListBuilder.create().texOffs(8, 0).addBox(-2.5F, 0F, -0.5F, 5F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 3.5F, -2F, -0.2617993877991494F, 0F, 0F));
        PartDefinition p_dress2 = p_body.addOrReplaceChild("dress2", CubeListBuilder.create().texOffs(20, 0).addBox(-0.5F, 0F, -2.5F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(2F, 3.5F, 0F, 0F, 0F, -0.2617993877991494F));
        PartDefinition p_dress3 = p_body.addOrReplaceChild("dress3", CubeListBuilder.create().texOffs(8, 0).addBox(-2.5F, 0F, -0.5F, 5F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 3.5F, 2F, 0.2617993877991494F, 0F, 0F));
        PartDefinition p_dress4 = p_body.addOrReplaceChild("dress4", CubeListBuilder.create().texOffs(20, 0).addBox(-0.5F, 0F, -2.5F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(-2F, 3.5F, 0F, 0F, 0F, 0.2617993877991494F));
        PartDefinition p_left_wing = p_body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(32, 0).addBox(0F, -4F, 0F, 1F, 8F, 8F),
                PartPose.offsetAndRotation(1F, -0.5F, 2F, 0F, 0.7853981633974483F, 0F));
        PartDefinition p_right_wing = p_body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(32, 0).addBox(0F, -4F, 0F, 1F, 8F, 8F),
                PartPose.offsetAndRotation(-1F, -0.5F, 2F, 0F, -0.7853981633974483F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition createFairyGreen() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 7).addBox(-2F, 0F, -2F, 4F, 6F, 4F),
                PartPose.offset(0F, 13F, 0F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 20).addBox(-3F, -6F, -3F, 6F, 6F, 6F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition p_hair = p_head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(24, 15).addBox(-3.5F, -6F, -3.5F, 7F, 10F, 7F),
                PartPose.offset(0F, -0.5F, 0F));
        PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(16, 10).addBox(-1F, 0F, -1F, 1F, 5F, 2F),
                PartPose.offsetAndRotation(-1.5F, 1F, 0F, 0F, 0F, 0.5061454830783556F));
        PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(16, 10).addBox(0F, 0F, -1F, 1F, 5F, 2F),
                PartPose.offsetAndRotation(1.5F, 1F, 0F, 0F, 0F, -0.5061454830783556F));
        PartDefinition p_right_leg = p_body.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-1F, 6F, 0F));
        PartDefinition p_left_leg = p_body.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(1F, 6F, 0F));
        PartDefinition p_dress1 = p_body.addOrReplaceChild("dress1", CubeListBuilder.create().texOffs(8, 0).addBox(-2.5F, 0F, -0.5F, 5F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 3.5F, -2F, -0.2617993877991494F, 0F, 0F));
        PartDefinition p_dress2 = p_body.addOrReplaceChild("dress2", CubeListBuilder.create().texOffs(20, 0).addBox(-0.5F, 0F, -2.5F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(2F, 3.5F, 0F, 0F, 0F, -0.2617993877991494F));
        PartDefinition p_dress3 = p_body.addOrReplaceChild("dress3", CubeListBuilder.create().texOffs(8, 0).addBox(-2.5F, 0F, -0.5F, 5F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 3.5F, 2F, 0.2617993877991494F, 0F, 0F));
        PartDefinition p_dress4 = p_body.addOrReplaceChild("dress4", CubeListBuilder.create().texOffs(20, 0).addBox(-0.5F, 0F, -2.5F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(-2F, 3.5F, 0F, 0F, 0F, 0.2617993877991494F));
        PartDefinition p_left_wing = p_body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(46, 0).addBox(0F, -4F, 0F, 1F, 8F, 8F),
                PartPose.offsetAndRotation(1F, -0.5F, 2F, 0F, 0.7853981633974483F, 0F));
        PartDefinition p_right_wing = p_body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(46, 0).addBox(0F, -4F, 0F, 1F, 8F, 8F),
                PartPose.offsetAndRotation(-1F, -0.5F, 2F, 0F, -0.7853981633974483F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition createFairyYellow() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 7).addBox(-2F, 0F, -2F, 4F, 6F, 4F),
                PartPose.offset(0F, 13F, 0F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 20).addBox(-3F, -6F, -3F, 6F, 6F, 6F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition p_hair = p_head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(24, 18).addBox(-3.5F, -6F, -3.5F, 7F, 7F, 7F),
                PartPose.offset(0F, -0.5F, 0F));
        PartDefinition p_ribbon = p_head.addOrReplaceChild("ribbon", CubeListBuilder.create().texOffs(46, 18).addBox(-4F, -5F, 3.5F, 8F, 5F, 1F),
                PartPose.offset(0F, -5.5F, -1.5F));
        PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(16, 10).addBox(-1F, 0F, -1F, 1F, 5F, 2F),
                PartPose.offsetAndRotation(-1.5F, 1F, 0F, 0F, 0F, 0.5061454830783556F));
        PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(16, 10).addBox(0F, 0F, -1F, 1F, 5F, 2F),
                PartPose.offsetAndRotation(1.5F, 1F, 0F, 0F, 0F, -0.5061454830783556F));
        PartDefinition p_right_leg = p_body.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-1F, 6F, 0F));
        PartDefinition p_left_leg = p_body.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(1F, 6F, 0F));
        PartDefinition p_dress1 = p_body.addOrReplaceChild("dress1", CubeListBuilder.create().texOffs(8, 0).addBox(-2.5F, 0F, -0.5F, 5F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 3.5F, -2F, -0.2617993877991494F, 0F, 0F));
        PartDefinition p_dress2 = p_body.addOrReplaceChild("dress2", CubeListBuilder.create().texOffs(20, 0).addBox(-0.5F, 0F, -2.5F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(2F, 3.5F, 0F, 0F, 0F, -0.2617993877991494F));
        PartDefinition p_dress3 = p_body.addOrReplaceChild("dress3", CubeListBuilder.create().texOffs(8, 0).addBox(-2.5F, 0F, -0.5F, 5F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 3.5F, 2F, 0.2617993877991494F, 0F, 0F));
        PartDefinition p_dress4 = p_body.addOrReplaceChild("dress4", CubeListBuilder.create().texOffs(20, 0).addBox(-0.5F, 0F, -2.5F, 1F, 6F, 5F),
                PartPose.offsetAndRotation(-2F, 3.5F, 0F, 0F, 0F, 0.2617993877991494F));
        PartDefinition p_left_wing = p_body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(32, 0).addBox(0F, -4F, 0F, 1F, 8F, 8F),
                PartPose.offsetAndRotation(1F, -0.5F, 2F, 0F, 0.7853981633974483F, 0F));
        PartDefinition p_right_wing = p_body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(32, 0).addBox(0F, -4F, 0F, 1F, 8F, 8F),
                PartPose.offsetAndRotation(-1F, -0.5F, 2F, 0F, -0.7853981633974483F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition createTenguCrow() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_tengu_head = root.addOrReplaceChild("tengu_head", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -4F, -4F, 8F, 8F, 8F),
                PartPose.offset(0F, 8F, -8F));
        PartDefinition p_tengu_beak = p_tengu_head.addOrReplaceChild("tengu_beak", CubeListBuilder.create().texOffs(32, 28).addBox(-1.6F, -0.5F, -6F, 3F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition p_tengu_hat = p_tengu_head.addOrReplaceChild("tengu_hat", CubeListBuilder.create().texOffs(42, 28).addBox(-2F, -7F, -2F, 4F, 3F, 4F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition p_tengu_body = root.addOrReplaceChild("tengu_body", CubeListBuilder.create().texOffs(0, 16).addBox(-4F, 4F, -3F, 8F, 16F, 8F),
                PartPose.offsetAndRotation(0F, 8F, -8F, 1.1971213339429108F, 0F, 0F));
        PartDefinition p_tengu_foot_left = p_tengu_body.addOrReplaceChild("tengu_foot_left", CubeListBuilder.create().texOffs(32, 32).addBox(1F, 16F, -5.5F, 2F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition p_tengu_wing_right = p_tengu_body.addOrReplaceChild("tengu_wing_right", CubeListBuilder.create().texOffs(34, 13).addBox(-16F, 4F, 0F, 14F, 14F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7853981633974483F, 0F));
        PartDefinition p_tengu_wing_right2 = p_tengu_wing_right.addOrReplaceChild("tengu_wing_right2", CubeListBuilder.create().texOffs(42, 0).addBox(-10F, 1F, 0F, 10F, 12F, 1F),
                PartPose.offsetAndRotation(-14F, 4F, 0F, 0F, 0.39269908169872414F, 0F));
        PartDefinition p_tengu_wing_left = p_tengu_body.addOrReplaceChild("tengu_wing_left", CubeListBuilder.create().texOffs(34, 13).mirror(true).addBox(2F, 4F, 0F, 14F, 14F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.7853981633974483F, 0F));
        PartDefinition p_tengu_wing_left2 = p_tengu_wing_left.addOrReplaceChild("tengu_wing_left2", CubeListBuilder.create().texOffs(42, 0).mirror(true).addBox(0F, 1F, 0F, 10F, 12F, 1F),
                PartPose.offsetAndRotation(14F, 4F, 0F, 0F, -0.39269908169872414F, 0F));
        PartDefinition p_tengu_tail = p_tengu_body.addOrReplaceChild("tengu_tail", CubeListBuilder.create().texOffs(24, 0).addBox(-3F, 19F, 1F, 6F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.05235987755982988F, 0F, 0F));
        PartDefinition p_tengu_foot_right = p_tengu_body.addOrReplaceChild("tengu_foot_right", CubeListBuilder.create().texOffs(32, 32).addBox(-3F, 16F, -5.5F, 2F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createHellRaven() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_raven_body = root.addOrReplaceChild("raven_body", CubeListBuilder.create().texOffs(0, 16).addBox(-4F, 4F, -3F, 8F, 16F, 8F),
                PartPose.offsetAndRotation(0F, 8F, -8F, 1.3089969389957472F, 0F, 0F));
        PartDefinition p_raven_foot_right = p_raven_body.addOrReplaceChild("raven_foot_right", CubeListBuilder.create().texOffs(32, 32).addBox(-3F, 16F, -5.5F, 2F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition p_raven_wing_left = p_raven_body.addOrReplaceChild("raven_wing_left", CubeListBuilder.create().texOffs(34, 13).mirror(true).addBox(2F, 4F, 0F, 14F, 14F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.6108652381980153F, 0F));
        PartDefinition p_raven_wing_left2 = p_raven_wing_left.addOrReplaceChild("raven_wing_left2", CubeListBuilder.create().texOffs(42, 0).mirror(true).addBox(0F, 1F, 0F, 10F, 12F, 1F),
                PartPose.offsetAndRotation(14F, 4F, 0F, 0F, -0.31154127148098787F, 0F));
        PartDefinition p_raven_foot_left = p_raven_body.addOrReplaceChild("raven_foot_left", CubeListBuilder.create().texOffs(32, 32).mirror(true).addBox(1F, 16F, -5.5F, 2F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition p_raven_tail = p_raven_body.addOrReplaceChild("raven_tail", CubeListBuilder.create().texOffs(24, 0).addBox(-3F, 19F, 1F, 6F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.05235987755982988F, 0F, 0F));
        PartDefinition p_raven_wing_right = p_raven_body.addOrReplaceChild("raven_wing_right", CubeListBuilder.create().texOffs(34, 13).addBox(-16F, 4F, 0F, 14F, 14F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.6108652381980153F, 0F));
        PartDefinition p_raven_wing_right2 = p_raven_wing_right.addOrReplaceChild("raven_wing_right2", CubeListBuilder.create().texOffs(42, 0).addBox(-10F, 1F, 0F, 10F, 12F, 1F),
                PartPose.offsetAndRotation(-14F, 4F, 0F, 0F, 0.31154127148098787F, 0F));
        PartDefinition p_raven_head = root.addOrReplaceChild("raven_head", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -4F, -4F, 8F, 8F, 8F),
                PartPose.offset(0F, 8F, -8F));
        PartDefinition p_raven_beak = p_raven_head.addOrReplaceChild("raven_beak", CubeListBuilder.create().texOffs(32, 28).addBox(-1.6F, -0.5F, -6F, 3F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createRumia() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_torso = root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 12).addBox(-2.5F, -4F, -1.5F, 5F, 5F, 3F),
                PartPose.offset(0F, 16F, 0F));
        PartDefinition p_head = p_torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -5.8F, -3F, 6F, 6F, 6F),
                PartPose.offset(-0.1F, -4.2F, 0F));
        PartDefinition p_hair_top = p_head.addOrReplaceChild("hair_top", CubeListBuilder.create().texOffs(42, 26).addBox(-3F, -6F, -3F, 6F, 0F, 6F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition p_hair_left = p_head.addOrReplaceChild("hair_left", CubeListBuilder.create().texOffs(24, 18).addBox(3.19F, -5.9F, -3F, 0F, 7F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.031415926535897934F));
        PartDefinition p_hair_right = p_head.addOrReplaceChild("hair_right", CubeListBuilder.create().texOffs(0, 18).addBox(-3.19F, -5.9F, -3F, 0F, 7F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.031415926535897934F));
        PartDefinition p_hair_back = p_head.addOrReplaceChild("hair_back", CubeListBuilder.create().texOffs(36, 23).addBox(-3F, -6F, 3.02F, 6F, 7F, 0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0017453292519943296F, 0F, 0F));
        PartDefinition p_hair_front = p_head.addOrReplaceChild("hair_front", CubeListBuilder.create().texOffs(12, 23).addBox(-3F, -5.9F, -3.26F, 6F, 4F, 0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.04363323129985824F, 0F, 0F));
        PartDefinition p_ribbon_base = p_head.addOrReplaceChild("ribbon_base", CubeListBuilder.create().texOffs(42, 26).addBox(0F, 0F, 0F, 0F, 0F, 0F),
                PartPose.offset(2.5F, -6F, 1.3F));
        PartDefinition p_ribbon_left = p_ribbon_base.addOrReplaceChild("ribbon_left", CubeListBuilder.create().texOffs(33, 0).addBox(-0.8F, -0.3F, 0F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.6373942428283291F, -0.22759093446006054F, -0.5394812717914472F));
        PartDefinition p_ribbon_left_small = p_ribbon_base.addOrReplaceChild("ribbon_left_small", CubeListBuilder.create().texOffs(51, 5).addBox(-0.3F, -1.7F, 0F, 3F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.059341194567807204F, -0.6462954220135002F, -0.8375835080320788F));
        PartDefinition p_arm_left = p_torso.addOrReplaceChild("arm_left", CubeListBuilder.create().texOffs(24, 13).addBox(0F, 0.5F, -1F, 1F, 5F, 2F),
                PartPose.offsetAndRotation(2.5F, -3F, 0F, 0F, 0F, -1.5707963267948966F));
        PartDefinition p_arm_left_thing = p_arm_left.addOrReplaceChild("arm_left_thing", CubeListBuilder.create().texOffs(18, 0).addBox(-1F, -0.5F, -1F, 2F, 2F, 2F),
                PartPose.offset(0.5F, 0F, 0F));
        PartDefinition p_arm_right = p_torso.addOrReplaceChild("arm_right", CubeListBuilder.create().texOffs(17, 13).addBox(-1F, 0.5F, -1F, 1F, 5F, 2F),
                PartPose.offsetAndRotation(-2.5F, -3F, 0F, 0F, 0F, 1.5707963267948966F));
        PartDefinition p_arm_right_thing = p_arm_right.addOrReplaceChild("arm_right_thing", CubeListBuilder.create().texOffs(18, 0).addBox(-1F, -0.5F, -1F, 2F, 2F, 2F),
                PartPose.offset(-0.5F, 0F, 0F));
        PartDefinition p_necc_left = p_torso.addOrReplaceChild("necc_left", CubeListBuilder.create().texOffs(0, 1).addBox(0.1F, 0F, 0F, 2F, 1F, 0F),
                PartPose.offsetAndRotation(0F, -4F, -1.5F, -0.22759093446006054F, 0F, -0.3141592653589793F));
        PartDefinition p_necc_right = p_torso.addOrReplaceChild("necc_right", CubeListBuilder.create().texOffs(0, 0).addBox(-2.1F, 0F, 0F, 2F, 1F, 0F),
                PartPose.offsetAndRotation(0F, -4F, -1.5F, -0.22759093446006054F, 0F, 0.3141592653589793F));
        PartDefinition p_skirt_base = p_torso.addOrReplaceChild("skirt_base", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, 0F, -1.5F, 0F, 0F, 0F),
                PartPose.offset(0F, 1F, 0F));
        PartDefinition p_skirt_left = p_skirt_base.addOrReplaceChild("skirt_left", CubeListBuilder.create().texOffs(31, 13).addBox(-0.5F, 0F, -2F, 1F, 5F, 4F),
                PartPose.offsetAndRotation(2.5F, 0F, 0F, 0F, 0F, -0.13962634015954636F));
        PartDefinition p_skirt_right = p_skirt_base.addOrReplaceChild("skirt_right", CubeListBuilder.create().texOffs(39, 7).addBox(-1F, 0F, -2F, 1F, 5F, 4F),
                PartPose.offsetAndRotation(-2F, 0F, 0F, 0F, 0F, 0.13962634015954636F));
        PartDefinition p_skirt_front = p_skirt_base.addOrReplaceChild("skirt_front", CubeListBuilder.create().texOffs(25, 5).addBox(-3F, -0.1F, 0F, 6F, 5F, 1F),
                PartPose.offsetAndRotation(0F, 0F, -2F, -0.13962634015954636F, 0F, 0F));
        PartDefinition p_skirt_back = p_skirt_base.addOrReplaceChild("skirt_back", CubeListBuilder.create().texOffs(50, 10).addBox(-3F, 0F, 0F, 6F, 5F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 1F, 0.13962634015954636F, 0F, 0F));
        PartDefinition p_leg_left = p_skirt_base.addOrReplaceChild("leg_left", CubeListBuilder.create().texOffs(56, 17).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(1.1F, 1F, 0F));
        PartDefinition p_leg_right = p_skirt_base.addOrReplaceChild("leg_right", CubeListBuilder.create().texOffs(48, 17).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-1.1F, 1F, 0F));
        PartDefinition p_necc_ribbon_base = p_torso.addOrReplaceChild("necc_ribbon_base", CubeListBuilder.create().texOffs(0, 4).addBox(-0.5F, -0.9F, -0.3F, 1F, 1F, 1F),
                PartPose.offset(0F, -3.1F, -1.5F));
        PartDefinition p_shape33 = p_necc_ribbon_base.addOrReplaceChild("shape33", CubeListBuilder.create().texOffs(2, 2).addBox(-0.4F, 0F, 0F, 1F, 2F, 0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.091106186954104F, 0F, -0.27314402793711257F));
        PartDefinition p_shape34 = p_necc_ribbon_base.addOrReplaceChild("shape34", CubeListBuilder.create().texOffs(0, 2).addBox(-0.6F, 0F, 0F, 1F, 2F, 0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.045553093477052F, 0F, 0.27314402793711257F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition createReimu() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_torso = root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 12).addBox(-2.5F, -4F, -1.5F, 5F, 6F, 3F),
                PartPose.offset(0F, 16F, 0F));
        PartDefinition p_head = p_torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -5.8F, -3F, 6F, 6F, 6F),
                PartPose.offset(-0.1F, -4.2F, 0F));
        PartDefinition p_hair_top = p_head.addOrReplaceChild("hair_top", CubeListBuilder.create().texOffs(42, 26).addBox(-3F, -6F, -3F, 6F, 0F, 6F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition p_hair_left = p_head.addOrReplaceChild("hair_left", CubeListBuilder.create().texOffs(24, 18).addBox(3.19F, -5.9F, -3F, 0F, 8F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.031415926535897934F));
        PartDefinition p_hair_left_ribbon = p_head.addOrReplaceChild("hair_left_ribbon", CubeListBuilder.create().texOffs(12, 27).addBox(-0.4F, -5.9F, -4.4F, 1F, 5F, 0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7853981633974483F, 0.03490658503988659F));
        PartDefinition p_hair_right = p_head.addOrReplaceChild("hair_right", CubeListBuilder.create().texOffs(0, 18).addBox(-3.19F, -5.9F, -3F, 0F, 8F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.031415926535897934F));
        PartDefinition p_hair_right_ribbon = p_head.addOrReplaceChild("hair_right_ribbon", CubeListBuilder.create().texOffs(22, 27).addBox(-0.4F, -5.9F, -4.4F, 1F, 5F, 0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.7853981633974483F, -0.03490658503988659F));
        PartDefinition p_hair_front = p_head.addOrReplaceChild("hair_front", CubeListBuilder.create().texOffs(12, 23).addBox(-3F, -5.9F, -3.26F, 6F, 4F, 0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.04363323129985824F, 0F, 0F));
        PartDefinition p_hair_back = p_head.addOrReplaceChild("hair_back", CubeListBuilder.create().texOffs(36, 23).addBox(-3F, -6F, 3.02F, 6F, 9F, 0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0017453292519943296F, 0F, 0F));
        PartDefinition p_ribbon_base = p_head.addOrReplaceChild("ribbon_base", CubeListBuilder.create().texOffs(42, 26).addBox(0F, 0F, 0F, 0F, 0F, 0F),
                PartPose.offset(0F, -6F, 3F));
        PartDefinition p_ribbon_left = p_ribbon_base.addOrReplaceChild("ribbon_left", CubeListBuilder.create().texOffs(33, 0).addBox(0F, -2.6F, -0.1F, 6F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.6373942428283291F, -0.22759093446006054F, -0.18203784098300857F));
        PartDefinition p_ribbon_left_small = p_ribbon_base.addOrReplaceChild("ribbon_left_small", CubeListBuilder.create().texOffs(51, 5).addBox(0F, -2.6F, 0F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.6373942428283291F, -0.091106186954104F, 0.5009094953223726F));
        PartDefinition p_ribbon_right = p_ribbon_base.addOrReplaceChild("ribbon_right", CubeListBuilder.create().texOffs(19, 0).addBox(-6F, -2.6F, 0F, 6F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.6829473363053812F, 0.045553093477052F, 0.18203784098300857F));
        PartDefinition p_ribbon_right_small = p_ribbon_base.addOrReplaceChild("ribbon_right_small", CubeListBuilder.create().texOffs(51, 1).addBox(-4F, -2.5F, 0.1F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.6829473363053812F, 0.045553093477052F, -0.4194026192542374F));
        PartDefinition p_arm_left = p_torso.addOrReplaceChild("arm_left", CubeListBuilder.create().texOffs(24, 13).addBox(0F, 0F, -1F, 1F, 6F, 2F),
                PartPose.offsetAndRotation(2F, -3.5F, 0F, 0F, 0F, -0.13962634015954636F));
        PartDefinition p_arm_right = p_torso.addOrReplaceChild("arm_right", CubeListBuilder.create().texOffs(17, 13).addBox(-1F, 0F, -1F, 1F, 6F, 2F),
                PartPose.offsetAndRotation(-2F, -3.5F, 0F, 0F, 0F, 0.13962634015954636F));
        PartDefinition p_yellow_stuff = p_torso.addOrReplaceChild("yellow_stuff", CubeListBuilder.create().texOffs(0, 21).addBox(-1F, 0F, 0F, 2F, 3F, 0F),
                PartPose.offsetAndRotation(0F, -3.7F, -1.5F, -0.091106186954104F, 0F, 0F));
        PartDefinition p_skirt_base = p_torso.addOrReplaceChild("skirt_base", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, 0F, -1.5F, 0F, 0F, 0F),
                PartPose.offset(0F, 2F, 0F));
        PartDefinition p_skirt_left = p_skirt_base.addOrReplaceChild("skirt_left", CubeListBuilder.create().texOffs(31, 13).addBox(-0.5F, 0F, -2F, 1F, 6F, 4F),
                PartPose.offsetAndRotation(2.5F, 0F, 0F, 0F, 0F, -0.13962634015954636F));
        PartDefinition p_skirt_right = p_skirt_base.addOrReplaceChild("skirt_right", CubeListBuilder.create().texOffs(39, 7).addBox(-1F, 0F, -2F, 1F, 6F, 4F),
                PartPose.offsetAndRotation(-2F, 0F, 0F, 0F, 0F, 0.13962634015954636F));
        PartDefinition p_skirt_front = p_skirt_base.addOrReplaceChild("skirt_front", CubeListBuilder.create().texOffs(25, 5).addBox(-3F, -0.1F, 0F, 6F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 0F, -2F, -0.13962634015954636F, 0F, 0F));
        PartDefinition p_skirt_back = p_skirt_base.addOrReplaceChild("skirt_back", CubeListBuilder.create().texOffs(50, 10).addBox(-3F, 0F, 0F, 6F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 1F, 0.13962634015954636F, 0F, 0F));
        PartDefinition p_leg_left = p_skirt_base.addOrReplaceChild("leg_left", CubeListBuilder.create().texOffs(56, 17).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(1.1F, 1F, 0F));
        PartDefinition p_leg_right = p_skirt_base.addOrReplaceChild("leg_right", CubeListBuilder.create().texOffs(48, 17).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-1.1F, 1F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }
}
