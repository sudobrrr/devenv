package com.example.devenv.client.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Frieren-style staff: a crimson shaft with gold fittings, a gold crescent head cradling a red
 * jeweled orb, a small gold finial and a red ribbon trailing from the neck.
 *
 * <p>Coordinates are in the riding orientation: the shaft lies along Z, the head points toward -Z
 * (the direction the player faces), +Y is up, and the crescent lies flat in the XZ plane (so it is
 * seen face-on from above/behind). For the held-in-hand rendering the staff layer rotates the whole
 * model +90 degrees around X, which stands the shaft up and makes the crescent vertical.
 */
public class StaffModel extends EntityModel<AvatarRenderState> {
	public static final ModelLayerLocation LAYER =
		new ModelLayerLocation(Identifier.fromNamespaceAndPath("devenv", "staff"), "main");
	public static final Identifier TEXTURE =
		Identifier.fromNamespaceAndPath("devenv", "textures/entity/staff.png");

	/** Z center of the red orb (and therefore of the crescent). */
	private static final float ORB_Z = -23.0F;
	/** Radius from the orb center to the middle of the crescent's cross-section. */
	private static final float CRESCENT_RADIUS = 6.5F;

	// Painted UV sheets on the 128x128 texture (see the texture layout in the texture itself).
	private static final int GOLD_U = 0;
	private static final int GOLD_V = 40;
	private static final int ORB_U = 0;
	private static final int ORB_V = 60;
	private static final int RIM_U = 36;
	private static final int RIM_V = 60;
	private static final int CLOTH_U = 78;
	private static final int CLOTH_V = 0;

	public StaffModel(ModelPart root) {
		super(root);
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// --- Crimson shaft, running through the whole length and extending well behind the rider ---
		root.addOrReplaceChild(
			"shaft",
			CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -15.0F, 2.0F, 2.0F, 30.0F),
			PartPose.ZERO
		);

		// --- Gold collar joining the shaft to the head ---
		addGold(root, "collar_wide", -2.0F, -2.0F, -17.0F, 4.0F, 4.0F, 2.0F);
		addGold(root, "collar_narrow", -1.5F, -1.5F, -19.0F, 3.0F, 3.0F, 2.0F);
		addGold(root, "collar_joint", -1.0F, -1.0F, -21.0F, 2.0F, 2.0F, 2.0F);

		// --- Gold pommel at the back end ---
		addGold(root, "pommel_band", -1.5F, -1.5F, 15.0F, 3.0F, 3.0F, 2.0F);
		addGold(root, "pommel_bulge", -2.0F, -2.0F, 17.0F, 4.0F, 4.0F, 2.0F);
		addGold(root, "pommel_band_back", -1.5F, -1.5F, 19.0F, 3.0F, 3.0F, 2.0F);
		addGold(root, "pommel_cap", -1.0F, -1.0F, 21.0F, 2.0F, 2.0F, 2.0F);

		// --- Red orb: three overlapping boxes form a faceted octagonal gem ---
		root.addOrReplaceChild(
			"orb_core",
			CubeListBuilder.create().texOffs(ORB_U, ORB_V).addBox(-3.0F, -2.5F, ORB_Z - 3.0F, 6.0F, 5.0F, 6.0F),
			PartPose.ZERO
		);
		root.addOrReplaceChild(
			"orb_wide",
			CubeListBuilder.create().texOffs(ORB_U, ORB_V).addBox(-4.0F, -2.0F, ORB_Z - 2.0F, 8.0F, 4.0F, 4.0F),
			PartPose.ZERO
		);
		root.addOrReplaceChild(
			"orb_deep",
			CubeListBuilder.create().texOffs(ORB_U, ORB_V).addBox(-2.0F, -2.0F, ORB_Z - 4.0F, 4.0F, 4.0F, 8.0F),
			PartPose.ZERO
		);

		// --- Thin gold rim framing the orb (visible as an outline from above/below) ---
		root.addOrReplaceChild(
			"orb_rim_a",
			CubeListBuilder.create().texOffs(RIM_U, RIM_V).addBox(-5.0F, -1.0F, ORB_Z - 4.0F, 10.0F, 2.0F, 8.0F),
			PartPose.ZERO
		);
		root.addOrReplaceChild(
			"orb_rim_b",
			CubeListBuilder.create().texOffs(RIM_U, RIM_V).addBox(-4.0F, -1.0F, ORB_Z - 5.0F, 8.0F, 2.0F, 10.0F),
			PartPose.ZERO
		);

		// --- Gold rods linking the orb to the crescent and the finial ---
		addGold(root, "rod_front", -0.5F, -0.5F, -32.0F, 1.0F, 1.0F, 5.0F);
		addGold(root, "pin_side", -6.0F, -0.5F, ORB_Z - 0.5F, 2.0F, 1.0F, 1.0F);

		// --- Gold finial at the front tip of the crescent ---
		addGold(root, "spike_base", -1.5F, -1.5F, ORB_Z - 10.5F, 3.0F, 3.0F, 3.0F);
		addGold(root, "spike_mid", -1.0F, -1.0F, ORB_Z - 12.5F, 2.0F, 2.0F, 2.0F);
		addGold(root, "spike_tip", -0.5F, -0.5F, ORB_Z - 13.5F, 1.0F, 1.0F, 1.0F);

		// --- Gold crescent cradling the orb. It wraps from the upper-right horn around the front,
		// the left side and the base; the opening faces +X (sideways when riding, to the side when held). ---
		int segment = 0;
		for (int i = 0; i < 12; i++) {
			float degrees = 126.0F + 19.5F * (i + 0.5F);
			addSegment(root, "crescent_" + segment++, degrees, CRESCENT_RADIUS, GOLD_U, GOLD_V, 3.0F, 3.0F, 2.0F);
		}
		// Short lower horn completing the crescent on the other side of the opening.
		addSegment(root, "horn_lower_" + segment++, 18.0F, CRESCENT_RADIUS, GOLD_U, GOLD_V, 3.0F, 3.0F, 2.0F);
		addSegment(root, "horn_lower_" + segment++, 38.0F, CRESCENT_RADIUS, GOLD_U, GOLD_V, 3.0F, 3.0F, 2.0F);

		// --- Red cloth wrap around the lower-left arc of the crescent ---
		addSegment(root, "wrap_0", 274.0F, CRESCENT_RADIUS, CLOTH_U, CLOTH_V, 3.0F, 4.0F, 3.0F);
		addSegment(root, "wrap_1", 296.0F, CRESCENT_RADIUS, CLOTH_U, CLOTH_V, 3.0F, 4.0F, 3.0F);
		addSegment(root, "wrap_2", 318.0F, CRESCENT_RADIUS, CLOTH_U, CLOTH_V, 3.0F, 4.0F, 3.0F);

		// --- Two red ribbon tails trailing back along the shaft from the wrap ---
		root.addOrReplaceChild(
			"ribbon_long",
			CubeListBuilder.create().texOffs(CLOTH_U, CLOTH_V).addBox(-7.0F, -3.0F, ORB_Z + 4.0F, 2.0F, 1.0F, 14.0F),
			PartPose.ZERO
		);
		addGold(root, "ribbon_long_tip", -7.0F, -3.0F, ORB_Z + 18.0F, 2.0F, 1.0F, 2.0F);
		root.addOrReplaceChild(
			"ribbon_short",
			CubeListBuilder.create().texOffs(CLOTH_U, CLOTH_V).addBox(-5.0F, -4.0F, ORB_Z + 5.0F, 2.0F, 1.0F, 10.0F),
			PartPose.ZERO
		);
		addGold(root, "ribbon_short_tip", -5.0F, -4.0F, ORB_Z + 15.0F, 2.0F, 1.0F, 2.0F);

		return LayerDefinition.create(mesh, 128, 128);
	}

	private static void addGold(PartDefinition root, String name, float x, float y, float z, float width, float height, float depth) {
		root.addOrReplaceChild(
			name,
			CubeListBuilder.create().texOffs(GOLD_U, GOLD_V).addBox(x, y, z, width, height, depth),
			PartPose.ZERO
		);
	}

	/**
	 * Adds a box tangent to the circle of {@code radius} around the orb center, at {@code degrees}
	 * measured from +Z (back, toward the player) toward +X (the player's side).
	 */
	private static void addSegment(
		PartDefinition root,
		String name,
		float degrees,
		float radius,
		int u,
		int v,
		float width,
		float height,
		float depth
	) {
		float radians = degrees * Mth.DEG_TO_RAD;
		float x = radius * Mth.sin(radians);
		float z = ORB_Z + radius * Mth.cos(radians);
		root.addOrReplaceChild(
			name,
			CubeListBuilder.create()
				.texOffs(u, v)
				.addBox(-width / 2.0F, -height / 2.0F, -depth / 2.0F, width, height, depth),
			PartPose.offsetAndRotation(x, 0.0F, z, 0.0F, radians, 0.0F)
		);
	}
}
