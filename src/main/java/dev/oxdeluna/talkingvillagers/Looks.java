package dev.oxdeluna.talkingvillagers;

import com.google.gson.Gson;
import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.npc.villager.Villager;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Each villager's skin: hair to match their voice, and one of a few brown skin
 * tones. Both come from the UUID, so they last for life. The skin is built from
 * the villager texture already in use (see {@link Skin}), and biome clothes,
 * profession outfits and badges draw on top as usual.
 */
public final class Looks {
	static final int TONES = 5;

	/** Skin name -> its texture, or empty if it couldn't be built. */
	private static final Map<String, Optional<Identifier>> skins = new HashMap<>();
	/** Outfit texture -> the copy without pack skin, or itself if it has none. */
	private static final Map<Identifier, Identifier> outfits = new HashMap<>();
	/** Whether Fresh Animations' face is in use; null until first asked after a reload. */
	private static Boolean freshFace;

	private Looks() {
	}

	static void init() {
		var mod = FabricLoader.getInstance().getModContainer(TalkingVillagersClient.MOD_ID).orElseThrow();
		for (int size : new int[] {16, 32}) {
			ResourceLoader.registerBuiltinPack(id("vanilla_" + size + "x"), mod,
					Component.literal("Talking Villagers: vanilla " + size + "x skins"), PackActivationType.NORMAL);
		}
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(id("looks"),
				(ResourceManagerReloadListener) manager -> forget());
	}

	/** Drops everything read from resource packs, since they may have changed. */
	private static void forget() {
		freshFace = null;
		var textures = Minecraft.getInstance().getTextureManager();
		skins.values().forEach(skin -> skin.ifPresent(textures::release));
		skins.clear();
		outfits.forEach((source, copy) -> {
			if (!copy.equals(source)) {
				textures.release(copy);
			}
		});
		outfits.clear();
	}

	/**
	 * Some packs paint skin onto outfits (Bare Bones' librarian has a whole forehead),
	 * which would sit in the pack's colour on top of the villager's own. This returns a
	 * copy with those pixels see-through, made once per texture.
	 */
	public static Identifier outfit(Identifier source) {
		return outfits.computeIfAbsent(source, Looks::withoutPackSkin);
	}

	private static Identifier withoutPackSkin(Identifier source) {
		try (NativeImage villager = read(Identifier.withDefaultNamespace("textures/entity/villager/villager.png"))) {
			// The sides and back of the head are bare skin, so their colours are the pack's skin.
			IntSet skin = new IntOpenHashSet();
			int scale = villager.getWidth() / 64;
			for (int y = 8 * scale; y < 18 * scale; y++) {
				for (int x = 0; x < 32 * scale; x++) {
					if ((x < 8 * scale || x >= 16 * scale) && villager.getPixel(x, y) >>> 24 == 255) {
						skin.add(villager.getPixel(x, y));
					}
				}
			}
			NativeImage outfit = read(source);
			boolean painted = false;
			for (int y = 0; y < outfit.getHeight(); y++) {
				for (int x = 0; x < outfit.getWidth(); x++) {
					if (skin.contains(outfit.getPixel(x, y))) {
						outfit.setPixel(x, y, 0);
						painted = true;
					}
				}
			}
			if (!painted) {
				outfit.close();
				return source;
			}
			Identifier copy = id("outfit/" + source.getNamespace() + "/" + source.getPath());
			// The texture manager owns the image from here on.
			Minecraft.getInstance().getTextureManager().register(copy, new DynamicTexture(copy::toString, outfit));
			return copy;
		} catch (IOException e) {
			TalkingVillagersClient.LOGGER.warn("Couldn't check {} for pack skin", source, e);
			return source;
		}
	}

	private static NativeImage read(Identifier texture) throws IOException {
		try (InputStream in = Minecraft.getInstance().getResourceManager().open(texture)) {
			return NativeImage.read(in);
		}
	}

	/** Skin tone index, independent of the voice. */
	static int tone(long hash) {
		return (int) Math.floorMod(hash >>> 24, (long) TONES);
	}

	/** The villager's skin texture, or null to leave vanilla's alone. */
	public static Identifier texture(Villager villager) {
		TalkingVillagersConfig config = TalkingVillagersConfig.get();
		if (!config.enabled || !config.voiceLooks) {
			return null;
		}
		Speech.VoiceChoice voice = Speech.voice(villager.getUUID(), villager.isBaby());
		if (voice == null) {
			return null;
		}
		boolean adult = !villager.isBaby();
		int tone = tone(Speech.hash(villager.getUUID()));
		String name = (adult ? "" : "baby/") + voice.id() + "_" + tone;
		return skins.computeIfAbsent(name, key -> build(key, voice.id(), tone, adult)).orElse(null);
	}

	private static Optional<Identifier> build(String name, String voice, int tone, boolean adult) {
		Identifier villager = Identifier.withDefaultNamespace(
				"textures/entity/villager/villager" + (adult ? "" : "_baby") + ".png");
		try {
			Style style = style();
			try (NativeImage base = style.vanilla() ? readVanilla(villager) : read(villager);
					NativeImage hair = read(id("textures/entity/villager/hair/" + voice + ".png"))) {
				int size = base.getWidth();
				if (size % 64 != 0 || base.getHeight() != size) {
					return Optional.empty();
				}
				int[] pixels = Skin.compose(pixels(base), size, pixels(hair), tone, adult, usesFreshFace());
				if (style.scale() == 2 && size == 64) {
					pixels = Skin.upscale(pixels, size);
					size *= 2;
				}
				NativeImage skin = new NativeImage(size, size, false);
				for (int i = 0; i < pixels.length; i++) {
					skin.setPixel(i % size, i / size, pixels[i]);
				}
				Identifier texture = id("skin/" + name);
				// The texture manager owns the image from here on.
				Minecraft.getInstance().getTextureManager().register(texture, new DynamicTexture(texture::toString, skin));
				return Optional.of(texture);
			}
		} catch (IOException e) {
			TalkingVillagersClient.LOGGER.warn("Couldn't build the {} villager skin", name, e);
			return Optional.empty();
		}
	}

	/** Set by the optional skin packs: start from Mojang's villager, at 16x or 32x. */
	private record Style(boolean vanilla, int scale) {
	}

	private static Style style() throws IOException {
		var marker = Minecraft.getInstance().getResourceManager().getResource(id("skin_style.json"));
		if (marker.isEmpty()) {
			return new Style(false, 1);
		}
		try (var reader = marker.get().openAsReader()) {
			return new Gson().fromJson(reader, Style.class);
		}
	}

	private static int[] pixels(NativeImage image) {
		int width = image.getWidth();
		int[] pixels = new int[width * image.getHeight()];
		for (int i = 0; i < pixels.length; i++) {
			pixels[i] = image.getPixel(i % width, i / width);
		}
		return pixels;
	}

	/** The game's own copy, whatever packs are on top of it. */
	private static NativeImage readVanilla(Identifier texture) throws IOException {
		var resource = Minecraft.getInstance().getVanillaPackResources().fullResources()
				.getResource(PackType.CLIENT_RESOURCES, texture);
		if (resource == null) {
			throw new IOException("not in the game files: " + texture);
		}
		try (InputStream in = resource.get()) {
			return NativeImage.read(in);
		}
	}

	/**
	 * Fresh Animations draws eyes, brows and mouth from their own spot on the texture,
	 * so the skin needs the face there instead of painted on the head.
	 */
	private static boolean usesFreshFace() {
		if (freshFace == null) {
			freshFace = false;
			if (FabricLoader.getInstance().isModLoaded("entity_model_features")) {
				var model = Minecraft.getInstance().getResourceManager()
						.getResource(Identifier.withDefaultNamespace("optifine/cem/villager.jem"));
				if (model.isPresent()) {
					try (InputStream in = model.get().open()) {
						freshFace = new String(in.readAllBytes(), StandardCharsets.UTF_8).contains("Fresh Animations");
					} catch (IOException e) {
						TalkingVillagersClient.LOGGER.warn("Failed to read the villager model", e);
					}
				}
			}
		}
		return freshFace;
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(TalkingVillagersClient.MOD_ID, path);
	}
}
