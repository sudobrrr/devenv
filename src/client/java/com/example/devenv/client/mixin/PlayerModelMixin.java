package com.example.devenv.client.mixin;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Poses the player model as if straddling and holding a staff while elytra flying.
 */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
	private static final float DEVENV$DEG_TO_RAD = (float) (Math.PI / 180.0);

	// Legs bent forward and spread slightly astride the staff.
	private static final float DEVENV$LEG_X_ROT = -1.0F;
	private static final float DEVENV$LEG_Z_ROT = 0.22F;

	// Arms reaching down and forward to grip the shaft in front of the hips.
	private static final float DEVENV$ARM_X_ROT = -0.78F;
	private static final float DEVENV$ARM_Y_ROT = 0.2F;

	@Inject(
		method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
		at = @At("TAIL")
	)
	private void devenv$setupStaffRidingPose(AvatarRenderState state, CallbackInfo ci) {
		if (!state.isFallFlying) {
			return;
		}

		float blend = state.fallFlyingScale();
		if (blend <= 0.0F) {
			return;
		}

		PlayerModel model = (PlayerModel) (Object) this;

		// Undo the vanilla -45 degree flight head tilt; look where the player is looking.
		model.head.xRot = Mth.lerp(blend, model.head.xRot, state.xRot * DEVENV$DEG_TO_RAD);
		model.head.yRot = Mth.lerp(blend, model.head.yRot, state.yRot * DEVENV$DEG_TO_RAD);

		model.rightLeg.xRot = Mth.lerp(blend, model.rightLeg.xRot, DEVENV$LEG_X_ROT);
		model.leftLeg.xRot = Mth.lerp(blend, model.leftLeg.xRot, DEVENV$LEG_X_ROT);
		model.rightLeg.yRot = Mth.lerp(blend, model.rightLeg.yRot, 0.0F);
		model.leftLeg.yRot = Mth.lerp(blend, model.leftLeg.yRot, 0.0F);
		model.rightLeg.zRot = Mth.lerp(blend, model.rightLeg.zRot, DEVENV$LEG_Z_ROT);
		model.leftLeg.zRot = Mth.lerp(blend, model.leftLeg.zRot, -DEVENV$LEG_Z_ROT);

		model.rightArm.xRot = Mth.lerp(blend, model.rightArm.xRot, DEVENV$ARM_X_ROT);
		model.leftArm.xRot = Mth.lerp(blend, model.leftArm.xRot, DEVENV$ARM_X_ROT);
		model.rightArm.yRot = Mth.lerp(blend, model.rightArm.yRot, -DEVENV$ARM_Y_ROT);
		model.leftArm.yRot = Mth.lerp(blend, model.leftArm.yRot, DEVENV$ARM_Y_ROT);
	}
}
