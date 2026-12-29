package dev.oxdeluna.talkingvillagers;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;

/** A nearby villager turns their head to whoever just started talking. */
public final class Glances {
	private static final double RADIUS = 6;
	private static final float TICKS = 50;
	private static final float MAX_TURN = 75;

	/** Listener entity id -> who they're looking at. Entries go stale harmlessly. */
	private static final Int2ObjectOpenHashMap<Glance> glances = new Int2ObjectOpenHashMap<>();

	private record Glance(Entity speaker, int start) {
	}

	private Glances() {
	}

	/** Picks the closest awake, silent villager. One lookup per spoken line. */
	static void start(Villager speaker) {
		glances.remove(speaker.getId());
		Villager listener = null;
		for (Villager other : speaker.level().getEntitiesOfClass(Villager.class, speaker.getBoundingBox().inflate(RADIUS),
				v -> v != speaker && v.isAlive() && !v.isSleeping() && Speech.currentText(v.getId()) == null)) {
			if (listener == null || other.distanceToSqr(speaker) < listener.distanceToSqr(speaker)) {
				listener = other;
			}
		}
		if (listener != null) {
			glances.put(listener.getId(), new Glance(speaker, listener.tickCount));
		}
	}

	static void clear() {
		glances.clear();
	}

	/** Who this villager is looking at, or null; for the game tests. */
	static Entity target(int listenerId) {
		Glance glance = glances.get(listenerId);
		return glance == null ? null : glance.speaker();
	}

	/** Turns the head in the render state only; the entity itself is untouched. */
	public static void apply(Villager listener, LivingEntityRenderState state, float partialTick) {
		Glance glance = glances.get(listener.getId());
		if (glance == null || !TalkingVillagersConfig.get().villagersGlance || !TalkingVillagersConfig.get().enabled) {
			return;
		}
		float age = listener.tickCount + partialTick - glance.start();
		Entity speaker = glance.speaker();
		if (age < 0 || age >= TICKS || speaker.isRemoved() || speaker.level() != listener.level()
				|| listener.isSleeping() || Speech.currentText(listener.getId()) != null) {
			return;
		}
		double dx = speaker.getX() - listener.getX();
		double dz = speaker.getZ() - listener.getZ();
		float turn = Mth.clamp(Mth.wrapDegrees((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f - state.bodyRot),
				-MAX_TURN, MAX_TURN);
		float pitch = (float) (-Mth.atan2(speaker.getEyeY() - listener.getEyeY(), Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG);
		float weight = Mth.clamp(Math.min(age / 6f, (TICKS - age) / 8f), 0f, 1f);
		state.yRot = Mth.rotLerp(weight, state.yRot, turn);
		state.xRot = Mth.lerp(weight, state.xRot, Mth.clamp(pitch, -30f, 30f));
	}
}
