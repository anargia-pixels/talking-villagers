"""Draws the hair and beards for each voice, plus the two vanilla skin packs.

The mod does not ship whole skins. In game it takes a villager texture, tints the
skin brown and lays one of these overlays on top, so the result keeps vanilla's
face, shading and clothes. Edit this file rather than the PNGs. No dependencies.
Run from anywhere:

  python3 -I tools/looks.py
"""

import json
import shutil
import struct
import zlib
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RESOURCES = ROOT / "src" / "main" / "resources"
HAIR = RESOURCES / "assets" / "talkingvillagers" / "textures" / "entity" / "villager" / "hair"
PACK_FORMAT = (97, 1)  # Minecraft 26.3


def tones(value):
    """Three close shades of one colour: low contrast, like vanilla's own textures."""
    base = tuple(int(value[i:i + 2], 16) for i in (1, 3, 5))
    return {key: tuple(min(255, round(c * f)) for c in base)
            for key, f in (("h", 1.09), ("b", 1.0), ("d", 0.88))}


def cloth(value):
    """The same for an accent, in capitals so a grid can use both."""
    return {key.upper(): colour for key, colour in tones(value).items()}


def grain(letter, x, y):
    """Picks the shade for one texture pixel. Fixed by position, so every run draws the same."""
    pick = (x * 7 + y * 13 + x * y * 3) % 11
    shade = "h" if pick < 2 else "d" if pick < 5 else "b"
    return shade.upper() if letter == "B" else shade


class Overlay:
    """A 64x64 texture, transparent wherever the villager's own skin should show."""

    def __init__(self, adult):
        self.pixels = [[(0, 0, 0, 0)] * 64 for _ in range(64)]
        height, depth, hat = (10, 8, (32, 0)) if adult else (8, 7, (0, 30))
        self.height = height
        self.boxes = {}
        for layer, (u, v) in ((False, (0, 0)), (True, hat)):
            self.boxes[layer] = {
                "top": (u + depth, v, 8, depth),
                "right": (u, v + depth, depth, height),
                "front": (u + depth, v + depth, 8, height),
                "left": (u + depth + 8, v + depth, depth, height),
                "back": (u + 2 * depth + 8, v + depth, 8, height),
            }

    def paint(self, face, rows, palette, hat=False, flip=False):
        """Paints rows of letters from the top of a face; '.' and missing rows stay clear.

        'b' and 'B' are grained with the two shades beside them, as vanilla's own skin is.
        """
        x0, y0, width, height = self.boxes[hat][face]
        if len(rows) > height:
            raise ValueError(f"{face} has {height} rows, got {len(rows)}")
        for y, row in enumerate(rows):
            if len(row) != width:
                raise ValueError(f"{face} row {y} needs {width} columns: {row!r}")
            for x, letter in enumerate(row[::-1] if flip else row):
                if letter in "bB":
                    letter = grain(letter, x0 + x, y0 + y)
                if letter != ".":
                    self.pixels[y0 + y][x0 + x] = (*palette[letter], 255)

    def sides(self, rows, palette, hat=False):
        """Both sides at once. Rows read from the face (first letter) to the back."""
        self.paint("left", rows, palette, hat)
        self.paint("right", rows, palette, hat, flip=True)

    def png(self):
        raw = b"".join(b"\0" + bytes(v for pixel in row for v in pixel) for row in self.pixels)

        def chunk(tag, data):
            return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data))

        header = struct.pack(">IIBBBBB", 64, 64, 8, 6, 0, 0, 0)
        return b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")


# Faces are 8 wide. Adults are 10 tall with brows on row 5, eyes on row 6 and
# the mouth on row 8; children are 8 tall with brows on row 4. The nose covers
# the two middle columns from the eyes down. "top" rows run from back to front.


def full(rows, width=8):
    return ["b" * width] * rows


def male(o):
    """Short crop."""
    hair = tones("#3b281c")
    o.paint("top", full(8), hair)
    o.paint("front", ["bbbbbbbb", "b......b"], hair)
    o.sides(full(3) + ["....bbbb"] * 3, hair)
    o.paint("back", full(6), hair)


def female(o):
    """Bob held by a faded red band."""
    colours = {**tones("#33221a"), **cloth("#74392e")}
    band = "BBBBBBBB"
    o.paint("top", full(8), colours)
    o.paint("front", ["bbbbbbbb", band, "bb....bb", "b......b"], colours)
    o.sides(["bbbbbbbb", band, "bbbbbbbb"] + ["..bbbbbb"] * 4, colours)
    o.paint("back", ["bbbbbbbb", band] + full(6), colours)


def deep(o):
    """Bald, with a full beard."""
    beard = tones("#211a17")
    o.paint("front", ["........"] * 6 + ["b......b", "b......b", "bbb..bbb", "bbbbbbbb"], beard)
    o.sides(["........"] * 5 + ["b.......", "bb......"] + ["bbbb...."] * 3, beard)


def low(o):
    """Long hair to the shoulders, parted in the middle."""
    hair = tones("#261a14")
    o.paint("top", full(8), hair)
    o.paint("front", ["bbbbbbbb", "bbb..bbb", "bb....bb", "b......b", "b......b"], hair)
    o.sides(full(3) + ["..bbbbbb"] * 6, hair)
    o.paint("back", full(9), hair)


def high_male(o):
    """Thick hair with the fringe swept to one side."""
    hair = tones("#4a3121")
    o.paint("top", full(8), hair)
    o.paint("front", ["bbbbbbbb", "bbbbbbbb", "bbbbb..b", "bb......"], hair)
    o.sides(full(4) + ["...bbbbb"] * 2, hair)
    o.paint("back", full(7), hair)


def high_female(o):
    """Two braids over the front, tied in dull teal."""
    colours = {**tones("#422a1c"), **cloth("#3a5c52")}
    o.paint("top", full(8), colours)
    o.paint("front", ["bbbbbbbb", "bbb..bbb", "bb....bb"] + ["b......b"] * 5
            + ["B......B", "b......b"], colours)
    o.sides(full(3) + ["bb...bbb"] * 2 + ["bb......"] * 3 + ["BB......", "bb......"], colours)
    o.paint("back", full(5), colours)


def gruff(o):
    """Bald on top, with hair round the back and a moustache."""
    hair = tones("#2e221b")
    o.paint("front", ["........"] * 7 + [".bb..bb.", ".b....b."], hair)
    o.sides(["........"] * 3 + ["..bbbbbb"] * 2 + ["...bbbbb"] * 2, hair)
    o.paint("back", ["........"] * 3 + full(4), hair)


def lady(o):
    """Short black hair, with gold earrings."""
    colours = {**tones("#1d1918"), "g": (190, 152, 66)}
    o.paint("top", full(8), colours)
    o.paint("front", ["bbbbbbbb", "bbbbbbbb", "b......b"], colours)
    o.sides(full(4) + ["....bbbb"] * 2 + ["........", "...g...."], colours)
    o.paint("back", full(6), colours)


def boy(o):
    """Short crop."""
    hair = tones("#3a271b")
    o.paint("top", full(7), hair)
    o.paint("front", ["bbbbbbbb", "bbb....b"], hair)
    o.sides(full(2, 7) + ["...bbbb"] * 2, hair)
    o.paint("back", full(5), hair)


def girl(o):
    """Two short pigtails tied in faded red."""
    colours = {**tones("#3f2a1d"), **cloth("#94463a")}
    o.paint("top", full(7), colours)
    o.paint("front", ["bbbbbbbb", "bbb..bbb", "b......b"], colours)
    o.sides(full(2, 7) + ["...bbbb", "....BB."] + ["....bb."] * 3, colours)
    o.paint("back", full(4), colours)


ADULTS = (male, female, deep, low, high_male, high_female, gruff, lady)
CHILDREN = (boy, girl)


def main():
    shutil.rmtree(HAIR.parent, ignore_errors=True)
    HAIR.mkdir(parents=True)
    for looks, adult in ((ADULTS, True), (CHILDREN, False)):
        for look in looks:
            overlay = Overlay(adult)
            look(overlay)
            (HAIR / f"{look.__name__}.png").write_bytes(overlay.png())
    # Each pack only says which villager to start from; the mod does the rest in game.
    for scale, name in ((1, "vanilla_16x"), (2, "vanilla_32x")):
        pack = RESOURCES / "resourcepacks" / name
        shutil.rmtree(pack, ignore_errors=True)
        marker = pack / "assets" / "talkingvillagers" / "skin_style.json"
        marker.parent.mkdir(parents=True)
        marker.write_text(json.dumps({"vanilla": True, "scale": scale}) + "\n")
        (pack / "pack.mcmeta").write_text(json.dumps({"pack": {
            "description": f"Voice skins on Mojang's villager, {16 * scale}x",
            "min_format": list(PACK_FORMAT), "max_format": list(PACK_FORMAT),
        }}, indent=1) + "\n")
    print("overlays written")


if __name__ == "__main__":
    main()
