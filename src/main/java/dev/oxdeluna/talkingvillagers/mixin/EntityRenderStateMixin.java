package dev.oxdeluna.talkingvillagers.mixin;

import dev.oxdeluna.talkingvillagers.SpeechState;
import dev.oxdeluna.talkingvillagers.SpeechText;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Gives render states slots for what villagers are saying and wearing; null for everything else. */
@Mixin(EntityRenderState.class)
abstract class EntityRenderStateMixin implements SpeechText.Holder {
	@Unique
	private SpeechState talkingvillagers$speech;
	@Unique
	private Identifier talkingvillagers$look;

	@Override
	public SpeechState talkingvillagers$getSpeech() {
		return talkingvillagers$speech;
	}

	@Override
	public void talkingvillagers$setSpeech(SpeechState speech) {
		talkingvillagers$speech = speech;
	}

	@Override
	public Identifier talkingvillagers$getLook() {
		return talkingvillagers$look;
	}

	@Override
	public void talkingvillagers$setLook(Identifier look) {
		talkingvillagers$look = look;
	}
}
