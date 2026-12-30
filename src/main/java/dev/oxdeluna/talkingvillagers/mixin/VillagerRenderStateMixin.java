package dev.oxdeluna.talkingvillagers.mixin;

import dev.oxdeluna.talkingvillagers.Work;
import dev.oxdeluna.talkingvillagers.WorkPose;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Carries a villager's work from extract to drawing. */
@Mixin(VillagerRenderState.class)
abstract class VillagerRenderStateMixin implements Work.Holder {
	@Unique
	private WorkPose talkingvillagers$work;
	@Unique
	private final ItemStackRenderState talkingvillagers$right = new ItemStackRenderState();
	@Unique
	private final ItemStackRenderState talkingvillagers$left = new ItemStackRenderState();

	@Override
	public WorkPose talkingvillagers$getWork() {
		return talkingvillagers$work;
	}

	@Override
	public void talkingvillagers$setWork(WorkPose work) {
		talkingvillagers$work = work;
	}

	@Override
	public ItemStackRenderState talkingvillagers$rightItem() {
		return talkingvillagers$right;
	}

	@Override
	public ItemStackRenderState talkingvillagers$leftItem() {
		return talkingvillagers$left;
	}
}
