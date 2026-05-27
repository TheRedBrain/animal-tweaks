package com.github.theredbrain.animaltweaks.registry;

import com.github.theredbrain.animaltweaks.AnimalTweaks;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class AnimalTweaksTags {
	public static final TagKey<Item> TEMPTS_CHICKEN = TagKey.create(Registries.ITEM, AnimalTweaks.identifier("tempts_chicken"));
	public static final TagKey<Item> TEMPTS_COW = TagKey.create(Registries.ITEM, AnimalTweaks.identifier("tempts_cow"));
	public static final TagKey<Item> TEMPTS_SHEEP = TagKey.create(Registries.ITEM, AnimalTweaks.identifier("tempts_sheep"));

}
