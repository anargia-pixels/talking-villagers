package dev.oxdeluna.talkingvillagers;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoodTest {
	@Test
	void categoriesMapToMoods() {
		assertEquals(Mood.PANIC, Mood.of("flee_zombie"));
		assertEquals(Mood.PANIC, Mood.of("ambient_danger"));
		assertEquals(Mood.HURT, Mood.of("baby_hurt"));
		assertEquals(Mood.SLEEPY, Mood.of("greet_night"));
		assertEquals(Mood.WET, Mood.of("greet_rain"));
		assertEquals(Mood.COLD, Mood.of("ambient_snow"));
		assertEquals(Mood.JOY, Mood.of("greet_emerald"));
		assertEquals(Mood.GREET, Mood.of("greet_farmer"));
		assertEquals(Mood.REFUSE, Mood.of("no"));
		assertEquals(Mood.CHAT, Mood.of("ambient_nitwit"));
		assertEquals(Mood.CHAT, Mood.of("work_farmer"));
	}

	@Test
	void gesturesStartAndEndAtRest() {
		for (Mood mood : Mood.values()) {
			for (Mood.Pose pose : new Mood.Pose[] {mood.pose(0, 40, 1), mood.pose(40, 0, 1)}) {
				assertEquals(0, Math.abs(pose.headX()) + Math.abs(pose.headY()) + Math.abs(pose.headZ())
						+ Math.abs(pose.armsX()), 1e-6, mood.name());
			}
		}
	}

	@Test
	void aLouderVoiceNodsFurther() {
		assertTrue(Mood.CHAT.pose(20, 20, 1).headX() > Mood.CHAT.pose(20, 20, 0.2f).headX());
	}

	@Test
	void loudnessBlendsBetweenSamples() {
		assertEquals(0f, Envelopes.level("09", 0f), 1e-6);
		assertEquals(0.5f, Envelopes.level("09", 0.05f), 1e-6);
		assertEquals(1f, Envelopes.level("09", 0.1f), 1e-6);
		assertEquals(0f, Envelopes.level("09", 5f), 1e-6);
		assertEquals(0f, Envelopes.level("", 0f), 1e-6);
	}
}
