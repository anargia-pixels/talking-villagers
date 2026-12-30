package dev.oxdeluna.talkingvillagers;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.util.Map;

/**
 * Two free arms for the villager model, hidden unless it's working. They use the
 * sleeves and hands already in every villager texture, so skins, outfits and
 * resource packs apply to them without extra files.
 */
public final class WorkArms {
	public static final String RIGHT = "talkingvillagers_right_arm";
	public static final String LEFT = "talkingvillagers_left_arm";
	/** Shoulder position in model pixels, beside the top of the body. */
	public static final float SHOULDER_X = 6;
	public static final float SHOULDER_Y = 3;
	public static final float SHOULDER_Z = -1;

	private WorkArms() {
	}

	/** Adds the arms to a freshly built villager model's parts. */
	public static void attach(Map<String, ModelPart> children) {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		for (boolean left : new boolean[] {false, true}) {
			CubeListBuilder cubes = CubeListBuilder.create().mirror(left)
					// The upper arm and sleeve, then the hand from the middle of the crossed pair.
					.texOffs(44, 22).addBox(-2, -2, -2, 4, 8, 4)
					.texOffs(42, 38).addBox(-2, 6, -2, 4, 4, 4);
			root.addOrReplaceChild(left ? LEFT : RIGHT, cubes,
					PartPose.offset(left ? SHOULDER_X : -SHOULDER_X, SHOULDER_Y, SHOULDER_Z));
		}
		ModelPart baked = LayerDefinition.create(mesh, 64, 64).bakeRoot();
		for (String name : new String[] {RIGHT, LEFT}) {
			ModelPart arm = baked.getChild(name);
			arm.visible = false;
			children.put(name, arm);
		}
	}

	/** Swaps the crossed arms for the free pair, or back. Models are shared, so both are always set. */
	public static void pose(ModelPart root, ModelPart crossed, WorkPose work) {
		crossed.visible = work == null;
		for (boolean left : new boolean[] {false, true}) {
			String name = left ? LEFT : RIGHT;
			if (!root.hasChild(name)) {
				continue;
			}
			ModelPart arm = root.getChild(name);
			arm.visible = work != null;
			if (work != null) {
				Job.Arm angles = left ? work.arms().left() : work.arms().right();
				arm.xRot = angles.x();
				arm.yRot = left ? angles.inward() : -angles.inward();
			}
		}
	}
}
