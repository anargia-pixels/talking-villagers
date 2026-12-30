# Beyond Hmm

![Beyond Hmm: villagers that talk and work](docs/media/banner.png)

A client-side Fabric mod for Minecraft 26.3, formerly Talking Villagers. It gives villagers voices. They greet you,
gossip, haggle, complain about the rain and snow, grumble at night, yell when zombies or
pillagers chase them, and say "ow" when you hit them.

![A librarian greets the player, a baby villager chatters, then a zombie shows up and the farmer and librarian panic](docs/media/showcase.gif)

The GIF is silent. [Watch it with sound](docs/media/showcase.mp4).

- About 2,300 voiced lines, each in 8 adult voices (male, female, deep, low, high male,
  high female, gruff, lady) and 2 child voices for baby villagers.
- Each villager keeps one voice and a slight personal pitch for life, based on its UUID.
- Vanilla "hmm" sounds are re-pitched to match that voice, so a villager with a woman's
  or a higher voice doesn't mumble like a man.
- The words float above the villager's head in a pop-in bubble, coloured by mood and
  stacked above the villager's name if it has one.
- Villagers gesture as they talk: nods, head shakes, shivers, panic. A nearby villager
  turns to look, and a small puff of particles shows how the line feels.
- With [Fresh Animations](https://modrinth.com/resourcepack/fresh-animations) and Entity
  Model Features, their mouths follow the voice.
- Each voice has its own hair and face, in one of five brown skin tones per villager.
- Villagers work. All 13 professions get free arms and tools at their job block: the
  weaponsmith grinds a sword and throws sparks, the toolsmith hammers, the farmer composts
  and plants.
- Lines also show as subtitles when subtitles are on.
- Plays on the **Voice/Speech** volume slider.

## Install

Download the jar from [Releases](https://github.com/anargia-pixels/talking-villagers/releases)
and put it in your `mods` folder alongside [Fabric API](https://modrinth.com/mod/fabric-api).
It only needs to be installed on the client, and it works on servers that don't have it.

## How it stays lightweight

Lines start from sounds, not from a timer. The mod hooks `SoundManager.play`:
when vanilla plays a villager sound (ambient mumble, hurt, death, trade, yes/no, work,
celebrate, or the zombie-villager cure), the mod finds that villager and, with some
probability, swaps the mumble for a spoken line. A right-click greeting uses Fabric's
`UseEntityCallback`. Any other sound costs a few string comparisons.

Work animations are different. The server never says who is working, so the client guesses.
While a villager is being drawn, it looks for the job block beside it about once a second.
A villager works if it stands still there in work hours (2000 to 9000), in bursts with rests.
Composting, planting, bone meal and vanilla work sounds start the motion at once. Walking,
greeting, trading, being hurt and panicking stop it. Turn `workAnimations` off to skip all
of this.

Context is checked only when a line is about to play:

| Context | How it's detected |
| --- | --- |
| Rain / snow / thunder | Level weather plus the biome's precipitation at the villager |
| Morning / evening / night | Overworld clock and `isDarkOutside()` |
| Zombie or pillager chasing | One entity query for monsters within 12 blocks of the villager |
| Player in the same house | Within 8 blocks, both under a low roof (heightmap), line of sight |
| Hero of the Village, emerald in hand | Player effect and main-hand item |
| Speech text, gestures, mouth | A map lookup per visible villager per frame; applied only while it speaks |
| Who looks at the speaker | One entity query within 6 blocks, per spoken line |
| Voice skin | A hash of the UUID; no lookups |
| Profession, baby | Villager data |
| Job block, for work animations | 50 block reads per drawn villager, every 20 to 26 ticks |

Danger always gets a reaction, so a villager running from a zombie speaks on its next sound
instead of at random.

Audio is streamed (`"stream": true`), so clips aren't kept in Minecraft's decoded
sound cache. Memory stays flat no matter how many lines you've heard.

## Skins and resource packs

The mod ships no villager textures of its own, only hair and beards. In game it takes the
villager texture you are using, tints its skin brown and lays the voice's hair on top. So
the face, shading and grain stay your pack's. Biome clothes, profession outfits and badges
draw on top as usual. Turn `voiceLooks` off to keep your pack's villager as it is.

| You want | What to do |
| --- | --- |
| Skins that match your resource pack | Nothing, this is the default |
| Mojang's villager at 16x, whatever your pack | Enable "Beyond Hmm: vanilla 16x skins" |
| Mojang's villager at 32x, whatever your pack | Enable "Beyond Hmm: vanilla 32x skins" |

The 32x skins are Mojang's villager doubled, with a finer grain added.

Some packs paint their own skin colour onto an outfit (Bare Bones does on the librarian
and armorer). The mod makes those pixels see-through so the villager's skin and hair show.

With Fresh Animations loaded, the mod moves the face to where its moving eyes and mouth
look for it, if the villager texture in use has it painted on the head.

No vanilla textures, models or sound files are overwritten, and packs that replace villager
sounds still work, because triggers are matched by sound event id, not by file.

## Configuration

With [Mod Menu](https://modrinth.com/mod/modmenu) installed, click the mod's config button
for a settings screen. Mod Menu is optional. Without it, edit `config/talkingvillagers.json`,
which is created on first launch:

| Option | Default | Meaning |
| --- | --- | --- |
| `enabled` | `true` | Master switch |
| `volume` | `1.0` | On top of the Voice/Speech slider |
| `ambientChance` | `0.35` | Chance an idle mumble becomes a line |
| `greetChance` | `0.85` | Chance a right-click gets a greeting |
| `tradeChance`, `tradeAcceptChance`, `refuseChance`, `workChance`, `celebrateChance` | various | Same, for those sounds |
| `maxSpeakers` | `3` | Villagers talking at once (pain and danger ignore this) |
| `showSpeechText` | `true` | Text above heads while talking |
| `speechBubble` | `true` | Mood-coloured bubble around that text |
| `animations` | `true` | Gestures and lip movement |
| `moodParticles` | `true` | Particle puff for lines with a mood |
| `villagersGlance` | `true` | A nearby villager looks at the speaker |
| `workAnimations` | `true` | Arms, tools and motion at job blocks |
| `workSounds` | `true` | Quiet block sounds in time with the work |
| `voiceLooks` | `true` | Voice-matched skins with varied tones |
| `speechTextDistance` | `16` | Blocks within which that text shows |
| `muteVanillaWhileSpeaking` | `true` | Silence "hmm" sounds from a villager mid-sentence |
| `disabledVoices` | `[]` | Voice ids to never assign, e.g. `["deep"]` |

## Building

The encoded voice clips are committed, since they cost money to regenerate. They're generated with Gemini 3.8 Flash Lite TTS through
OpenRouter. You need an OpenRouter key in `OPENROUTER_API_KEY` or in a git-ignored `.env`
(`OPENROUTER_API_KEY=...`), and `ffmpeg` built with rubberband:

```sh
python3 -I tools/generate.py --samples   # one line per candidate speaker, into tools/tts-samples/
python3 -I tools/generate.py --dry-run   # how many clips and output tokens a run would cost
python3 -I tools/generate.py             # everything
```

The script synthesizes 4 adult Gemini speakers and 2 child speakers (about 9,000 clips).
Each category gets its own delivery direction: pained hurt lines, panicked zombie and
pillager lines, hushed night lines. The deep, low and high voices are pitch-shifted from
the same clips, not synthesized separately. Gemini bills 25 output tokens per second of
audio. A full run is roughly 650k tokens (about $4), and the script stops at `--max-tokens`
(default 900k, counted across runs in `tools/tts-cache/spend.json`). Clips are cached by
text, speaker and direction, so after editing `dialogue/*.txt` only the changed lines are
paid for again.

Lip movement uses `envelopes.json`, the loudness of every clip over time. A generation run
rewrites it; `python3 -I tools/generate.py --envelopes` rebuilds it without an API key.
`python3 -I tools/looks.py` redraws the hair and beards.
`uv run --with pillow python -I tools/icon.py` redraws the icon and banner.

Then build with a JDK 25 or newer:

```sh
JAVA_HOME=/usr/lib/jvm/java-27-openjdk ./gradlew build
JAVA_HOME=/usr/lib/jvm/java-27-openjdk ./gradlew installToPrism   # copy into the 26.3 Prism instance
```

## Tests

```sh
JAVA_HOME=/usr/lib/jvm/java-27-openjdk ./gradlew test                # line-choice logic
JAVA_HOME=/usr/lib/jvm/java-27-openjdk ./gradlew runClientGameTest   # opens the game
```

The client game test (`src/gametest`) creates a superflat world and checks the hurt,
zombie, pillager, snow, greeting and indoor-greeting lines. For each, it confirms a
matching line plays with a real sound, and that the head text is shown. Screenshots go to
`build/run/clientGameTest/screenshots/`.

The footage at the top is recorded in-game by `src/gametest/.../TalkingVillagersShowcase.java`,
which only runs under `runShowcase`. It saves a frame per tick and the time each line
started, and `tools/showcase.py` turns that into `docs/media/showcase.mp4`, with the
voice clips mixed in where they started, and a silent `showcase.gif`:

```sh
JAVA_HOME=/usr/lib/jvm/java-27-openjdk ./gradlew runShowcase   # opens the game
python3 -I tools/showcase.py                                    # needs ffmpeg
```

## Editing lines

`dialogue/*.txt` has one line per row, grouped under `[category]` headers. Line ids come
from their position, so add new lines at the end of a section. The categories the mod
picks from are in `Situation.java` and `Speech.java`. A missing category (for example a
modded profession) falls back to the generic one.

## License

[GNU AGPL v3](LICENSE).
