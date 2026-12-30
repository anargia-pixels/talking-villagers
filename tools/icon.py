"""Draws the Beyond Hmm mod icon (128x128) and cover banner (1920x1080).

  uv run --with pillow python -I tools/icon.py

Pixel art on whole-number grids, upscaled with nearest-neighbour only. The icon is
drawn at 64x64; the banner at 320x180, with the same logo in it.
"""

from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ICON = ROOT / "src/main/resources/assets/talkingvillagers/icon.png"
BANNER = ROOT / "docs/media/banner.png"


# ---------------------------------------------------------------------------
# Color utilities (vanilla-plus 3-shade grain matching tools/looks.py)
# ---------------------------------------------------------------------------

def hex_rgb(code: str) -> tuple[int, int, int]:
    code = code.lstrip("#")
    return (int(code[0:2], 16), int(code[2:4], 16), int(code[4:6], 16))


def tones(code: str, hi: float = 1.09, lo: float = 0.88) -> dict[str, tuple[int, int, int]]:
    base = hex_rgb(code)
    return {
        "h": tuple(min(255, round(c * hi)) for c in base),
        "b": base,
        "d": tuple(max(0, round(c * lo)) for c in base),
    }


def grain_tone(palette: dict[str, tuple[int, int, int]], x: int, y: int) -> tuple[int, int, int]:
    pick = (x * 7 + y * 13 + x * y * 3) % 11
    key = "h" if pick < 2 else "d" if pick < 5 else "b"
    return palette[key]


# Authentic mod palettes (from Skin.java, tools/looks.py, SpeechText.java, Mood.java)
OUTLINE = hex_rgb("#191310")

# Warm medium brown skin (Skin.TONES: #c28e67, #b07c57, #9c6a49, #895a3d, #764c34)
SKIN_LIGHT = tones("#c28e67", 1.06, 0.92)
SKIN_MID = tones("#b07c57", 1.07, 0.90)
SKIN_SHADE = tones("#966545", 1.06, 0.89)
SKIN_DEEP = tones("#7c5035", 1.05, 0.88)

# Natural dark brown hair (tools/looks.py: #3b281c, #4a3121, #261a14)
HAIR_DARK = tones("#3f2a1d", 1.13, 0.83)
HAIR_HI = hex_rgb("#573b28")
HAIR_DEEP = hex_rgb("#291b12")
BROW = hex_rgb("#2a1c14")
BROW_HI = hex_rgb("#3e2a1e")

# Villager eyes
EYE_WHITE = hex_rgb("#f0ede4")
EYE_WHITE_SHADE = hex_rgb("#d6d1c4")
EYE_GREEN = hex_rgb("#32993f")
EYE_GREEN_HI = hex_rgb("#55c45f")
EYE_GREEN_DARK = hex_rgb("#1f6b29")

# Clothes & weaponsmith apron
ROBE = tones("#73503a", 1.10, 0.85)
APRON = tones("#38322f", 1.12, 0.82)
CUFF = tones("#5c4435", 1.10, 0.85)
GLOVE = tones("#2e2927", 1.12, 0.84)
BELT_METAL = hex_rgb("#9aa2ab")

# Speech bubble (SpeechText.java / Mood.java)
BUBBLE_FILL = hex_rgb("#1c1a19")
BUBBLE_INNER_SHADE = hex_rgb("#282523")
BUBBLE_BORDER = hex_rgb("#f4f3ee")
BUBBLE_BORDER_SHADE = hex_rgb("#cfd1cc")
MOOD_GREET = hex_rgb("#7cc36b")
MOOD_GREET_HI = hex_rgb("#a5e096")
MOOD_JOY = hex_rgb("#f7c948")
MOOD_JOY_HI = hex_rgb("#ffe894")

# Iron sword & grindstone
IRON_HI = hex_rgb("#eef3f7")
IRON_MID = hex_rgb("#b8c2cc")
IRON_SHADE = hex_rgb("#7f8994")
IRON_DARK = hex_rgb("#4f565f")
WOOD_HILT = tones("#7a502d", 1.10, 0.84)
STONE_WHEEL = tones("#8e939a", 1.10, 0.84)
STONE_DARK = tones("#5f646b", 1.08, 0.84)
OAK_POST = tones("#8a5f39", 1.09, 0.85)
OAK_DARK = tones("#614024", 1.08, 0.85)

# Fiery grindstone sparks (from grind.png)
SPARK_WHITE = hex_rgb("#fffac8")
SPARK_YELLOW = hex_rgb("#ffdb42")
SPARK_ORANGE = hex_rgb("#ff8a1a")
SPARK_EMBER = hex_rgb("#e34c12")


# ---------------------------------------------------------------------------
# Crisp pixel canvas
# ---------------------------------------------------------------------------

class Canvas:
    def __init__(self, width: int, height: int, fill=(0, 0, 0, 0)):
        self.w = width
        self.h = height
        self.img = Image.new("RGBA", (width, height), fill)
        self.px = self.img.load()

    def set(self, x: int, y: int, color: tuple[int, ...]) -> None:
        if 0 <= x < self.w and 0 <= y < self.h:
            if len(color) == 3:
                self.px[x, y] = (*color, 255)
            else:
                self.px[x, y] = color

    def rect(self, x0: int, y0: int, x1: int, y1: int, color: tuple[int, ...]) -> None:
        """Inclusive-exclusive rectangle [x0, x1) x [y0, y1)."""
        for y in range(max(0, y0), min(self.h, y1)):
            for x in range(max(0, x0), min(self.w, x1)):
                self.set(x, y, color)

    def grained_rect(self, x0: int, y0: int, x1: int, y1: int, pal: dict[str, tuple[int, int, int]]) -> None:
        for y in range(max(0, y0), min(self.h, y1)):
            for x in range(max(0, x0), min(self.w, x1)):
                self.set(x, y, grain_tone(pal, x, y))

    def stamp_sprite(self, ox: int, oy: int, rows: list[str], legend: dict[str, tuple[int, ...]]) -> None:
        for dy, row in enumerate(rows):
            for dx, ch in enumerate(row):
                if ch in legend:
                    self.set(ox + dx, oy + dy, legend[ch])

    def blit(self, src: "Canvas", ox: int, oy: int) -> None:
        for y in range(src.h):
            for x in range(src.w):
                c = src.px[x, y]
                if c[3] > 0:
                    self.set(ox + x, oy + y, c)


# ---------------------------------------------------------------------------
# Logo artwork (64x64 logical grid -> 128x128 icon, 1:1 in 320x180 banner)
# Key silhouettes & UI bars align to even 2px bounds so 32x32 stays razor sharp!
# ---------------------------------------------------------------------------

def draw_logo(framed: bool = True) -> Canvas:
    """Draws the 64x64 Beyond Hmm logo."""
    c = Canvas(64, 64)

    # 1. Stepped Minecraft sky + dark timber/cobble workshop backdrop
    c.rect(0, 0, 64, 12, hex_rgb("#4f7fd0"))
    c.rect(0, 12, 64, 22, hex_rgb("#6898e2"))
    c.rect(0, 22, 64, 34, hex_rgb("#88b5ef"))

    # Crisp blocky Minecraft cloud in top-left sky (even-aligned)
    c.rect(4, 6, 18, 10, hex_rgb("#e0ecfa"))
    c.rect(6, 4, 14, 6, hex_rgb("#f0f7fe"))
    c.rect(4, 10, 18, 12, hex_rgb("#b9d3f0"))

    # Lower workshop backdrop (oak beam + dark cobblestone so iron sword & sparks pop!)
    beam_pal = tones("#5e3f27", 1.09, 0.86)
    c.rect(0, 32, 64, 34, hex_rgb("#2b1e15"))
    c.grained_rect(0, 34, 64, 38, beam_pal)
    c.rect(0, 38, 64, 39, hex_rgb("#322216"))

    cobble_a = tones("#3c3b42", 1.12, 0.85)
    cobble_b = tones("#494750", 1.10, 0.86)
    for y in range(39, 64):
        for x in range(0, 64):
            by = (y - 39) // 6
            bx = (x + (4 if by % 2 else 0)) // 8
            pal = cobble_a if (bx + by) % 2 == 0 else cobble_b
            if (y - 39) % 6 == 0 or (x + (4 if by % 2 else 0)) % 8 == 0:
                c.set(x, y, hex_rgb("#2b2a30"))
            else:
                c.set(x, y, grain_tone(pal, x, y))

    # 2. Villager torso, blacksmith apron & reaching arm (bottom-left)
    c.rect(2, 46, 36, 64, OUTLINE)
    c.grained_rect(4, 48, 34, 64, ROBE)
    c.rect(4, 48, 34, 50, ROBE["h"])
    # Dark leather blacksmith apron
    c.rect(10, 48, 28, 64, OUTLINE)
    c.grained_rect(12, 50, 26, 64, APRON)
    c.rect(12, 48, 15, 52, APRON["h"])
    c.rect(23, 48, 26, 52, APRON["h"])
    # Belt & iron buckle
    c.rect(11, 56, 27, 60, OUTLINE)
    c.rect(16, 56, 22, 60, BELT_METAL)
    c.rect(18, 57, 20, 59, APRON["d"])

    # Villager right arm extending to hold the sword hilt (brighter sleeve + distinct cuff)
    c.rect(28, 48, 42, 60, OUTLINE)
    c.grained_rect(28, 50, 35, 58, ROBE)
    c.rect(28, 50, 35, 52, ROBE["h"])
    c.grained_rect(34, 50, 36, 58, CUFF)
    c.grained_rect(36, 50, 40, 58, GLOVE)
    c.rect(36, 50, 40, 52, GLOVE["h"])

    # 3. Villager Head (3x vanilla 8x10 = 24x30 interior: x=6..30, y=16..46)
    c.rect(4, 14, 32, 48, OUTLINE)
    # Warm medium-brown skin with left highlight & right shade
    c.grained_rect(6, 16, 30, 46, SKIN_MID)
    c.grained_rect(6, 24, 9, 46, SKIN_LIGHT)
    c.grained_rect(27, 24, 30, 46, SKIN_SHADE)
    c.rect(6, 44, 30, 46, SKIN_SHADE["b"])

    # Natural dark brown swept hair (inspired by tools/looks.py high_male)
    c.grained_rect(6, 16, 30, 22, HAIR_DARK)
    # Subtle blocky hair crown highlights (varied strands, not one flat bar)
    c.rect(8, 17, 15, 19, HAIR_HI)
    c.rect(18, 17, 26, 19, HAIR_HI)
    c.rect(11, 20, 21, 21, HAIR_HI)
    # Swept fringe across left-to-center forehead + neat sideburns
    c.grained_rect(6, 22, 24, 25, HAIR_DARK)
    c.grained_rect(6, 25, 17, 27, HAIR_DARK)
    c.grained_rect(27, 22, 30, 27, HAIR_DARK)
    c.grained_rect(6, 27, 8, 32, HAIR_DARK)
    c.grained_rect(28, 27, 30, 31, HAIR_DARK)
    # Deep roots right at top edge & hairline shadow on skin
    c.rect(6, 16, 30, 17, HAIR_DEEP)
    c.rect(8, 27, 17, 28, SKIN_SHADE["b"])
    c.rect(17, 25, 24, 26, SKIN_SHADE["b"])
    c.rect(24, 22, 27, 23, SKIN_SHADE["b"])

    # Classic villager unibrow (vanilla row 5 -> y=30..32, cols 1..6 -> x=9..27)
    c.rect(9, 30, 27, 33, BROW)
    c.rect(10, 30, 26, 31, BROW_HI)

    # Classic emerald-green villager eyes (y=33..37, crisp 3x4 blocks)
    # Left eye: white x=9..12, emerald x=12..15
    c.rect(9, 33, 12, 37, EYE_WHITE)
    c.rect(9, 36, 12, 37, EYE_WHITE_SHADE)
    c.rect(12, 33, 15, 37, EYE_GREEN)
    c.rect(12, 33, 14, 35, EYE_GREEN_HI)
    c.rect(12, 36, 15, 37, EYE_GREEN_DARK)
    # Right eye: emerald x=21..24, white x=24..27
    c.rect(21, 33, 24, 37, EYE_GREEN)
    c.rect(21, 33, 23, 35, EYE_GREEN_HI)
    c.rect(21, 36, 24, 37, EYE_GREEN_DARK)
    c.rect(24, 33, 27, 37, EYE_WHITE)
    c.rect(24, 36, 27, 37, EYE_WHITE_SHADE)

    # Expressive mouth corners beside the nose (vanilla row 8 -> y=41..44)
    c.rect(10, 41, 14, 44, SKIN_DEEP["b"])
    c.rect(22, 41, 26, 44, SKIN_DEEP["b"])
    c.rect(11, 42, 14, 43, hex_rgb("#4a2d1d"))
    c.rect(22, 42, 25, 43, hex_rgb("#4a2d1d"))

    # Iconic chunky villager nose (x=15..21, y=33..49, hanging below chin!)
    c.rect(14, 37, 22, 50, OUTLINE)
    c.grained_rect(15, 33, 21, 48, SKIN_MID)
    c.rect(15, 34, 17, 47, SKIN_LIGHT["h"])
    c.rect(19, 34, 21, 48, SKIN_SHADE["b"])
    c.rect(15, 46, 21, 48, SKIN_DEEP["b"])
    c.rect(19, 46, 21, 48, SKIN_DEEP["d"])

    # 4. Grindstone (bottom-right: x=42..62, y=46..64)
    # Clipped-top stone wheel silhouette mounted on oak side legs
    c.rect(44, 46, 60, 62, OUTLINE)
    c.rect(42, 48, 62, 62, OUTLINE)
    # Oak wooden side posts
    c.grained_rect(43, 52, 47, 62, OAK_POST)
    c.rect(43, 52, 44, 62, OAK_POST["h"])
    c.grained_rect(58, 52, 61, 62, OAK_DARK)
    # Rounded-corner stone grinding wheel
    c.grained_rect(46, 48, 59, 59, STONE_WHEEL)
    c.grained_rect(45, 50, 60, 58, STONE_WHEEL)
    c.rect(46, 48, 58, 50, STONE_WHEEL["h"])
    c.rect(45, 57, 60, 59, STONE_DARK["b"])
    c.rect(58, 50, 60, 59, STONE_DARK["b"])
    # Wheel oak axle hub
    c.rect(51, 52, 55, 56, OAK_DARK["d"])
    c.rect(52, 53, 54, 55, OAK_POST["h"])
    # Deep shadow underneath wheel
    c.rect(47, 59, 58, 62, hex_rgb("#24201e"))

    # 5. Iron Sword held across the grindstone (diagonal from hand up-right)
    sword_art = [
        "......................OOOO..",
        ".....................OHHMO..",
        "....................OHHMDO..",
        "...................OHHMDDO..",
        "..................OHHMDDDO..",
        ".................OHHMDDDO...",
        "................OHHMDDDO....",
        "...............OHHMDDDO.....",
        "..............OHHMDDDO......",
        ".............OHHMDDDO.......",
        "............OHHMDDDO........",
        "......OOO..OHHMDDDO.........",
        ".....OMMOOOHHMDDDO..........",
        ".....OOMMHHMDDDO............",
        ".......OOMMDDO..............",
        "......OOWWMMO...............",
        ".....OOWWOOOMMO.............",
        "....OOWWOO..OMMO............",
        "....OOWO.....OO.............",
        ".....OO.....................",
    ]
    sword_legend = {
        "O": OUTLINE,
        "H": IRON_HI,
        "M": IRON_MID,
        "D": IRON_SHADE,
        "W": WOOD_HILT["b"],
    }
    c.stamp_sprite(34, 33, sword_art, sword_legend)
    # Re-paint gloved fingers gripping the sword handle
    c.rect(36, 50, 40, 54, GLOVE["b"])
    c.rect(37, 50, 39, 52, GLOVE["h"])
    c.rect(36, 54, 40, 55, OUTLINE)

    # 6. Fiery Grinding Sparks bursting from blade-on-wheel contact point
    # Star-shaped contact flash (dynamic jagged silhouette, not a flat box!)
    c.rect(48, 44, 52, 48, SPARK_ORANGE)
    c.rect(46, 45, 54, 47, SPARK_ORANGE)
    c.rect(49, 43, 51, 49, SPARK_ORANGE)
    c.rect(48, 45, 52, 47, SPARK_YELLOW)
    c.rect(49, 45, 51, 47, SPARK_WHITE)

    def spark_plus(cx: int, cy: int, core, arm):
        c.rect(cx, cy, cx + 2, cy + 2, core)
        c.rect(cx, cy - 2, cx + 2, cy, arm)
        c.rect(cx, cy + 2, cx + 2, cy + 4, arm)
        c.rect(cx - 2, cy, cx, cy + 2, arm)
        c.rect(cx + 2, cy, cx + 4, cy + 2, arm)

    # Even-aligned 2x2-core sparks so every spark stays bright and sharp at 32x32!
    spark_plus(42, 36, SPARK_WHITE, SPARK_YELLOW)
    spark_plus(52, 36, SPARK_YELLOW, SPARK_ORANGE)
    spark_plus(56, 42, SPARK_YELLOW, SPARK_EMBER)
    # Smaller 2x2 flying embers
    c.rect(38, 32, 40, 34, SPARK_ORANGE)
    c.rect(46, 30, 48, 32, SPARK_YELLOW)
    c.rect(58, 30, 60, 32, SPARK_ORANGE)
    c.rect(38, 42, 40, 44, SPARK_EMBER)
    c.rect(60, 38, 62, 40, SPARK_EMBER)

    # 7. Signature In-Game Speech Bubble (top-right, even-aligned for razor-sharp 32x32!)
    # Matches SpeechText.java: clipped corners, dark #1c1a19 fill, crisp 2px bright border.
    # Placed with clean sky margin from top/right icon edges (interior x=30..58, y=6..22).
    bx0, by0, bx1, by1 = 30, 6, 58, 22  # 28x16 interior

    # Clean clipped-corner dark outer silhouette (2px thick, beveled corners, no square bumps)
    c.rect(bx0, by0 - 4, bx1, by1 + 4, OUTLINE)
    c.rect(bx0 - 4, by0, bx1 + 4, by1, OUTLINE)
    c.rect(bx0 - 2, by0 - 2, bx1 + 2, by1 + 2, OUTLINE)
    # Clean diagonal tail outline pointing down-left toward villager's head
    c.rect(34, by1 + 2, 44, by1 + 6, OUTLINE)
    c.rect(32, by1 + 4, 42, by1 + 8, OUTLINE)
    c.rect(32, by1 + 6, 38, by1 + 10, OUTLINE)

    # Crisp 2px bright white clipped-corner border (even coordinates!)
    c.rect(bx0, by0 - 2, bx1, by1 + 2, BUBBLE_BORDER)
    c.rect(bx0 - 2, by0, bx1 + 2, by1, BUBBLE_BORDER)
    # Subtle inner border shade on bottom/right edge
    c.rect(bx0, by1, bx1, by1 + 2, BUBBLE_BORDER_SHADE)
    c.rect(bx1, by0, bx1 + 2, by1, BUBBLE_BORDER_SHADE)

    # Dark charcoal bubble interior (#1c1a19)
    c.rect(bx0, by0, bx1, by1, BUBBLE_FILL)
    c.rect(bx0 + 2, by0, bx1 - 2, by0 + 2, BUBBLE_INNER_SHADE)

    # Crisp pixel tail (even-aligned white border + dark fill pointing down-left)
    c.rect(36, by1, 42, by1 + 2, BUBBLE_FILL)
    c.rect(36, by1 + 2, 40, by1 + 4, BUBBLE_FILL)
    c.rect(34, by1 + 2, 36, by1 + 6, BUBBLE_BORDER)
    c.rect(34, by1 + 6, 38, by1 + 8, BUBBLE_BORDER)
    c.rect(38, by1 + 4, 40, by1 + 6, BUBBLE_BORDER_SHADE)
    c.rect(40, by1 + 2, 42, by1 + 4, BUBBLE_BORDER_SHADE)

    # Expressive speech content inside bubble (ALL even-aligned 2px blocks -> crisp at 32x32!)
    # Top spoken row (y=8..12)
    c.rect(32, 8, 40, 12, BUBBLE_BORDER)
    c.rect(42, 8, 48, 12, MOOD_GREET)
    c.rect(42, 8, 48, 10, MOOD_GREET_HI)
    # Bottom spoken row (y=14..18)
    c.rect(32, 14, 36, 18, MOOD_GREET)
    c.rect(32, 14, 36, 16, MOOD_GREET_HI)
    c.rect(38, 14, 48, 18, BUBBLE_BORDER)
    # Right: bold warm-gold exclamation mark "!" (x=52..56, y=8..18)
    c.rect(52, 8, 56, 14, MOOD_JOY)
    c.rect(52, 8, 56, 10, MOOD_JOY_HI)
    c.rect(52, 16, 56, 18, MOOD_JOY)

    # 8. Crisp 2px pixel tile border on icon.png (even 2px thick -> clean 1px rim at 32x32!)
    if framed:
        frame_dark = hex_rgb("#1c1511")
        frame_wood = hex_rgb("#6e4c2e")
        frame_hi = hex_rgb("#8f6640")
        # 2px solid dark-framed wood border
        c.rect(0, 0, 64, 2, frame_dark)
        c.rect(0, 62, 64, 64, frame_dark)
        c.rect(0, 0, 2, 64, frame_dark)
        c.rect(62, 0, 64, 64, frame_dark)
        # Subtle inner 1px bevel highlight on top/left, wood on bottom/right
        c.rect(1, 1, 63, 2, frame_hi)
        c.rect(1, 1, 2, 63, frame_hi)
        c.rect(1, 62, 63, 63, frame_wood)
        c.rect(62, 1, 63, 63, frame_wood)

    return c


# ---------------------------------------------------------------------------
# Hand-crafted pixel typography (NO Minecraft font copy; custom clean bitmap)
# ---------------------------------------------------------------------------

# Small crisp 7px-tall 1px-stroke font for "13 trades • 10 voices • client-side"
FONT_7 = {
    "1": [
        ".#.",
        "##.",
        ".#.",
        ".#.",
        ".#.",
        ".#.",
        "###",
    ],
    "3": [
        "###.",
        "...#",
        "...#",
        ".##.",
        "...#",
        "...#",
        "###.",
    ],
    "0": [
        ".##.",
        "#..#",
        "#..#",
        "#..#",
        "#..#",
        "#..#",
        ".##.",
    ],
    "a": [
        ".....",
        ".....",
        ".###.",
        "....#",
        ".####",
        "#...#",
        ".####",
    ],
    "c": [
        "....",
        "....",
        ".###",
        "#...",
        "#...",
        "#...",
        ".###",
    ],
    "d": [
        "...#",
        "...#",
        ".###",
        "#..#",
        "#..#",
        "#..#",
        ".###",
    ],
    "e": [
        "....",
        "....",
        ".##.",
        "#..#",
        "####",
        "#...",
        ".###",
    ],
    "i": [
        "#",
        ".",
        "#",
        "#",
        "#",
        "#",
        "#",
    ],
    "l": [
        "#",
        "#",
        "#",
        "#",
        "#",
        "#",
        "#",
    ],
    "n": [
        "....",
        "....",
        "###.",
        "#..#",
        "#..#",
        "#..#",
        "#..#",
    ],
    "o": [
        "....",
        "....",
        ".##.",
        "#..#",
        "#..#",
        "#..#",
        ".##.",
    ],
    "r": [
        "...",
        "...",
        "###",
        "#..",
        "#..",
        "#..",
        "#..",
    ],
    "s": [
        "....",
        "....",
        ".###",
        "#...",
        ".##.",
        "...#",
        "###.",
    ],
    "t": [
        ".#.",
        ".#.",
        "###",
        ".#.",
        ".#.",
        ".#.",
        "..#",
    ],
    "v": [
        ".....",
        ".....",
        "#...#",
        "#...#",
        "#...#",
        ".#.#.",
        "..#..",
    ],
    "-": [
        "...",
        "...",
        "...",
        "...",
        "###",
        "...",
        "...",
    ],
    "•": [
        "..",
        "..",
        "..",
        "##",
        "##",
        "..",
        "..",
    ],
    " ": [
        "..",
        "..",
        "..",
        "..",
        "..",
        "..",
        "..",
    ],
}

# Medium crisp 11px-tall font (9px cap + 2px descender for g) for "Villagers that talk and work"
FONT_9 = {
    "V": [
        "##...##",
        "##...##",
        "##...##",
        "##...##",
        ".##.##.",
        ".##.##.",
        "..###..",
        "..###..",
        "...#...",
        ".......",
        ".......",
    ],
    "a": [
        "......",
        "......",
        "......",
        ".####.",
        "....##",
        ".#####",
        "##..##",
        "##..##",
        ".#####",
        "......",
        "......",
    ],
    "d": [
        "....##",
        "....##",
        "....##",
        ".#####",
        "##..##",
        "##..##",
        "##..##",
        "##..##",
        ".#####",
        "......",
        "......",
    ],
    "e": [
        "......",
        "......",
        "......",
        ".####.",
        "##..##",
        "######",
        "##....",
        "##..##",
        ".####.",
        "......",
        "......",
    ],
    "g": [
        "......",
        "......",
        "......",
        ".#####",
        "##..##",
        "##..##",
        "##..##",
        "##..##",
        ".#####",
        "....##",
        ".####.",
    ],
    "h": [
        "##....",
        "##....",
        "##....",
        "#####.",
        "##..##",
        "##..##",
        "##..##",
        "##..##",
        "##..##",
        "......",
        "......",
    ],
    "i": [
        "##",
        "##",
        "..",
        "##",
        "##",
        "##",
        "##",
        "##",
        "##",
        "..",
        "..",
    ],
    "k": [
        "##....",
        "##....",
        "##....",
        "##..##",
        "##.##.",
        "####..",
        "##.##.",
        "##..##",
        "##..##",
        "......",
        "......",
    ],
    "l": [
        "##",
        "##",
        "##",
        "##",
        "##",
        "##",
        "##",
        "##",
        "##",
        "..",
        "..",
    ],
    "n": [
        "......",
        "......",
        "......",
        "#####.",
        "##..##",
        "##..##",
        "##..##",
        "##..##",
        "##..##",
        "......",
        "......",
    ],
    "o": [
        "......",
        "......",
        "......",
        ".####.",
        "##..##",
        "##..##",
        "##..##",
        "##..##",
        ".####.",
        "......",
        "......",
    ],
    "r": [
        ".....",
        ".....",
        ".....",
        "#####",
        "##...",
        "##...",
        "##...",
        "##...",
        "##...",
        ".....",
        ".....",
    ],
    "s": [
        ".....",
        ".....",
        ".....",
        ".####",
        "##...",
        ".###.",
        "...##",
        "...##",
        "####.",
        ".....",
        ".....",
    ],
    "t": [
        "..##.",
        "..##.",
        "..##.",
        "#####",
        "..##.",
        "..##.",
        "..##.",
        "..##.",
        "...##",
        ".....",
        ".....",
    ],
    "w": [
        "........",
        "........",
        "........",
        "##....##",
        "##....##",
        "##.##.##",
        "##.##.##",
        ".######.",
        ".##..##.",
        "........",
        "........",
    ],
    " ": [
        "...",
        "...",
        "...",
        "...",
        "...",
        "...",
        "...",
        "...",
        "...",
        "...",
        "...",
    ],
}

# Custom bold display pixel letters (18px tall with clean beveled corners, NOT Minecraft font)
TITLE_FONT = {
    "B": [
        "##########..",
        "###########.",
        "############",
        "###......###",
        "###......###",
        "###......###",
        "###.....###.",
        "##########..",
        "##########..",
        "###.....###.",
        "###......###",
        "###......###",
        "###......###",
        "###......###",
        "############",
        "###########.",
        "##########..",
        "............",
    ],
    "e": [
        "............",
        "............",
        "............",
        "............",
        "..#######...",
        ".#########..",
        "###.....###.",
        "###.....###.",
        "###########.",
        "###########.",
        "###.........",
        "###.........",
        "###.....###.",
        "###.....###.",
        ".#########..",
        "..#######...",
        "............",
        "............",
    ],
    "y": [
        "............",
        "............",
        "............",
        "............",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        ".##########.",
        "..#########.",
        "........###.",
        "........###.",
        "..########..",
        "..#######...",
        "............",
    ],
    "o": [
        "............",
        "............",
        "............",
        "............",
        "..#######...",
        ".#########..",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        ".#########..",
        "..#######...",
        "............",
        "............",
    ],
    "n": [
        "............",
        "............",
        "............",
        "............",
        "########....",
        "#########...",
        "###....###..",
        "###....###..",
        "###....###..",
        "###....###..",
        "###....###..",
        "###....###..",
        "###....###..",
        "###....###..",
        "###....###..",
        "###....###..",
        "............",
        "............",
    ],
    "d": [
        "........###.",
        "........###.",
        "........###.",
        "........###.",
        "..#########.",
        ".##########.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        "###.....###.",
        ".##########.",
        "..#########.",
        "............",
        "............",
    ],
    "H": [
        "###......###",
        "###......###",
        "###......###",
        "###......###",
        "###......###",
        "###......###",
        "###......###",
        "############",
        "############",
        "###......###",
        "###......###",
        "###......###",
        "###......###",
        "###......###",
        "###......###",
        "###......###",
        "###......###",
        "............",
    ],
    "m": [
        "...............",
        "...............",
        "...............",
        "...............",
        "#####..#####...",
        "######.######..",
        "###..###..###..",
        "###..###..###..",
        "###..###..###..",
        "###..###..###..",
        "###..###..###..",
        "###..###..###..",
        "###..###..###..",
        "###..###..###..",
        "###..###..###..",
        "###..###..###..",
        "...............",
        "...............",
    ],
    " ": [
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
        ".....",
    ],
}


def measure_text(text: str, font: dict[str, list[str]], spacing: int = 1) -> int:
    total = 0
    for i, ch in enumerate(text):
        glyph = font[ch]
        total += len(glyph[0])
        if i + 1 < len(text):
            total += spacing
    return total


def draw_bitmap_text(
    c: Canvas,
    x: int,
    y: int,
    text: str,
    font: dict[str, list[str]],
    color: tuple[int, int, int],
    shadow: tuple[int, int, int] | None = None,
    spacing: int = 1,
    per_char_color: dict[str, tuple[int, int, int]] | None = None,
) -> int:
    cx = x
    for ch in text:
        glyph = font[ch]
        col = per_char_color.get(ch, color) if per_char_color else color
        if shadow:
            for gy, row in enumerate(glyph):
                for gx, px in enumerate(row):
                    if px == "#":
                        c.set(cx + gx + 1, y + gy + 1, shadow)
                        c.set(cx + gx, y + gy + 1, shadow)
        for gy, row in enumerate(glyph):
            for gx, px in enumerate(row):
                if px == "#":
                    c.set(cx + gx, y + gy, col)
        cx += len(glyph[0]) + spacing
    return cx - x - spacing


def draw_display_title(c: Canvas, x: int, y: int) -> int:
    """Draws 'Beyond Hmm' with crisp banded pixel shading, 1px outline & chunky drop shadow."""
    text = "Beyond Hmm"
    spacing = 2

    lit: list[tuple[int, int, int, int]] = []
    cx = x
    word_idx = 0
    for ch in text:
        if ch == " ":
            word_idx = 1
        glyph = TITLE_FONT[ch]
        for gy, row in enumerate(glyph):
            for gx, val in enumerate(row):
                if val == "#":
                    lit.append((cx + gx, y + gy, gy, word_idx))
        cx += len(glyph[0]) + spacing

    lit_set = {(px, py) for px, py, _, _ in lit}

    # 1. Chunky dark drop shadow
    shadow_col = hex_rgb("#110d16")
    for px, py, _, _ in lit:
        c.set(px + 1, py + 2, shadow_col)
        c.set(px + 2, py + 2, shadow_col)
        c.set(px + 1, py + 3, shadow_col)
        c.set(px, py + 2, shadow_col)

    # 2. Crisp 1px dark outline
    for px, py, _, _ in lit:
        for oy in (-1, 0, 1):
            for ox in (-1, 0, 1):
                if (ox != 0 or oy != 0) and (px + ox, py + oy) not in lit_set:
                    c.set(px + ox, py + oy, OUTLINE)

    # 3. Hard-edged banded pixel fill (warm cream for 'Beyond', warm gold for 'Hmm')
    beyond_bands = (
        (6, hex_rgb("#fffaf0")),
        (11, hex_rgb("#efe6d2")),
        (18, hex_rgb("#cfc0a3")),
    )
    hmm_bands = (
        (6, hex_rgb("#ffec94")),
        (11, hex_rgb("#f7c244")),
        (18, hex_rgb("#d48724")),
    )
    for px, py, gy, widx in lit:
        bands = beyond_bands if widx == 0 else hmm_bands
        col = bands[-1][1]
        for limit, bcol in bands:
            if gy < limit:
                col = bcol
                break
        if (px, py - 1) not in lit_set:
            col = hex_rgb("#ffffff") if widx == 0 else hex_rgb("#fff7c7")
        c.set(px, py, col)

    return cx - x - spacing


# ---------------------------------------------------------------------------
# Banner scenery helpers (320x180 logical grid -> 1920x1080 at 6x)
# ---------------------------------------------------------------------------

def draw_oak_tree(c: Canvas, trunk_x: int, base_y: int, scale: int = 1) -> None:
    """Draws a crisp blocky Minecraft oak tree with subtle leaf grain."""
    trunk = hex_rgb("#3b281d")
    trunk_hi = hex_rgb("#4f3627")
    leaf_dark = tones("#213b24", 1.10, 0.85)
    leaf_mid = tones("#2c4f30", 1.12, 0.86)
    leaf_hi = tones("#3b663d", 1.10, 0.88)
    h = 18 if scale == 1 else 23
    # Trunk
    c.rect(trunk_x, base_y - h, trunk_x + 4, base_y, trunk)
    c.rect(trunk_x, base_y - h, trunk_x + 1, base_y, trunk_hi)
    # Blocky Minecraft leaf canopy
    cy = base_y - h
    w_bot = 18 if scale == 1 else 22
    w_top = 10 if scale == 1 else 14
    x0 = trunk_x + 2 - w_bot // 2
    c.grained_rect(x0, cy - 8, x0 + w_bot, cy + 1, leaf_dark)
    c.grained_rect(x0 + 1, cy - 8, x0 + w_bot - 1, cy - 2, leaf_mid)
    tx0 = trunk_x + 2 - w_top // 2
    c.grained_rect(tx0, cy - 13, tx0 + w_top, cy - 7, leaf_mid)
    c.grained_rect(tx0 + 1, cy - 13, tx0 + w_top - 2, cy - 10, leaf_hi)
    c.grained_rect(x0 + 2, cy - 8, x0 + w_bot - 5, cy - 6, leaf_hi)


def draw_village_house(
    c: Canvas, x: int, y: int, w: int, h: int, roof_h: int,
    lit_window: bool = True, chimney: bool = False
) -> None:
    """Draws a crisp blocky Minecraft villager house in the dusk background."""
    wall_col = hex_rgb("#3f3a48")
    wall_cobble = tones("#383444", 1.12, 0.86)
    pillar_col = hex_rgb("#2b232a")
    roof_col = hex_rgb("#523a30")
    roof_hi = hex_rgb("#694b3e")
    roof_edge = hex_rgb("#261b19")

    # Optional smithy chimney + pixel smoke puffs
    if chimney:
        cx = x + w - 9
        cy = y - roof_h * 2 - 4
        c.rect(cx, cy, cx + 5, y, hex_rgb("#42414a"))
        c.rect(cx, cy, cx + 1, y, hex_rgb("#565460"))
        # Crisp floating smoke puffs
        c.rect(cx + 1, cy - 5, cx + 4, cy - 2, hex_rgb("#5c6882"))
        c.rect(cx + 3, cy - 10, cx + 7, cy - 7, hex_rgb("#4c5d80"))
        c.rect(cx + 6, cy - 15, cx + 9, cy - 13, hex_rgb("#3d5078"))

    # Cobblestone wall
    c.rect(x, y, x + w, y + h, wall_col)
    for py in range(y, y + h):
        for px in range(x + 2, x + w - 2):
            c.set(px, py, grain_tone(wall_cobble, px, py))
    # Corner oak log pillars
    c.rect(x, y, x + 3, y + h, pillar_col)
    c.rect(x + w - 3, y, x + w, y + h, pillar_col)

    # Stepped blocky Minecraft stair roof
    for step in range(roof_h):
        rx0 = x - 2 + step * 2
        rx1 = x + w + 2 - step * 2
        ry = y - 2 - step * 2
        if rx1 <= rx0:
            break
        c.rect(rx0, ry, rx1, ry + 2, roof_col)
        c.rect(rx0, ry, rx1, ry + 1, roof_hi)
        c.rect(rx0, ry + 2, rx1, ry + 3, roof_edge)

    # Warm glowing cottage window
    if lit_window and w >= 18 and h >= 14:
        wx = x + w // 2 - 4
        wy = y + 5
        c.rect(wx - 1, wy - 1, wx + 9, wy + 7, hex_rgb("#211a1e"))
        c.rect(wx, wy, wx + 8, wy + 6, hex_rgb("#e89a38"))
        c.rect(wx + 1, wy + 1, wx + 7, wy + 5, hex_rgb("#ffd970"))
        c.rect(wx + 3, wy, wx + 5, wy + 6, hex_rgb("#543828"))
        c.rect(wx, wy + 3, wx + 8, wy + 4, hex_rgb("#543828"))


def draw_lantern_post(c: Canvas, x: int, base_y: int) -> None:
    """Draws a Minecraft village oak post + glowing hanging lantern (nod to grind.png)."""
    post = hex_rgb("#3f2c22")
    post_hi = hex_rgb("#583e2f")
    iron = hex_rgb("#2c303a")
    c.rect(x, base_y - 24, x + 3, base_y, post)
    c.rect(x, base_y - 24, x + 1, base_y, post_hi)
    c.rect(x - 1, base_y - 25, x + 7, base_y - 23, post)
    lx, ly = x + 3, base_y - 22
    c.rect(lx + 1, ly, lx + 3, ly + 1, iron)
    c.rect(lx, ly + 1, lx + 4, ly + 6, iron)
    c.rect(lx + 1, ly + 2, lx + 3, ly + 5, hex_rgb("#ffbe45"))
    c.set(lx + 1, ly + 3, hex_rgb("#fff3ad"))
    glow = hex_rgb("#8c6b59")
    for gx, gy in ((lx - 1, ly + 3), (lx + 4, ly + 3), (lx + 1, ly + 6), (lx + 2, ly + 6)):
        c.set(gx, gy, glow)


def draw_banner(logo: Canvas) -> Canvas:
    """Draws the 320x180 cover banner (upscaled 6x to 1920x1080)."""
    c = Canvas(320, 180)

    # 1. Clean stepped dusk-to-golden-horizon pixel sky (gentle bands, zero distracting zipper lines)
    sky_bands = [
        (0, 20, "#18243e"),
        (20, 40, "#1e2e4f"),
        (40, 62, "#263a61"),
        (62, 84, "#2f4773"),
        (84, 104, "#3b5685"),
        (104, 118, "#4c6794"),
        (118, 129, "#657699"),
        (129, 139, "#8c7a82"),
        (139, 149, "#b88969"),
    ]
    for y0, y1, col in sky_bands:
        c.rect(0, y0, 320, y1, hex_rgb(col))

    # Calm pale blocky Minecraft square moon high in the upper-right sky
    mx, my = 290, 12
    c.rect(mx, my, mx + 10, my + 10, hex_rgb("#c5d4eb"))
    c.rect(mx + 1, my + 1, mx + 9, my + 9, hex_rgb("#dce6f5"))
    c.rect(mx + 2, my + 6, mx + 5, my + 8, hex_rgb("#b0c3e0"))
    c.rect(mx + 6, my + 2, mx + 8, my + 5, hex_rgb("#bdcde6"))

    # Crisp 1px twinkling dusk stars high in sky (kept away from text)
    star_hi = hex_rgb("#cbdcf5")
    star_dim = hex_rgb("#6c86b3")
    for sx, sy, bright in (
        (16, 10, True), (46, 17, False), (88, 11, True), (140, 9, False),
        (194, 14, True), (242, 10, True), (268, 22, False), (12, 33, False),
        (118, 21, False), (222, 23, False), (66, 28, False),
    ):
        c.set(sx, sy, star_hi if bright else star_dim)

    # Multi-layered Minecraft blocky clouds drifting along top edges
    def cloud(x0: int, y0: int, w: int, h: int, top_col, bot_col):
        c.rect(x0, y0, x0 + w, y0 + h, top_col)
        c.rect(x0 + 6, y0 - 2, x0 + w - 8, y0, top_col)
        c.rect(x0 + 2, y0 + h - 2, x0 + w - 2, y0 + h, bot_col)

    cloud(8, 24, 48, 6, hex_rgb("#354c78"), hex_rgb("#283b61"))
    cloud(248, 28, 56, 7, hex_rgb("#354c78"), hex_rgb("#283b61"))
    cloud(126, 20, 42, 5, hex_rgb("#2c4169"), hex_rgb("#233457"))

    # 2. Organic two-layer blocky Minecraft hills (hand-sculpted heights, zero sawtooth!)
    far_heights = [
        134, 134, 132, 130, 130, 132, 134, 136, 136, 134,
        132, 130, 128, 128, 130, 132, 134, 136, 138, 138,
        136, 134, 132, 132, 134, 136, 134, 132, 130, 130,
        132, 134, 134, 132, 130, 128, 130, 132, 134, 134,
    ]  # 40 segments * 8px = 320px
    near_heights = [
        142, 142, 140, 140, 142, 144, 144, 142, 142, 140,
        140, 142, 144, 144, 142, 142, 144, 144, 142, 140,
        140, 142, 142, 144, 144, 142, 140, 140, 142, 142,
        144, 142, 140, 140, 142, 142, 144, 142, 140, 140,
    ]
    hill_far = hex_rgb("#354863")
    hill_near = hex_rgb("#283c36")
    for idx, hy in enumerate(far_heights):
        c.rect(idx * 8, hy, (idx + 1) * 8, 150, hill_far)
    for idx, hy in enumerate(near_heights):
        c.rect(idx * 8, hy, (idx + 1) * 8, 150, hill_near)

    # Cozy village skyline framing the lower horizon (away from title/logo)
    draw_oak_tree(c, 58, 150, scale=1)
    draw_village_house(c, 4, 128, 30, 22, 6, lit_window=True)
    draw_lantern_post(c, 40, 150)

    # Subtle wooden village fence + golden wheat patch in center-horizon
    fence_col = hex_rgb("#4a3324")
    for fx in range(84, 212, 10):
        c.rect(fx, 144, fx + 2, 150, fence_col)
    c.rect(84, 146, 212, 147, fence_col)
    # Golden Minecraft wheat stalks peeking behind fence (organic staggered heights)
    wheat_base = hex_rgb("#7a622a")
    wheat_mid = hex_rgb("#b08d38")
    wheat_tip = hex_rgb("#dbb956")
    for idx, wx in enumerate(range(118, 166, 2)):
        top_y = 142 + ((idx * 3 + 1) % 3)
        c.rect(wx, top_y, wx + 2, 149, wheat_base)
        c.rect(wx, top_y, wx + 2, top_y + 3, wheat_mid)
        c.set(wx + (idx % 2), top_y, wheat_tip)

    # Right village smithy cluster (with smoking chimney + oak tree + lantern)
    draw_lantern_post(c, 228, 150)
    draw_village_house(c, 244, 134, 26, 16, 5, lit_window=True)
    draw_village_house(c, 276, 126, 36, 24, 7, lit_window=True, chimney=True)
    draw_oak_tree(c, 312, 150, scale=1)

    # 3. Foreground lush blocky Minecraft grass + village dirt path (y = 148..180)
    grass_top = tones("#4a7c3a", 1.10, 0.88)
    grass_mid = tones("#3c662f", 1.09, 0.88)
    grass_deep = tones("#2d4e23", 1.08, 0.88)
    path_pal = tones("#91774b", 1.08, 0.88)
    path_edge = tones("#735b36", 1.08, 0.88)

    c.rect(0, 148, 320, 150, hex_rgb("#5f994a"))
    c.grained_rect(0, 150, 320, 157, grass_top)
    c.grained_rect(0, 157, 320, 168, grass_mid)
    c.grained_rect(0, 168, 320, 180, grass_deep)

    # Village dirt path with subtle cobble stepping stones
    c.grained_rect(0, 158, 320, 160, path_edge)
    c.grained_rect(0, 160, 320, 167, path_pal)
    c.grained_rect(0, 167, 320, 169, path_edge)
    stone_step = hex_rgb("#7d8085")
    stone_step_hi = hex_rgb("#999ca1")
    for sx, sy in ((54, 162), (108, 163), (178, 162), (242, 163)):
        c.rect(sx, sy, sx + 6, sy + 3, stone_step)
        c.rect(sx + 1, sy, sx + 5, sy + 1, stone_step_hi)

    # Tiny blocky wildflowers (poppies & dandelions)
    for fx, fy, petal in (
        (22, 153, "#d93b3b"), (74, 154, "#f2cf44"), (116, 172, "#d93b3b"),
        (192, 153, "#f2cf44"), (224, 173, "#d93b3b"), (296, 154, "#f2cf44"),
    ):
        c.rect(fx, fy, fx + 2, fy + 1, hex_rgb(petal))
        c.rect(fx, fy + 1, fx + 2, fy + 2, hex_rgb("#264a1f"))

    # Gentle warm golden sparks / fireflies near lower horizon
    for ex, ey, col in (
        (104, 134, SPARK_YELLOW), (112, 128, SPARK_ORANGE), (92, 140, SPARK_ORANGE),
        (206, 137, SPARK_YELLOW), (218, 131, SPARK_ORANGE),
    ):
        c.set(ex, ey, col)

    # 4. Hero Logo Plaque on the Left (horizontally balanced inside 8% safe zone!)
    # 64x64 exact logo inside 4px oak-and-iron frame -> 72x72 at x=36..108, y=42..114
    lx, ly = 40, 46  # exact 64x64 logo origin (occupies 40..104, 46..110)
    # Plaque drop shadow
    c.rect(lx - 2, ly - 2, lx + 69, ly + 70, hex_rgb("#101626"))
    # Outer dark outline of plaque
    c.rect(lx - 4, ly - 4, lx + 68, ly + 68, OUTLINE)
    # Warm oak wood frame
    oak_frame = tones("#7c5432", 1.10, 0.85)
    c.grained_rect(lx - 3, ly - 3, lx + 67, ly + 67, oak_frame)
    # Frame top-left highlight & bottom-right shadow
    c.rect(lx - 3, ly - 3, lx + 67, ly - 2, hex_rgb("#a8784e"))
    c.rect(lx - 3, ly - 3, lx - 2, ly + 67, hex_rgb("#a8784e"))
    c.rect(lx - 3, ly + 66, lx + 67, ly + 67, hex_rgb("#4a301b"))
    c.rect(lx + 66, ly - 3, lx + 67, ly + 67, hex_rgb("#4a301b"))
    # Iron corner rivets
    for rx, ry in ((lx - 2, ly - 2), (lx + 65, ly - 2), (lx - 2, ly + 65), (lx + 65, ly + 65)):
        c.set(rx, ry, IRON_MID)
        c.set(rx + 1, ry + 1, IRON_DARK)

    # Blit exact 64x64 logo art at 1:1 grid scale
    c.blit(logo, lx, ly)

    # 5. Right Typography Column (x = 120..284, centered nicely inside 8% safe zone!)
    tx = 120

    # Title: "Beyond Hmm"
    title_w = draw_display_title(c, tx, 47)

    # Subtle speech-palette pixel divider (emerald + gold + white)
    bar_y = 70
    c.rect(tx, bar_y, tx + 26, bar_y + 2, MOOD_GREET)
    c.rect(tx, bar_y, tx + 26, bar_y + 1, MOOD_GREET_HI)
    c.rect(tx + 29, bar_y, tx + 41, bar_y + 2, MOOD_JOY)
    c.rect(tx + 29, bar_y, tx + 41, bar_y + 1, MOOD_JOY_HI)
    c.rect(tx + 44, bar_y, tx + 48, bar_y + 2, BUBBLE_BORDER)

    # Tagline: "Villagers that talk and work"
    tagline = "Villagers that talk and work"
    tag_w = measure_text(tagline, FONT_9, spacing=1)
    draw_bitmap_text(
        c,
        tx,
        77,
        tagline,
        FONT_9,
        color=hex_rgb("#f7f5ee"),
        shadow=hex_rgb("#131826"),
        spacing=1,
    )

    # Metadata bar: "13 trades • 10 voices • client-side"
    meta = "13 trades • 10 voices • client-side"
    meta_w = measure_text(meta, FONT_7, spacing=1)
    px0 = tx
    py0 = 96
    px1 = tx + meta_w + 12
    py1 = py0 + 15

    # Clipped-corner dark speech-bubble pill
    c.rect(px0 + 1, py0 + 2, px1 + 1, py1 + 2, hex_rgb("#101626"))
    pill_border = hex_rgb("#688c66")
    pill_border_hi = MOOD_GREET
    c.rect(px0 + 1, py0, px1 - 1, py1, pill_border)
    c.rect(px0, py0 + 1, px1, py1 - 1, pill_border)
    c.rect(px0 + 1, py0, px1 - 1, py0 + 1, pill_border_hi)
    c.rect(px0 + 1, py0 + 1, px1 - 1, py1 - 1, BUBBLE_FILL)
    c.rect(px0 + 2, py0 + 1, px1 - 2, py0 + 2, BUBBLE_INNER_SHADE)

    draw_bitmap_text(
        c,
        px0 + 6,
        py0 + 4,
        meta,
        FONT_7,
        color=hex_rgb("#e8ebe4"),
        shadow=None,
        spacing=1,
        per_char_color={
            "•": MOOD_JOY,
            "1": MOOD_GREET_HI,
            "3": MOOD_GREET_HI,
            "0": MOOD_GREET_HI,
        },
    )

    # Enforce strict 8% safe zone (320x180 -> x in [26, 294], y in [15, 165])
    assert lx - 4 >= 26, f"Logo left {lx - 4} crosses 8% safe zone"
    assert tx + title_w <= 294, f"Title right {tx + title_w} crosses 8% safe zone"
    assert tx + tag_w <= 294, f"Tagline right {tx + tag_w} crosses 8% safe zone"
    assert px1 <= 294, f"Metadata pill right {px1} crosses 8% safe zone"
    assert ly - 4 >= 15 and py1 <= 165, "Vertical bounds cross 8% safe zone"

    return c


def main() -> None:
    logo = draw_logo(framed=True)
    icon_128 = logo.img.resize((128, 128), Image.Resampling.NEAREST)
    icon_128.save(ICON)

    logo_inner = draw_logo(framed=False)
    banner_logical = draw_banner(logo_inner)
    banner_1080p = banner_logical.img.resize((1920, 1080), Image.Resampling.NEAREST)
    banner_1080p.save(BANNER)

    print(f"Wrote {ICON.relative_to(ROOT)} and {BANNER.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
