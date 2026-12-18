package com.github.theredbrain.animaltweaks.world.entity.ai.goal;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.level.gamerules.GameRules;

public class ChickenBreedGoal extends BreedGoal {
	public ChickenBreedGoal(Animal animal, double speedModifier) {
		super(animal, speedModifier);
	}

//	protected void breed() {
//		this.animal.spawnChildFromBreeding(this.level, this.partner);
//	}
	@Override
	protected void breed() {
//		Fox offspring = (Fox)this.animal.getBreedOffspring(this.level, this.partner);
		if (this.partner != null) {
			ServerPlayer animalLoveCause = this.animal.getLoveCause();
//			ServerPlayer partnerLoveCause = this.partner.getLoveCause();
			ServerPlayer loveCause = animalLoveCause;
//			if (animalLoveCause != null) {
//				offspring.addTrustedEntity(animalLoveCause);
//			} else {
//				loveCause = partnerLoveCause;
//			}
//
//			if (partnerLoveCause != null && animalLoveCause != partnerLoveCause) {
//				offspring.addTrustedEntity(partnerLoveCause);
//			}

			if (loveCause != null) {
				loveCause.awardStat(Stats.ANIMALS_BRED);
				CriteriaTriggers.BRED_ANIMALS.trigger(loveCause, this.animal, this.partner, offspring);
			}

			this.animal.setAge(6000);
			this.partner.setAge(6000);
			this.animal.resetLove();
			this.partner.resetLove();
			offspring.setAge(-24000);
			offspring.snapTo(this.animal.getX(), this.animal.getY(), this.animal.getZ(), 0.0F, 0.0F);
			this.level.addFreshEntityWithPassengers(offspring);
			this.level.broadcastEntityEvent(this.animal, (byte)18);
			if (this.level.getGameRules().get(GameRules.MOB_DROPS)) {
				this.level
						.addFreshEntity(new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(), this.animal.getZ(), this.animal.getRandom().nextInt(7) + 1));
			}
		}
	}

}
