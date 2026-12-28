package com.example.devenv.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

/**
 * Replaces the elytra with the staff: while gliding the player rides the staff, and while grounded
 * the staff is held in an empty hand.
 *
 * <p>Layer space matches the player model: +Y is up, -Z is the direction the player faces, and the
 * origin is at the player's feet.
 */
public class StaffLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	// --- Riding pose (staff under the player's hips, nose slightly up) ---
	private static final float RIDE_HEIGHT = 0.68F;
	private static final float RIDE_FORWARD_OFFSET = 0.15F;
	private static final float RIDE_PITCH_DEGREES = 8.0F;

	// --- Held-in-hand pose (staff upright at the player's side) ---
	private static final float HAND_SCALE = 0.75F;
	/** Point along the staff (model Z) that sits in the hand; larger Z is closer to the pommel end. */
	private static final float HAND_GRIP_Z = 9.0F;

	private final StaffModel staffModel;

	public StaffLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityModelSet modelSet) {
		super(parent);
		this.staffModel = new StaffModel(modelSet.bakeLayer(StaffModel.LAYER));
	}

	@Override
	public void submit(
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int lightCoords,
		AvatarRenderState state,
		float yRot,
		float xRot
	) {
		// The staff stands in for the elytra, so it only appears when an elytra is worn.
		if (state.isInvisible || !state.chestEquipment.has(DataComponents.GLIDER)) {
			return;
		}

		if (state.isFallFlying && !state.isAutoSpinAttack) {
			submitRiddenStaff(poseStack, submitNodeCollector, lightCoords, state);
		} else {
			submitHeldStaff(poseStack, submitNodeCollector, lightCoords, state);
		}
	}

	private void submitRiddenStaff(
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int lightCoords,
		AvatarRenderState state
	) {
		float blend = state.fallFlyingScale();
		if (blend <= 0.0F) {
			return;
		}

		poseStack.pushPose();
		poseStack.translate(0.0F, RIDE_HEIGHT * blend, -RIDE_FORWARD_OFFSET * blend);
		poseStack.rotateDegrees(Axis.XP, RIDE_PITCH_DEGREES * blend);
		submitStaff(poseStack, submitNodeCollector, lightCoords, state);
		poseStack.popPose();
	}

	private void submitHeldStaff(
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int lightCoords,
		AvatarRenderState state
	) {
		HumanoidArm arm = pickFreeArm(state);
		if (arm == null) {
			return;
		}

		poseStack.pushPose();
		// Move into the hand (includes the arm's current swing/holding rotation).
		this.getParentModel().translateToHand(state, arm, poseStack);
		// translateToHand lands on the shoulder pivot, so step down the arm to the hand centre
		// (same offset the vanilla item-in-hand layer uses).
		float across = arm == HumanoidArm.RIGHT ? -1.0F : 1.0F;
		poseStack.translate(across / 16.0F, 10.0F / 16.0F, -2.0F / 16.0F);
		// Stand the staff upright: the model's -Z (head) becomes +Y.
		poseStack.rotateDegrees(Axis.XP, 90.0F);
		poseStack.scale(HAND_SCALE, HAND_SCALE, HAND_SCALE);
		// Put the grip point in the hand.
		poseStack.translate(0.0F, 0.0F, -HAND_GRIP_Z);
		submitStaff(poseStack, submitNodeCollector, lightCoords, state);
		poseStack.popPose();
	}

	/** Prefers the main hand, falls back to the off hand; returns null if both hold items. */
	private static HumanoidArm pickFreeArm(AvatarRenderState state) {
		HumanoidArm mainArm = state.mainArm;
		if (getHandStack(state, mainArm).isEmpty()) {
			return mainArm;
		}
		HumanoidArm offArm = mainArm == HumanoidArm.RIGHT ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
		return getHandStack(state, offArm).isEmpty() ? offArm : null;
	}

	private static ItemStack getHandStack(AvatarRenderState state, HumanoidArm arm) {
		return arm == HumanoidArm.RIGHT ? state.rightHandItemStack : state.leftHandItemStack;
	}

	private void submitStaff(
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int lightCoords,
		AvatarRenderState state
	) {
		submitNodeCollector.order(0).submitModel(
			this.staffModel,
			state,
			poseStack,
			RenderTypes.entityCutout(StaffModel.TEXTURE),
			lightCoords,
			OverlayTexture.NO_OVERLAY,
			-1,
			null,
			state.outlineColor
		);
	}
}
