package com.github.theredbrain.animaltweaks.mixin.entity.animal.chicken;

import com.github.theredbrain.animaltweaks.entity.DataAttachmentHelper;
import com.github.theredbrain.animaltweaks.entity.animal.chicken.DuckChickenMixin;
import com.github.theredbrain.animaltweaks.registry.AnimalTweaksConfigs;
import com.github.theredbrain.animaltweaks.registry.AnimalTweaksTags;
import com.github.theredbrain.animaltweaks.world.entity.ai.goal.ChickenBreedGoal;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Chicken.class)
public abstract class ChickenMixin extends Animal implements DuckChickenMixin {

	protected ChickenMixin(EntityType<? extends Animal> type, Level level) {
		super(type, level);
	}

	@WrapMethod(method = "registerGoals")
	protected void animaltweaks$wrap_registerGoals(Operation<Void> original) {
		if (AnimalTweaksConfigs.SERVER_CONFIG.chicken_tweaks.enable_chicken_ai_changes.get()) {
			this.goalSelector.addGoal(0, new FloatGoal(this));
			this.goalSelector.addGoal(1, new PanicGoal(this, 1.4));
			this.goalSelector.addGoal(2, new ChickenBreedGoal(this, 1.0));
			this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, i -> i.is(AnimalTweaksTags.TEMPTS_CHICKEN), false));
			this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
			this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
			this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
			this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		} else {
			original.call();
		}
	}

	public int animaltweaks$getEggCounter() {
		return DataAttachmentHelper.getEggCounter(this);
	}

	public void animaltweaks$setEggCounter(int eggCounter) {
		DataAttachmentHelper.setEggCounter(this, eggCounter);
	}

}
