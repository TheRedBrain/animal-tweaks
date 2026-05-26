package com.github.theredbrain.animaltweaks.mixin.entity.animal.cow;

import com.github.theredbrain.animaltweaks.entity.DataAttachmentHelper;
import com.github.theredbrain.animaltweaks.entity.animal.cow.DuckAbstractCowMixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(AbstractCow.class)
public abstract class AbstractCowMixin extends Animal implements DuckAbstractCowMixin {
	protected AbstractCowMixin(EntityType<? extends Animal> type, Level level) {
		super(type, level);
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

}
