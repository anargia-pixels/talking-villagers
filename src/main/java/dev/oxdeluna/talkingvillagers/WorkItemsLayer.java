package dev.oxdeluna.talkingvillagers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Draws the tools in a working villager's hands, placed as vanilla places them for players. */
final class WorkItemsLayer extends RenderLayer<VillagerRenderState, VillagerModel> {
	/** The top of a grindstone one block ahead, in model pixels. */
	private static final Vector3f WHEEL = new Vector3f(0, 7.5f, -16);

	WorkItemsLayer(RenderLayerParent<VillagerRenderState, VillagerModel> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector collector, int light, VillagerRenderState state,
			float yRot, float xRot) {
		Work.Holder holder = (Work.Holder) state;
		WorkPose work = holder.talkingvillagers$getWork();
		if (work == null || state.isInvisible) {
			return;
		}
		if (work.job() == Job.WEAPONSMITH) {
			grind(pose, collector, light, state, holder.talkingvillagers$rightItem(), work);
		} else {
			hand(pose, collector, light, state, holder.talkingvillagers$rightItem(), work.arms().right(), false,
					work.weight());
		}
		hand(pose, collector, light, state, holder.talkingvillagers$leftItem(), work.arms().left(), true, work.weight());
	}

	/** The blade lies from the right hand across the top of the grindstone, rather than pointing up and away. */
	private static void grind(PoseStack pose, SubmitNodeCollector collector, int light, VillagerRenderState state,
			ItemStackRenderState item, WorkPose work) {
		if (item.isEmpty()) {
			return;
		}
		Job.Arm arm = work.arms().right();
		// Where the hand is: the shoulder, plus the arm turned the way the model part turns.
		Vector3f hand = new Vector3f(0, 9, 0).rotateX(arm.x()).rotateY(-arm.inward())
				.add(-WorkArms.SHOULDER_X, WorkArms.SHOULDER_Y, WorkArms.SHOULDER_Z);
		Vector3f blade = new Vector3f(WHEEL).sub(hand).normalize();
		// The flat of the blade faces up and toward the grinder's right, so it isn't seen edge-on.
		Vector3f across = new Vector3f(blade).cross(-0.7f, -0.7f, 0).normalize();
		Vector3f flat = new Vector3f(blade).cross(across);
		// A sword's picture runs from its grip, bottom left, to its tip, top right.
		Matrix3f picture = new Matrix3f(new Vector3f(1, 1, 0).normalize(), new Vector3f(-1, 1, 0).normalize(),
				new Vector3f(0, 0, 1));
		Matrix3f turn = new Matrix3f(blade, across, flat).mul(picture.transpose());

		pose.pushPose();
		pose.translate(hand.x / 16, hand.y / 16, hand.z / 16);
		pose.rotate(new Quaternionf().setFromNormalized(turn));
		float scale = work.weight() * 0.95f;
		pose.scale(scale, scale, scale);
		// Put the grip, not the middle of the picture, in the hand.
		pose.translate(0.28f, 0.28f, 0);
		item.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
		pose.popPose();
	}

	private static void hand(PoseStack pose, SubmitNodeCollector collector, int light, VillagerRenderState state,
			ItemStackRenderState item, Job.Arm arm, boolean left, float size) {
		if (item.isEmpty()) {
			return;
		}
		pose.pushPose();
		pose.translate((left ? WorkArms.SHOULDER_X : -WorkArms.SHOULDER_X) / 16f, WorkArms.SHOULDER_Y / 16f,
				WorkArms.SHOULDER_Z / 16f);
		// The same order a model part turns in.
		pose.rotate(Axis.YP, left ? arm.inward() : -arm.inward());
		pose.rotate(Axis.XP, arm.x());
		pose.rotateDegrees(Axis.XP, -90);
		pose.rotateDegrees(Axis.YP, 180);
		pose.translate((left ? -1 : 1) / 16f, 0.125f, -0.625f);
		// A little under player size, to suit a villager's build.
		float scale = size * 0.75f;
		pose.scale(scale, scale, scale);
		item.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
		pose.popPose();
	}
}
