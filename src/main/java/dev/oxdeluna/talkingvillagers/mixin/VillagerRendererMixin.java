package dev.oxdeluna.talkingvillagers.mixin;

import dev.oxdeluna.talkingvillagers.Glances;
import dev.oxdeluna.talkingvillagers.Looks;
import dev.oxdeluna.talkingvillagers.SpeechText;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Gives villagers their own skin and lets them glance at whoever is talking. */
@Mixin(VillagerRenderer.class)
abstract class VillagerRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/npc/villager/Villager;"
			+ "Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;F)V", at = @At("TAIL"))
	private void talkingvillagers$extract(Villager villager, VillagerRenderState state, float partialTick, CallbackInfo ci) {
		((SpeechText.Holder) state).talkingvillagers$setLook(Looks.texture(villager));
		Glances.apply(villager, state, partialTick);
	}

	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;)"
			+ "Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
	private void talkingvillagers$texture(VillagerRenderState state, CallbackInfoReturnable<Identifier> cir) {
		Identifier look = ((SpeechText.Holder) state).talkingvillagers$getLook();
		if (look != null) {
			cir.setReturnValue(look);
		}
	}
}
