package com.github.theredbrain.animaltweaks.mixin.client.renderer.entity;

import com.github.theredbrain.animaltweaks.entity.animal.cow.DuckAbstractCowMixin;
import com.github.theredbrain.animaltweaks.renderer.entity.layers.CowUdderLayer;
import com.github.theredbrain.animaltweaks.renderer.entity.state.DuckAbstractCowRenderStateMixin;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.MushroomCowRenderer;
import net.minecraft.client.renderer.entity.state.MushroomCowRenderState;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(MushroomCowRenderer.class)
public abstract class MushroomCowRendererMixin extends MobRenderer<MushroomCow, MushroomCowRenderState, CowModel> {

	public MushroomCowRendererMixin(EntityRendererProvider.Context context, CowModel model, float shadow) {
		super(context, model, shadow);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	public void CowRenderer(EntityRendererProvider.Context context, CallbackInfo ci) {
		this.addLayer(new CowUdderLayer<>(((MushroomCowRenderer) (Object) this), context.getModelSet(), true));
	}

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/cow/MushroomCow;Lnet/minecraft/client/renderer/entity/state/MushroomCowRenderState;F)V", at = @At("TAIL"))
	private static void rpginventory$extractRenderState(
			MushroomCow entity, MushroomCowRenderState state, float partialTicks, CallbackInfo ci
	) {
		((DuckAbstractCowRenderStateMixin) state).animaltweaks$setIsMilked(((DuckAbstractCowMixin) entity).animaltweaks$isMilked());
		((DuckAbstractCowRenderStateMixin) state).animaltweaks$setHeadEatPositionScale(((DuckAbstractCowMixin) entity).animaltweaks$getHeadEatPositionScale(partialTicks));
		((DuckAbstractCowRenderStateMixin) state).animaltweaks$setHeadEatAngleScale(((DuckAbstractCowMixin) entity).animaltweaks$getHeadEatAngleScale(partialTicks));
	}
}
