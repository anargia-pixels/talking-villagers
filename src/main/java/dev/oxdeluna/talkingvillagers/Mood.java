package dev.oxdeluna.talkingvillagers;

/**
 * How a line feels, worked out from its category, and how that moves a villager.
 * Kept free of game classes so it's easy to test.
 */
public enum Mood {
	CHAT(0xFFE8E8E8),
	GREET(0xFF7CC36B),
	AGREE(0xFF7CC36B),
	JOY(0xFFF2C14E),
	REFUSE(0xFFF08A3C),
	PANIC(0xFFE5484D),
	HURT(0xFFE5484D),
	COLD(0xFF8FD0FF),
	WET(0xFF5EA8FF),
	SLEEPY(0xFF8B8FB0);

	/** Speech bubble border, ARGB. */
	public final int color;

	Mood(int color) {
		this.color = color;
	}

	/** Offsets to add to a villager's pose, in radians. Negative armsX raises the arms. */
	public record Pose(float headX, float headY, float headZ, float armsX) {
	}

	public static Mood of(String category) {
		if (category.endsWith("hurt") || category.equals("death")) return HURT;
		if (category.startsWith("flee_") || category.equals("ambient_danger")) return PANIC;
		if (category.endsWith("_snow")) return COLD;
		if (category.endsWith("_rain") || category.endsWith("_thunder")) return WET;
		if (category.endsWith("_night")) return SLEEPY;
		if (category.equals("no")) return REFUSE;
		if (category.equals("trade_yes")) return AGREE;
		if (category.equals("celebrate") || category.equals("cured")
				|| category.equals("greet_hero") || category.equals("greet_emerald")) return JOY;
		if (category.startsWith("greet") || category.equals("baby_greet")) return GREET;
		return CHAT;
	}

	/**
	 * @param ticks     since the line started
	 * @param remaining until the line ends
	 * @param mouth     loudness of the voice right now, 0 to 1
	 */
	public Pose pose(float ticks, float remaining, float mouth) {
		// Ease in and out so the body never snaps into or out of a gesture.
		float ease = clamp(Math.min(ticks / 4f, remaining / 5f));
		float headX = mouth * 0.14f;
		float headY = 0;
		float headZ = sin(ticks * 0.45f) * 0.04f * mouth;
		float armsX = 0;
		switch (this) {
			case CHAT -> armsX = -0.12f * mouth;
			case GREET -> {
				headX += 0.4f * pulse(ticks, 16);
				armsX = -0.3f * pulse(ticks, 20);
			}
			case AGREE -> headX += 0.3f * (pulse(ticks, 8) + pulse(ticks - 8, 8));
			case JOY -> {
				headZ += sin(ticks * 0.5f) * 0.14f;
				armsX = -0.55f * Math.abs(sin(ticks * 0.4f));
			}
			case REFUSE -> headY = sin(ticks * 0.9f) * 0.4f * clamp(1 - ticks / 30f);
			case PANIC -> {
				headY = sin(ticks * 1.9f) * 0.16f;
				headZ += sin(ticks * 2.3f) * 0.08f;
				armsX = -0.35f + sin(ticks * 2.6f) * 0.15f;
			}
			case HURT -> {
				float fade = clamp(1 - ticks / 12f);
				headX -= 0.5f * fade;
				headZ += sin(ticks * 1.4f) * 0.18f * fade;
			}
			case COLD, WET -> {
				headX += 0.14f;
				headZ += sin(ticks * 3.1f) * 0.045f;
				armsX = -0.12f - sin(ticks * 3.1f) * 0.05f;
			}
			case SLEEPY -> {
				headX += 0.24f;
				headZ += sin(ticks * 0.09f) * 0.1f;
			}
		}
		return new Pose(headX * ease, headY * ease, headZ * ease, armsX * ease);
	}

	/** A single bump from 0 up to 1 and back, over the first {@code length} ticks. */
	private static float pulse(float ticks, float length) {
		return ticks <= 0 || ticks >= length ? 0 : sin((float) Math.PI * ticks / length);
	}

	private static float sin(float value) {
		return (float) Math.sin(value);
	}

	private static float clamp(float value) {
		return Math.max(0, Math.min(1, value));
	}
}
