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
            for key, f in (("h", 1.14), ("b", 1.0), ("d", 0.82))}


def cloth(value):
    """The same for an accent, in capitals so a grid can use both."""
    return {key.upper(): colour for key, colour in tones(value).items()}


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
        """Paints rows of letters from the top of a face; '.' and missing rows stay clear."""
        x0, y0, width, height = self.boxes[hat][face]
        if len(rows) > height:
            raise ValueError(f"{face} has {height} rows, got {len(rows)}")
        for y, row in enumerate(rows):
            if len(row) != width:
                raise ValueError(f"{face} row {y} needs {width} columns: {row!r}")
            for x, letter in enumerate(row[::-1] if flip else row):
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


def male(o):
    """Short, neat crop with a side parting."""
    hair = tones("#4a3020")
    o.paint("top", ["dbbbbbbd", "bbbhbbbb", "bbhhbbbb", "bbbbbhbb",
                    "bdbbbbbb", "bdbbhbbb", "bdbhhbbb", "bdbbbbbb"], hair)
    o.paint("front", ["bdbbbbbb", "bd...dbb", "d......d"], hair)
    o.sides(["bbbbbbbb", "bbbbhbbb", "dbbbbbbd", "d..dbbbd", "d....bbd", ".....ddd"], hair)
    o.paint("back", ["bbbbbbbb", "bbhbbbbb", "bbbbbhbb", "bbbbbbbb", "dbbbbbbd", ".dddddd."], hair)


def female(o):
    """A faded red kerchief over brown hair."""
    colours = {**tones("#3d281b"), **cloth("#8c4a3c")}
    o.paint("top", ["DBBBBBBD", "BBBBBBBB", "BBHBBBBB", "BBBBBHBB",
                    "BBBBBBBB", "BHBBBBBB", "BBBBBBBB", "DDDDDDDD"], colours)
    o.paint("front", ["BBBHBBBB", "DDDDDDDD", "bbd..dbb", "bd....db", "d......d"], colours)
    o.sides(["BBBBBBBB", "DDBBBBBB", "bbDDBBBB", "bbbbDDBB", "bbbbbbDD",
             "dbbhbbbd", ".dbbbbbd", "..dddbd."], colours)
    o.paint("back", ["BBBBBBBB", "BBHBBBBB", "BBBBBHBB", "BBBBBBBB", "DBBBBBBD",
                     "bDBBBBDb", "bbDBBDbb", "dbbbbbbd", ".dddddd."], colours)
    o.paint("back", ["........", "........", "........", "........", "...BB...",
                     "...BB...", "..D..D.."], colours, hat=True)


def deep(o):
    """Bald, with a full black beard."""
    beard = tones("#261f1c")
    clear = ["........"] * 5
    o.paint("front", clear + ["........", "d......d", "bb....bb", "bbb..bbb", "bbbhbbbb"], beard)
    o.sides(clear + ["dd......", "bbd.....", "bbbd....", "bbbbd...", "dbbbd..."], beard)
    o.paint("front", clear + ["........", "........", "b......b", "bb....bb", "dbbbbbbd"], beard, hat=True)


def low(o):
    """Centre parting, drawn back into a low bun."""
    hair = tones("#2f1e17")
    o.paint("top", ["dbbddbbd", "bbbddbbb", "bhbddbhb", "bbbddbbb",
                    "bbbddbbb", "bhbddbhb", "bbbddbbb", "bbbddbbb"], hair)
    o.paint("front", ["bbbddbbb", "bbd..dbb", "bd....db", "d......d", "d......d"], hair)
    o.sides(["bbbbbbbb", "bbhhbbbb", "dbbbhhbb", "ddbbbbhb", ".ddbbbbb",
             "...ddbbb", ".....dbb", "......dd"], hair)
    o.paint("back", ["bbbbbbbb", "bbbbbbbb", "bhbbbbhb", "bbbbbbbb", "bbbbbbbb",
                     "dbbbbbbd", "dbbbbbbd", ".dbbbbd."], hair)
    o.paint("back", ["........", "........", "........", "........", "........",
                     "..bhhb..", "..hbbh..", "..bbbb..", "..dbbd.."], hair, hat=True)


def high_male(o):
    """Shaggy mop with an uneven fringe."""
    hair = tones("#5a3a22")
    o.paint("top", ["dbbbbbbd", "bbhbbbbb", "bhbbbhbb", "bbbdbbhb",
                    "bbdbbbbb", "hbbbhbbb", "bbhbbdbb", "bbbbhbbb"], hair)
    o.paint("front", ["bbbbhbbb", "bhbbbdbb", "bdbd.bdb", "d..d...d", "d......."], hair)
    o.sides(["bbbbbbbb", "bhbbhbbb", "bbbbbbhb", "dbdbbbbb", "d..dbdbb",
             "....d.bb", "......bd", "......d."], hair)
    o.paint("back", ["bbbbbbbb", "bhbbbhbb", "bbbbbbbb", "bbhbbbhb", "bbbbbbbb",
                     "dbbdbbbd", "bdb.bbdb", ".d..d.d."], hair)
    o.paint("front", ["hbhbbhbb", "b.bd.b.b"], hair, hat=True)


def high_female(o):
    """Parted hair with two braids tied in dull teal."""
    colours = {**tones("#4f321e"), **cloth("#3f6b60")}
    o.paint("top", ["dbbddbbd", "bbbddbbb", "bhbddbhb", "bbbddbbb",
                    "bbbddbbb", "bhbddbhb", "bbbddbbb", "bbbddbbb"], colours)
    o.paint("front", ["bbbddbbb", "bbd..dbb", "bd....db", "d......d", "d......d"], colours)
    o.sides(["bbbbbbbb", "bbhbbbbb", "bbbbbhbb", "bbbbbbbb", "bbdbbbbb",
             "bd..dbbd"], colours)
    o.paint("back", ["bbbddbbb", "bbbddbbb", "bhbddbhb", "bbbddbbb", "dbbddbbd",
                     ".dbddbd."], colours)
    above = ["........"] * 3
    o.paint("front", above + ["b......b", "h......h", "d......d", "h......h", "d......d",
                              "B......B", "d......d"], colours, hat=True)
    o.sides(above + ["b.......", "d.......", "h.......", "d.......", "h.......",
                     "B.......", "d......."], colours, hat=True)


def gruff(o):
    """Bald on top, with a fringe round the sides and a heavy moustache."""
    hair = tones("#3b2c22")
    o.paint("front", ["........", "........", "........", "........", "d......d",
                      "b......b", "d......d", "dbb..bbd"], hair)
    o.sides(["........", "........", "........", "....dddd", "dddbbbbb",
             "bbbbbhbb", "bbdbbbbb", "d...dbbd", "......d."], hair)
    o.paint("back", ["........", "........", "........", "dddddddd", "bbbbbbbb",
                     "bbhbbbhb", "bbbbbbbb", "dbbdbbbd", ".d.dd.d."], hair)


def lady(o):
    """Black hair pinned up high under a moss band, with gold earrings."""
    colours = {**tones("#1f1a19"), **cloth("#56663a"), "g": (201, 160, 66)}
    o.paint("top", ["dbbbbbbd", "bbbbbbbb", "bbhbbhbb", "bbbbbbbb",
                    "BBBBBBBB", "bbbbbbbb", "bhbbbbhb", "bbbbbbbb"], colours)
    o.paint("front", ["bbbhbbbb", "BBBBBBBB", "bd....db", "d......d"], colours)
    o.paint("front", ["........"] * 7 + ["g......g"], colours, hat=True)
    o.sides(["bbBbbbbb", "bbBbhbbb", "dbBbbbhb", "d.Bbbbbb", "..Bdbbbb",
             "....ddbb", "......dd"], colours)
    o.paint("back", ["bbbbbbbb", "bbhbbhbb", "bbbbbbbb", "bbbbbbbb", "dbbbbbbd",
                     ".ddbbdd."], colours)
    o.paint("top", ["..bhhb..", "..hbbh..", "..bbbb..", "..dbbd.."], colours, hat=True)
    o.paint("back", ["..bbbb..", "..dbbd.."], colours, hat=True)


def boy(o):
    """Tousled crop with a tuft that will not lie flat."""
    hair = tones("#44291a")
    o.paint("top", ["dbbbbbbd", "bbhbbbbb", "bbbbbhbb", "bbbbbbbb",
                    "bhbbbbbb", "bbbbhbbb", "bbbbbbbb"], hair)
    o.paint("front", ["bbhbbbbb", "bdbbhbdb", "d..dbd.d"], hair)
    o.sides(["bbbbbbb", "bhbbbhb", "dbdbbbb", "...dbbb", "....dbd"], hair)
    o.paint("back", ["bbbbbbbb", "bhbbbbhb", "bbbbbbbb", "bbbhbbbb", "dbbbbbbd",
                     ".d.dd.d."], hair)
    o.paint("top", ["........", "........", "........", "...h....", "...bh..."], hair, hat=True)


def girl(o):
    """Two short bunches tied in faded red."""
    colours = {**tones("#553620"), **cloth("#94463a")}
    o.paint("top", ["dbbddbbd", "bbbddbbb", "bhbddbhb", "bbbddbbb",
                    "bbbddbbb", "bhbddbhb", "bbbddbbb"], colours)
    o.paint("front", ["bbbddbbb", "bbd..dbb", "bd....db", "d......d"], colours)
    o.sides(["bbbbbbb", "bbhbbbb", "bbbbhbb", "dbbbbbb", "..ddbbd"], colours)
    o.paint("back", ["bbbddbbb", "bhbddbhb", "bbbddbbb", "dbbddbbd", ".dbddbd."], colours)
    o.sides([".......", "BB.....", "bhb....", "bbbb...", "dbbd...", ".dd...."], colours, hat=True)
    o.paint("front", ["........", "B......B", "h......h", "b......b", "d......d"], colours, hat=True)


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
