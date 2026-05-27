package com.github.theredbrain.animaltweaks.entity.animal.sheep;

import com.github.theredbrain.animaltweaks.config.ServerConfig;
import com.github.theredbrain.animaltweaks.registry.AnimalTweaksConfigs;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.biome.Biome;
import org.apache.commons.lang3.tuple.MutablePair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CustomSheepColors {
	private static List<MutablePair<TagKey<Biome>, SpawnConfig>> VARIANTS_LIST = new ArrayList<>();
	private static SpawnConfig DEFAULT;

	public static DyeColor select(Holder<Biome> biome, RandomSource random) {
		if (!VARIANTS_LIST.isEmpty()) {
			for (MutablePair<TagKey<Biome>, SpawnConfig> pair : VARIANTS_LIST) {
				if (biome.is(pair.left)) {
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
		ServerConfig serverConfig = AnimalTweaksConfigs.SERVER_CONFIG;
		ServerConfig.SheepColorConfig default_config = serverConfig.sheep_tweaks.initial_color_default.get();
		DEFAULT = new SpawnConfig(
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
		for (Map.Entry<String, ? extends ServerConfig.SheepColorConfig> entry : serverConfig.sheep_tweaks.initial_color_variants.get().entrySet()) {
			ServerConfig.SheepColorConfig config = entry.getValue();
			VARIANTS_LIST.add(new MutablePair<>(
					TagKey.create(Registries.BIOME, Identifier.parse(entry.getKey())),
					new SpawnConfig(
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

	private static ColorSelector createCombinedSelector(WeightedList<ColorSelector> pool) {
		if (pool.isEmpty()) {
			throw new IllegalArgumentException("List must be non-empty");
		} else {
			return random -> pool.getRandomOrThrow(random).get(random);
		}
	}

	private static ColorSelector createSingleSelector(DyeColor color) {
		return random -> color;
	}

	private static WeightedList.Builder<ColorSelector> poolBuilder() {
		return WeightedList.builder();
	}

	@FunctionalInterface
	interface ColorSelector {
		DyeColor get(RandomSource random);
	}

	record SpawnConfig(ColorSelector colors) {
	}
}
