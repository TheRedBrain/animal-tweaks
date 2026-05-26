package com.github.theredbrain.animaltweaks.mixin.client.renderer.entity;

import com.github.theredbrain.animaltweaks.entity.animal.cow.DuckAbstractCowMixin;
import com.github.theredbrain.animaltweaks.renderer.entity.layers.CowUdderLayer;
import com.github.theredbrain.animaltweaks.renderer.entity.state.DuckAbstractCowRenderStateMixin;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.CowRenderState;
import net.minecraft.world.entity.animal.cow.Cow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(CowRenderer.class)
public abstract class CowRendererMixin extends MobRenderer<Cow, CowRenderState, CowModel> {

	public CowRendererMixin(EntityRendererProvider.Context context, CowModel model, float shadow) {
		super(context, model, shadow);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	public void CowRenderer(EntityRendererProvider.Context context, CallbackInfo ci) {
		this.addLayer(new CowUdderLayer<>(((CowRenderer) (Object) this), context.getModelSet(), false));
	}

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/cow/Cow;Lnet/minecraft/client/renderer/entity/state/CowRenderState;F)V", at = @At("TAIL"))
	private static void rpginventory$extractRenderState(
			Cow entity, CowRenderState state, float partialTicks, CallbackInfo ci
	) {
		((DuckAbstractCowRenderStateMixin) state).animaltweaks$setIsMilked(((DuckAbstractCowMixin) entity).animaltweaks$isMilked());
		((DuckAbstractCowRenderStateMixin) state).animaltweaks$setHeadEatPositionScale(((DuckAbstractCowMixin) entity).animaltweaks$getHeadEatPositionScale(partialTicks));
		((DuckAbstractCowRenderStateMixin) state).animaltweaks$setHeadEatAngleScale(((DuckAbstractCowMixin) entity).animaltweaks$getHeadEatAngleScale(partialTicks));
	}
}
