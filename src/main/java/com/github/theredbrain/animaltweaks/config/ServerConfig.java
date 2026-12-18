package com.github.theredbrain.animaltweaks.config;

import com.github.theredbrain.animaltweaks.AnimalTweaks;
import me.fzzyhmstrs.fzzy_config.annotations.Action;
import me.fzzyhmstrs.fzzy_config.annotations.Comment;
import me.fzzyhmstrs.fzzy_config.annotations.ConvertFrom;
import me.fzzyhmstrs.fzzy_config.annotations.RequiresAction;
import me.fzzyhmstrs.fzzy_config.annotations.Translation;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.util.Walkable;
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedMap;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedAny;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import net.minecraft.world.item.DyeColor;

import java.util.HashMap;

@ConvertFrom(fileName = "server.toml", folder = "customsheepbreeding")
public class ServerConfig extends Config {
	public ServerConfig() {
		super(AnimalTweaks.identifier("server"));
	}

	public ChickenTweaks chicken_tweaks = new ChickenTweaks();

	public static class ChickenTweaks extends ConfigSection {
		public ValidatedBoolean enable_chicken_ai_changes = new ValidatedBoolean(true);
		public ValidatedBoolean enable_thrown_egg_changes = new ValidatedBoolean(true);
	}

	public CowTweaks cow_tweaks = new CowTweaks();

	public static class CowTweaks extends ConfigSection {
		public ValidatedBoolean enable_cow_ai_changes = new ValidatedBoolean(true);
	}

	public SheepTweaks sheep_tweaks = new SheepTweaks();

	public static class SheepTweaks extends ConfigSection {
		public ValidatedBoolean enable_sheep_ai_changes = new ValidatedBoolean(true);

		@Comment("""
				When set to true, the color of sheep can't be changed permanently with dye items.
				When a dye item is used, the sheep's color is changed until it is sheared.
				The natural color is used when determining the child color.
				
				For vanilla behaviour change this to false
				""")
		public ValidatedBoolean enable_natural_colors = new ValidatedBoolean(true);
		public ValidatedBoolean enable_custom_colors = new ValidatedBoolean(true);

		@Comment("""
				Default spawn colors and their weight
				
				(in the default configuration this translates to:
				a 81.836% chance for white,
				a 0.164% chance for pink,
				a 5% chance for black,
				a 5% chance for gray,
				a 5% chance for light_gray,
				a 3% chance for brown)
				
				The default values are equal to the vanilla temperate colors
				""")
		@RequiresAction(action = Action.RESTART)
		public ValidatedAny<SheepColorConfig> initial_color_default = new ValidatedAny<>(new SheepColorConfig(82, DyeColor.WHITE, 499, DyeColor.PINK, 1, DyeColor.BLACK, 5, DyeColor.GRAY, 5, DyeColor.LIGHT_GRAY, 5, DyeColor.BROWN, 3));


		@Comment("""
				Spawn colors and their weight for biomes in the defined tag
				
				The default values are equal to the vanilla warm and cold colors
				""")
		@RequiresAction(action = Action.RESTART)
		public ValidatedMap<String, SheepColorConfig> initial_color_variants = new ValidatedMap<>(new HashMap<>() {{
			put("minecraft:spawns_warm_variant_farm_animals", new SheepColorConfig(82, DyeColor.BROWN, 499, DyeColor.PINK, 1, DyeColor.GRAY, 5, DyeColor.LIGHT_GRAY, 5, DyeColor.WHITE, 5, DyeColor.BLACK, 3));
			put("minecraft:spawns_cold_variant_farm_animals", new SheepColorConfig(82, DyeColor.BLACK, 499, DyeColor.PINK, 1, DyeColor.LIGHT_GRAY, 5, DyeColor.GRAY, 5, DyeColor.WHITE, 5, DyeColor.BROWN, 3));
		}}, new ValidatedString(), new ValidatedAny<>(new SheepColorConfig()));

		@Comment("""
				Weight for the child to get the color of the first parent
				
				(in the default configuration this translates to a 38% chance)
				
				For vanilla behaviour change this to 0
				""")
		public ValidatedInt parent_color_1_weight = new ValidatedInt(114);
		@Comment("""
				Weight for the child to get the color of the second parent
				
				(in the default configuration this translates to a 38% chance)
				
				For vanilla behaviour change this to 0
				""")
		public ValidatedInt parent_color_2_weight = new ValidatedInt(114);
		@Comment("""
				Special mutation colors and their weight
				
				(in the default configuration this translates to:
				a 3% chance for black,
				a 0.33% chance for light_blue,
				a 0.33% chance for lime,
				a 0.33% chance for pink)
				
				For vanilla behaviour change this to []
				""")
		public ValidatedMap<DyeColor, Integer> mutation_colors = new ValidatedMap<>(new HashMap<>() {{
			put(DyeColor.BLACK, 9);
			put(DyeColor.LIGHT_BLUE, 1);
			put(DyeColor.LIME, 1);
			put(DyeColor.PINK, 1);
		}}, new ValidatedEnum<>(DyeColor.WHITE, ValidatedEnum.WidgetType.CYCLING), new ValidatedInt(0));
		@Comment("""
				Weight for the child's color to be a blend of the colors of both parents
				(in the default configuration this translates to a 20% chance)
				
				By default the blend has an equal chance to be one of the parents colors
				Exceptions can be defined below
				
				For vanilla behaviour change this to 1
				""")
		public ValidatedInt blending_color_weight = new ValidatedInt(60);
		@Comment("""
				Blending exceptions are defined here
				
				Note that by default both permutations for the color pair of black and white are defined
				This means when breeding a black and white sheep there is an equal chance for the child to become gray or light_gray
				
				For vanilla behaviour change this to
				["black+white:gray","blue+green:cyan","blue+red:purple","blue+white:light_blue","gray+white:light_gray","green+white:lime","pink+purple:magenta","red+white:pink","red+yellow:orange"]
				""")
		public ValidatedMap<DyeColorPair, DyeColor> color_blending_exceptions = new ValidatedMap<>(new HashMap<>() {{
			put(new DyeColorPair(DyeColor.BLACK, DyeColor.WHITE), DyeColor.GRAY);
			put(new DyeColorPair(DyeColor.WHITE, DyeColor.BLACK), DyeColor.LIGHT_GRAY);
			put(new DyeColorPair(DyeColor.BLACK, DyeColor.LIGHT_GRAY), DyeColor.GRAY);
			put(new DyeColorPair(DyeColor.GRAY, DyeColor.WHITE), DyeColor.LIGHT_GRAY);
			put(new DyeColorPair(DyeColor.BLACK, DyeColor.LIGHT_BLUE), DyeColor.BLUE);
			put(new DyeColorPair(DyeColor.BLACK, DyeColor.LIME), DyeColor.GREEN);
			put(new DyeColorPair(DyeColor.BLACK, DyeColor.PINK), DyeColor.RED);
			put(new DyeColorPair(DyeColor.BLUE, DyeColor.PINK), DyeColor.MAGENTA);
			put(new DyeColorPair(DyeColor.RED, DyeColor.LIGHT_BLUE), DyeColor.MAGENTA);
			put(new DyeColorPair(DyeColor.BLACK, DyeColor.MAGENTA), DyeColor.PURPLE);
			put(new DyeColorPair(DyeColor.RED, DyeColor.BLUE), DyeColor.PURPLE);
			put(new DyeColorPair(DyeColor.BLUE, DyeColor.GREEN), DyeColor.CYAN);
			put(new DyeColorPair(DyeColor.RED, DyeColor.GREEN), DyeColor.YELLOW);
			put(new DyeColorPair(DyeColor.CYAN, DyeColor.RED), DyeColor.BROWN);
			put(new DyeColorPair(DyeColor.YELLOW, DyeColor.RED), DyeColor.ORANGE);
		}}, new ValidatedAny<>(new DyeColorPair()), new ValidatedEnum<>(DyeColor.WHITE, ValidatedEnum.WidgetType.CYCLING));
	}

	@Translation(prefix = "customsheepbreeding.server.sheep_color_config")
	public static class SheepColorConfig implements Walkable {

		public SheepColorConfig() {
			this(0, DyeColor.WHITE, 0, DyeColor.WHITE, 0, DyeColor.WHITE, 0, DyeColor.WHITE, 0, DyeColor.WHITE, 0, DyeColor.WHITE, 0);
		}

		public SheepColorConfig(int default_weight, DyeColor main_color, int main_weight, DyeColor rare_color, int rare_weight, DyeColor bonus_color_1, int bonus_weight_1, DyeColor bonus_color_2, int bonus_weight_2, DyeColor bonus_color_3, int bonus_weight_3, DyeColor bonus_color_4, int bonus_weight_4) {
			this.default_weight = default_weight;
			this.main_color = main_color;
			this.main_weight = main_weight;
			this.rare_color = rare_color;
			this.rare_weight = rare_weight;
			this.bonus_color_1 = bonus_color_1;
			this.bonus_weight_1 = bonus_weight_1;
			this.bonus_color_2 = bonus_color_2;
			this.bonus_weight_2 = bonus_weight_2;
			this.bonus_color_3 = bonus_color_3;
			this.bonus_weight_3 = bonus_weight_3;
			this.bonus_color_4 = bonus_color_4;
			this.bonus_weight_4 = bonus_weight_4;
		}

		public int default_weight;
		public DyeColor main_color;
		public int main_weight;
		public DyeColor rare_color;
		public int rare_weight;
		public DyeColor bonus_color_1;
		public int bonus_weight_1;
		public DyeColor bonus_color_2;
		public int bonus_weight_2;
		public DyeColor bonus_color_3;
		public int bonus_weight_3;
		public DyeColor bonus_color_4;
		public int bonus_weight_4;

		public String toString() {
			return "default_weight: " + this.default_weight + ", main_color: " + this.main_color + ", main_weight: " + this.main_weight + ", rare_color: " + this.rare_color + ", rare_weight: " + this.rare_weight + ", bonus_color_1: " + this.bonus_color_1 + ", bonus_weight_1: " + this.bonus_weight_1 + ", bonus_color_2: " + this.bonus_color_2 + ", bonus_weight_2: " + this.bonus_weight_2 + ", bonus_color_3: " + this.bonus_color_3 + ", bonus_weight_3: " + this.bonus_weight_3 + ", bonus_color_4: " + this.bonus_color_4 + ", bonus_color_4: " + this.bonus_weight_4;
		}
	}

	@Translation(prefix = "customsheepbreeding.server.dye_color_pair")
	public static class DyeColorPair implements Walkable {

		public DyeColorPair() {
			new DyeColorPair(DyeColor.WHITE, DyeColor.WHITE);
		}

		public DyeColorPair(DyeColor color_1, DyeColor color_2) {
			this.color_1 = color_1;
			this.color_2 = color_2;
		}

		public DyeColor color_1;
		public DyeColor color_2;

		public String toString() {
			return "color_1: " + this.color_1 + ", color_2: " + this.color_2;
		}


	}
}
