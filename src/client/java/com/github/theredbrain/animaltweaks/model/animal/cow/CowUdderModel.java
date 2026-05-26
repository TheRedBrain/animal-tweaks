package com.github.theredbrain.animaltweaks.model.animal.cow;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class CowUdderModel<T extends LivingEntityRenderState> extends EntityModel<T> {
	public CowUdderModel(final ModelPart root) {
		super(root);
	}

	public static LayerDefinition createUdderLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild(
				"udder",
				CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 4.0F, 3.0F, 6.0F),
				PartPose.offset(-2.0F, 13.0F, 4.0F)
		);
		return LayerDefinition.create(mesh, 32, 16);
	}
}
