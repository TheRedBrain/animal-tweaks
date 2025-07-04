package com.github.theredbrain.customsheepbreeding.entity.passive;

import com.github.theredbrain.customsheepbreeding.CustomSheepBreeding;
import com.github.theredbrain.customsheepbreeding.config.ServerConfig;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.Pool;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.biome.Biome;
import org.apache.commons.lang3.tuple.MutablePair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CustomSheepColors {
	private static List<MutablePair<TagKey<Biome>, CustomSheepColors.SpawnConfig>> VARIANTS_LIST = new ArrayList<>();
	private static CustomSheepColors.SpawnConfig DEFAULT;

	public static DyeColor select(RegistryEntry<Biome> biome, Random random) {
		if (!VARIANTS_LIST.isEmpty()) {
			for (MutablePair<TagKey<Biome>, CustomSheepColors.SpawnConfig> pair : VARIANTS_LIST) {
				if (biome.isIn(pair.left)) {
					return pair.getRight().colors.get(random);
				}
			}
		}
		if (DEFAULT != null) {
			return DEFAULT.colors.get(random);
		}
		return DyeColor.WHITE;
	}

	public static void init() {
		ServerConfig serverConfig = CustomSheepBreeding.SERVER_CONFIG;
		ServerConfig.SheepColorConfig default_config = serverConfig.initial_color_default.get();
		DEFAULT = new CustomSheepColors.SpawnConfig(
				createCombinedSelector(
						poolBuilder()
								.add(createSingleSelector(default_config.bonus_color_1), default_config.bonus_weight_1)
								.add(createSingleSelector(default_config.bonus_color_2), default_config.bonus_weight_2)
								.add(createSingleSelector(default_config.bonus_color_3), default_config.bonus_weight_3)
								.add(createSingleSelector(default_config.bonus_color_4), default_config.bonus_weight_4)
								.add(createCombinedSelector(poolBuilder()
										.add(createSingleSelector(default_config.main_color), default_config.main_weight)
										.add(createSingleSelector(default_config.rare_color), default_config.rare_weight)
										.build()
								), default_config.default_weight)
								.build()
				)
		);

		VARIANTS_LIST.clear();
		for (Map.Entry<String, ? extends ServerConfig.SheepColorConfig> entry : serverConfig.initial_color_variants.get().entrySet()) {
			ServerConfig.SheepColorConfig config = entry.getValue();
			VARIANTS_LIST.add(new MutablePair<>(
					TagKey.of(RegistryKeys.BIOME, Identifier.of(entry.getKey())),
					new CustomSheepColors.SpawnConfig(
							createCombinedSelector(
									poolBuilder()
											.add(createSingleSelector(config.bonus_color_1), config.bonus_weight_1)
											.add(createSingleSelector(config.bonus_color_2), config.bonus_weight_2)
											.add(createSingleSelector(config.bonus_color_3), config.bonus_weight_3)
											.add(createSingleSelector(config.bonus_color_4), config.bonus_weight_4)
											.add(createCombinedSelector(poolBuilder()
													.add(createSingleSelector(config.main_color), config.main_weight)
													.add(createSingleSelector(config.rare_color), config.rare_weight)
													.build()
											), config.default_weight)
											.build()
							)
					)));
		}
	}

	private static CustomSheepColors.ColorSelector createCombinedSelector(Pool<CustomSheepColors.ColorSelector> pool) {
		if (pool.isEmpty()) {
			throw new IllegalArgumentException("List must be non-empty");
		} else {
			return random -> pool.get(random).get(random);
		}
	}

	private static CustomSheepColors.ColorSelector createSingleSelector(DyeColor color) {
		return random -> color;
	}

	private static Pool.Builder<CustomSheepColors.ColorSelector> poolBuilder() {
		return Pool.builder();
	}

	@FunctionalInterface
	interface ColorSelector {
		DyeColor get(Random random);
	}

	record SpawnConfig(CustomSheepColors.ColorSelector colors) {
	}
}
