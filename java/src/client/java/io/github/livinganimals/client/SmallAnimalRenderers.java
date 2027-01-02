package io.github.livinganimals.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.livinganimals.LivingAnimals;
import io.github.livinganimals.beast.BrownBear;
import io.github.livinganimals.beast.Ringtail;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.polarbear.PolarBearModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.PolarBearRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** Draws the ringtail and the brown bear. */
final class SmallAnimalRenderers {
	private static final ModelLayerLocation RINGTAIL = new ModelLayerLocation(LivingAnimals.id("ringtail"), "main");
	private static final float YOUNG = 0.55F;

	private SmallAnimalRenderers() {
	}

	static void register() {
		ModelLayerRegistry.registerModelLayer(RINGTAIL, SmallAnimalRenderers::ringtail);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Ringtail.TYPE, RingtailRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, BrownBear.TYPE, BrownBearRenderer::new);
	}

	/** The skin has a patch for each: the coat, the darker rings, the eyes and the nose. */
	private static CubeListBuilder coat(CubeListBuilder b) {
		return b.texOffs(0, 0);
	}

	private static CubeListBuilder dark(CubeListBuilder b) {
		return b.texOffs(64, 0);
	}

	private static CubeListBuilder light(CubeListBuilder b) {
		return b.texOffs(96, 16);
	}

	private static LayerDefinition ringtail() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		for (int i = 0; i < 4; i++)
			root.addOrReplaceChild("leg" + i, dark(CubeListBuilder.create()).addBox(-1, 0, -1, 2, 4, 2), PartPose.offset(i % 2 == 0 ? -1.6F : 1.6F, 20, i < 2 ? -3 : 3));
		root.addOrReplaceChild("body", coat(CubeListBuilder.create()).addBox(-3, 0, -5, 6, 5, 10), PartPose.offset(0, 15.5F, 0));
		CubeListBuilder head = coat(CubeListBuilder.create()).addBox(-3, -2, -4, 6, 4, 4).addBox(-3, -4, -2, 2, 2, 1).addBox(1, -4, -2, 2, 2, 1);
		dark(head).addBox(-3.1F, -1, -4.1F, 6.2F, 2, 2);
		light(head).addBox(-1, 0, -6, 2, 2, 2).addBox(-2, -0.7F, -4.4F, 1, 1, 1).addBox(1, -0.7F, -4.4F, 1, 1, 1);
		head.texOffs(96, 0).addBox(-0.5F, 0, -6.3F, 1, 1, 1);
		root.addOrReplaceChild("head", head, PartPose.offset(0, 16, -5));
		CubeListBuilder tail = coat(CubeListBuilder.create()).addBox(-1.5F, -1.5F, 0, 3, 3, 2).addBox(-1.5F, -1.5F, 4, 3, 3, 2).addBox(-1, -1, 8, 2, 2, 1);
		dark(tail).addBox(-1.6F, -1.6F, 2, 3.2F, 3, 2).addBox(-1.6F, -1.6F, 6, 3.2F, 3, 2);
		root.addOrReplaceChild("tail", tail, PartPose.offset(0, 17, 5));
		return LayerDefinition.create(mesh, 128, 64);
	}

	private static class RingtailModel extends EntityModel<LivingEntityRenderState> {
		private final ModelPart head, tail;
		private final ModelPart[] legs = new ModelPart[4];

		RingtailModel(ModelPart root) {
			super(root);
			head = root.getChild("head");
			tail = root.getChild("tail");
			for (int i = 0; i < 4; i++) legs[i] = root.getChild("leg" + i);
		}

		@Override
		public void setupAnim(LivingEntityRenderState s) {
			super.setupAnim(s);
			head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.8F;
			head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.7F;
			for (int i = 0; i < 4; i++) legs[i].xRot = Mth.cos(s.walkAnimationPos * 0.6662F + (i == 0 || i == 3 ? 0 : Mth.PI)) * s.walkAnimationSpeed * 1.1F;
			tail.yRot = Mth.sin(s.ageInTicks * 0.12F) * 0.25F;
			tail.xRot = 0.35F;
		}
	}

	private static class RingtailRenderer extends MobRenderer<Ringtail, LivingEntityRenderState, RingtailModel> {
		private static final Identifier SKIN = LivingAnimals.id("textures/entity/ringtail.png");

		RingtailRenderer(EntityRendererProvider.Context context) {
			super(context, new RingtailModel(context.bakeLayer(RINGTAIL)), 0.3F);
		}

		@Override
		public LivingEntityRenderState createRenderState() {
			return new LivingEntityRenderState();
		}

		@Override
		protected void scale(LivingEntityRenderState s, PoseStack pose) {
			if (s.isBaby) pose.scale(YOUNG, YOUNG, YOUNG);
		}

		@Override
		public Identifier getTextureLocation(LivingEntityRenderState s) {
			return SKIN;
		}
	}

	private static class BrownBearRenderer extends MobRenderer<BrownBear, PolarBearRenderState, PolarBearModel> {
		private static final Identifier SKIN = LivingAnimals.id("textures/entity/brown_bear.png");

		BrownBearRenderer(EntityRendererProvider.Context context) {
			super(context, new PolarBearModel(context.bakeLayer(ModelLayers.POLAR_BEAR)), 0.9F);
		}

		@Override
		public PolarBearRenderState createRenderState() {
			return new PolarBearRenderState();
		}

		@Override
		public void extractRenderState(BrownBear b, PolarBearRenderState s, float partial) {
			super.extractRenderState(b, s, partial);
			s.standScale = b.getStandingAnimationScale(partial);
		}

		@Override
		protected void scale(PolarBearRenderState s, PoseStack pose) {
			if (s.isBaby) pose.scale(YOUNG, YOUNG, YOUNG);
		}

		@Override
		public Identifier getTextureLocation(PolarBearRenderState s) {
			return SKIN;
		}
	}
}
