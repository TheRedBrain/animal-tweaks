package com.github.theredbrain.animaltweaks.mixin.client.renderer.entity.state;

import com.github.theredbrain.animaltweaks.renderer.entity.state.DuckAbstractCowRenderStateMixin;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.CowRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(EnvType.CLIENT)
@Mixin(CowRenderState.class)
public class CowRenderStateMixin implements DuckAbstractCowRenderStateMixin {
	@Unique
	private boolean isMilked;

	public boolean animaltweaks$isMilked() {
		return this.isMilked;
	}

	public void animaltweaks$setIsMilked(boolean isMilked) {
		this.isMilked = isMilked;
	}

}
