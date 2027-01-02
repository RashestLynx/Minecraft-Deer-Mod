package io.github.livinganimals.client;

import io.github.livinganimals.LivingAnimals;
import io.github.livinganimals.beast.ScoutOwl;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** Draws the owl. */
public class OwlRenderer extends MobRenderer<ScoutOwl, OwlRenderer.State, OwlRenderer.Shape> {
	private static final ModelLayerLocation LAYER = new ModelLayerLocation(LivingAnimals.id("scout_owl"), "main");

	public static void register() {
		ModelLayerRegistry.registerModelLayer(LAYER, OwlShape::scoutOwl);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ScoutOwl.TYPE, OwlRenderer::new);
	}

	static class State extends LivingEntityRenderState {
		float flap;
		boolean flies, sits;
	}

	static class Shape extends EntityModel<State> {
		private final ModelPart head, right, left, rightLeg, leftLeg, body;

		Shape(ModelPart root) {
			super(root);
			body = root.getChild("body");
			head = root.getChild("head");
			right = root.getChild("right_wing");
			left = root.getChild("left_wing");
			rightLeg = root.getChild("right_leg");
			leftLeg = root.getChild("left_leg");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			head.xRot += s.xRot * Mth.DEG_TO_RAD;
			head.yRot += s.yRot * Mth.DEG_TO_RAD;
			if (s.flies) {
				body.xRot += 0.6F;
				right.zRot += 1.1F + s.flap;
				left.zRot -= 1.1F + s.flap;
				rightLeg.xRot += 0.9F;
				leftLeg.xRot += 0.9F;
			} else if (s.sits) root.y += 1.9F;
			else {
				rightLeg.xRot += Mth.cos(s.walkAnimationPos * 0.6662F) * 1.4F * s.walkAnimationSpeed;
				leftLeg.xRot += Mth.cos(s.walkAnimationPos * 0.6662F + Mth.PI) * 1.4F * s.walkAnimationSpeed;
			}
		}
	}

	private static final Identifier SKIN = LivingAnimals.id("textures/entity/scout_owl.png");

	OwlRenderer(EntityRendererProvider.Context c) {
		super(c, new Shape(c.bakeLayer(LAYER)), 0.3F);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(ScoutOwl o, State s, float partial) {
		super.extractRenderState(o, s, partial);
		s.flap = (Mth.sin(Mth.lerp(partial, o.oFlap, o.flap)) + 1) * Mth.lerp(partial, o.oFlapSpeed, o.flapSpeed) * 0.6F;
		s.flies = o.isFlying();
		s.sits = o.isInSittingPose();
	}

	@Override
	public Identifier getTextureLocation(State s) {
		return SKIN;
	}
}
