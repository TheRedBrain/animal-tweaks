package com.github.theredbrain.animaltweaks.registry;

import com.github.theredbrain.animaltweaks.model.animal.cow.CowUdderModel;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

public class AnimalTweaksModelLayers {

	public static final ModelLayerLocation COW_UDDER = registerModelLayer(Identifier.withDefaultNamespace("cow"), "udder");
	public static final ModelLayerLocation MOOSHROOM_UDDER = registerModelLayer(Identifier.withDefaultNamespace("mooshroom"), "udder");

	private static ModelLayerLocation registerModelLayer(Identifier model, String layer) {
		ModelLayerLocation modelLayerLocation = new ModelLayerLocation(model, layer);
		ModelLayerRegistry.registerModelLayer(modelLayerLocation, CowUdderModel::createUdderLayer);
		return modelLayerLocation;
	}

	public static void bootstrap() {
	}
}
