package dev.oxdeluna.talkingvillagers.mixin;

import dev.oxdeluna.talkingvillagers.Speech;
import dev.oxdeluna.talkingvillagers.Work;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Watches vanilla villager sounds; they're the triggers for every spoken line. */
@Mixin(SoundManager.class)
abstract class SoundManagerMixin {
	@Inject(method = "play", at = @At("HEAD"), cancellable = true)
	private void talkingvillagers$onPlay(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
		if (Work.playing()) {
			return;
		}
		Work.onSound(sound);
		if (Speech.onVanillaSound(sound)) {
			cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
		}
	}
}
