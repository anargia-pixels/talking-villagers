package dev.oxdeluna.talkingvillagers.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.oxdeluna.talkingvillagers.Looks;
import dev.oxdeluna.talkingvillagers.SpeechText;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Stops outfits painting the resource pack's skin colour over a villager's own. */
@Mixin(VillagerProfessionLayer.class)
abstract class VillagerProfessionLayerMixin {
	@WrapOperation(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;"
			+ "ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/VillagerProfessionLayer;"
					+ "renderColoredCutoutModel(Lnet/minecraft/client/model/Model;Lnet/minecraft/resources/Identifier;"
					+ "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;"
					+ "ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;II)V"))
	private void talkingvillagers$clearPackSkin(Model<?> model, Identifier texture, PoseStack pose,
			SubmitNodeCollector collector, int light, LivingEntityRenderState state, int color, int order,
			Operation<Void> original) {
		// Only villagers wearing one of our skins; zombie villagers share this layer.
		if (((SpeechText.Holder) state).talkingvillagers$getLook() != null) {
			texture = Looks.outfit(texture);
		}
		original.call(model, texture, pose, collector, light, state, color, order);
	}
}
