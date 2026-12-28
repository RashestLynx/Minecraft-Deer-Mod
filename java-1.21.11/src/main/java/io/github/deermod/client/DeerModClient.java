package io.github.deermod.client;

import io.github.deermod.DeerMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class DeerModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(DeerRenderer.DEER_LAYER, DeerGeometry::deer);
		EntityModelLayerRegistry.registerModelLayer(DeerRenderer.REINDEER_LAYER, DeerGeometry::reindeer);
		EntityRendererRegistry.register(DeerMod.DEER, DeerRenderer::deer);
		EntityRendererRegistry.register(DeerMod.REINDEER, DeerRenderer::reindeer);
	}
}
