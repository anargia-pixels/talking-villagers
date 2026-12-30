package dev.oxdeluna.talkingvillagers;

/**
 * What working looks like for each profession: what's in each hand, how the arms
 * move over one cycle, and what flies off the block. Kept free of game classes so
 * it's easy to test.
 */
public enum Job {
	/** Both hands draw the blade back and forth across the wheel. */
	WEAPONSMITH("grindstone", "iron_sword", null, 16, Spark.GRIND, "block.grindstone.use", true, 4,
			// ticks, right raise, right inward, left raise, left inward (degrees)
			f(0, 55, 24, 72, 22), f(8, 88, 18, 98, 20)),
	TOOLSMITH("smithing_table", "mace", "iron_ingot", 20, Spark.CRIT, "block.anvil.land", true, 10,
			f(0, 72, 5, 55, 20), f(7, 170, 5, 55, 20), f(10, 48, 12, 55, 20), f(13, 72, 8, 55, 20)),
	ARMORER("blast_furnace", "iron_ingot", null, 36, Spark.SMOKE, "block.blastfurnace.fire_crackle", false, 12,
			f(0, 68, 15, 40, 25), f(10, 82, 15, 45, 25), f(17, 82, -8, 45, 25), f(24, 82, 28, 45, 25), f(31, 102, 10, 40, 25)),
	/** Tipping scraps into the composter. */
	FARMER("composter", "wheat", null, 22, Spark.NONE, "block.composter.fill_success", false, 14,
			f(0, 45, 28, 45, 28), f(8, 108, 22, 98, 22), f(14, 55, 22, 55, 22)),
	/** Sowing, when the game says a seed just went in. */
	PLANT(null, "wheat_seeds", null, 18, Spark.NONE, null, false, 9,
			f(0, 55, 15, 30, 15), f(9, 22, 0, 30, 15), f(13, 40, -18, 30, 15)),
	/** Scattering bone meal. */
	BONEMEAL(null, "bone_meal", null, 16, Spark.NONE, null, false, 7,
			f(0, 45, 30, 35, 25), f(6, 92, 8, 35, 25), f(10, 68, -22, 35, 25)),
	LIBRARIAN("lectern", "feather", null, 40, Spark.NONE, "item.book.page_turn", false, 30,
			f(0, 62, 15, 62, 25), f(6, 68, 24, 62, 25), f(12, 63, 6, 62, 25), f(18, 68, 24, 62, 25),
			f(24, 63, 8, 62, 25), f(30, 66, 15, 88, -5), f(35, 62, 15, 68, 30)),
	CARTOGRAPHER("cartography_table", "feather", "map", 34, Spark.NONE, "ui.cartography_table.take_result", false, 28,
			f(0, 66, 30, 58, 18), f(10, 70, -6, 58, 18), f(22, 70, 42, 58, 18), f(28, 60, 20, 88, 12)),
	CLERIC("brewing_stand", "potion", "glass_bottle", 28, Spark.WITCH, "block.brewing_stand.brew", false, 16,
			f(0, 55, 12, 45, 22), f(10, 100, 10, 55, 22), f(16, 82, 32, 62, 22)),
	BUTCHER("smoker", "beef", null, 30, Spark.SMOKE, "block.smoker.smoke", false, 14,
			f(0, 52, 10, 40, 20), f(10, 78, 16, 40, 20), f(15, 68, -12, 40, 20), f(20, 84, 16, 40, 20)),
	MASON("stonecutter", "cobblestone", null, 26, Spark.STONE, "ui.stonecutter.take_result", true, 12,
			f(0, 58, 24, 58, 24), f(6, 72, 24, 70, 24), f(9, 66, 30, 66, 30), f(12, 78, 22, 76, 22),
			f(15, 68, 30, 68, 30), f(18, 78, 22, 76, 22)),
	FLETCHER("fletching_table", "feather", "arrow", 24, Spark.NONE, "entity.villager.work_fletcher", false, 9,
			f(0, 72, 28, 62, 30), f(9, 60, 44, 62, 30), f(14, 76, 20, 62, 30), f(19, 70, 26, 96, 12)),
	LEATHERWORKER("cauldron", "leather", "leather", 28, Spark.SPLASH, "entity.villager.work_leatherworker", false, 11,
			f(0, 72, 18, 72, 18), f(11, 44, 18, 44, 18), f(18, 84, 24, 78, 24), f(22, 84, 42, 78, 42)),
	FISHERMAN("barrel", "cod", null, 26, Spark.SPLASH, "block.barrel.open", false, 8,
			f(0, 55, 15, 45, 25), f(8, 36, 15, 40, 25), f(16, 100, 8, 55, 25)),
	SHEPHERD("loom", "white_wool", null, 22, Spark.NONE, "ui.loom.take_result", false, 11,
			f(0, 70, 36, 55, 4), f(11, 62, -12, 70, 40));

	/** What comes off the work on each cycle. */
	public enum Spark { NONE, CRIT, GRIND, SMOKE, WITCH, SPLASH, STONE }

	/** One arm's angles in radians: negative x lifts it forward, {@code inward} turns it to the chest. */
	public record Arm(float x, float inward) {
		public Arm lerp(Arm to, float amount) {
			return new Arm(x + (to.x - x) * amount, inward + (to.inward - inward) * amount);
		}
	}

	public record Arms(Arm right, Arm left) {
		public Arms lerp(Arms to, float amount) {
			return new Arms(right.lerp(to.right, amount), left.lerp(to.left, amount));
		}
	}

	private record Frame(float tick, Arms arms) {
	}

	/** Where separate arms sit when they stand in for the crossed pair. */
	public static final Arms FOLDED = new Arms(arm(43, 30), arm(43, 30));

	/** The job-site block's id, or null for work that only an event starts. */
	public final String block;
	/** Item ids in the right and left hand; null for an empty hand. */
	public final String right;
	public final String left;
	/** Length of one cycle in ticks. */
	public final int period;
	public final Spark spark;
	/**
	 * Sound id, or null to stay silent. Check what an id plays before using it:
	 * vanilla's {@code block.*.hit} events are footsteps.
	 */
	public final String sound;
	/** Whether the sound lands on every cycle, like a hammer, or once per spell of work. */
	public final boolean everyStroke;
	/** Tick within the cycle when the work lands. */
	public final int impact;
	private final Frame[] frames;

	Job(String block, String right, String left, int period, Spark spark, String sound, boolean everyStroke, int impact,
			Frame... frames) {
		this.block = block;
		this.right = right;
		this.left = left;
		this.period = period;
		this.spark = spark;
		this.sound = sound;
		this.everyStroke = everyStroke;
		this.impact = impact;
		this.frames = frames;
	}

	private static Arm arm(float raise, float inward) {
		return new Arm((float) Math.toRadians(-raise), (float) Math.toRadians(inward));
	}

	private static Frame f(float tick, float rightRaise, float rightIn, float leftRaise, float leftIn) {
		// Held low enough that tools don't hide the face.
		return new Frame(tick, new Arms(arm(rightRaise * 0.8f, rightIn), arm(leftRaise * 0.8f, leftIn)));
	}

	/** The arms {@code ticks} into the work; repeats every {@link #period}, easing between frames. */
	public Arms sample(float ticks) {
		float t = ticks % period;
		if (t < 0) {
			t += period;
		}
		int i = frames.length - 1;
		while (i > 0 && frames[i].tick() > t) {
			i--;
		}
		Frame from = frames[i];
		boolean last = i == frames.length - 1;
		Frame to = frames[last ? 0 : i + 1];
		float span = (last ? period : to.tick()) - from.tick();
		float amount = (t - from.tick()) / span;
		return from.arms().lerp(to.arms(), amount * amount * (3 - 2 * amount));
	}

	/** The work done at a profession's job block; null for those with none. */
	public static Job of(String profession) {
		for (Job job : values()) {
			if (job.block != null && job.name().equalsIgnoreCase(profession)) {
				return job;
			}
		}
		return null;
	}

	/** Each villager's own rhythm: how long it works, rests, and how fast it goes. */
	public record Rhythm(int work, int rest, int offset, float tempo) {
		public static Rhythm of(long hash) {
			int work = 80 + (int) Math.floorMod(hash, 90L);
			int rest = 50 + (int) Math.floorMod(hash >>> 8, 130L);
			return new Rhythm(work, rest, (int) Math.floorMod(hash >>> 16, (long) (work + rest)),
					0.85f + Math.floorMod(hash >>> 24, 31L) / 100f);
		}

		public boolean working(long time) {
			return Math.floorMod(time + offset, (long) (work + rest)) < work;
		}
	}
}
