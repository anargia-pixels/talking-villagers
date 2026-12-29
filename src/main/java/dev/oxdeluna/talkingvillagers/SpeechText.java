package dev.oxdeluna.talkingvillagers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;

import java.util.List;

/**
 * Draws what a villager is saying above its head, in a bubble coloured by mood
 * (or bare, nametag-style, if bubbles are off). It's separate text placed above
 * any existing name, so named villagers keep their names.
 */
public final class SpeechText {
	/** Same world-to-text scale vanilla uses for nametags. */
	private static final float SCALE = 0.025f;
	private static final int MAX_WIDTH = 160;
	private static final int ROW_HEIGHT = 10;
	/** Lift the text above a nametag when there is one: one text row, plus a gap. */
	private static final double NAME_CLEARANCE = (ROW_HEIGHT + 2) * SCALE;

	/** Bubble space around the words, and how far the tail hangs, in font pixels. */
	private static final int PADDING = 3;
	private static final int TAIL = 4;
	private static final int FILL = 0xF01C1A19;
	private static final float POP_TICKS = 5;

	/** Implemented on EntityRenderState by a mixin, to carry things from extract to drawing. */
	public interface Holder {
		SpeechState talkingvillagers$getSpeech();

		void talkingvillagers$setSpeech(SpeechState speech);

		Identifier talkingvillagers$getLook();

		void talkingvillagers$setLook(Identifier look);
	}

	private SpeechText() {
	}

	/** Called for every entity when its render state is filled in. */
	public static void extract(Entity entity, EntityRenderState state, float partialTick) {
		Holder holder = (Holder) state;
		SpeechState speech = null;
		if (entity instanceof Villager villager && TalkingVillagersConfig.get().enabled) {
			speech = Speech.current(villager, partialTick);
		}
		holder.talkingvillagers$setSpeech(speech);
	}

	public static void submit(EntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		SpeechState speech = ((Holder) state).talkingvillagers$getSpeech();
		TalkingVillagersConfig config = TalkingVillagersConfig.get();
		if (speech == null || state.isInvisible || !config.showSpeechText
				|| state.distanceToCameraSq > (double) config.speechTextDistance * config.speechTextDistance) {
			return;
		}
		Font font = Minecraft.getInstance().font;
		List<FormattedCharSequence> rows = font.split(speech.text(), MAX_WIDTH);
		boolean bubble = config.speechBubble;
		// Vanilla draws nametags half a block above the attachment point (the top of the head).
		double y = (state.nameTagAttachment != null ? state.nameTagAttachment.y : state.boundingBoxHeight) + 0.5;
		if (state.nameTag != null) {
			y += NAME_CLEARANCE;
		}
		if (bubble) {
			y += (PADDING + TAIL) * SCALE;
		}
		int light = LightCoordsUtil.lightCoordsWithEmission(state.lightCoords, 2);

		pose.pushPose();
		pose.translate(0, y, 0);
		pose.rotate(camera.orientation);
		float size = SCALE;
		if (bubble) {
			// Pop in: grow from small, slightly overshooting.
			float t = Math.min(1f, speech.ticks() / POP_TICKS) - 1f;
			size *= 0.55f + 0.45f * (1f + 2.7f * t * t * t + 1.7f * t * t);
		}
		pose.scale(size, -size, size);
		if (bubble) {
			if (speech.mood() == Mood.PANIC || speech.mood() == Mood.HURT) {
				pose.translate((float) Math.sin(speech.ticks() * 2.7f) * 1.2f, 0, 0);
			}
			int width = 0;
			for (FormattedCharSequence row : rows) {
				width = Math.max(width, font.width(row));
			}
			bubble(pose, collector, width / 2f + PADDING + 1, -(rows.size() - 1) * ROW_HEIGHT - PADDING,
					ROW_HEIGHT - 1 + PADDING, speech.mood().color, light);
			// Lift the words off the bubble so they never flicker into it.
			pose.translate(0, 0, 0.06f);
		}
		// Bottom row sits where a nametag would; earlier rows stack upward.
		for (int i = 0; i < rows.size(); i++) {
			FormattedCharSequence row = rows.get(i);
			float rowY = (i - rows.size() + 1) * ROW_HEIGHT;
			collector.submitText(pose, -font.width(row) / 2f, rowY, row, !bubble, Font.DisplayMode.NORMAL,
					light, 0xFFFFFFFF, 0, 0);
		}
		pose.popPose();
	}

	/** A pixel bubble with clipped corners and a tail, built from rectangles that don't overlap. */
	private static void bubble(PoseStack pose, SubmitNodeCollector collector, float half, float top, float bottom,
			int border, int light) {
		// Border.
		rect(pose, collector, -half + 1, top - 1, half - 1, top, border, light);
		rect(pose, collector, -half + 1, bottom, -3, bottom + 1, border, light);
		rect(pose, collector, 3, bottom, half - 1, bottom + 1, border, light);
		rect(pose, collector, -half - 1, top + 1, -half, bottom - 1, border, light);
		rect(pose, collector, half, top + 1, half + 1, bottom - 1, border, light);
		rect(pose, collector, -half, top, -half + 1, top + 1, border, light);
		rect(pose, collector, half - 1, top, half, top + 1, border, light);
		rect(pose, collector, -half, bottom - 1, -half + 1, bottom, border, light);
		rect(pose, collector, half - 1, bottom - 1, half, bottom, border, light);
		// Fill, around those inner corner pixels.
		rect(pose, collector, -half + 1, top, half - 1, top + 1, FILL, light);
		rect(pose, collector, -half, top + 1, half, bottom - 1, FILL, light);
		rect(pose, collector, -half + 1, bottom - 1, half - 1, bottom, FILL, light);
		// Tail.
		rect(pose, collector, -3, bottom, 3, bottom + 1, FILL, light);
		for (int step = 1; step < TAIL; step++) {
			int reach = TAIL - step;
			rect(pose, collector, -reach, bottom + step, reach, bottom + step + 1, FILL, light);
			rect(pose, collector, -reach - 1, bottom + step, -reach, bottom + step + 1, border, light);
			rect(pose, collector, reach, bottom + step, reach + 1, bottom + step + 1, border, light);
		}
		rect(pose, collector, -1, bottom + TAIL, 1, bottom + TAIL + 1, border, light);
	}

	private static void rect(PoseStack pose, SubmitNodeCollector collector, float x0, float y0, float x1, float y1,
			int color, int light) {
		collector.submitTextBackground(pose, x0, y0, x1, y1, color, Font.DisplayMode.NORMAL, light);
	}
}
