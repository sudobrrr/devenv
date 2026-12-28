package com.example.devenv.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.component.DataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hides the vanilla elytra wings whenever a player wears a glider, so the staff fully replaces the
 * elytra: ridden while gliding, held in hand while grounded.
 */
@Mixin(WingsLayer.class)
public abstract class WingsLayerMixin {
	@Inject(
		method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void devenv$hideElytraWings(
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int lightCoords,
		HumanoidRenderState state,
		float yRot,
		float xRot,
		CallbackInfo ci
	) {
		if (state instanceof AvatarRenderState avatar && avatar.chestEquipment.has(DataComponents.GLIDER)) {
			ci.cancel();
		}
	}
}
