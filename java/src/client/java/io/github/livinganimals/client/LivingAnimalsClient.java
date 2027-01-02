package io.github.livinganimals.client;

import io.github.livinganimals.LivingAnimals;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class LivingAnimalsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(DeerRenderer.DEER_LAYER, DeerGeometry::deer);
		ModelLayerRegistry.registerModelLayer(DeerRenderer.REINDEER_LAYER, DeerGeometry::reindeer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, LivingAnimals.DEER, DeerRenderer::deer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, LivingAnimals.REINDEER, DeerRenderer::reindeer);
		BeastRenderer.register();
	}
}
