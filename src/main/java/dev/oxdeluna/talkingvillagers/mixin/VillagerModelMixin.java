package dev.oxdeluna.talkingvillagers.mixin;

import dev.oxdeluna.talkingvillagers.Mood;
import dev.oxdeluna.talkingvillagers.SpeechState;
import dev.oxdeluna.talkingvillagers.SpeechText;
import dev.oxdeluna.talkingvillagers.TalkingVillagersConfig;
import dev.oxdeluna.talkingvillagers.Work;
import dev.oxdeluna.talkingvillagers.WorkArms;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Talking gestures on the vanilla model. If Entity Model Features animates this
 * model, it overwrites these and {@code EmfBridge} adds them back afterwards.
 */
@Mixin(VillagerModel.class)
abstract class VillagerModelMixin {
	@Shadow
	@Final
	private ModelPart head;
	@Shadow
	@Final
	private ModelPart arms;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void talkingvillagers$addArms(ModelPart root, CallbackInfo ci) {
		WorkArms.attach(((ModelPartAccessor) (Object) root).talkingvillagers$children());
	}

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;)V", at = @At("TAIL"))
	private void talkingvillagers$gesture(VillagerRenderState state, CallbackInfo ci) {
		WorkArms.pose(((VillagerModel) (Object) this).root(), arms, ((Work.Holder) state).talkingvillagers$getWork());
		SpeechState speech = ((SpeechText.Holder) state).talkingvillagers$getSpeech();
		if (speech == null || !TalkingVillagersConfig.get().animations) {
			return;
		}
		// The pose was reset just before this, so adding never builds up.
		Mood.Pose pose = speech.mood().pose(speech.ticks(), speech.remaining(), speech.mouth());
		head.xRot += pose.headX();
		head.yRot += pose.headY();
		head.zRot += pose.headZ();
		arms.xRot += pose.armsX();
		if (head.hasChild("nose")) {
			head.getChild("nose").xRot -= speech.mouth() * 0.3f;
		}
	}
}
