package io.github.livinganimals.client;

import io.github.livinganimals.LivingAnimals;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class LivingAnimalsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(DeerRenderer.DEER_LAYER, DeerGeometry::deer);
		EntityModelLayerRegistry.registerModelLayer(DeerRenderer.REINDEER_LAYER, DeerGeometry::reindeer);
		EntityRendererRegistry.register(LivingAnimals.DEER, DeerRenderer::deer);
		EntityRendererRegistry.register(LivingAnimals.REINDEER, DeerRenderer::reindeer);
		BeastRenderer.register();
	}
}
