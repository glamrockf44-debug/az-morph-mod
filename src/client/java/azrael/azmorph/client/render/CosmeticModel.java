package azrael.azmorph.client.render;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;

/**
 * A copy of the player skeleton with no cubes of its own, plus one set of simple cuboid cosmetics
 * attached to the head or body. Because it is a PlayerModel it follows the player's pose and the AZ Morph sliders.
 */
public class CosmeticModel extends PlayerModel {
	public enum Kind { CAT_EARS, TAIL, WINGS }

	private final Kind kind;
	private final ModelPart a;
	private final ModelPart b;

	private CosmeticModel(ModelPart root, Kind kind) {
		super(root, false);
		this.kind = kind;
		switch (kind) {
			case CAT_EARS -> { a = this.head.getChild("left_cat_ear"); b = this.head.getChild("right_cat_ear"); }
			case TAIL -> { a = this.body.getChild("tail"); b = a.getChild("tail_tip"); }
			default -> { a = this.body.getChild("left_wing"); b = this.body.getChild("right_wing"); }
		}
	}

	public static CosmeticModel create(Kind kind) {
		MeshDefinition mesh = PlayerModel.createMesh(CubeDeformation.NONE, false);
		PartDefinition root = mesh.getRoot().clearRecursively();
		PartDefinition head = root.getChild("head");
		PartDefinition body = root.getChild("body");
		switch (kind) {
			case CAT_EARS -> {
				CubeListBuilder ear = CubeListBuilder.create().texOffs(0, 0)
					.addBox(-1.5f, -2.0f, -0.5f, 3.0f, 2.0f, 1.0f)
					.addBox(-1.0f, -3.0f, -0.5f, 2.0f, 1.0f, 1.0f)
					.addBox(-0.5f, -4.0f, -0.5f, 1.0f, 1.0f, 1.0f);
				head.addOrReplaceChild("left_cat_ear", ear, PartPose.offsetAndRotation(2.6f, -7.9f, -0.5f, 0.0f, 0.0f, 0.18f));
				head.addOrReplaceChild("right_cat_ear", ear, PartPose.offsetAndRotation(-2.6f, -7.9f, -0.5f, 0.0f, 0.0f, -0.18f));
			}
			case TAIL -> {
				PartDefinition tail = body.addOrReplaceChild("tail",
					CubeListBuilder.create().texOffs(0, 0).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 6.0f),
					PartPose.offsetAndRotation(0.0f, 10.5f, 1.5f, -0.15f, 0.0f, 0.0f));
				tail.addOrReplaceChild("tail_tip",
					CubeListBuilder.create().texOffs(0, 0).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 5.0f),
					PartPose.offsetAndRotation(0.0f, 0.0f, 5.5f, 0.75f, 0.0f, 0.0f));
			}
			case WINGS -> {
				CubeListBuilder left = CubeListBuilder.create().texOffs(0, 0)
					.addBox(0.0f, 0.0f, 0.0f, 10.0f, 5.0f, 1.0f)
					.addBox(0.0f, 5.0f, 0.0f, 8.0f, 4.0f, 1.0f)
					.addBox(0.0f, 9.0f, 0.0f, 5.0f, 3.0f, 1.0f);
				CubeListBuilder right = CubeListBuilder.create().texOffs(0, 0)
					.addBox(-10.0f, 0.0f, 0.0f, 10.0f, 5.0f, 1.0f)
					.addBox(-8.0f, 5.0f, 0.0f, 8.0f, 4.0f, 1.0f)
					.addBox(-5.0f, 9.0f, 0.0f, 5.0f, 3.0f, 1.0f);
				body.addOrReplaceChild("left_wing", left, PartPose.offset(1.0f, 1.0f, 2.2f));
				body.addOrReplaceChild("right_wing", right, PartPose.offset(-1.0f, 1.0f, 2.2f));
			}
		}
		ModelPart baked = LayerDefinition.create(mesh, 16, 16).bakeRoot();
		return new CosmeticModel(baked, kind);
	}

	@Override
	public void setupAnim(AvatarRenderState state) {
		super.setupAnim(state);
		float t = state.ageInTicks;
		float walk = Math.min(state.walkAnimationSpeed, 1.0f);
		switch (kind) {
			case CAT_EARS -> {
				float twitch = Mth.sin(t * 0.07f) > 0.97f ? 0.12f : 0.0f;
				a.zRot = 0.18f + twitch;
				b.zRot = -0.18f;
			}
			case TAIL -> {
				a.yRot = Mth.sin(t * 0.12f) * 0.25f + Mth.sin(state.walkAnimationPos * 0.6662f) * 0.35f * walk;
				a.xRot = -0.15f + (state.isCrouching ? 0.35f : 0.0f) + walk * 0.3f;
				b.xRot = 0.75f + Mth.sin(t * 0.09f) * 0.12f;
			}
			case WINGS -> {
				float flap = Mth.sin(t * 0.15f) * 0.12f + walk * Mth.sin(t * 0.6f) * 0.2f;
				a.yRot = -0.45f - flap;
				b.yRot = 0.45f + flap;
				a.zRot = -0.05f;
				b.zRot = 0.05f;
			}
		}
	}
}
