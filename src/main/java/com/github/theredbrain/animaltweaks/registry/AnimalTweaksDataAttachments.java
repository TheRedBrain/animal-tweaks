package com.github.theredbrain.animaltweaks.registry;

import com.github.theredbrain.animaltweaks.AnimalTweaks;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;

public class AnimalTweaksDataAttachments {
	public static AttachmentType<Byte> NATURAL_COLOR;
	public static AttachmentType<Boolean> IS_MILKED;
	public static AttachmentType<Integer> EGG_COUNTER;

	public static void bootstrap() {
	}

	static {
		NATURAL_COLOR = AttachmentRegistry.create(AnimalTweaks.identifier("natural_color"), builder -> builder
				.persistent(Codec.BYTE)
				.syncWith(ByteBufCodecs.BYTE, AttachmentSyncPredicate.all())
		);
		IS_MILKED = AttachmentRegistry.create(AnimalTweaks.identifier("is_milked"), builder -> builder
				.persistent(Codec.BOOL)
				.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all())
		);
		EGG_COUNTER = AttachmentRegistry.create(AnimalTweaks.identifier("egg_counter"), builder -> builder
				.persistent(Codec.INT)
				.syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.all())
		);
	}
}
