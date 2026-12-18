package com.github.theredbrain.animaltweaks;

import com.github.theredbrain.animaltweaks.entity.animal.sheep.CustomSheepColors;
import com.github.theredbrain.animaltweaks.registry.AnimalTweaksConfigs;
import com.github.theredbrain.animaltweaks.registry.AnimalTweaksDataAttachments;
import com.github.theredbrain.animaltweaks.registry.AnimalTweaksItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AnimalTweaks implements ModInitializer {
	public static final String MOD_ID = "animaltweaks";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Tweaking animals!");
		CustomSheepColors.init();

		AnimalTweaksConfigs.bootstrap();
		AnimalTweaksDataAttachments.bootstrap();
		AnimalTweaksItems.bootstrap();
	}

	public static Identifier identifier(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}