package com.github.theredbrain.animaltweaks;

import com.github.theredbrain.animaltweaks.registry.AnimalTweaksModelLayers;
import net.fabricmc.api.ClientModInitializer;


public class AnimalTweaksClient implements ClientModInitializer {


	@Override
	public void onInitializeClient() {
		AnimalTweaksModelLayers.bootstrap();
	}
}
