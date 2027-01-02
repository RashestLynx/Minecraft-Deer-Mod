package io.github.livinganimals.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.livinganimals.LivingAnimals;
import io.github.livinganimals.beast.Beasts;
import io.github.livinganimals.beast.WildAnimal;
import io.github.livinganimals.beast.WildAnimal.Kind;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;

/** Draws the animals that graze, and the terror bird. */
final class WildRenderer<T extends Mob> extends MobRenderer<T, WildRenderer.State, WildRenderer.Shape> {
	private static final float YOUNG = 0.5F;

	static class State extends LivingEntityRenderState {
		float up;
	}

	static class Shape extends EntityModel<State> {
		private final ModelPart body, head;
		private final @Nullable ModelPart tail, antlers;
		/** Right and left in front, then right and left behind. A bird has only the last two. */
		private final @Nullable ModelPart[] legs;

		Shape(ModelPart root) {
			super(root);
			body = root.getChild("body");
			head = root.hasChild("head") ? root.getChild("head") : body.hasChild("neck") ? body.getChild("neck").getChild("head") : body.getChild("head");
			tail = body.hasChild("tail") ? body.getChild("tail") : null;
			antlers = head.hasChild("antlers") ? head.getChild("antlers") : null;
			ModelPart arms = root.hasChild("right_front_leg") ? root : body;
			legs = root.hasChild("right_leg") ? new ModelPart[]{null, null, root.getChild("right_leg"), root.getChild("left_leg")}
				: new ModelPart[]{arms.getChild("right_front_leg"), arms.getChild("left_front_leg"), root.getChild("right_hind_leg"), root.getChild("left_hind_leg")};
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.8F;
			head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.7F;
			for (int i = 0; i < 4; i++) if (legs[i] != null) legs[i].xRot += Mth.cos(s.walkAnimationPos * 0.6662F + (i == 0 || i == 3 ? Mth.PI : 0)) * s.walkAnimationSpeed * 0.9F;
			if (tail != null) tail.yRot += Mth.sin(s.ageInTicks * 0.1F) * 0.12F;
			if (antlers != null) antlers.visible = !s.isBaby;
			if (s.up <= 0) return;
			body.xRot -= 0.8F * s.up;
			head.xRot += 0.6F * s.up;
			legs[0].xRot -= (0.2F + Mth.sin(s.ageInTicks * 0.25F) * 0.15F) * s.up;
			legs[1].xRot -= (0.2F - Mth.sin(s.ageInTicks * 0.25F) * 0.15F) * s.up;
		}
	}

	private final Identifier skin;

	private WildRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, String name, float shadow) {
		super(context, new Shape(context.bakeLayer(layer)), shadow);
		skin = LivingAnimals.id("textures/entity/" + name + ".png");
	}

	static void register() {
		one(WildAnimal.TYPES.get(Kind.WOOLLY_RHINO), "woolly_rhino", WildShapes::woollyRhino, 1);
		one(WildAnimal.TYPES.get(Kind.GROUND_SLOTH), "ground_sloth", WildShapes::groundSloth, 1.1F);
		one(WildAnimal.TYPES.get(Kind.GIANT_BEAVER), "giant_beaver", WildShapes::giantBeaver, 0.6F);
		one(WildAnimal.TYPES.get(Kind.MOOSE), "moose", WildShapes::moose, 0.8F);
		one(WildAnimal.TYPES.get(Kind.WILD_BOAR), "wild_boar", WildShapes::wildBoar, 0.5F);
		one(Beasts.TERROR_BIRD, "terror_bird", WildShapes::terrorBird, 0.6F);
	}

	private static <T extends Mob> void one(EntityType<T> type, String name, Supplier<LayerDefinition> shape, float shadow) {
		ModelLayerLocation layer = new ModelLayerLocation(LivingAnimals.id(name), "main");
		ModelLayerRegistry.registerModelLayer(layer, shape::get);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, context -> new WildRenderer<>(context, layer, name, shadow));
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(T mob, State s, float partial) {
		super.extractRenderState(mob, s, partial);
		s.up = mob instanceof WildAnimal a ? a.up(partial) : 0;
	}

	@Override
	protected void scale(State s, PoseStack pose) {
		if (s.isBaby) pose.scale(YOUNG, YOUNG, YOUNG);
	}

	@Override
	public Identifier getTextureLocation(State s) {
		return skin;
	}
}
