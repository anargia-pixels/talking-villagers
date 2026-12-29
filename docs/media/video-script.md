# Talking Villagers — Gameplay Showcase Video Script

## Production Specs

- **Total runtime:** 80 seconds (`1:20`)
- **Format:** 16:9 (`1920x1080` or `1280x720`, 30 fps output via `tools/showcase.py`)
- **Visual style:** "Vanilla plus" — Bare Bones + Fresh Animations + Entity Model Features (EMF)
- **HUD policy:** Hidden (`F1`) for all shots except **Shot 5**, where the HUD is shown with an emerald in the player's main hand (empty hotbar otherwise, or only the emerald visible in hand).
- **Audio:** Villager voice clips only (no background music or added SFX). Lines do not overlap except **Shot 10**, where overlapping panic is the point of the shot.
- **Line timing:** Spoken lines last ~1.5–4.0 s. Target durations below include a short lead-in beat (~0.6–1.4 s) and a brief reaction hold (~0.5–1.0 s). Because the mod picks a random line within each category, let each shot wait for the active line to finish (as in `TalkingVillagersShowcase.say`), keeping total runtime inside 60–90 s.
- **Framing rules:** Speaking villagers stay within 2.4–6.0 blocks of the camera (well inside the 16-block `speechTextDistance`). Featured faces sit within 2.4–3.5 blocks so hair, skin tone, eyes, and subtle mouth movement read clearly.

---

## Story Summary

A day in a lively village, seen through a player's eyes:

1. **Arrival at Dawn (0:00–0:19.5):** The player walks into a sunlit village square. A welcoming villager greets them with a pop-in green bubble, music note, and nod while her neighbor turns to look. The player watches the toolsmith work and two village kids chat back and forth by the well.
2. **Market Day (0:19.5–0:37.5):** At the market stalls, a gruff mason refuses a deal with angry puffs and a head shake. The player pulls out an emerald, winning a sparkling, gold-bubbled reaction from a cleric (close-up on lip-sync and joyful arms), then closes a happy trade with a cartographer.
3. **Changing Weather (0:37.5–0:50.0):** Afternoon rain brings blue bubbles, splashes, and shivers in the lane. A cut to the snowy village outskirts shows snowflakes and a cold shiver.
4. **Nightfall & Zombie Scare (0:50.0–1:09.5):** Night settles under warm lanterns with a drowsy, hushed villager. A zombie shambles into the square, triggering shaking red panic bubbles, sweat splashes, overlapping shouts, and a sharp hurt recoil.
5. **Sunrise Celebration & Ending (1:09.5–1:20.0):** Morning breaks. The whole cast of ten villagers gathers around the sunlit bell as a golden celebratory cheer rings out and the camera drifts up into the end card.

---

## Cast & Voice Look Matrix

All 10 voices speak in their own close-up and use hatless or minimal-accessory professions so Bare Bones + Fresh Animations never cover their hair, headwear, or beards. Pick UUIDs whose `Speech.voice(uuid, baby)` matches the voice id (pitch near `1.0`) and whose `Looks.tone(Speech.hash(uuid))` covers all 5 brown skin tones (`0` lightest to `4` deepest).

| Voice ID | Age | Profession | Skin Tone | Signature Look (`tools/looks.py`) | Shots Featured |
| --- | --- | --- | --- | --- | --- |
| `female` | Adult | `none` | 1 | Faded red kerchief over brown hair, knot at back | 1 (speaks), 2 (glances), 10 (speaks), 12–13 |
| `male` | Adult | `toolsmith` | 3 | Short neat brown crop with side parting | 1 (glances), 2 (speaks), 10, 12 (speaks), 13 |
| `boy` | Baby | `none` | 2 | Tousled crop with sticking-up top tuft | 3 (speaks & glances), 12–13 |
| `girl` | Baby | `none` | 4 | Two short bunches tied in faded red | 3 (glances & speaks), 12–13 |
| `gruff` | Adult | `mason` | 0 | Bald top, side fringe, heavy moustache | 4 (speaks), 11 (speaks), 12–13 |
| `lady` | Adult | `cleric` | 4 | Black hair pinned high, moss headband, gold earrings | 5 (speaks, close-up), 12 (glances), 13 |
| `high_female` | Adult | `cartographer` | 3 | Parted hair, two front braids tied in dull teal, monocle | 4 (glances), 6 (speaks, close-up), 12–13 |
| `low` | Adult | `leatherworker` | 2 | Centre parting drawn back into a low bun | 7 (speaks), 12–13 |
| `high_male` | Adult | `nitwit` | 0 | Shaggy warm-brown mop with uneven fringe (`plains` type) | 7 (glances), 8 (speaks), 12–13 |
| `deep` | Adult | `weaponsmith` | 1 | Bald crown, full black beard, eyepatch | 9 (speaks), 10 (speaks), 12–13 |

---

## Shot Table

All positions are relative to the main village origin `(0, y, 0)` (facing `+Z` into the village; `+X` is right/west-east axis, `y` is ground level). Camera `y` offsets are relative to standing player eye height (`y + 1.62`). Shot 8 uses a separate snowy set offset at `x = +80`.

| # | Start | Dur | Camera Position & Movement (blocks) | Who Is in Frame (voice, profession, age, pos) | Trigger Sound | Expected Mood, Context & Visuals | Caption / Title |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | `0:00.0` | `5.5s` | **Hook (first-person walk-in).** Start `(0.0, 0.0, -5.5)` facing `(0.0, 1.4, 0.2)`; smoothly glide forward to `(0.0, 0.0, -2.8)` over `1.8s`, then gentle micro-drift forward to `-2.6`. Slight upward tilt (`-6°`) keeps bubble cleanly framed. | `female` (`none`, adult) at `(-0.8, 0, 0.0)` facing player; `male` (`toolsmith`, adult) at `(1.4, 0, 0.3)` facing slightly left (`2.2` blocks from `female`). | Right-click `female` at `0:01.4` | **`GREET` (`greet`)** — Green bubble `#7CC36B` pops in, 1 `NOTE` particle, warm nod + arm lift. `male` smoothly turns head to glance at `female`. | *(none for first 3.5s)* At `0:03.5–0:05.3`: small lower-left title **`Talking Villagers`** |
| 2 | `0:05.5` | `5.5s` | Smooth lateral slide from `(0.0, 0.0, -2.8)` to `(1.1, 0.0, -2.8)` over `1.0s`, settling `~3.1` blocks from `male` with `female` on the left third. | `male` (`toolsmith`, adult) at `(1.4, 0, 0.3)` beside smithing table; `female` (`none`, adult) at `(-0.8, 0, 0.0)`. | `VILLAGER_WORK_TOOLSMITH` on `male` at `0:06.4` | **`CHAT` (`work_toolsmith`)** — Off-white bubble `#E8E8E8`, mouth movement + subtle arm motion. `female` glances right at `male` (reciprocal glance). | *(none)* |
| 3 | `0:11.0` | `8.5s` | Smooth walk/arc from `(1.1, 0.0, -2.8)` to `(7.4, -0.35, -1.6)` over `1.2s` (slightly crouched height so kids fill frame at `~2.7` blocks), gentle pan tracking `boy` then `girl`. | `boy` (`none`, baby) at `(6.6, 0, 1.0)` facing front-right; `girl` (`none`, baby) at `(8.2, 0, 1.3)` facing front-left (`1.6` blocks apart, `>5` blocks from `male`). | Right-click `boy` at `0:12.0`; once he finishes (~`0:15.2`), `VILLAGER_AMBIENT` on `girl`. | `boy`: **`GREET` (`baby_greet`)** — green bubble, 1 `NOTE`, nod; `girl` glances left. `girl`: **`CHAT` (`baby_ambient`)** — off-white bubble; `boy` glances right. | `10 voices, each with its own look` |
| 4 | `0:19.5` | `6.0s` | Cut to Market Row. Start `(-12.6, 0.0, -2.6)` facing `(-12.2, 1.4, 0.6)`, slow drift to `(-12.4, 0.0, -2.3)` (`~2.9` blocks from `gruff`, `high_female` on right third). | `gruff` (`mason`, adult) at `(-13.2, 0, 0.5)` at stone stall; `high_female` (`cartographer`, adult) at `(-10.8, 0, 0.8)` (`2.4` blocks away). | `VILLAGER_NO` on `gruff` at `0:20.4` | **`REFUSE` (`no`)** — Orange bubble `#F08A3C`, strong side-to-side head shake, 2 `ANGRY_VILLAGER` puffs. `high_female` glances left at `gruff`. | `Mood bubbles, gestures & particles` |
| 5 | `0:25.5` | `6.5s` | **HUD ON, emerald in main hand.** Cut to Cleric stall: `(-7.6, -0.1, -1.9)` slow push-in to `(-7.5, -0.1, -1.7)` (`~2.3` blocks from `lady`, very steady, slight 15° 3/4 angle so mouth under nose reads clearly). | `lady` (`cleric`, adult) at `(-7.2, 0, 0.5)` facing camera (moss headband, high bun, gold earrings, beardless face clearly lit). | Right-click `lady` (player holding `minecraft:emerald`) at `0:26.3` | **`JOY` (`greet_emerald`)** — Gold bubble `#F2C14E`, 7 `HAPPY_VILLAGER` sparkles, tilted head sway + bouncing arms, **close-up Fresh Animations mouth sync**. | `They notice what you're holding` |
| 6 | `0:32.0` | `5.5s` | **HUD OFF.** Smooth pan/slide left from `(-7.5, -0.1, -1.7)` to `(-10.5, -0.05, -1.8)` over `1.0s`, holding steady `~2.6` blocks from `high_female`. | `high_female` (`cartographer`, adult) at `(-10.8, 0, 0.8)` by cartography table (parted hair + teal-tied braids clearly visible). | `VILLAGER_YES` on `high_female` at `0:32.8` | **`AGREE` (`trade_yes`)** — Green bubble `#7CC36B`, brisk double nod, 7 `HAPPY_VILLAGER` sparkles, clear mouth movement. | *(none)* |
| 7 | `0:37.5` | `6.5s` | **Afternoon rain** (`time 7000`, `weather rain`). Cut to Rainy Lane: `(16.8, 0.0, -2.7)` drifting gently left to `(16.2, 0.0, -2.5)` (`~2.9` blocks from `low`, 3/4 angle showing her low bun and face). Player and `low` both under open sky. | `low` (`leatherworker`, adult) at `(16.0, 0, 0.2)` angled 35° right so low bun is visible; `high_male` (`nitwit`, adult) at `(18.6, 0, 0.8)` (`2.7` blocks away). | `VILLAGER_AMBIENT` on `low` at `0:38.5` | **`WET` (`ambient_rain`)** — Sky-blue bubble `#5EA8FF`, hunched shiver + hugged arms, 7 `SPLASH` particles. `high_male` glances left at `low`. | `They react to rain, snow & night` |
| 8 | `0:44.0` | `6.0s` | **Snowy outskirts** (`snowy_plains` biome, `weather rain` -> snow, `time 4000`). Cut to `(80.0, 0.0, -2.8)`, slow drift right to `(80.6, 0.0, -2.6)` (`~2.9` blocks from `high_male`). | `high_male` (`nitwit`, adult, `plains` type so shaggy mop stays uncovered) at `(80.0, 0, 0.2)` beside snowy spruce and lantern fence. | `VILLAGER_AMBIENT` on `high_male` at `0:45.0` | **`COLD` (`ambient_snow`)** — Ice-blue bubble `#8FD0FF`, rapid cold shiver + hugged arms, 7 `SNOWFLAKE` particles. | *(none)* |
| 9 | `0:50.0` | `6.0s` | **Nightfall** (`time 15000`, `weather clear`). Cut back to Village Square: `(0.3, 0.0, -2.8)` facing `deep` (`~3.0` blocks). At `0:54.5`, begin slow suspense pan right toward dark alley `(6.0, 0.8, 2.0)`. | `deep` (`weaponsmith`, adult) at `(0.0, 0, 0.2)` beside warm hanging lantern post (bald crown + full black beard lit warmly). | `VILLAGER_AMBIENT` on `deep` at `0:50.8` | **`SLEEPY` (`ambient_night`)** — Lavender bubble `#8B8FB0`, drooping head + slow sway, hushed deep voice. | *(none)* |
| 10 | `0:56.0` | `9.0s` | **Zombie in the square!** Smooth pull-back from `(0.3, 0.0, -2.8)` to `(0.2, 0.3, -5.2)` (`~5.4` blocks from villagers), framing villagers on left/center and zombie entering on right. | `deep` (`weaponsmith`, adult) at `(-0.6, 0, 0.4)`; `female` (`none`, adult) at `(-2.4, 0, 0.8)`; `male` (`toolsmith`, adult) at `(1.4, 0, 0.6)`; `zombie` glides smoothly from `(6.8, 0, 2.0)` to `(3.8, 0, 1.2)` (within 12-block threat radius). | `VILLAGER_AMBIENT` on `deep` at `0:57.2`; `VILLAGER_AMBIENT` on `female` at `0:58.3` *(intentional overlap)*. | **`PANIC` (`flee_zombie` ×2)** — Two **shaking** red bubbles `#E5484D`, frantic head shakes + raised waving arms, 7 `SPLASH` sweat drops each. | `When danger arrives, panic spreads` |
| 11 | `1:05.0` | `4.5s` | Tight action cut at `(2.4, 0.0, -2.4)` (`~2.9` blocks from `gruff`), slight micro-pan toward lunging zombie on right edge. | `gruff` (`mason`, adult) at `(2.2, 0, 0.5)` facing front-right; `zombie` lunges from `(4.4, 0, 0.8)` to `(3.3, 0, 0.6)` on beat. | `VILLAGER_HURT` on `gruff` at `1:05.6` | **`HURT` (`hurt`)** — **Shaking** red bubble `#E5484D`, sharp backward head recoil + wince tilt. | *(none)* |
| 12 | `1:09.5` | `6.5s` | **Sunrise finale** (`time 23600`, `weather clear`). Cut to `(0.0, 0.2, -3.5)` facing `+Z`; smoothly pull back and rise to `(0.0, 1.4, -7.2)` over `6.5s`, revealing the full sunlit village. | Hero center: `male` (`toolsmith`, adult) at `(0.0, 0, 0.0)` and `lady` (`cleric`, adult) at `(-2.1, 0, 0.4)` (`2.1` blocks from `male`). Remaining 8 cast members clustered naturally in pairs at `3.2–6.2` blocks around the bell & path. | `VILLAGER_CELEBRATE` on `male` at `1:10.3` | **`JOY` (`celebrate`)** — Gold bubble `#F2C14E`, 7 `HAPPY_VILLAGER` sparkles, bouncing celebratory arms; `lady` glances right at `male`. | `A village that actually feels alive` |
| 13 | `1:16.0` | `4.0s` | **End card.** Continue smooth slow pull-back from `(0.0, 1.4, -7.2)` to `(0.0, 2.0, -9.0)`, gentle tilt up toward sunrise sky and rooftops. | Full 10-villager sunlit square below in gentle Fresh Animations idle life. | *(none — let Shot 12 finish cleanly)* | Calm sunlit village outro. | **End Card:** `Talking Villagers` / `Client-side Fabric mod for Minecraft 26.3` / `~2,300 voiced lines • 10 voices • Works on any server` |

---

## Feature Coverage Check

| Required Feature | Shots Where It Shows Clearly |
| --- | --- |
| Pop-in speech bubbles | Every speaking shot (1–12) |
| Mood-coloured bubbles | Green (`1, 3, 6`), off-white (`2, 3`), orange (`4`), gold (`5, 12`), sky blue (`7`), ice blue (`8`), lavender (`9`), red (`10, 11`) |
| Shaking bubbles (panic & pain) | Shot 10 (`PANIC`), Shot 11 (`HURT`) |
| Body gestures (nod, double nod, head shake, shiver, arms, recoil, drowsy) | Nod + arms (`1, 3`), double nod (`6`), head shake (`4`), shiver (`7, 8`), joyful arms (`5, 12`), panic arms (`10`), hurt recoil (`11`), sleepy droop (`9`) |
| Subtle mouth following voice (Fresh Animations) | Close-ups in Shot 5 (`lady`, 2.3 blocks) and Shot 6 (`high_female`, 2.6 blocks), plus Shot 2 (`male`) |
| Nearby villager turning to look (`Glances`) | Shots 1, 2 (reciprocal), 3 (reciprocal), 4, 7, 12 |
| Mood particles — Notes | Shots 1, 3 (`GREET`) |
| Mood particles — Angry puffs | Shot 4 (`REFUSE`) |
| Mood particles — Sparkles | Shots 5 (`JOY`), 6 (`AGREE`), 12 (`JOY`) |
| Mood particles — Splashes | Shots 7 (`WET`), 10 (`PANIC`) |
| Mood particles — Snowflakes | Shot 8 (`COLD`) |
| All 10 voice looks & 5 brown skin tones | All 10 speak in dedicated close-ups (Shots 1–12); 2 cast members per skin tone `0–4` |

---

## Set-Dressing List

Build on a superflat grass world at ground height `y`. Clear any stray `minecraft:jigsaw` blocks after placing village templates (`fill ... air replace minecraft:jigsaw`).

### 1. Main Village Square (`x = -6..+5`, `z = -8..+12`)
- **Structures:** `minecraft:village/plains/houses/plains_small_house_1` behind left (`x = -11, z = 6`); `minecraft:village/plains/houses/plains_small_house_5` behind right (`x = 5, z = 6`).
- **Paths & centrepiece:** Winding `minecraft:dirt_path` (`z = -10..+3`, branching east-west along `z = -2..+2`); cobblestone plinth with `minecraft:bell` at `(0, y, 3)`; `minecraft:smithing_table` and anvil beside `male` at `(2.4, y, 0.8)`.
- **Foliage & warmth:** Poppies, dandelions, oxeye daisies, short grass tufts along path edges; 2 hay bales near the right house; oak fence posts with hanging `minecraft:lantern` at `(-1.3, y+2, 0.6)` and `(3.2, y+2, 2.2)` so Shots 9–11 stay brightly lit on faces at night.

### 2. Well Corner (`x = +6..+11`, `z = -1..+6`)
- **Props:** Small rustic 3×3 cobblestone/mossy-cobblestone well with water and oak-fence canopy at `(8.5, y, 3.5)`; two barrels and poppies beside it; dirt path connecting cleanly from the square.

### 3. Market Row (`x = -16..-5`, `z = -1..+5`)
- **Three wooden stalls** (`z = 1.5`, oak fence posts + slab counters + 3-wide wool awnings):
  - Mason stall (`x = -13.5`): white/light-gray wool awning, `minecraft:stonecutter`, stacked stone bricks.
  - Cartographer stall (`x = -10.5`): cyan/white wool awning, `minecraft:cartography_table`, lantern.
  - Cleric stall (`x = -7.0`): purple/white wool awning, `minecraft:brewing_stand`, bookshelves and lantern behind `lady` for warm rim lighting in Shot 5.

### 4. Rainy Lane (`x = +14..+21`, `z = -1..+7`)
- **Props:** Small plains house or porch overhang starting at `z >= 2.5` (leaving `z = 0.2` and camera `z = -2.7` completely under open sky so `indoorsWithPlayer` never fires); `minecraft:cauldron` (filled with water) and oak barrel near `low`; muddy `minecraft:coarse_dirt` patches mixed into the dirt path; lanterns under the eaves.

### 5. Snowy Outskirts (`x = +70..+92`, `z = -8..+14`)
- **Biome:** `/fillbiome 65 <y-4> -15 95 <y+16> 20 minecraft:snowy_plains` so `weather rain` falls as snow and triggers `Situation.Weather.SNOW`.
- **Structures & props:** `minecraft:village/snowy/houses/snowy_small_house_1` at `(77, y, 5)` (clear jigsaws); spruce trees (`place feature minecraft:spruce`), scattered `minecraft:snow[layers=1..2]`, spruce fence with lantern beside `high_male`, coarse-dirt/gravel path.

---

## Riskiest Shots & Recording Notes

1. **Probabilistic category rolls (Shots 5, 7, 8, 9, 11):**
   `Situation.java` uses probability rolls for several contextual categories:
   - **Shot 5 (`greet_emerald`):** 50% chance when holding an emerald (otherwise falls back to `greet_cleric` / `greet`, which is green `GREET` instead of gold `JOY`).
   - **Shot 7 (`ambient_rain`):** 40% chance in rain (`WET` splashes + shiver). **Also watch the roof:** keep both player and `low` out from under any roof (`z <= 1.5`), because `indoorsWithPlayer` is checked *before* weather and steals 50% of rolls.
   - **Shot 8 (`ambient_snow`):** 40% chance in snow (`COLD` snowflakes + shiver). Requires both `/fillbiome ... minecraft:snowy_plains` AND `weather rain`.
   - **Shot 9 (`ambient_night`):** 45% chance when `level.isDarkOutside()` (`time 15000` guarantees dark outside).
   - **Shot 11 (`hurt` near zombie):** 50% chance of `hurt` vs 50% `flee_zombie` when a zombie is within 12 blocks.
   - **Mitigation:** Before starting the frame-capture loop for a probabilistic shot (or on the trigger tick), check `Speech.lastCategory`! If it didn't land on the target category, stop the active sound (`Speech.reset()` or `mc.getSoundManager().stop(...)`) and re-trigger before recording the shot's frames. All other triggers (`greet`, `work_toolsmith`, `baby_greet`, `baby_ambient`, `no`, `trade_yes`, `flee_zombie`, `celebrate`) are 100% deterministic for their target mood.

2. **Glance hijacking (`Glances.java`, Shots 1, 2, 3, 4, 7, 12):**
   `Glances.start(speaker)` turns only the **single closest** awake, silent villager within 6 blocks. Keep the coordinate spacings above intact so the intended listener is always strictly closer to the speaker than every other villager (e.g., in Shot 12, `lady` is `2.1` blocks from `male` while all other 8 villagers sit `>= 3.2` blocks away). Also wait until the previous speaker finishes before triggering a reciprocal reply in Shots 2 and 3, because speaking cancels a villager's active glance.

3. **Subtle mouth movement (Shots 5 & 6):**
   `EmfBridge.open()` stretches `EMF_mouth` downwards and slightly wider, partially behind the villager's nose. Camera sway or long distances hide it. Keep camera movement minimal in Shots 5 (`2.3` blocks) and 6 (`2.6` blocks), use beardless voices (`lady`, `high_female`), frame slightly off-center (10–15° 3/4) with warm front light, and make sure Fresh Animations + EMF are loaded.

4. **Night visibility vs. `isDarkOutside()` (Shots 9–11):**
   At `time 15000`, dark brown skin tones and hair can crush into black shadows without local block light. Keep lanterns within 2–3 blocks of `deep`, `female`, `male`, and `gruff` (block light does not affect `isDarkOutside()`).

5. **Real-time audio vs. per-tick screenshot capture (`tools/showcase.py`):**
   `TalkingVillagersShowcase.java` stamps `timeline.txt` with wall-clock `System.nanoTime()` while OpenAL plays clips in real time. If full-HD screenshots take more than 50 ms per tick, a 2.5 s voice clip can finish in fewer game ticks, making gestures and lip-sync look choppy when `tools/showcase.py` re-times frames to 30 fps. Test capture speed at target resolution first (or record at `1280x720` if `1920x1080` stalls ticks).
