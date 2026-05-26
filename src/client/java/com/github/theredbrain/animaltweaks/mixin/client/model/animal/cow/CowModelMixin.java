package com.github.theredbrain.animaltweaks.mixin.client.model.animal.cow;

import com.github.theredbrain.animaltweaks.renderer.entity.state.DuckAbstractCowRenderStateMixin;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.CowRenderState;
import org.spongepowered.asm.mixin.Mixin;

@Environment(EnvType.CLIENT)
@Mixin(CowModel.class)
public abstract class CowModelMixin extends QuadrupedModel<CowRenderState> {

	protected CowModelMixin(ModelPart root) {
		super(root);
	}

	@Override
	public void setupAnim(final CowRenderState state) {
		super.setupAnim(state);
		this.head.y = this.head.y + ((DuckAbstractCowRenderStateMixin) state).animaltweaks$getHeadEatPositionScale() * 9.0F * state.ageScale;
		this.head.xRot = ((DuckAbstractCowRenderStateMixin) state).animaltweaks$getHeadEatAngleScale();
	}
}
