package com.github.theredbrain.customsheepbreeding.mixin.entity.passive;

import com.github.theredbrain.customsheepbreeding.CustomSheepBreeding;
import com.github.theredbrain.customsheepbreeding.config.ServerConfig;
import com.github.theredbrain.customsheepbreeding.entity.passive.CustomSheepColors;
import com.github.theredbrain.customsheepbreeding.entity.passive.DuckSheepEntityMixin;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(Sheep.class)
public abstract class SheepEntityMixin extends Animal implements DuckSheepEntityMixin {

	@Shadow
	public abstract DyeColor getColor();

	@Shadow
	public abstract void setColor(DyeColor color);

	@Unique
	private static final EntityDataAccessor<Byte> NATURAL_COLOR;

	protected SheepEntityMixin(EntityType<? extends Animal> entityType, Level world) {
		super(entityType, world);
	}

	@Inject(method = "defineSynchedData", at = @At("TAIL"))
	protected void customsheepbreeding$defineSynchedData(SynchedEntityData.Builder builder, CallbackInfo ci) {
		builder.define(NATURAL_COLOR, (byte) 0);
	}

	@Inject(method = "shear", at = @At("TAIL"))
	public void customsheepbreeding$shear(ServerLevel world, SoundSource shearedSoundCategory, ItemStack shears, CallbackInfo ci) {
		if (CustomSheepBreeding.SERVER_CONFIG.enable_natural_colors.get()) {
			this.setColor(this.customsheepbreeding$getNaturalColor());
		}
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	public void customsheepbreeding$addAdditionalSaveData(ValueOutput view, CallbackInfo ci) {
		view.store("natural_color", DyeColor.LEGACY_ID_CODEC, this.customsheepbreeding$getNaturalColor());
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	public void customsheepbreeding$readAdditionalSaveData(ValueInput view, CallbackInfo ci) {
		this.customsheepbreeding$setNaturalColor((DyeColor) view.read("natural_color", DyeColor.LEGACY_ID_CODEC).orElse(this.getColor()));
	}

	@Inject(method = "finalizeSpawn", at = @At("RETURN"))
	public void customsheepbreeding$finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, EntitySpawnReason spawnReason, SpawnGroupData entityData, CallbackInfoReturnable<SpawnGroupData> cir) {
		this.customsheepbreeding$setNaturalColor(this.getColor());
	}

	@WrapOperation(
			method = "getRandomSheepColor",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/sheep/SheepColorSpawnRules;getSheepColor(Lnet/minecraft/core/Holder;Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/item/DyeColor;")
	)
	private static DyeColor customsheepbreeding$wrap_getRandomSheepColor(Holder<Biome> biome, RandomSource random, Operation<DyeColor> original) {
		if (CustomSheepBreeding.SERVER_CONFIG.enable_custom_colors.get()) {
			return CustomSheepColors.select(biome, random);
		} else {
			return original.call(biome, random);
		}
	}

	@WrapOperation(
			method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/sheep/Sheep;",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/sheep/Sheep;getColor()Lnet/minecraft/world/item/DyeColor;")
	)
	private DyeColor customsheepbreeding$wrap_getChildColor(Sheep instance, Operation<DyeColor> original) {
		if (CustomSheepBreeding.SERVER_CONFIG.enable_custom_colors.get()) {
			return ((DuckSheepEntityMixin) (Object) instance).customsheepbreeding$getNaturalColor();
		} else {
			return original.call(instance);
		}
	}

	@WrapOperation(
			method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/sheep/Sheep;",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/DyeColor;getMixedColor(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/DyeColor;Lnet/minecraft/world/item/DyeColor;)Lnet/minecraft/world/item/DyeColor;")
	)
	private DyeColor customsheepbreeding$wrap_getMixedColor(ServerLevel world, DyeColor first, DyeColor second, Operation<DyeColor> original) {
		if (CustomSheepBreeding.SERVER_CONFIG.enable_custom_colors.get()) {
			return customsheepbreeding$getOverhauledChildColor(first, second);
		} else {
			return original.call(world, first, second);
		}
	}

	@Inject(method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/sheep/Sheep;", at = @At("RETURN"), cancellable = true)
	public void customsheepbreeding$getBreedOffspring(ServerLevel serverWorld, AgeableMob passiveEntity, CallbackInfoReturnable<Sheep> cir) {
		Sheep sheepEntity = cir.getReturnValue();
		if (sheepEntity != null) {
			((DuckSheepEntityMixin) sheepEntity).customsheepbreeding$setNaturalColor(sheepEntity.getColor());
		}

		cir.setReturnValue(sheepEntity);
	}

	@Unique
	private DyeColor customsheepbreeding$getOverhauledChildColor(DyeColor firstColor, DyeColor secondColor) {
		ServerConfig config = CustomSheepBreeding.SERVER_CONFIG;
		DyeColor blendingColor = customsheepbreeding$getBlendingColor(firstColor, secondColor, this);

		int parent_color_1_weight = config.parent_color_1_weight.get();
		if (parent_color_1_weight < 0) {
			parent_color_1_weight = 0;
		}
		int parent_color_2_weight = config.parent_color_2_weight.get();
		if (parent_color_2_weight < 0) {
			parent_color_2_weight = 0;
		}
		int blending_color_weight = config.blending_color_weight.get();
		if (blending_color_weight < 1) {
			blending_color_weight = 1;
		}
		Map<DyeColor, Integer> mutation_colors = CustomSheepBreeding.SERVER_CONFIG.mutation_colors;

		int total_weight = parent_color_1_weight + parent_color_2_weight + blending_color_weight;
		for (Map.Entry<DyeColor, Integer> entry : mutation_colors.entrySet()) {
			if (entry.getKey() != null) {
				total_weight += entry.getValue();
			}
		}

		int randomInt = this.level().getRandom().nextInt(total_weight);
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

	@Unique
	private static DyeColor customsheepbreeding$getBlendingColor(DyeColor parentColor1, DyeColor parentColor2, Animal entity) {
		Map<ServerConfig.DyeColorPair, DyeColor> color_blending_exceptions = CustomSheepBreeding.SERVER_CONFIG.color_blending_exceptions;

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

	static {
		NATURAL_COLOR = SynchedEntityData.defineId(Sheep.class, EntityDataSerializers.BYTE);
	}

	@Override
	public DyeColor customsheepbreeding$getNaturalColor() {
		return DyeColor.byId((Byte) this.entityData.get(NATURAL_COLOR) & 15);
	}

	@Override
	public void customsheepbreeding$setNaturalColor(DyeColor color) {
		byte b = (Byte) this.entityData.get(NATURAL_COLOR);
		this.entityData.set(NATURAL_COLOR, (byte) (b & 240 | color.getId() & 15));
	}
}
