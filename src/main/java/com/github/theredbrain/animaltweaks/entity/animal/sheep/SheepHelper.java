package com.github.theredbrain.animaltweaks.entity.animal.sheep;

import com.github.theredbrain.animaltweaks.config.ServerConfig;
import com.github.theredbrain.animaltweaks.registry.AnimalTweaksConfigs;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;

import java.util.Map;

public class SheepHelper {

	public static DyeColor getOverhauledChildColor(Sheep sheep, DyeColor firstColor, DyeColor secondColor) {
		ServerConfig config = AnimalTweaksConfigs.SERVER_CONFIG;
		DyeColor blendingColor = getBlendingColor(firstColor, secondColor, sheep);

		int parent_color_1_weight = config.sheep_tweaks.parent_color_1_weight.get();
		if (parent_color_1_weight < 0) {
			parent_color_1_weight = 0;
		}
		int parent_color_2_weight = config.sheep_tweaks.parent_color_2_weight.get();
		if (parent_color_2_weight < 0) {
			parent_color_2_weight = 0;
		}
		int blending_color_weight = config.sheep_tweaks.blending_color_weight.get();
		if (blending_color_weight < 1) {
			blending_color_weight = 1;
		}
		Map<DyeColor, Integer> mutation_colors = AnimalTweaksConfigs.SERVER_CONFIG.sheep_tweaks.mutation_colors;

		int total_weight = parent_color_1_weight + parent_color_2_weight + blending_color_weight;
		for (Map.Entry<DyeColor, Integer> entry : mutation_colors.entrySet()) {
			if (entry.getKey() != null) {
				total_weight += entry.getValue();
			}
		}

		int randomInt = sheep.level().getRandom().nextInt(total_weight);
		int threshold = parent_color_1_weight;
		if (randomInt < threshold) {
			return firstColor;
		} else {
			threshold += parent_color_2_weight;
			if (randomInt < threshold) {
				return secondColor;
			} else {
				threshold += blending_color_weight;
				if (randomInt < threshold) {
					return blendingColor;
				} else {
					for (Map.Entry<DyeColor, Integer> entry : mutation_colors.entrySet()) {
						if (entry.getKey() != null) {
							threshold += entry.getValue();
							if (randomInt < threshold) {
								return entry.getKey();
							}
						}
					}
				}
			}
		}
		// fallback
		return DyeColor.WHITE;
	}

	public static DyeColor getBlendingColor(DyeColor parentColor1, DyeColor parentColor2, Animal entity) {
		Map<ServerConfig.DyeColorPair, DyeColor> color_blending_exceptions = AnimalTweaksConfigs.SERVER_CONFIG.sheep_tweaks.color_blending_exceptions;

		// enables random blending when two different blending colors are defined for a pair of colors, should have no effect otherwise
		if (entity.level().getRandom().nextBoolean()) {
			DyeColor temp = parentColor1;
			parentColor1 = parentColor2;
			parentColor2 = temp;
		}

		DyeColor dyeColor = color_blending_exceptions.get(new ServerConfig.DyeColorPair(parentColor1, parentColor2));
		if (dyeColor == null) {
			dyeColor = color_blending_exceptions.get(new ServerConfig.DyeColorPair(parentColor2, parentColor1));
		}
		return dyeColor != null ? dyeColor : entity.level().getRandom().nextBoolean() ? parentColor1 : parentColor2;
	}

}
