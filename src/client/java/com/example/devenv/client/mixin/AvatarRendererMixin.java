package com.example.devenv.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the horizontal "superman" elytra flight rotation with an upright riding pose
 * (with a slight forward lean) while the player is gliding.
 */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
	private static final float DEVENV$RIDING_LEAN_DEGREES = 10.0F;

	@Inject(
		method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
		at = @At("TAIL")
	)
	private void devenv$applyRidingRotations(
		AvatarRenderState state,
		PoseStack poseStack,
		float bodyRot,
		float entityScale,
		CallbackInfo ci
	) {
		if (!state.isFallFlying || state.isAutoSpinAttack) {
			return;
		}

		float flyingScale = state.fallFlyingScale();
		if (flyingScale <= 0.0F) {
			return;
		}

		// Undo the vanilla prone rotations. Vanilla applies the X rotation first and the Y
		// rotation second, so undo them in reverse order.
		if (state.shouldApplyFlyingYRot) {
			poseStack.rotate(Axis.YP, -state.flyingYRot);
		}
		poseStack.rotateDegrees(Axis.XP, -flyingScale * (-90.0F - state.xRot));

		// Lean slightly forward so the player reads as riding rather than standing stiffly upright.
		poseStack.rotateDegrees(Axis.XP, -DEVENV$RIDING_LEAN_DEGREES * flyingScale);
	}
}
