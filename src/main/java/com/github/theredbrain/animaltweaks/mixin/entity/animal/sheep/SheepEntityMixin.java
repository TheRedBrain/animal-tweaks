package com.github.theredbrain.animaltweaks.mixin.entity.animal.sheep;

import com.github.theredbrain.animaltweaks.entity.DataAttachmentHelper;
import com.github.theredbrain.animaltweaks.entity.animal.sheep.CustomSheepColors;
import com.github.theredbrain.animaltweaks.entity.animal.sheep.DuckSheepEntityMixin;
import com.github.theredbrain.animaltweaks.entity.animal.sheep.SheepHelper;
import com.github.theredbrain.animaltweaks.registry.AnimalTweaksConfigs;
import com.github.theredbrain.animaltweaks.registry.AnimalTweaksTags;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Sheep.class)
public abstract class SheepEntityMixin extends Animal implements DuckSheepEntityMixin {

	@Shadow
	public abstract DyeColor getColor();

	@Shadow
	public abstract void setColor(DyeColor color);

	@Shadow
	private EatBlockGoal eatBlockGoal;

	protected SheepEntityMixin(EntityType<? extends Animal> entityType, Level world) {
		super(entityType, world);
	}

	@WrapMethod(method = "registerGoals")
	protected void animaltweaks$wrap_registerGoals(Operation<Void> original) {
		if (AnimalTweaksConfigs.SERVER_CONFIG.sheep_tweaks.enable_sheep_ai_changes.get()) {
			this.eatBlockGoal = new EatBlockGoal(this);
			this.goalSelector.addGoal(0, new FloatGoal(this));
			this.goalSelector.addGoal(1, new PanicGoal(this, 1.25));
			this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
			this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, i -> i.is(AnimalTweaksTags.TEMPTS_SHEEP), false));
			this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
			this.goalSelector.addGoal(5, this.eatBlockGoal);
			this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
			this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
			this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		} else {
			original.call();
		}
	}

	@Inject(method = "shear", at = @At("TAIL"))
	public void animaltweaks$shear(ServerLevel world, SoundSource shearedSoundCategory, ItemStack shears, CallbackInfo ci) {
		if (AnimalTweaksConfigs.SERVER_CONFIG.sheep_tweaks.enable_natural_colors.get()) {
			this.setColor(this.animaltweaks$getNaturalColor());
		}
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	public void animaltweaks$addAdditionalSaveData(ValueOutput view, CallbackInfo ci) {
		view.store("natural_color", DyeColor.LEGACY_ID_CODEC, this.animaltweaks$getNaturalColor());
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	public void animaltweaks$readAdditionalSaveData(ValueInput view, CallbackInfo ci) {
		this.animaltweaks$setNaturalColor(view.read("natural_color", DyeColor.LEGACY_ID_CODEC).orElse(this.getColor()));
	}

	@Inject(method = "finalizeSpawn", at = @At("RETURN"))
	public void animaltweaks$finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, EntitySpawnReason spawnReason, SpawnGroupData entityData, CallbackInfoReturnable<SpawnGroupData> cir) {
		this.animaltweaks$setNaturalColor(this.getColor());
	}

	@WrapOperation(
			method = "getRandomSheepColor",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/sheep/SheepColorSpawnRules;getSheepColor(Lnet/minecraft/core/Holder;Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/item/DyeColor;")
	)
	private static DyeColor animaltweaks$wrap_getRandomSheepColor(Holder<Biome> biome, RandomSource random, Operation<DyeColor> original) {
		if (AnimalTweaksConfigs.SERVER_CONFIG.sheep_tweaks.enable_custom_colors.get()) {
			return CustomSheepColors.select(biome, random);
		} else {
			return original.call(biome, random);
		}
	}

	@WrapOperation(
			method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/sheep/Sheep;",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/sheep/Sheep;getColor()Lnet/minecraft/world/item/DyeColor;")
	)
	private DyeColor animaltweaks$wrap_getChildColor(Sheep instance, Operation<DyeColor> original) {
		if (AnimalTweaksConfigs.SERVER_CONFIG.sheep_tweaks.enable_custom_colors.get()) {
			return ((DuckSheepEntityMixin) instance).animaltweaks$getNaturalColor();
		} else {
			return original.call(instance);
		}
	}

	@WrapOperation(
			method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/sheep/Sheep;",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/DyeColor;getMixedColor(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/DyeColor;Lnet/minecraft/world/item/DyeColor;)Lnet/minecraft/world/item/DyeColor;")
	)
	private DyeColor animaltweaks$wrap_getMixedColor(ServerLevel world, DyeColor first, DyeColor second, Operation<DyeColor> original) {
		if (AnimalTweaksConfigs.SERVER_CONFIG.sheep_tweaks.enable_custom_colors.get()) {
			return SheepHelper.getOverhauledChildColor(((Sheep) (Object) this), first, second);
		} else {
			return original.call(world, first, second);
		}
	}

	@Inject(method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/sheep/Sheep;", at = @At("RETURN"), cancellable = true)
	public void animaltweaks$getBreedOffspring(ServerLevel serverWorld, AgeableMob passiveEntity, CallbackInfoReturnable<Sheep> cir) {
		Sheep sheepEntity = cir.getReturnValue();
		if (sheepEntity != null) {
			((DuckSheepEntityMixin) sheepEntity).animaltweaks$setNaturalColor(sheepEntity.getColor());
		}

		cir.setReturnValue(sheepEntity);
	}

	@Override
	public DyeColor animaltweaks$getNaturalColor() {
		return DyeColor.byId(DataAttachmentHelper.getNaturalColor(this) & 15);
	}

	@Override
	public void animaltweaks$setNaturalColor(DyeColor color) {
		byte b = DataAttachmentHelper.getNaturalColor(this);
		DataAttachmentHelper.setNaturalColor(this, (byte) (b & 240 | color.getId() & 15));
	}
}
