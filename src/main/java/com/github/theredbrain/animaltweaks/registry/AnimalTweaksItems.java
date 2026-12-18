package com.github.theredbrain.animaltweaks.registry;

import com.github.theredbrain.animaltweaks.AnimalTweaks;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import java.util.List;

public class AnimalTweaksItems {

	public static ResourceKey<Item> RAW_EGG_KEY = ResourceKey.create(Registries.ITEM, AnimalTweaks.identifier("raw_egg"));
	public static final Item RAW_EGG = registerItem(RAW_EGG_KEY, new Item(new Item.Properties().setId(RAW_EGG_KEY)), List.of(CreativeModeTabs.FOOD_AND_DRINKS));

	private static Item registerItem(ResourceKey<Item> key, Item item, List<ResourceKey<CreativeModeTab>> creativeModeTabList) {

		for (ResourceKey<CreativeModeTab> creativeModeTab : creativeModeTabList) {
			CreativeModeTabEvents.modifyOutputEvent(creativeModeTab).register(content -> {
				content.accept(item);
			});
		}

		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static void bootstrap() {
	}
}
