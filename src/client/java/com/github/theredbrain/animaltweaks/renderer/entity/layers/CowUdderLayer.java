package com.github.theredbrain.animaltweaks.renderer.entity.layers;

import com.github.theredbrain.animaltweaks.AnimalTweaks;
import com.github.theredbrain.animaltweaks.model.animal.cow.CowUdderModel;
import com.github.theredbrain.animaltweaks.registry.AnimalTweaksModelLayers;
import com.github.theredbrain.animaltweaks.renderer.entity.state.DuckAbstractCowRenderStateMixin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class CowUdderLayer<S extends LivingEntityRenderState, M extends CowModel> extends RenderLayer<S, M> {
	private static final Identifier COW_UDDER_LOCATION = AnimalTweaks.identifier("textures/entity/cow/cow_udder.png");
	private final CowUdderModel<S> udderModel;

	public CowUdderLayer(final RenderLayerParent<S, M> renderer, final EntityModelSet modelSet, boolean isMooshroom) {
		super(renderer);
		if (isMooshroom) {
			this.udderModel = new CowUdderModel<>(modelSet.bakeLayer(AnimalTweaksModelLayers.MOOSHROOM_UDDER));
		} else {
			this.udderModel = new CowUdderModel<>(modelSet.bakeLayer(AnimalTweaksModelLayers.COW_UDDER));
		}
	}

	public void submit(
			final PoseStack poseStack,
			final SubmitNodeCollector submitNodeCollector,
			final int lightCoords,
			final S state,
			final float yRot,
			final float xRot
	) {
		if (!((DuckAbstractCowRenderStateMixin) state).animaltweaks$isMilked() && !state.isBaby) {
			if (state.isInvisible) {
				if (state.appearsGlowing()) {
					submitNodeCollector.submitModel(
							this.udderModel,
							state,
							poseStack,
							RenderTypes.outline(COW_UDDER_LOCATION),
							lightCoords,
							LivingEntityRenderer.getOverlayCoords(state, 0.0F),
							-16777216,
							null,
							state.outlineColor,
							null
					);
				}
			} else {
				int overlayCoords = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
				submitNodeCollector.submitModel(this.udderModel, state, poseStack, RenderTypes.entitySolid(COW_UDDER_LOCATION), lightCoords, overlayCoords, state.outlineColor, null);
			}
		}
	}
}
