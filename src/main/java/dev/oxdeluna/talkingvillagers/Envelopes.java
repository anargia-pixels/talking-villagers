package dev.oxdeluna.talkingvillagers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * How loud each clip is over time, measured ahead of time by tools/generate.py,
 * so mouths can follow the voice without decoding audio in game.
 */
final class Envelopes {
	/** Samples per second of audio, and the loudest value a sample can have. */
	static final int RATE = 10;
	private static final int PEAK = 9;

	private static Map<String, Map<String, List<String>>> clips = Map.of();

	private Envelopes() {
	}

	static void load() {
		try (InputStream in = Envelopes.class.getResourceAsStream("/assets/talkingvillagers/envelopes.json")) {
			if (in == null) {
				TalkingVillagersClient.LOGGER.warn("envelopes.json is missing; mouths won't follow the voice");
				return;
			}
			clips = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
					new TypeToken<Map<String, Map<String, List<String>>>>() { }.getType());
		} catch (Exception e) {
			TalkingVillagersClient.LOGGER.warn("Failed to read envelopes.json", e);
		}
	}

	/** The loudness digits of one clip, or an empty string if unknown. */
	static String of(String voice, String category, int line) {
		List<String> lines = clips.getOrDefault(voice, Map.of()).get(category);
		return lines == null || line > lines.size() ? "" : lines.get(line - 1);
	}

	/** Loudness from 0 to 1, blended between samples. */
	static float level(String envelope, float seconds) {
		float at = seconds * RATE;
		if (at < 0 || at >= envelope.length()) {
			return 0;
		}
		int index = (int) at;
		float from = envelope.charAt(index) - '0';
		float to = index + 1 < envelope.length() ? envelope.charAt(index + 1) - '0' : 0;
		return (from + (to - from) * (at - index)) / PEAK;
	}
}
