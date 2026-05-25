package com.github.theredbrain.animaltweaks;

import com.github.theredbrain.animaltweaks.config.ServerConfig;
import com.github.theredbrain.animaltweaks.entity.passive.CustomSheepColors;
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AnimalTweaks implements ModInitializer {
	public static final String MOD_ID = "animaltweaks";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static ServerConfig SERVER_CONFIG;

	@Override
	public void onInitialize() {
		LOGGER.info("Tweaking animals!");
		SERVER_CONFIG = ConfigApiJava.registerAndLoadConfig(ServerConfig::new, RegisterType.BOTH);
		CustomSheepColors.init();
	}

	public static Identifier identifier(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}