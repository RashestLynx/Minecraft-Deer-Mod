package io.github.livinganimals.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Written by tools/gen_wild.py. Change the shapes there, not here. */
final class WildShapes {
	private WildShapes() {
	}

	static LayerDefinition woollyRhino() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, 0.0F, -11.0F, 14.0F, 13.0F, 23.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
		body.addOrReplaceChild("hump", CubeListBuilder.create().texOffs(0, 63).addBox(-6.0F, -4.0F, -5.0F, 12.0F, 5.0F, 11.0F), PartPose.offset(0.0F, 0.0F, -6.0F));
		body.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 36).addBox(-8.0F, 0.0F, -11.0F, 16.0F, 5.0F, 22.0F), PartPose.offset(0.0F, 12.0F, 0.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(78, 63).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 3.0F, 12.0F, 0.3F, 0.0F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(76, 36).addBox(-4.0F, -4.0F, -12.0F, 8.0F, 9.0F, 13.0F).texOffs(86, 63).addBox(-3.0F, -1.0F, -15.0F, 6.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 5.0F, -10.0F, 0.3F, 0.0F, 0.0F));
		PartDefinition horn = head.addOrReplaceChild("horn", CubeListBuilder.create().texOffs(66, 63).addBox(-1.0F, -8.0F, -2.0F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -13.0F, 0.2F, 0.0F, 0.0F));
		horn.addOrReplaceChild("horn_tip", CubeListBuilder.create().texOffs(104, 63).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(0.5F, -8.0F, -0.5F, -0.35F, 0.0F, 0.0F));
		head.addOrReplaceChild("horn_back", CubeListBuilder.create().texOffs(112, 63).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -7.0F, 0.15F, 0.0F, 0.0F));
		head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(120, 63).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-3.4F, -4.0F, -1.0F, 0.0F, 0.0F, -0.25F));
		head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(120, 63).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(3.4F, -4.0F, -1.0F, 0.0F, 0.0F, 0.25F));
		root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(46, 63).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F), PartPose.offset(-4.2F, 13.0F, -7.0F));
		root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(46, 63).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F), PartPose.offset(4.2F, 13.0F, -7.0F));
		root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(46, 63).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F), PartPose.offset(-4.2F, 13.0F, 8.0F));
		root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(46, 63).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F), PartPose.offset(4.2F, 13.0F, 8.0F));
		return LayerDefinition.create(mesh, 128, 128);
	}

	static LayerDefinition groundSloth() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -10.0F, -20.0F, 16.0F, 16.0F, 24.0F), PartPose.offset(0.0F, 8.0F, 9.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(80, 0).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 15.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 2.0F, 0.95F, 0.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(28, 40).addBox(-4.0F, -5.0F, -8.0F, 8.0F, 9.0F, 9.0F).texOffs(62, 40).addBox(-2.5F, -1.0F, -13.0F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -19.0F, 0.1F, 0.0F, 0.0F));
		head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(90, 40).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F), PartPose.offset(-4.0F, -3.0F, -2.0F));
		head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(90, 40).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F), PartPose.offset(4.0F, -3.0F, -2.0F));
		body.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(104, 0).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 16.0F, 5.0F).texOffs(82, 40).addBox(-2.5F, 13.0F, -5.5F, 1.0F, 2.0F, 3.0F).texOffs(82, 40).addBox(-0.5F, 13.0F, -5.5F, 1.0F, 2.0F, 3.0F).texOffs(82, 40).addBox(1.5F, 13.0F, -5.5F, 1.0F, 2.0F, 3.0F), PartPose.offset(-7.0F, 1.0F, -15.0F));
		body.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(104, 0).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 16.0F, 5.0F).texOffs(82, 40).addBox(-2.5F, 13.0F, -5.5F, 1.0F, 2.0F, 3.0F).texOffs(82, 40).addBox(-0.5F, 13.0F, -5.5F, 1.0F, 2.0F, 3.0F).texOffs(82, 40).addBox(1.5F, 13.0F, -5.5F, 1.0F, 2.0F, 3.0F), PartPose.offset(7.0F, 1.0F, -15.0F));
		root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(0, 40).addBox(-3.5F, -2.0F, -3.5F, 7.0F, 14.0F, 7.0F).texOffs(96, 40).addBox(-2.5F, 10.0F, -5.5F, 1.0F, 2.0F, 2.0F).texOffs(96, 40).addBox(1.5F, 10.0F, -5.5F, 1.0F, 2.0F, 2.0F), PartPose.offset(-5.0F, 12.0F, 8.0F));
		root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(0, 40).addBox(-3.5F, -2.0F, -3.5F, 7.0F, 14.0F, 7.0F).texOffs(96, 40).addBox(-2.5F, 10.0F, -5.5F, 1.0F, 2.0F, 2.0F).texOffs(96, 40).addBox(1.5F, 10.0F, -5.5F, 1.0F, 2.0F, 2.0F), PartPose.offset(5.0F, 12.0F, 8.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	static LayerDefinition giantBeaver() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, 0.0F, -8.0F, 12.0F, 10.0F, 18.0F), PartPose.offset(0.0F, 9.0F, 0.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(60, 0).addBox(-4.0F, -1.0F, 0.0F, 8.0F, 2.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 7.0F, 9.0F, -0.12F, 0.0F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 28).addBox(-4.0F, -5.0F, -7.0F, 8.0F, 8.0F, 8.0F).texOffs(62, 28).addBox(-3.0F, -1.0F, -9.0F, 6.0F, 4.0F, 2.0F).texOffs(78, 28).addBox(-1.0F, 3.0F, -8.5F, 2.0F, 3.0F, 1.0F), PartPose.offset(0.0F, 13.0F, -7.0F));
		head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(84, 28).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 2.0F, 1.0F), PartPose.offset(-3.4F, -4.5F, -2.0F));
		head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(84, 28).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 2.0F, 1.0F), PartPose.offset(3.4F, -4.5F, -2.0F));
		root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(50, 28).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offset(-4.0F, 18.0F, -5.0F));
		root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(50, 28).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offset(4.0F, 18.0F, -5.0F));
		root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(32, 28).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 6.0F, 5.0F), PartPose.offset(-4.5F, 18.0F, 6.0F));
		root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(32, 28).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 6.0F, 5.0F), PartPose.offset(4.5F, 18.0F, 6.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	static LayerDefinition moose() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, 0.0F, -10.0F, 12.0F, 13.0F, 22.0F), PartPose.offset(0.0F, -4.0F, 0.0F));
		body.addOrReplaceChild("hump", CubeListBuilder.create().texOffs(30, 35).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 4.0F, 10.0F), PartPose.offset(0.0F, 0.0F, -5.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(48, 51).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 12.0F, 0.3F, 0.0F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(84, 0).addBox(-3.0F, -5.0F, -6.0F, 6.0F, 10.0F, 8.0F).texOffs(0, 35).addBox(-3.0F, -7.0F, -13.0F, 6.0F, 7.0F, 9.0F).texOffs(66, 35).addBox(-3.5F, -5.0F, -19.0F, 7.0F, 6.0F, 6.0F).texOffs(38, 51).addBox(-1.0F, 0.0F, -9.0F, 2.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -9.0F, 0.1F, 0.0F, 0.0F));
		head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(54, 51).addBox(-1.0F, -4.0F, -0.5F, 2.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-3.0F, -6.0F, -5.0F, 0.0F, 0.0F, -1.1F));
		head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(54, 51).addBox(-1.0F, -4.0F, -0.5F, 2.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(3.0F, -6.0F, -5.0F, 0.0F, 0.0F, 1.1F));
		PartDefinition antlers = head.addOrReplaceChild("antlers", CubeListBuilder.create(), PartPose.offset(0.0F, -7.0F, -7.0F));
		antlers.addOrReplaceChild("antler_right", CubeListBuilder.create().texOffs(64, 51).addBox(-5.0F, -1.0F, -1.0F, 5.0F, 2.0F, 2.0F).texOffs(0, 51).addBox(-14.0F, -1.0F, -5.0F, 9.0F, 1.0F, 10.0F).texOffs(60, 51).addBox(-7.0F, -5.0F, -5.0F, 1.0F, 4.0F, 1.0F).texOffs(60, 51).addBox(-10.0F, -4.0F, -5.0F, 1.0F, 4.0F, 1.0F).texOffs(60, 51).addBox(-14.0F, -5.0F, -4.0F, 1.0F, 4.0F, 1.0F).texOffs(60, 51).addBox(-14.0F, -4.0F, -1.0F, 1.0F, 4.0F, 1.0F).texOffs(60, 51).addBox(-14.0F, -5.0F, 2.0F, 1.0F, 4.0F, 1.0F).texOffs(60, 51).addBox(-11.0F, -4.0F, 4.0F, 1.0F, 4.0F, 1.0F).texOffs(60, 51).addBox(-8.0F, -5.0F, 4.0F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.45F));
		antlers.addOrReplaceChild("antler_left", CubeListBuilder.create().texOffs(64, 51).addBox(0.0F, -1.0F, -1.0F, 5.0F, 2.0F, 2.0F).texOffs(0, 51).addBox(5.0F, -1.0F, -5.0F, 9.0F, 1.0F, 10.0F).texOffs(60, 51).addBox(6.0F, -5.0F, -5.0F, 1.0F, 4.0F, 1.0F).texOffs(60, 51).addBox(9.0F, -4.0F, -5.0F, 1.0F, 4.0F, 1.0F).texOffs(60, 51).addBox(13.0F, -5.0F, -4.0F, 1.0F, 4.0F, 1.0F).texOffs(60, 51).addBox(13.0F, -4.0F, -1.0F, 1.0F, 4.0F, 1.0F).texOffs(60, 51).addBox(13.0F, -5.0F, 2.0F, 1.0F, 4.0F, 1.0F).texOffs(60, 51).addBox(10.0F, -4.0F, 4.0F, 1.0F, 4.0F, 1.0F).texOffs(60, 51).addBox(7.0F, -5.0F, 4.0F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.45F));
		root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(68, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offset(-3.9F, 8.0F, -7.0F));
		root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(68, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offset(3.9F, 8.0F, -7.0F));
		root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(68, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offset(-3.9F, 8.0F, 9.0F));
		root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(68, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offset(3.9F, 8.0F, 9.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	static LayerDefinition wildBoar() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, 0.0F, -7.0F, 9.0F, 9.0F, 15.0F), PartPose.offset(0.0F, 9.0F, 0.0F));
		body.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(48, 0).addBox(-1.5F, -2.0F, 0.0F, 3.0F, 3.0F, 12.0F), PartPose.offset(0.0F, 0.0F, -7.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(16, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 1.0F, 8.0F, 0.35F, 0.0F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(78, 0).addBox(-3.5F, -4.0F, -6.0F, 7.0F, 8.0F, 7.0F).texOffs(0, 24).addBox(-2.0F, 0.0F, -10.0F, 4.0F, 4.0F, 4.0F).texOffs(20, 24).addBox(-3.0F, 0.0F, -9.0F, 1.0F, 3.0F, 1.0F).texOffs(20, 24).addBox(2.0F, 0.0F, -9.0F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 12.0F, -6.0F, 0.12F, 0.0F, 0.0F));
		head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(24, 24).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-2.6F, -3.5F, -1.0F, 0.0F, 0.0F, -0.35F));
		head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(24, 24).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(2.6F, -3.5F, -1.0F, 0.0F, 0.0F, 0.35F));
		root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(106, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offset(-2.8F, 17.0F, -4.5F));
		root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(106, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offset(2.8F, 17.0F, -4.5F));
		root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(106, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offset(-2.8F, 17.0F, 5.5F));
		root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(106, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offset(2.8F, 17.0F, 5.5F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	static LayerDefinition terrorBird() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, 0.0F, -7.0F, 10.0F, 10.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 1.0F, -0.12F, 0.0F, 0.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(40, 24).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 2.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 1.0F, 6.0F, 0.3F, 0.0F, 0.0F));
		body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(64, 0).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 7.0F, 10.0F), PartPose.offsetAndRotation(-5.0F, 1.0F, -4.0F, 0.15F, 0.0F, 0.08F));
		body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(64, 0).addBox(0.0F, 0.0F, 0.0F, 1.0F, 7.0F, 10.0F), PartPose.offsetAndRotation(5.0F, 1.0F, -4.0F, 0.15F, 0.0F, -0.08F));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(48, 0).addBox(-2.0F, -15.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 4.0F, -6.0F, 0.22F, 0.0F, 0.0F));
		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(86, 0).addBox(-3.0F, -6.0F, -5.0F, 6.0F, 7.0F, 8.0F).texOffs(0, 24).addBox(-2.0F, -5.0F, -12.0F, 4.0F, 5.0F, 7.0F).texOffs(112, 24).addBox(-1.5F, 0.0F, -12.0F, 3.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, -0.1F, 0.0F, 0.0F));
		head.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(74, 24).addBox(-1.0F, -5.0F, 0.0F, 2.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 1.0F, -0.5F, 0.0F, 0.0F));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(22, 24).addBox(-2.0F, -1.0F, -2.5F, 4.0F, 7.0F, 5.0F).texOffs(88, 24).addBox(-1.0F, 6.0F, -0.5F, 2.0F, 8.0F, 2.0F).texOffs(96, 24).addBox(-1.5F, 13.0F, -4.0F, 3.0F, 1.0F, 5.0F).texOffs(122, 24).addBox(-1.5F, 13.0F, -5.0F, 1.0F, 1.0F, 1.0F).texOffs(122, 24).addBox(0.5F, 13.0F, -5.0F, 1.0F, 1.0F, 1.0F), PartPose.offset(-3.0F, 10.0F, 1.0F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(22, 24).addBox(-2.0F, -1.0F, -2.5F, 4.0F, 7.0F, 5.0F).texOffs(88, 24).addBox(-1.0F, 6.0F, -0.5F, 2.0F, 8.0F, 2.0F).texOffs(96, 24).addBox(-1.5F, 13.0F, -4.0F, 3.0F, 1.0F, 5.0F).texOffs(122, 24).addBox(-1.5F, 13.0F, -5.0F, 1.0F, 1.0F, 1.0F).texOffs(122, 24).addBox(0.5F, 13.0F, -5.0F, 1.0F, 1.0F, 1.0F), PartPose.offset(3.0F, 10.0F, 1.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}
}
