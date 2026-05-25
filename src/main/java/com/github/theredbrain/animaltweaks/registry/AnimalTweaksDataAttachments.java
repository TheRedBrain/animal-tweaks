package com.github.theredbrain.animaltweaks.registry;

import com.github.theredbrain.animaltweaks.AnimalTweaks;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;

public class AnimalTweaksDataAttachments {
	public static AttachmentType<Byte> NATURAL_COLOR;

	public static void bootstrap() {
	}

	static {
		NATURAL_COLOR = AttachmentRegistry.create(AnimalTweaks.identifier("stamina"), builder -> builder
				.persistent(Codec.BYTE)
				.syncWith(ByteBufCodecs.BYTE, AttachmentSyncPredicate.all())
		);
	}
}
