package dev.oxdeluna.talkingvillagers;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobTest {
	@Test
	void noJobSoundsLikeAFootstep() {
		for (Job job : Job.values()) {
			assertFalse(job.sound != null && job.sound.startsWith("block.") && job.sound.endsWith(".hit"), job.name());
		}
	}

	@Test
	void everyWorkingProfessionHasAJob() {
		for (String profession : new String[] {"armorer", "butcher", "cartographer", "cleric", "farmer", "fisherman",
				"fletcher", "leatherworker", "librarian", "mason", "shepherd", "toolsmith", "weaponsmith"}) {
			assertEquals(profession, Job.of(profession).name().toLowerCase());
		}
		assertNull(Job.of("nitwit"));
		assertNull(Job.of("none"));
	}

	@Test
	void theCycleLoopsWithoutJumps() {
		for (Job job : Job.values()) {
			Job.Arms start = job.sample(0);
			assertEquals(start, job.sample(job.period));
			// No tick moves an arm more than a fast hammer swing does.
			for (float t = 0; t < job.period; t++) {
				float step = Math.abs(job.sample(t + 1).right().x() - job.sample(t).right().x());
				assertTrue(step < 1f, job + " jumps at " + t);
			}
			assertTrue(job.impact < job.period, job.name());
		}
	}

	@Test
	void villagersWorkInSpellsAndOutOfStep() {
		Job.Rhythm rhythm = Job.Rhythm.of(12345);
		int working = 0;
		int total = (rhythm.work() + rhythm.rest()) * 10;
		for (long t = 0; t < total; t++) {
			working += rhythm.working(t) ? 1 : 0;
		}
		assertEquals(rhythm.work() * 10, working);
		assertNotEquals(rhythm, Job.Rhythm.of(987654321987L));
	}
}
