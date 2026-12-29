package dev.oxdeluna.talkingvillagers;

/**
 * Builds a villager skin from somebody else's: the pack's (or vanilla's) villager
 * with its skin tinted brown and a voice's hair on top. Pixels are ARGB, row by
 * row, in square textures 64 pixels wide or a whole multiple of that.
 */
final class Skin {
	/** Light to deep, all clearly brown. */
	private static final int[] TONES = {0xc28e67, 0xb07c57, 0x9c6a49, 0x895a3d, 0x764c34};

	private Skin() {
	}

	/**
	 * @param base       the villager texture to start from; left untouched
	 * @param size       its width and height
	 * @param hair       a 64x64 overlay, see tools/looks.py
	 * @param freshFace  whether Fresh Animations draws the face
	 */
	static int[] compose(int[] base, int size, int[] hair, int tone, boolean adult, boolean freshFace) {
		int scale = size / 64;
		int[] skin = base.clone();
		int[] reference = reference(base, scale, adult);
		int target = TONES[tone];
		if (freshFace) {
			moveFace(skin, size, adult);
		}
		for (int i = 0; i < skin.length; i++) {
			if (isSkin(skin[i])) {
				int argb = skin[i];
				skin[i] = argb & 0xff000000
						| channel(argb >> 16, (target >> 16 & 0xff) / (float) reference[0]) << 16
						| channel(argb >> 8, (target >> 8 & 0xff) / (float) reference[1]) << 8
						| channel(argb, (target & 0xff) / (float) reference[2]);
			}
		}

		// The hair picks up the base head's mottling, so it is as grainy (or flat) as the skin.
		float average = brightness(reference[0], reference[1], reference[2]);
		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				int colour = hair[y / scale * 64 + x / scale];
				if (colour >>> 24 == 0) {
					continue;
				}
				// Pixels on the hat layer read the head pixel underneath.
				int headX = adult && x >= 32 * scale && y < 18 * scale ? x - 32 * scale : x;
				int headY = !adult && x < 32 * scale && y >= 30 * scale ? y - 30 * scale : y;
				int under = base[headY * size + headX];
				float grain = under >>> 24 == 0 ? 1
						: brightness(under >> 16 & 0xff, under >> 8 & 0xff, under & 0xff) / average;
				grain = Math.clamp(1 + (grain - 1) * 2, 0.88f, 1.1f);
				skin[y * size + x] = 0xff000000 | channel(colour >> 16, grain) << 16
						| channel(colour >> 8, grain) << 8 | channel(colour, grain);
			}
		}
		return skin;
	}

	/** Doubles the resolution, with a finer grain so the extra pixels have something to show. */
	static int[] upscale(int[] pixels, int size) {
		int[] large = new int[size * size * 4];
		for (int y = 0; y < size * 2; y++) {
			for (int x = 0; x < size * 2; x++) {
				int argb = pixels[y / 2 * size + x / 2];
				int n = x * 374761393 + y * 668265263;
				n = (n ^ n >>> 13) * 1274126177;
				float grain = 1 + (((n ^ n >>> 16) >>> 24) / 255f - 0.5f) * 0.07f;
				large[y * size * 2 + x] = argb & 0xff000000 | channel(argb >> 16, grain) << 16
						| channel(argb >> 8, grain) << 8 | channel(argb, grain);
			}
		}
		return large;
	}

	/** The average skin colour, from the sides and back of the head, which are bare. */
	private static int[] reference(int[] base, int scale, boolean adult) {
		int size = 64 * scale;
		int top = adult ? 8 : 7;
		int bottom = adult ? 18 : 15;
		long red = 0;
		long green = 0;
		long blue = 0;
		int count = 0;
		for (int y = top * scale; y < bottom * scale; y++) {
			for (int x = (adult ? 16 : 15) * scale; x < (adult ? 32 : 30) * scale; x++) {
				int argb = base[y * size + x];
				if (argb >>> 24 == 255) {
					red += argb >> 16 & 0xff;
					green += argb >> 8 & 0xff;
					blue += argb & 0xff;
					count++;
				}
			}
		}
		// A pack with nothing there gets vanilla's skin colour as its reference.
		return count == 0 ? new int[] {0xbd, 0x86, 0x6a}
				: new int[] {(int) Math.max(1, red / count), (int) Math.max(1, green / count), (int) Math.max(1, blue / count)};
	}

	/**
	 * Skin, including its shadows and the mouth: orange-brown hues that are neither
	 * grey (the tunic) nor very dark (the belt, brows).
	 */
	static boolean isSkin(int argb) {
		int red = argb >> 16 & 0xff;
		int green = argb >> 8 & 0xff;
		int blue = argb & 0xff;
		int max = Math.max(red, Math.max(green, blue));
		int range = max - Math.min(red, Math.min(green, blue));
		if (argb >>> 24 == 0 || max != red || max < 0x60 || range < max / 4) {
			return false;
		}
		float hue = 60f * (green - blue) / range;
		return hue >= 4 && hue <= 36;
	}

	/**
	 * Fresh Animations reads the eyes, brow and mouth from their own spot. A texture
	 * that only has them painted on the head gets them moved there.
	 */
	private static void moveFace(int[] skin, int size, boolean adult) {
		int scale = size / 64;
		// Where the painted face starts (brow, left end) and where the brow goes.
		int fromX = adult ? 9 : 8;
		int fromY = adult ? 13 : 11;
		int toX = adult ? 14 : 0;
		int toY = adult ? 20 : 2;
		if (skin[toY * scale * size + toX * scale] >>> 24 != 0) {
			return; // the pack already has it
		}
		int eyes = fromY + 1;
		copy(skin, size, fromX, fromY, toX, toY, 6, 1);
		copy(skin, size, fromX + 1, eyes, toX + 1, toY + 1, 1, 1); // pupils
		copy(skin, size, fromX + 4, eyes, toX + 4, toY + 1, 1, 1);
		for (int i = 0; i < 2; i++) {
			copy(skin, size, fromX, eyes, toX + i, toY + 2, 1, 1); // whites
			copy(skin, size, fromX + 5, eyes, toX + 4 + i, toY + 2, 1, 1);
		}
		copy(skin, size, fromX + 1, fromY + 3, toX + 1, toY + 3, 4, 1); // mouth
		// Plain skin where the painted face was, taken from the forehead.
		copy(skin, size, fromX, fromY - 2, fromX, fromY, 6, 1);
		copy(skin, size, fromX, fromY - 2, fromX, eyes, 6, 1);
		copy(skin, size, fromX + 1, fromY - 1, fromX + 1, fromY + 3, 4, 1);
	}

	/** Copies a block given in 64x64 coordinates. */
	private static void copy(int[] skin, int size, int fromX, int fromY, int toX, int toY, int width, int height) {
		int scale = size / 64;
		for (int y = 0; y < height * scale; y++) {
			System.arraycopy(skin, (fromY * scale + y) * size + fromX * scale,
					skin, (toY * scale + y) * size + toX * scale, width * scale);
		}
	}

	private static int channel(int value, float factor) {
		return Math.min(255, Math.round((value & 0xff) * factor));
	}

	private static float brightness(int red, int green, int blue) {
		return 0.299f * red + 0.587f * green + 0.114f * blue;
	}
}
