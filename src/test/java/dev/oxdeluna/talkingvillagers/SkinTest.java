package dev.oxdeluna.talkingvillagers;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkinTest {
	private static final int SKIN = 0xffbd866a;
	private static final int SHADOW = 0xff905e43;
	private static final int TUNIC = 0xff6a6762;
	private static final int BELT = 0xff43302b;
	private static final int BROW = 0xff332411;

	/** A plain head with a painted brow, and a bit of clothing. */
	private static int[] villager() {
		int[] base = new int[64 * 64];
		for (int y = 8; y < 18; y++) {
			Arrays.fill(base, y * 64, y * 64 + 32, SKIN);
		}
		Arrays.fill(base, 13 * 64 + 9, 13 * 64 + 15, BROW);
		base[30 * 64 + 20] = TUNIC;
		base[35 * 64 + 20] = BELT;
		base[40 * 64 + 45] = SHADOW;
		return base;
	}

	@Test
	void tintsSkinAndKeepsItsShadows() {
		int[] skin = Skin.compose(villager(), 64, new int[64 * 64], 4, true, false);
		assertEquals(0xff764c34, skin[9 * 64]);
		assertTrue((skin[40 * 64 + 45] >> 16 & 0xff) < 0x76);
		assertEquals(TUNIC, skin[30 * 64 + 20]);
		assertEquals(BELT, skin[35 * 64 + 20]);
		assertEquals(BROW, skin[13 * 64 + 9]);
	}

	@Test
	void movesThePaintedFaceForFreshAnimations() {
		int[] skin = Skin.compose(villager(), 64, new int[64 * 64], 0, true, true);
		assertEquals(BROW, skin[20 * 64 + 14]);
		assertTrue(Skin.isSkin(skin[13 * 64 + 9]));
	}

	@Test
	void laysHairOverTheSkin() {
		int[] hair = new int[64 * 64];
		hair[8 * 64 + 8] = 0xff201810;
		assertEquals(0xff201810, Skin.compose(villager(), 64, hair, 0, true, false)[8 * 64 + 8]);
		int[] large = Skin.compose(Skin.upscale(villager(), 64), 128, hair, 0, true, false);
		assertTrue(!Skin.isSkin(large[17 * 128 + 17]));
	}
}
