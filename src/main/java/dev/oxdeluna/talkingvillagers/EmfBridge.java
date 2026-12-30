package dev.oxdeluna.talkingvillagers;

import net.minecraft.client.model.geom.ModelPart;
import traben.entity_model_features.EMFAnimationApi;
import traben.entity_model_features.models.parts.EMFModelPartCustom;

/**
 * Gestures and lip movement on top of Entity Model Features (which runs Fresh
 * Animations). EMF sets poses outright, so ours have to be added after it has
 * animated. Only loaded when EMF is installed.
 */
final class EmfBridge extends EMFAnimationApi.EMFAnimationHook {
	static void register() {
		try {
			EMFAnimationApi.registerAnimationHook(new EmfBridge());
		} catch (Exception | LinkageError e) {
			TalkingVillagersClient.LOGGER.warn("Couldn't hook Entity Model Features; no gestures on custom models", e);
		}
	}

	@Override
	public void onAnimationEnd(EMFAnimationApi.EMFAnimationHook.AnimationContext context, boolean flag) {
		if (context.activeState() == null
				|| !(context.activeState().vanillaState() instanceof SpeechText.Holder holder)) {
			return;
		}
		var parts = context.animatingModelRoot().getAllVanillaPartsByNameEMF();
		ModelPart arms = parts.get("arms");
		// Fresh Animations poses its own crossed arms; keep them away while the free pair works.
		if (arms != null && context.activeState().vanillaState() instanceof Work.Holder worker) {
			arms.visible = worker.talkingvillagers$getWork() == null;
		}
		SpeechState speech = holder.talkingvillagers$getSpeech();
		if (speech == null || !TalkingVillagersConfig.get().animations) {
			return;
		}
		Mood.Pose pose = speech.mood().pose(speech.ticks(), speech.remaining(), speech.mouth());
		// The face sits several levels down, so walk the whole model.
		for (ModelPart part : context.animatingModelRoot().getAllParts()) {
			if (part instanceof EMFModelPartCustom custom && custom.id.equals("EMF_mouth")) {
				open(custom, speech.mouth());
			}
		}
		ModelPart head = parts.get("head");
		if (head != null) {
			head.xRot += pose.headX();
			head.yRot += pose.headY();
			head.zRot += pose.headZ();
		}
		if (arms != null) {
			arms.xRot += pose.armsX();
		}
	}

	/** Stretches the one-pixel mouth downwards, keeping its top edge where it was. */
	private static void open(ModelPart mouth, float amount) {
		float stretch = 1 + amount * 1.8f;
		// Wider too, since the nose hides the middle of the mouth.
		mouth.xScale *= 1 + amount * 0.3f;
		mouth.yScale *= stretch;
		mouth.y -= stretch - 1;
	}
}
