package com.github.theredbrain.animaltweaks.mixin.entity.animal.cow;

import com.github.theredbrain.animaltweaks.entity.DataAttachmentHelper;
import com.github.theredbrain.animaltweaks.entity.animal.cow.DuckAbstractCowMixin;
import com.github.theredbrain.animaltweaks.registry.AnimalTweaksConfigs;
import com.github.theredbrain.animaltweaks.registry.AnimalTweaksTags;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractCow.class)
public abstract class AbstractCowMixin extends Animal implements DuckAbstractCowMixin {

	@Unique
	private int eatAnimationTick;

	@Unique
	private EatBlockGoal eatBlockGoal;

	protected AbstractCowMixin(EntityType<? extends Animal> type, Level level) {
		super(type, level);
	}

	@WrapMethod(method = "registerGoals")
	protected void animaltweaks$wrap_registerGoals(Operation<Void> original) {
		if (AnimalTweaksConfigs.SERVER_CONFIG.cow_tweaks.enable_cow_ai_changes.get()) {
			this.eatBlockGoal = new EatBlockGoal(this);
			this.goalSelector.addGoal(0, new FloatGoal(this));
			this.goalSelector.addGoal(1, new PanicGoal(this, 2.0));
			this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
			this.goalSelector.addGoal(3, new TemptGoal(this, 1.25, i -> i.is(AnimalTweaksTags.TEMPTS_COW), false));
			this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.25));
			this.goalSelector.addGoal(5, this.eatBlockGoal);
			this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
			this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
			this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		} else {
			original.call();
		}
	}

	@Override
	protected void customServerAiStep(final ServerLevel level) {
		this.eatAnimationTick = this.eatBlockGoal.getEatAnimationTick();
		super.customServerAiStep(level);
	}

	@Override
	public void aiStep() {
		if (this.level().isClientSide()) {
			this.eatAnimationTick = Math.max(0, this.eatAnimationTick - 1);
		}

		super.aiStep();
	}

	@Override
	public void handleEntityEvent(final byte id) {
		if (id == 10) {
			this.eatAnimationTick = 40;
		} else {
			super.handleEntityEvent(id);
		}
	}

	public float animaltweaks$getHeadEatPositionScale(final float a) {
		if (this.eatAnimationTick <= 0) {
			return 0.0F;
		} else if (this.eatAnimationTick >= 4 && this.eatAnimationTick <= 36) {
			return 1.0F;
		} else {
			return this.eatAnimationTick < 4 ? (this.eatAnimationTick - a) / 4.0F : -(this.eatAnimationTick - 40 - a) / 4.0F;
		}
	}

	public float animaltweaks$getHeadEatAngleScale(final float a) {
		if (this.eatAnimationTick > 4 && this.eatAnimationTick <= 36) {
			float scale = (this.eatAnimationTick - 4 - a) / 32.0F;
			return (float) (Math.PI / 5) + 0.21991149F * Mth.sin(scale * 28.7F);
		} else {
			return this.eatAnimationTick > 0 ? (float) (Math.PI / 5) : this.getXRot(a) * (float) (Math.PI / 180.0);
		}
	}

	@Override
	public boolean animaltweaks$isMilked() {
		return DataAttachmentHelper.isMilked(this);
	}

	@Override
	public void animaltweaks$setIsMilked(boolean isMilked) {
		DataAttachmentHelper.setIsMilked(this, isMilked);
	}

	@Override
	public void ate() {
		super.ate();
		this.animaltweaks$setIsMilked(false);
		if (this.canAgeUp()) {
			this.ageUp(60);
		}
	}

	@WrapOperation(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
	public boolean animaltweaks$wrap_itemStackIs(ItemStack instance, Object o, Operation<Boolean> original) {
		return original.call(instance, o) && !this.animaltweaks$isMilked();
	}

	@Inject(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setItemInHand(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;)V"))
	public void animaltweaks$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		this.animaltweaks$setIsMilked(true);
	}

}
