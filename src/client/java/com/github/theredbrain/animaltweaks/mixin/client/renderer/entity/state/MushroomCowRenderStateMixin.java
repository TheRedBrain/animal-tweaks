package com.github.theredbrain.animaltweaks.mixin.client.renderer.entity.state;

import com.github.theredbrain.animaltweaks.renderer.entity.state.DuckAbstractCowRenderStateMixin;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.MushroomCowRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(EnvType.CLIENT)
@Mixin(MushroomCowRenderState.class)
public class MushroomCowRenderStateMixin implements DuckAbstractCowRenderStateMixin {
	@Unique
	private boolean isMilked;

	@Unique
	private float headEatPositionScale;

	@Unique
	private float headEatAngleScale;

	public boolean animaltweaks$isMilked() {
		return this.isMilked;
	}

	public void animaltweaks$setIsMilked(boolean isMilked) {
		this.isMilked = isMilked;
	}

	@Override
	public float animaltweaks$getHeadEatPositionScale() {
		return this.headEatPositionScale;
	}

	@Override
	public void animaltweaks$setHeadEatPositionScale(float headEatPositionScale) {
		this.headEatPositionScale = headEatPositionScale;
	}

	@Override
	public float animaltweaks$getHeadEatAngleScale() {
		return this.headEatAngleScale;
	}

	@Override
	public void animaltweaks$setHeadEatAngleScale(float headEatAngleScale) {
		this.headEatAngleScale = headEatAngleScale;
	}

}
