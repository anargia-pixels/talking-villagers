package dev.oxdeluna.talkingvillagers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Makes villagers look busy. The server never says who is working, so it's read
 * from what the client can see: standing still beside the job block in work hours,
 * or a sound that only work makes. Only the picture changes; nothing on the
 * server moves. All of it runs while a villager is being drawn.
 */
public final class Work {
	private static final long WORK_FROM = 2000;
	private static final long WORK_UNTIL = 9000;
	private static final int SCAN_EVERY = 20;
	private static final int STILL_TICKS = 10;
	private static final float UNFOLD_TICKS = 8;
	/** How long a sound keeps a villager at it. */
	private static final int EVENT_TICKS = 70;
	private static final float QUIET = 0.25f;

	/** Implemented on VillagerRenderState by a mixin. */
	public interface Holder {
		WorkPose talkingvillagers$getWork();

		void talkingvillagers$setWork(WorkPose work);

		ItemStackRenderState talkingvillagers$rightItem();

		ItemStackRenderState talkingvillagers$leftItem();
	}

	private static final class Worker {
		private BlockPos block;
		private Job blockJob;
		private long nextScan;
		private double x;
		private double z;
		private long movedAt = Long.MIN_VALUE / 2;
		private long time = Long.MIN_VALUE / 2;
		private float weight;
		private float lastFrame;
		private Job job;
		private float clock;
		private Job event;
		private BlockPos eventBlock;
		private long eventUntil;
		private long lastStroke = -1;
		private long sparked;
		private boolean heard;
	}

	/** Weak so villagers that unload are forgotten on their own. */
	private static final Map<Villager, Worker> workers = new WeakHashMap<>();

	/** True while one of our own work sounds starts, so the hooks don't take it for the game's. */
	private static boolean playing;

	private Work() {
	}

	public static boolean playing() {
		return playing;
	}

	static void clear() {
		workers.clear();
	}

	/** What this villager is visibly doing, or null; for the game tests. */
	static Job job(Villager villager) {
		Worker worker = workers.get(villager);
		return worker == null || worker.weight <= 0 ? null : worker.job;
	}

	/** Called while a villager's render state is filled in. */
	public static void extract(Villager villager, VillagerRenderState state, float partialTick, ItemModelResolver items) {
		Holder holder = (Holder) state;
		holder.talkingvillagers$setWork(null);
		TalkingVillagersConfig config = TalkingVillagersConfig.get();
		if (!(villager.level() instanceof ClientLevel level) || villager.isBaby()) {
			return;
		}
		Worker worker = workers.computeIfAbsent(villager, v -> new Worker());
		if (!config.enabled || !config.workAnimations) {
			worker.weight = 0;
			return;
		}

		long now = level.getGameTime();
		float frame = now + partialTick;
		track(villager, level, worker, now);
		Job wanted = wanted(villager, state, level, worker, now);

		float passed = Mth.clamp(frame - worker.lastFrame, 0, 5);
		worker.lastFrame = frame;
		if (wanted != null && (worker.job == wanted || worker.weight <= 0)) {
			if (worker.job != wanted || worker.weight <= 0) {
				worker.clock = 0;
				worker.lastStroke = -1;
			}
			worker.job = wanted;
			worker.weight = Math.min(1, worker.weight + passed / UNFOLD_TICKS);
		} else {
			// Fold away before changing jobs; drop at once when something is wrong.
			boolean startled = villager.hurtTime > 0 || startled(state);
			worker.weight = Math.max(0, worker.weight - passed / (startled ? 2 : UNFOLD_TICKS));
			if (worker.weight <= 0) {
				worker.heard = false;
			}
		}
		if (worker.weight <= 0 || worker.job == null) {
			return;
		}

		Job job = worker.job;
		Job.Rhythm rhythm = Job.Rhythm.of(Speech.hash(villager.getUUID()));
		worker.clock += passed * rhythm.tempo();
		float eased = worker.weight * worker.weight * (3 - 2 * worker.weight);
		Job.Arms arms = Job.FOLDED.lerp(job.sample(worker.clock), eased);
		holder.talkingvillagers$setWork(new WorkPose(job, eased, arms));

		// The blade being ground is placed by hand, so it takes the bare item.
		hold(items, holder.talkingvillagers$rightItem(), job.right, villager,
				job == Job.WEAPONSMITH ? ItemDisplayContext.NONE : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
		hold(items, holder.talkingvillagers$leftItem(), job.left, villager, ItemDisplayContext.THIRD_PERSON_LEFT_HAND);
		// Whatever the server put in the crossed arms is in the right hand now.
		state.heldItem.clear();

		BlockPos block = worker.event != null && worker.eventBlock != null ? worker.eventBlock : worker.block;
		if (block != null) {
			double dx = block.getX() + 0.5 - villager.getX();
			double dz = block.getZ() + 0.5 - villager.getZ();
			if (dx * dx + dz * dz > 0.04) {
				float toBlock = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
				state.bodyRot = Mth.rotLerp(eased, state.bodyRot, toBlock);
			}
			state.yRot = Mth.lerp(eased, state.yRot, 0);
			state.xRot = Mth.lerp(eased, state.xRot, job == Job.PLANT ? 38 : 22);
			if (worker.weight >= 1) {
				stroke(level, villager, worker, job, block, config);
				if (job == Job.WEAPONSMITH && now != worker.sparked) {
					worker.sparked = now;
					grind(villager, state.bodyRot);
				}
			}
		}
	}

	private static boolean startled(VillagerRenderState state) {
		SpeechState speech = ((SpeechText.Holder) state).talkingvillagers$getSpeech();
		return speech != null && (speech.mood() == Mood.HURT || speech.mood() == Mood.PANIC);
	}

	/** Notes whether the villager has stood still, and finds its job block now and then. */
	private static void track(Villager villager, ClientLevel level, Worker worker, long now) {
		if (now == worker.time) {
			return;
		}
		double dx = villager.getX() - worker.x;
		double dz = villager.getZ() - worker.z;
		double allowed = 0.02 * Math.max(1, Math.min(now - worker.time, 20));
		if (dx * dx + dz * dz > allowed * allowed) {
			worker.movedAt = now;
		}
		worker.x = villager.getX();
		worker.z = villager.getZ();
		worker.time = now;

		if (now >= worker.nextScan) {
			// Spread the looking-around of a whole village over different ticks.
			worker.nextScan = now + SCAN_EVERY + Math.floorMod(villager.getId(), 7);
			Job job = villager.getVillagerData().profession().unwrapKey()
					.map(key -> Job.of(key.identifier().getPath())).orElse(null);
			worker.blockJob = job;
			worker.block = job == null ? null : find(villager, level, job);
		}
	}

	private static BlockPos find(Villager villager, ClientLevel level, Job job) {
		Block block = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(job.block));
		BlockPos feet = BlockPos.containing(villager.getX(), villager.getY() + 0.2, villager.getZ());
		BlockPos best = null;
		double bestDistance = 1.8 * 1.8;
		for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-2, 0, -2), feet.offset(2, 1, 2))) {
			Block found = level.getBlockState(pos).getBlock();
			// A filled cauldron is a different block from an empty one.
			if (found != block && !(block == Blocks.CAULDRON && found instanceof AbstractCauldronBlock)) {
				continue;
			}
			double dx = pos.getX() + 0.5 - villager.getX();
			double dz = pos.getZ() + 0.5 - villager.getZ();
			if (dx * dx + dz * dz < bestDistance) {
				bestDistance = dx * dx + dz * dz;
				best = pos.immutable();
			}
		}
		return best;
	}

	private static Job wanted(Villager villager, VillagerRenderState state, ClientLevel level, Worker worker, long now) {
		if (worker.event != null && now >= worker.eventUntil) {
			worker.event = null;
			worker.eventBlock = null;
		}
		SpeechState speech = ((SpeechText.Holder) state).talkingvillagers$getSpeech();
		// Chatting over the work is fine; greeting, refusing or panicking stops it.
		if (villager.isSleeping() || villager.isPassenger() || villager.hurtTime > 0 || state.isUnhappy
				|| speech != null && speech.mood() != Mood.CHAT) {
			return null;
		}
		// An offered trade stays in the crossed arms, where the player can see it.
		ItemStack held = villager.getMainHandItem();
		if (!held.isEmpty() && !held.is(Items.BONE_MEAL)) {
			return null;
		}
		boolean still = now - worker.movedAt >= STILL_TICKS;
		if (held.is(Items.BONE_MEAL)) {
			return still ? Job.BONEMEAL : null;
		}
		if (worker.event != null) {
			return now - worker.movedAt >= 2 ? worker.event : null;
		}
		long clock = Math.floorMod(level.getOverworldClockTime(), 24000L);
		if (!still || worker.block == null || clock < WORK_FROM || clock >= WORK_UNTIL) {
			return null;
		}
		return Job.Rhythm.of(Speech.hash(villager.getUUID())).working(now) ? worker.blockJob : null;
	}

	private static void hold(ItemModelResolver resolver, ItemStackRenderState into, String id, Villager villager,
			ItemDisplayContext context) {
		if (id == null) {
			into.clear();
			return;
		}
		ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(id)));
		resolver.updateForLiving(into, stack, context, villager);
	}

	/** Sparks and a tap when the work lands. */
	private static void stroke(ClientLevel level, Villager villager, Worker worker, Job job, BlockPos block,
			TalkingVillagersConfig config) {
		long stroke = (long) Math.floor((worker.clock - job.impact) / job.period);
		if (stroke < 0 || stroke == worker.lastStroke) {
			return;
		}
		worker.lastStroke = stroke;
		double x = block.getX() + 0.5;
		double y = block.getY() + 1.02;
		double z = block.getZ() + 0.5;
		// Toward the villager's side of the block, where its hands are.
		x += (villager.getX() - x) * 0.3;
		z += (villager.getZ() - z) * 0.3;

		if (job.spark == Job.Spark.CRIT) {
			var random = villager.getRandom();
			for (int i = 0; i < 6; i++) {
				spark(x, y, z, (random.nextFloat() - 0.5f) * 0.7f, 0.2 + random.nextFloat() * 0.3f,
						(random.nextFloat() - 0.5f) * 0.7f, random.nextFloat());
			}
		}
		ParticleOptions particle = switch (job.spark) {
			case NONE, CRIT, GRIND -> null;
			case SMOKE -> ParticleTypes.SMOKE;
			case WITCH -> ParticleTypes.WITCH;
			case SPLASH -> ParticleTypes.SPLASH;
			case STONE -> new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState());
		};
		if (particle != null) {
			var random = villager.getRandom();
			int count = job.spark == Job.Spark.SMOKE || job.spark == Job.Spark.WITCH ? 2 : 5;
			for (int i = 0; i < count; i++) {
				level.addParticle(particle, x + (random.nextFloat() - 0.5f) * 0.3f, y, z + (random.nextFloat() - 0.5f) * 0.3f,
						(random.nextFloat() - 0.5f) * 0.24f, 0.02,
						(random.nextFloat() - 0.5f) * 0.24f);
			}
		}
		if (config.workSounds && job.sound != null && (job.everyStroke || !worker.heard)) {
			worker.heard = true;
			playing = true;
			try {
				level.playLocalSound(x, y, z, SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace(job.sound)),
						SoundSource.BLOCKS, QUIET, 0.9f + villager.getRandom().nextFloat() * 0.2f, false);
			} finally {
				playing = false;
			}
		}
	}

	/** A steady spray from where the blade meets the wheel, thrown past it and out to the sides. */
	private static void grind(Villager villager, float bodyRot) {
		float yaw = bodyRot * Mth.DEG_TO_RAD;
		double forwardX = -Mth.sin(yaw);
		double forwardZ = Mth.cos(yaw);
		double x = villager.getX() + forwardX * 0.85;
		double y = villager.getY() + 1.0;
		double z = villager.getZ() + forwardZ * 0.85;
		var random = villager.getRandom();
		for (int i = 0; i < 3; i++) {
			double out = 0.15 + random.nextFloat() * 0.45;
			double side = (random.nextFloat() - 0.5f) * 1.1;
			spark(x, y, z, forwardX * out - forwardZ * side, 0.05 + random.nextFloat() * 0.45,
					forwardZ * out + forwardX * side, random.nextFloat());
		}
	}

	/** Vanilla's critical-hit fleck, dyed the orange of hot metal. */
	private static void spark(double x, double y, double z, double vx, double vy, double vz, float heat) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.options.particles().get() == ParticleStatus.MINIMAL) {
			return;
		}
		if (minecraft.particleEngine.createParticle(ParticleTypes.CRIT, x, y, z, vx, vy, vz)
				instanceof SingleQuadParticle fleck) {
			fleck.setColor(1, 0.5f + heat * 0.45f, 0.05f + heat * 0.25f);
			fleck.scale(0.55f);
		}
	}

	/** Sounds only work makes: they start the matching motion at once, whatever the hour. */
	public static void onSound(SoundInstance sound) {
		Identifier id = sound.getIdentifier();
		if (!id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)) {
			return;
		}
		Job event = switch (id.getPath()) {
			case "block.composter.fill", "block.composter.fill_success" -> Job.FARMER;
			case "item.crop.plant" -> Job.PLANT;
			case "item.bone_meal.use" -> Job.BONEMEAL;
			default -> null;
		};
		String work = id.getPath().startsWith("entity.villager.work_")
				? id.getPath().substring("entity.villager.work_".length()) : null;
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null || event == null && work == null) {
			return;
		}
		double reach = work == null ? 2.5 : 0.8;
		AABB area = new AABB(sound.getX() - reach, sound.getY() - 2, sound.getZ() - reach,
				sound.getX() + reach, sound.getY() + 1, sound.getZ() + reach);
		Villager nearest = null;
		double best = Double.MAX_VALUE;
		for (Villager villager : level.getEntitiesOfClass(Villager.class, area, v -> !v.isBaby())) {
			Job own = villager.getVillagerData().profession().unwrapKey()
					.map(key -> Job.of(key.identifier().getPath())).orElse(null);
			// Only a farmer plants; players use composters too.
			if (event != null ? own != Job.FARMER : own == null || !own.name().equalsIgnoreCase(work)) {
				continue;
			}
			double distance = villager.distanceToSqr(sound.getX(), sound.getY(), sound.getZ());
			if (distance < best) {
				best = distance;
				nearest = villager;
			}
		}
		if (nearest == null) {
			return;
		}
		Worker worker = workers.computeIfAbsent(nearest, v -> new Worker());
		Job own = Job.of(nearest.getVillagerData().profession().unwrapKey()
				.map(key -> key.identifier().getPath()).orElse(""));
		worker.event = event != null ? event : own;
		worker.eventBlock = event != null ? BlockPos.containing(sound.getX(), sound.getY(), sound.getZ()) : null;
		worker.eventUntil = level.getGameTime() + EVENT_TICKS;
		// The game has just made this noise; don't echo it. Hammer blows still land.
		if (event != null || !own.everyStroke) {
			worker.heard = true;
		}
	}
}
