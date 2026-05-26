package com.github.theredbrain.animaltweaks.entity;

import com.github.theredbrain.animaltweaks.registry.AnimalTweaksDataAttachments;
import net.minecraft.world.entity.LivingEntity;

public class DataAttachmentHelper {

	public static byte getNaturalColor(LivingEntity livingEntity) {
		return livingEntity.getAttachedOrElse(AnimalTweaksDataAttachments.NATURAL_COLOR, (byte) 0);
	}

	public static void setNaturalColor(LivingEntity livingEntity, byte naturalColor) {
		livingEntity.setAttached(AnimalTweaksDataAttachments.NATURAL_COLOR, naturalColor);
	}

	public static boolean isMilked(LivingEntity livingEntity) {
		return livingEntity.getAttachedOrElse(AnimalTweaksDataAttachments.IS_MILKED, false);
	}

	public static void setIsMilked(LivingEntity livingEntity, boolean isMilked) {
		livingEntity.setAttached(AnimalTweaksDataAttachments.IS_MILKED, isMilked);
	}

}
