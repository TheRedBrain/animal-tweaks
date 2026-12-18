package com.github.theredbrain.animaltweaks.mixin.entity.projectile.throwableitemprojectile;

import com.github.theredbrain.animaltweaks.registry.AnimalTweaksConfigs;
import com.github.theredbrain.animaltweaks.registry.AnimalTweaksItems;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;

@Mixin(ThrownEgg.class)
public abstract class ThrownEggMixin extends ThrowableItemProjectile {


	@Shadow
	@Final
	private static EntityDimensions ZERO_SIZED_DIMENSIONS;

	public ThrownEggMixin(EntityType<? extends ThrowableItemProjectile> type, Level level) {
		super(type, level);
	}

	@WrapMethod(method = "onHit")
	protected void animaltweaks$wrap_onHit(HitResult hitResult, Operation<Void> original) {
		super.onHit(hitResult);
		if (AnimalTweaksConfigs.SERVER_CONFIG.chicken_tweaks.enable_thrown_egg_changes.get()) {

			if (!this.level().isClientSide()) {
				if (this.random.nextInt(8) == 0) {
					Chicken chicken = EntityType.CHICKEN.create(this.level(), EntitySpawnReason.TRIGGERED);
					if (chicken != null) {
						chicken.setAge(-24000);
						chicken.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
						Optional.ofNullable(this.getItem().get(DataComponents.CHICKEN_VARIANT)).ifPresent(chicken::setVariant);
						if (chicken.fudgePositionAfterSizeChange(ZERO_SIZED_DIMENSIONS)) {
							this.level().addFreshEntity(chicken);
						}

					}
				} else {
					this.level().addFreshEntity(new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), AnimalTweaksItems.RAW_EGG.getDefaultInstance()));
				}

				this.level().broadcastEntityEvent(this, (byte) 3);
				this.discard();
			}
		} else {
			original.call(hitResult);
		}
	}
}
