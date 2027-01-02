#!/usr/bin/env python3
"""The woolly rhino, ground sloth, giant beaver, moose, wild boar and terror bird: shapes, skins, eggs, and what they leave.

Writes their files for Java (java-1.21.11 and java) and for Bedrock (tools/animals). Shapes use Java model space:
y points down, the ground is y=24, and -z is forward.
Run:  python3 tools/gen_wild.py     (needs Pillow), then tools/gen_bedrock.py
"""
import json, math, os, random, re
from PIL import Image
ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
JAVA = [os.path.join(ROOT, "java-1.21.11/src/main/resources"), os.path.join(ROOT, "java/src/main/resources")]
SHAPES = [os.path.join(ROOT, p, "java/io/github/livinganimals/client/WildShapes.java") for p in ("java-1.21.11/src/main", "java/src/client")]
BED = os.path.join(ROOT, "tools/animals"); NS = "living_animals"

def box(style, x, y, z, w, h, d, skin=None): return (style, x, y, z, w, h, d, skin or style)
def both(name, parent, piv, rot, *boxes, mirror=False):
    """The same part on the right and on the left. The pivot, and turns to the side, are mirrored."""
    out = []
    for side, s in (("right", -1), ("left", 1)):
        bs = [(b[0], -b[1] - b[4] if mirror and s < 0 else b[1], *b[2:]) for b in boxes]
        out.append((name.replace("*", side), parent, (piv[0] * s, piv[1], piv[2]), (rot[0], rot[1] * s, rot[2] * s), bs))
    return out

Z = (0, 0, 0)
MODELS = {
    "woolly_rhino": [
        ("body", None, (0, 0, 0), Z, [box("fur", -7, 0, -11, 14, 13, 23)]),
        ("hump", "body", (0, 0, -6), Z, [box("fur", -6, -4, -5, 12, 5, 11, "hump")]),
        ("skirt", "body", (0, 12, 0), Z, [box("fringe", -8, 0, -11, 16, 5, 22)]),
        ("tail", "body", (0, 3, 12), (.3, 0, 0), [box("fur", -1, 0, -1, 2, 9, 2, "tail")]),
        ("head", None, (0, 5, -10), (.3, 0, 0), [box("fur", -4, -4, -12, 8, 9, 13, "head"), box("muzzle", -3, -1, -15, 6, 6, 3)]),
        ("horn", "head", (0, -2, -13), (.2, 0, 0), [box("horn", -1, -8, -2, 3, 9, 3, "horn_base")]),
        ("horn_tip", "horn", (.5, -8, -.5), (-.35, 0, 0), [box("horn", -1, -7, -1, 2, 7, 2, "horn_tip")]),
        ("horn_back", "head", (0, -4, -7), (.15, 0, 0), [box("horn", -1, -4, -1, 2, 5, 2, "horn_back")]),
        *both("*_ear", "head", (3.4, -4, -1), (0, 0, .25), box("fur", -1, -3, -.5, 2, 3, 1, "ear")),
        *both("*_front_leg", None, (4.2, 13, -7), Z, box("leg", -2.5, 0, -2.5, 5, 11, 5)),
        *both("*_hind_leg", None, (4.2, 13, 8), Z, box("leg", -2.5, 0, -2.5, 5, 11, 5)),
    ],
    "ground_sloth": [
        ("body", None, (0, 8, 9), Z, [box("fur", -8, -10, -20, 16, 16, 24)]),
        ("tail", "body", (0, -2, 2), (.95, 0, 0), [box("fur", -3, 0, -3, 6, 15, 6, "tail")]),
        ("head", "body", (0, -4, -19), (.1, 0, 0), [box("fur", -4, -5, -8, 8, 9, 9, "head"), box("muzzle", -2.5, -1, -13, 5, 5, 5)]),
        *both("*_ear", "head", (4, -3, -2), Z, box("fur", -.5, -1, -1, 1, 2, 2, "ear")),
        *both("*_front_leg", "body", (7, 1, -15), Z, box("fur", -2.5, -1, -2.5, 5, 16, 5, "arm"), box("claw", -2.5, 13, -5.5, 1, 2, 3), box("claw", -.5, 13, -5.5, 1, 2, 3), box("claw", 1.5, 13, -5.5, 1, 2, 3)),
        *both("*_hind_leg", None, (5, 12, 8), Z, box("leg", -3.5, -2, -3.5, 7, 14, 7), box("claw", -2.5, 10, -5.5, 1, 2, 2, "toe"), box("claw", 1.5, 10, -5.5, 1, 2, 2, "toe")),
    ],
    "giant_beaver": [
        ("body", None, (0, 9, 0), Z, [box("fur", -6, 0, -8, 12, 10, 18)]),
        ("tail", "body", (0, 7, 9), (-.12, 0, 0), [box("scales", -4, -1, 0, 8, 2, 14)]),
        ("head", None, (0, 13, -7), Z, [box("fur", -4, -5, -7, 8, 8, 8, "head"), box("muzzle", -3, -1, -9, 6, 4, 2), box("teeth", -1, 3, -8.5, 2, 3, 1)]),
        *both("*_ear", "head", (3.4, -4.5, -2), Z, box("fur", -1, -1.5, -.5, 2, 2, 1, "ear")),
        *both("*_front_leg", None, (4, 18, -5), Z, box("leg", -1.5, 0, -1.5, 3, 6, 3)),
        *both("*_hind_leg", None, (4.5, 18, 6), Z, box("leg", -2, 0, -3, 4, 6, 5, "hind")),
    ],
    "moose": [
        ("body", None, (0, -4, 0), Z, [box("fur", -6, 0, -10, 12, 13, 22)]),
        ("hump", "body", (0, 0, -5), Z, [box("fur", -4, -3, -5, 8, 4, 10, "hump")]),
        ("tail", "body", (0, 2, 12), (.3, 0, 0), [box("fur", -1, 0, -1, 2, 4, 1, "tail")]),
        ("head", None, (0, -1, -9), (.1, 0, 0), [box("fur", -3, -5, -6, 6, 10, 8, "neck"), box("fur", -3, -7, -13, 6, 7, 9, "head"), box("muzzle", -3.5, -5, -19, 7, 6, 6), box("fur", -1, 0, -9, 2, 6, 3, "bell")]),
        *both("*_ear", "head", (3, -6, -5), (0, 0, 1.1), box("fur", -1, -4, -.5, 2, 4, 1, "ear")),
        ("antlers", "head", (0, -7, -7), Z, []),
        *both("antler_*", "antlers", (2, 0, 0), (0, 0, -.45), box("antler", 0, -1, -1, 5, 2, 2, "beam"), box("antler", 5, -1, -5, 9, 1, 10, "palm"),
              *[box("antler", x, -5 + (i % 2), z, 1, 4, 1, "tine") for i, (x, z) in enumerate(((6, -5), (9, -5), (13, -4), (13, -1), (13, 2), (10, 4), (7, 4)))], mirror=True),
        *both("*_front_leg", None, (3.9, 8, -7), Z, box("leg", -2, 0, -2, 4, 16, 4)),
        *both("*_hind_leg", None, (3.9, 8, 9), Z, box("leg", -2, 0, -2, 4, 16, 4)),
    ],
    "wild_boar": [
        ("body", None, (0, 9, 0), Z, [box("fur", -4.5, 0, -7, 9, 9, 15)]),
        ("mane", "body", (0, 0, -7), Z, [box("mane", -1.5, -2, 0, 3, 3, 12)]),
        ("tail", "body", (0, 1, 8), (.35, 0, 0), [box("fur", -.5, 0, -.5, 1, 6, 1, "tail")]),
        ("head", None, (0, 12, -6), (.12, 0, 0), [box("fur", -3.5, -4, -6, 7, 8, 7, "head"), box("muzzle", -2, 0, -10, 4, 4, 4), box("tusk", -3, 0, -9, 1, 3, 1), box("tusk", 2, 0, -9, 1, 3, 1)]),
        *both("*_ear", "head", (2.6, -3.5, -1), (0, 0, .35), box("fur", -1, -3, -.5, 2, 3, 1, "ear")),
        *both("*_front_leg", None, (2.8, 17, -4.5), Z, box("leg", -1.5, 0, -1.5, 3, 7, 3)),
        *both("*_hind_leg", None, (2.8, 17, 5.5), Z, box("leg", -1.5, 0, -1.5, 3, 7, 3)),
    ],
    "terror_bird": [
        ("body", None, (0, 2, 1), (-.12, 0, 0), [box("feathers", -5, 0, -7, 10, 10, 14)]),
        ("tail", "body", (0, 1, 6), (.3, 0, 0), [box("quills", -4, 0, 0, 8, 2, 9)]),
        *both("*_wing", "body", (5, 1, -4), (.15, 0, -.08), box("quills", 0, 0, 0, 1, 7, 10, "wing"), mirror=True),
        ("neck", "body", (0, 4, -6), (.22, 0, 0), [box("feathers", -2, -15, -2, 4, 16, 4, "neck")]),
        ("head", "neck", (0, -14, 0), (-.1, 0, 0), [box("feathers", -3, -6, -5, 6, 7, 8, "head"), box("beak", -2, -5, -12, 4, 5, 7), box("beak", -1.5, 0, -12, 3, 3, 2, "hook")]),
        ("crest", "head", (0, -5, 1), (-.5, 0, 0), [box("crest", -1, -5, 0, 2, 5, 5)]),
        *both("*_leg", None, (3, 10, 1), Z, box("feathers", -2, -1, -2.5, 4, 7, 5, "thigh"), box("shin", -1, 6, -.5, 2, 8, 2), box("shin", -1.5, 13, -4, 3, 1, 5, "foot"), box("claw", -1.5, 13, -5, 1, 1, 1), box("claw", .5, 13, -5, 1, 1, 1)),
    ],
}
# dark, middle, light of each material
COLOURS = {
    "woolly_rhino": dict(fur=("5a3a22", "73492b", "8a5c38"), fringe=("452b19", "5a3a22", "6b4528"), leg=("4a2f1c", "5c3b24", "6b482d"), muzzle=("6e5a4a", "85705d", "97826e"), horn=("4b443c", "6b6257", "8d8374")),
    "ground_sloth": dict(fur=("75593a", "947249", "b18d5f"), leg=("5f472e", "75593a", "87683f"), muzzle=("3e3128", "55443a", "67544a"), claw=("3a332c", "544b41", "6e6456")),
    "giant_beaver": dict(fur=("4b2c18", "633b20", "7a4c2b"), leg=("33231a", "443026", "543d30"), muzzle=("7c5637", "936a47", "a67d58"), scales=("2e2826", "453c38", "5b504a"), teeth=("c97a22", "e08f2c", "f0a84a")),
    "moose": dict(fur=("35241b", "483228", "5c4234"), leg=("7b6a5b", "93806e", "a7947f"), muzzle=("54402f", "6b5340", "7f6550"), antler=("a58a63", "c2a57a", "dbc299")),
    "wild_boar": dict(fur=("3b302a", "50423a", "66564b"), mane=("1d1815", "2a231f", "3b322c"), leg=("2a231f", "38302a", "463c35"), muzzle=("6b5048", "84655b", "96766b"), tusk=("d8ccb0", "ece2ca", "fbf5e4")),
    "terror_bird": dict(feathers=("27394a", "36506a", "4a6c8c"), quills=("18222d", "27394a", "8fa3b3"), crest=("9c2f1f", "c5432b", "e0623f"), beak=("b9852b", "d9a23b", "efc164"), shin=("8a6a34", "a88445", "c09c5b"), claw=("2a2622", "3a342e", "4a433b")),
}
EYES = {  # box, how far back on the side, how high, white, iris
    "woolly_rhino": ("head", 4, 2, "e8dfd0", "120c08"), "ground_sloth": ("head", 2, 3, "d8c9ae", "1a110b"), "giant_beaver": ("head", 2, 2, "efe6d8", "120a06"),
    "moose": ("head", 4, 2, "cfc0ac", "0f0906"), "wild_boar": ("head", 2, 2, "d9b06a", "140d09"), "terror_bird": ("head", 2, 2, "ffcf3a", "120d06")}
EGGS = {  # d, m, l: the coat. Others: see egg()
    "woolly_rhino": ["........w.......", ".......ww.......", ".......hw.......", "..d....hh....d..", ".dmd...hh...dmd.", ".dmmmm.hhh.mmmd.", "..dmlmmhhhmlmd..", "..dmmlmhhhmmmd..", "..dwkmmhhhmkwd..", "..dmmmmmmmmmmd..", "..dmmuuuuuummd..", "...dmunuunumd...", "...dduuuuuudd...", "....ddddddddd...", ".....d.d.d.d....", "................"],
    "ground_sloth": ["................", "....dddddddd....", "...dmmlllmmmd...", "..dmmllllllmmd..", ".ddmlllllllmmdd.", ".dmmmmmmmmmmmmd.", "..dmwkmmmmkwmd..", "..dmmmmuummmmd..", "..dmmmuuuummmd..", "..dmmuunnuummd..", "...dmuunnuumd...", "...ddmuuuumdd...", "....ddddddd.....", "..c.c.c..c.c.c..", "..c.c.c..c.c.c..", "................"],
    "giant_beaver": ["................", "..dd........dd..", ".dmmd.dddd.dmmd.", "..dmmmmllmmmmd..", "..dmmlllllmmmd..", "..dmmmllmmmmmd..", "..dwkmmmmmmkwd..", "..dmmmunnummmd..", "..dmmuunnuummd..", "..dmuuuuuuuumd..", "...dmuuuuuumd...", "...ddmttttmdd...", ".....dt..td.....", "......t..t......", "................", "................"],
    "moose": ["a.a.a......a.a.a", "aaaaa......aaaaa", "aaaaaa....aaaaaa", ".aaaaaa..aaaaaa.", "..aaaa.dd.aaaa..", "......dmmd......", "..dd.dmllmd.dd..", "...ddmmllmmdd...", "....dkmllmkd....", "....dmmmmmmd....", "....dmmuummd....", "....duuuuuud....", "....unuuuunu....", "....uuuuuuuu....", ".....uuuuuu.....", ".......dd......."],
    "wild_boar": ["................", "..d...bbbb...d..", "..dd.bbbbbb.dd..", "..dmdbbbbbbdmd..", "...dmmmbbmmmd...", "..dmmllmmllmmd..", "..dmmmmmmmmmmd..", "..dmkwmmmmwkmd..", "..dmmmmmmmmmmd..", "..dmmmuuuummmd..", "..wdmuuuuuumdw..", "..wwuunuunuuww..", "...wuunuunuuw...", "....duuuuuud....", ".....dddddd.....", "................"],
    "terror_bird": [".....r..........", "....rrr.r.......", "....rrrrrr......", "...dmmrrrrd.....", "..dmmmmmmmmd....", "..dmllmmmmmyyy..", "..dmlmmkommyyyy.", "..dmmmmmmmmyyyyy", "..dmmmmmmmyyyyyy", "...dmmmmmdyy.yyy", "...dmmmmd.....yy", "...dmmlmd.....y.", "...dmllmd.......", "..ddmllmmd......", "..dmmllmmmd.....", "..dmmmmmmmd....."],
}
NAMES = {"woolly_rhino": "Woolly Rhino", "ground_sloth": "Giant Ground Sloth", "giant_beaver": "Giant Beaver", "moose": "Moose", "wild_boar": "Wild Boar", "terror_bird": "Terror Bird"}
CALM = [k for k in MODELS if k != "terror_bird"]
MEAT = f"{NS}:game_meat"
LOOT = {  # what, fewest, most
    "woolly_rhino": [("minecraft:leather", 2, 4), (MEAT, 2, 4)], "ground_sloth": [("minecraft:leather", 2, 4), (MEAT, 2, 5)], "giant_beaver": [("minecraft:leather", 0, 2), (MEAT, 1, 2), ("minecraft:stick", 0, 2)],
    "moose": [("minecraft:leather", 1, 3), (MEAT, 2, 4)], "wild_boar": [("minecraft:porkchop", 1, 3), ("minecraft:leather", 0, 1)], "terror_bird": [("minecraft:feather", 2, 5), (MEAT, 1, 3)]}
FOOD = {"woolly_rhino": ["wheat", "hay_block"], "ground_sloth": ["melon_slice", "sweet_berries", "glow_berries"], "giant_beaver": ["apple", "carrot", "lily_pad"], "moose": ["apple", "sweet_berries", "wheat"], "wild_boar": ["carrot", "potato", "beetroot", "brown_mushroom"]}
BIOMES = {
    "woolly_rhino": ["minecraft:snowy_plains", "minecraft:snowy_taiga", "minecraft:grove", "minecraft:windswept_hills"], "ground_sloth": ["#minecraft:is_savanna", "minecraft:sparse_jungle", "minecraft:bamboo_jungle"],
    "giant_beaver": ["minecraft:river", "minecraft:swamp", "minecraft:mangrove_swamp", "minecraft:forest", "minecraft:taiga", "minecraft:old_growth_spruce_taiga"],
    "moose": ["#minecraft:is_taiga", "minecraft:swamp", "minecraft:birch_forest", "minecraft:old_growth_birch_forest"], "wild_boar": ["#minecraft:is_forest", "#minecraft:is_jungle", "minecraft:swamp"]}
# weight, fewest, most, tags of the lands on Bedrock, tags that rule a land out. The same weights as WildAnimal.Kind.
SPAWN = {"woolly_rhino": (3, 1, 2, ["frozen", "ice_plains", "grove"], ["ocean", "river"]), "ground_sloth": (4, 1, 2, ["savanna", "jungle"], []), "giant_beaver": (4, 1, 3, ["river", "swamp", "mangrove_swamp", "forest", "taiga"], ["frozen", "jungle"]),
         "moose": (4, 1, 2, ["taiga", "swamp", "birch"], []), "wild_boar": (6, 3, 5, ["forest", "jungle", "swamp"], ["frozen"])}
# health, damage, speed, width, height, knockback resistance, speed when it attacks
BODY = {"woolly_rhino": (50, 9, .24, 1.6, 1.8, .8, 1.7), "ground_sloth": (60, 10, .17, 1.7, 2.0, .9, 1.3), "giant_beaver": (16, 3, .22, 1.0, 1.0, 0, 1.3), "moose": (36, 8, .25, 1.3, 2.3, .4, 1.5), "wild_boar": (14, 4, .26, .9, 1.0, 0, 1.4)}
SOUNDS = {"woolly_rhino": ("mob.ravager.ambient", "mob.ravager.hurt", "mob.ravager.death", [1.15, 1.3]), "ground_sloth": ("mob.panda.idle", "mob.panda.hurt", "mob.panda.death", [.5, .6]), "giant_beaver": ("mob.fox.sniff", "mob.fox.hurt", "mob.fox.death", [.65, .75]),
          "moose": ("mob.llama.idle", "mob.llama.hurt", "mob.llama.death", [.55, .65]), "wild_boar": ("mob.hoglin.ambient", "mob.hoglin.hurt", "mob.hoglin.death", [1.3, 1.5]), "terror_bird": ("mob.parrot.idle", "mob.parrot.hurt", "mob.parrot.death", [.45, .55])}

# ------------------------------------------------------------------ helpers
def wr(p, s):
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf8", newline="\n") as f: f.write(s)
def js(p, o): wr(p, json.dumps(o, indent=2, ensure_ascii=False) + "\n")
def rd(p):
    with open(p, encoding="utf8") as f: return json.load(f)
def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)

def pack(model):
    """Where each skin patch lies. Boxes with the same patch share it."""
    sizes = {}
    for *_, boxes in model:
        for b in boxes: assert sizes.setdefault(b[7], b[4:7]) == b[4:7], b
    at, x, y, row = {}, 0, 0, 0
    for n, (w, h, d) in sorted(sizes.items(), key=lambda e: -(e[1][1] + e[1][2])):
        if x + 2 * (w + d) > 128: x, y, row = 0, y + row, 0
        at[n] = (x, y); x += 2 * (w + d); row = max(row, h + d)
    return at, 64 if y + row <= 64 else 128

def skin(name, model, uv, tall):
    img, rnd = Image.new("RGBA", (128, tall)), random.Random(name); done = set()
    for *_, boxes in model:
        for style, _, _, _, w, h, d, key in boxes:
            if key in done: continue
            done.add(key); dark, mid, light = map(rgb, COLOURS[name][style]); u, v = uv[key]
            faces = {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h), "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}
            for face, (fx, fy, fw, fh) in faces.items():
                streak = [rnd.random() for _ in range(fw)]
                for i in range(fw):
                    for j in range(fh):
                        r = rnd.random()
                        if style in ("fur", "fringe", "mane", "leg"):  # long hair hangs down
                            r = r * .55 + streak[i] * .45; c = dark if r < .3 else light if r > .72 else mid
                        elif style == "feathers": c = dark if (i + 2 * (j % 2)) % 4 == 0 and j % 3 == 1 else light if r > .88 else mid
                        elif style == "quills": c = light if (fw - 1 - i if face == "right" else i) % 4 == 3 and r > .25 and face not in ("front", "back") else dark if r < .5 else mid
                        elif style == "scales": c = dark if (i + j) % 2 else (light if r > .7 else mid)
                        elif style in ("horn", "antler"): c = light if j < fh * .3 and r > .3 else dark if r < .3 or j % 4 == 3 and r < .6 else mid
                        else: c = dark if r < .22 else light if r > .82 else mid
                        if face == "bottom": c = tuple(int(x * .8) for x in c[:3]) + (255,)
                        if face == "top" and style in ("fur", "feathers"): c = tuple(min(255, int(x * 1.07)) for x in c[:3]) + (255,)
                        if style == "fringe" and j >= fh - 2 and streak[i] < (.35 if j == fh - 2 else .65) and face not in ("top", "bottom"): c = (0, 0, 0, 0)
                        if style == "fringe" and face == "bottom": c = (0, 0, 0, 0)
                        img.putpixel((fx + i, fy + j), c)
            if style == "leg" and name in ("woolly_rhino", "moose", "wild_boar"):  # hooves
                for face in ("right", "front", "left", "back"):
                    fx, fy, fw, fh = faces[face]
                    for i in range(fw):
                        for j in (1, 2): img.putpixel((fx + i, fy + fh - j), rgb("1f1915" if j == 1 else "2b231d"))
            if key == EYES[name][0]:
                _, back, high, white, iris = EYES[name]
                for face, step in (("right", -1), ("left", 1)):
                    fx, fy, fw, fh = faces[face]; x = fx + (fw - 1 - back if step < 0 else back)
                    img.putpixel((x, fy + high), rgb(iris)); img.putpixel((x + step, fy + high), rgb(white))
                    for k in (0, 1): img.putpixel((x + step * k, fy + high - 1), tuple(int(c * .6) for c in dark[:3]) + (255,))
                if name not in ("woolly_rhino", "moose"):
                    fx, fy, fw, fh = faces["front"]
                    for x in (fx, fx + fw - 1): img.putpixel((x, fy + high), rgb(iris))
            if key == "muzzle":
                fx, fy, fw, fh = faces["front"]; hole = rgb("17100c"); j = fy + (1 if fh > 2 else 0)
                for x in (fx + max(0, fw // 2 - 2), fx + min(fw - 1, (fw + 1) // 2 + 1)): img.putpixel((x, j), hole)
                if name in ("giant_beaver", "ground_sloth"):
                    for x in range(fx + fw // 2 - 1, fx + (fw + 1) // 2 + 1): img.putpixel((x, fy), hole)
                for face in ("right", "left"):
                    sx, sy, sw, sh = faces[face]
                    for i in range(sw): img.putpixel((sx + i, sy + sh - 2), tuple(int(c * .7) for c in dark[:3]) + (255,))
            if key == "beak":
                for face in ("right", "left"):
                    sx, sy, sw, sh = faces[face]
                    for i in range(sw): img.putpixel((sx + i, sy + sh - 2), rgb("7a5318"))
                    img.putpixel((sx + sw // 2, sy + 1), rgb("3a2708"))
    return img

def egg(name):
    c = COLOURS[name]; d, m, l = c.get("fur") or c["feathers"]
    key = dict(d=d, m=m, l=l, k="120c08", w="efe6d4", n="17100c", u=c.get("muzzle", "ddd")[1], h=c.get("horn", "ddd")[1], c=c.get("claw", "ddd")[1], t=c.get("teeth", "ddd")[1], a=c.get("antler", "ddd")[1], b=c.get("mane", "ddd")[1], r=c.get("crest", "ddd")[1], y=c.get("beak", "ddd")[1], o="ffcf3a")
    img = Image.new("RGBA", (16, 16)); rows = EGGS[name]; assert len(rows) == 16
    for y, row in enumerate(rows):
        assert len(row) == 16, (name, y, len(row))
        for x, ch in enumerate(row):
            if ch != ".": img.putpixel((x, y), rgb(key[ch]))
    return img

# ------------------------------------------------------------------ shapes
def f(v): return f"{round(float(v), 4)}F"
def java(shapes):
    out = ["package io.github.livinganimals.client;\n", "import net.minecraft.client.model.geom.PartPose;", "import net.minecraft.client.model.geom.builders.CubeListBuilder;", "import net.minecraft.client.model.geom.builders.LayerDefinition;",
           "import net.minecraft.client.model.geom.builders.MeshDefinition;", "import net.minecraft.client.model.geom.builders.PartDefinition;\n", "/** Written by tools/gen_wild.py. Change the shapes there, not here. */", "final class WildShapes {", "\tprivate WildShapes() {\n\t}"]
    for name, (model, uv, tall) in shapes.items():
        parents = {p for _, p, *_ in model}; var = lambda n: re.sub(r"_(\w)", lambda m: m[1].upper(), n)
        out += [f"\n\tstatic LayerDefinition {var(name)}() {{", "\t\tMeshDefinition mesh = new MeshDefinition();", "\t\tPartDefinition root = mesh.getRoot();"]
        for part, parent, piv, rot, boxes in model:
            cubes = "".join(f".texOffs({uv[b[7]][0]}, {uv[b[7]][1]}).addBox({', '.join(f(x) for x in b[1:7])})" for b in boxes)
            pose = f"PartPose.offsetAndRotation({', '.join(f(x) for x in (*piv, *rot))})" if any(rot) else f"PartPose.offset({', '.join(map(f, piv))})"
            out.append(f"\t\t{f'PartDefinition {var(part)} = ' if part in parents else ''}{var(parent) if parent else 'root'}.addOrReplaceChild(\"{part}\", CubeListBuilder.create(){cubes}, {pose});")
        out += [f"\t\treturn LayerDefinition.create(mesh, 128, {tall});", "\t}"]
    return "\n".join(out) + "\n}\n"

def r(v): v = round(v, 4); return int(v) if v == int(v) else v
def geo(name, model, uv, tall):
    at, bones = {}, []
    for part, parent, piv, rot, boxes in model:
        p = at[part] = tuple(a + b for a, b in zip(at.get(parent, Z), piv)); bone = {"name": part, "pivot": [r(p[0]), r(24 - p[1]), r(p[2])]}
        if parent: bone["parent"] = parent
        if any(rot): bone["rotation"] = [r(math.degrees(a)) for a in rot]
        if boxes: bone["cubes"] = [{"origin": [r(p[0] + b[1]), r(24 - p[1] - b[2] - b[5]), r(p[2] + b[3])], "size": list(b[4:7]), "uv": list(uv[b[7]])} for b in boxes]
        bones.append(bone)
    return {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": f"geometry.la.{name}", "texture_width": 128, "texture_height": tall, "visible_bounds_width": 5, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1, 0]}, "bones": bones}]}

# ------------------------------------------------------------------ what they leave
def loot_old(name):
    def entry(i, lo, hi):
        fs = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
        if i == MEAT or i.endswith("porkchop"): fs.append({"function": "minecraft:furnace_smelt", "conditions": [{"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"flags": {"is_on_fire": True}}}]})
        return {"type": "minecraft:item", "name": i, "functions": fs + [{"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}
    return {"type": "minecraft:entity", "pools": [{"rolls": 1, "entries": [entry(*e)]} for e in LOOT[name]], "random_sequence": f"{NS}:entities/{name}"}
def loot_new(o):
    """Minecraft 26.4 writes loot tables in another way."""
    if isinstance(o, list): return [loot_new(x) for x in o]
    if not isinstance(o, dict): return o
    o = {k: loot_new(v) for k, v in o.items()}
    for old in ("function", "condition"):
        if isinstance(o.get(old), str): o = {"type": o.pop(old), **o}
    if "conditions" in o: o["condition"] = o.pop("conditions")[0]
    if "functions" in o: o["modifier"] = o.pop("functions")
    if "flags" in o: o["minecraft:flags"] = o.pop("flags")
    return o
def loot_bedrock(name):
    def entry(i, lo, hi):
        fs = [{"function": "set_count", "count": {"min": lo, "max": hi}}]
        if i == MEAT or i.endswith("porkchop"): fs.append({"function": "furnace_smelt", "conditions": [{"condition": "entity_properties", "entity": "this", "properties": {"on_fire": True}}]})
        return {"type": "item", "name": i, "functions": fs + [{"function": "looting_enchant", "count": {"min": 0, "max": 1}}]}
    return {"pools": [{"rolls": 1, "entries": [entry(*e)]} for e in LOOT[name]]}

# ------------------------------------------------------------------ Bedrock
def other(test, value, **kw): return {"test": test, "subject": "other", "value": value, **kw}
PLAYER = other("is_family", "player")
def add(*on, off=()): return {**({"remove": {"component_groups": [f"{NS}:{g}" for g in off]}} if off else {}), "add": {"component_groups": [f"{NS}:{g}" for g in on]}}

def calm(name):
    health, damage, speed, wide, tall, firm, rush = BODY[name]; me = f"{NS}:{name}"; food = FOOD[name]; fights = name != "giant_beaver"
    # Scripts mark who is running, and who is near a calf: files cannot see that.
    target = {"woolly_rhino": ("la_running", 14), "moose": ("la_calf", 10)}.get(name)
    grown = {"minecraft:loot": {"table": f"loot_tables/entities/la_{name}.json"}, "minecraft:experience_reward": {"on_bred": "Math.Random(1,7)", "on_death": "query.last_hit_by_player ? Math.Random(1,3) : 0"},
             "minecraft:behavior.breed": {"priority": 3, "speed_multiplier": 1}, "minecraft:breedable": {"require_tame": False, "breed_items": food, "breeds_with": {me: {}}}}
    if fights: grown |= {"minecraft:attack": {"damage": damage}, "minecraft:behavior.melee_box_attack": {"priority": 2, "speed_multiplier": rush, "track_target": True}}
    else: grown |= {"minecraft:behavior.panic": {"priority": 1, "speed_multiplier": 1.5}, "minecraft:spawn_entity": {"entities": {"min_wait_time": 300, "max_wait_time": 600, "spawn_sound": "plop", "spawn_item": "minecraft:stick"}}}
    if target: grown["minecraft:behavior.nearest_attackable_target"] = {"priority": 2, "must_see": True, "must_see_forget_duration": 6, "reselect_targets": True, "within_radius": target[1], "entity_types": [{"filters": {"all_of": [PLAYER, other("has_tag", target[0])]}, "max_dist": target[1]}]}
    c = {
        "minecraft:type_family": {"family": [name, "animal", "mob"]}, "minecraft:health": {"value": health, "max": health}, "minecraft:movement": {"value": speed}, "minecraft:collision_box": {"width": wide, "height": tall},
        "minecraft:physics": {}, "minecraft:pushable": {"is_pushable": True, "is_pushable_by_piston": True}, "minecraft:nameable": {}, "minecraft:leashable": {}, "minecraft:breathable": {"total_supply": 15, "suffocate_time": 0},
        "minecraft:conditional_bandwidth_optimization": {}, "minecraft:despawn": {"despawn_from_distance": {}}, "minecraft:follow_range": {"value": 24, "max": 32}, "minecraft:movement.basic": {}, "minecraft:jump.static": {},
        "minecraft:navigation.walk": {"can_path_over_water": True, "avoid_damage_blocks": True, "avoid_water": fights}, "minecraft:can_climb": {}, "minecraft:variable_max_auto_step": {"base_value": 1.0625, "jump_prevented_value": .5625},
        "minecraft:behavior.float": {"priority": 0}, "minecraft:behavior.tempt": {"priority": 4, "speed_multiplier": 1.1, "within_radius": 10, "items": food}, "minecraft:behavior.random_stroll": {"priority": 6, "speed_multiplier": .8},
        "minecraft:behavior.look_at_player": {"priority": 7, "look_distance": 8}, "minecraft:behavior.random_look_around": {"priority": 8}}
    if firm: c["minecraft:knockback_resistance"] = {"value": firm}
    if fights: c["minecraft:behavior.hurt_by_target"] = {"priority": 1, "alert_same_type": True}
    else: c["minecraft:underwater_movement"] = {"value": .14}
    return {"format_version": "1.21.100", "minecraft:entity": {"description": {"identifier": me, "spawn_category": "creature", "is_spawnable": True, "is_summonable": True},
        "component_groups": {
            f"{NS}:baby": {"minecraft:is_baby": {}, "minecraft:scale": {"value": .5}, "minecraft:ageable": {"duration": 1200, "feed_items": food, "grow_up": {"event": "minecraft:ageable_grow_up", "target": "self"}},
                           "minecraft:behavior.follow_parent": {"priority": 5, "speed_multiplier": 1.2}, "minecraft:behavior.panic": {"priority": 1, "speed_multiplier": 1.5}},
            f"{NS}:grown": grown},
        "components": c | {"minecraft:offspring": {"offspring_pairs": {me: me}}},
        "events": {"minecraft:entity_spawned": {"randomize": [{"weight": 90, **add("grown")}, {"weight": 10, **add("baby")}]}, "minecraft:entity_born": add("baby"), "minecraft:ageable_grow_up": add("grown", off=("baby",))}}}

def bird():
    """Like the other hunters, but it hunts by day and is drowsy at night."""
    o = rd(f"{BED}/BP/entities/cave_bear.json"); e = json.loads(json.dumps(o).replace("cave_bear", "terror_bird"))["minecraft:entity"]; c, g = e["components"], e["component_groups"]
    def hunts(far): return {"priority": 2, "must_see": True, "must_see_forget_duration": 6, "reselect_targets": True, "within_radius": far, "entity_types": [{"filters": PLAYER, "max_dist": far}]}
    for k, far in (("day", 24), ("night", 4), ("furious", 24)): g[f"{NS}:{k}"]["minecraft:behavior.nearest_attackable_target"] = hunts(far)
    c["minecraft:type_family"]["family"] = ["terror_bird", "beast", "monster", "mob"]
    c |= {"minecraft:health": {"value": 30, "max": 30}, "minecraft:attack": {"damage": 7}, "minecraft:movement": {"value": .33}, "minecraft:collision_box": {"width": 1.0, "height": 2.4}, "minecraft:experience_reward": {"on_death": "query.last_hit_by_player ? 8 : 0"},
          "minecraft:damage_sensor": {"triggers": [{"cause": "fall", "deals_damage": "no"}]}}
    c.pop("minecraft:knockback_resistance", None); return {"format_version": o["format_version"], "minecraft:entity": e}

def client(name):
    anim = {"walk": "animation.la.bird.walk" if name == "terror_bird" else "animation.la.beast.walk", "look": "animation.common.look_at_target"}; play = ["walk", "look"]
    if name == "ground_sloth": anim["rear"] = "animation.la.sloth.rear"; play.append({"rear": "query.has_target && !query.is_baby"})
    return {"format_version": "1.10.0", "minecraft:client_entity": {"description": {"identifier": f"{NS}:{name}", "materials": {"default": "entity_alphatest"}, "textures": {"default": f"textures/entity/la_{name}"}, "geometry": {"default": f"geometry.la.{name}"},
        "animations": anim, "scripts": {"animate": play}, "render_controllers": ["controller.render.la.moose" if name == "moose" else "controller.render.la.beast"], "spawn_egg": {"texture": f"la_{name}_spawn_egg", "texture_index": 0}}}}

def spawn(name):
    weight, lo, hi, yes, no = SPAWN[name]; tag = lambda t, op: {"test": "has_biome_tag", "operator": op, "value": t}
    return {"format_version": "1.8.0", "minecraft:spawn_rules": {"description": {"identifier": f"{NS}:{name}", "population_control": "animal"}, "conditions": [{
        "minecraft:weight": {"default": weight}, "minecraft:herd": {"min_size": lo, "max_size": hi}, "minecraft:biome_filter": {"all_of": [{"any_of": [tag(t, "==") for t in yes]}, *[tag(t, "!=") for t in no]]}, "minecraft:spawns_on_surface": {},
        "minecraft:spawns_on_block_filter": ["minecraft:grass_block", "minecraft:podzol", "minecraft:mud", "minecraft:snow_layer", "minecraft:snow"], "minecraft:brightness_filter": {"min": 8, "max": 15, "adjust_for_weather": False}, "minecraft:density_limit": {"surface": hi + 2}}]}}

def main():
    shapes = {}
    for n, m in MODELS.items(): shapes[n] = (m, *pack(m))
    for p in SHAPES: wr(p, java(shapes))
    for n, (m, uv, tall) in shapes.items():
        s, e = skin(n, m, uv, tall), egg(n)
        for i, res in enumerate(JAVA):
            a, d = f"{res}/assets/{NS}", f"{res}/data/{NS}"; os.makedirs(f"{a}/textures/entity", exist_ok=True)
            s.save(f"{a}/textures/entity/{n}.png"); e.save(f"{a}/textures/item/{n}_spawn_egg.png"); i_ = f"{NS}:item/{n}_spawn_egg"
            js(f"{a}/items/{n}_spawn_egg.json", {"model": {"type": "minecraft:model", "model": i_}}); js(f"{a}/models/item/{n}_spawn_egg.json", {"parent": "minecraft:item/generated", "textures": {"layer0": i_}})
            js(f"{d}/loot_table/entities/{n}.json", loot_new(loot_old(n)) if i else loot_old(n))
            if n in FOOD: js(f"{d}/tags/item/{n}_food.json", {"values": ["minecraft:" + x for x in FOOD[n]]}); js(f"{d}/tags/worldgen/biome/spawns_{n}.json", {"values": BIOMES[n]})
            lang = rd(f"{a}/lang/en_us.json"); lang[f"entity.{NS}.{n}"] = NAMES[n]; lang[f"item.{NS}.{n}_spawn_egg"] = NAMES[n] + " Spawn Egg"; js(f"{a}/lang/en_us.json", dict(sorted(lang.items())))
        s.save(f"{BED}/RP/textures/entity/la_{n}.png"); e.save(f"{BED}/RP/textures/items/la_{n}_spawn_egg.png")
        js(f"{BED}/RP/models/entity/la_{n}.geo.json", geo(n, m, uv, tall)); js(f"{BED}/RP/entity/{n}.entity.json", client(n)); js(f"{BED}/BP/loot_tables/entities/la_{n}.json", loot_bedrock(n))
        js(f"{BED}/BP/entities/{n}.json", calm(n) if n in FOOD else bird())
        if n in SPAWN: js(f"{BED}/BP/spawn_rules/{n}.json", spawn(n))
    p = f"{BED}/merge/sounds.json"; o = rd(p)
    for n, (idle, hurt, death, pitch) in SOUNDS.items(): o["entity_sounds"]["entities"][f"{NS}:{n}"] = {"volume": 1, "pitch": pitch, "events": {"ambient": idle, "hurt": hurt, "death": death, "step": {"sound": "step.grass", "volume": .15}}}
    js(p, o); p = f"{BED}/merge/textures/item_texture.json"; o = rd(p)
    for n in MODELS: o["texture_data"][f"la_{n}_spawn_egg"] = {"textures": f"textures/items/la_{n}_spawn_egg"}
    js(p, o); p = f"{BED}/merge/texts/en_US.lang"
    with open(p, encoding="utf8") as fh: lines = dict(l.split("=", 1) for l in fh.read().splitlines() if "=" in l)
    for n, t in NAMES.items(): lines[f"entity.{NS}:{n}.name"] = t; lines[f"item.spawn_egg.entity.{NS}:{n}.name"] = t + " Spawn Egg"
    wr(p, "\n".join(f"{k}={v}" for k, v in sorted(lines.items())) + "\n")
    p = f"{BED}/RP/render_controllers/la_animals.render_controllers.json"; o = rd(p)
    o["render_controllers"]["controller.render.la.moose"] = {"geometry": "Geometry.default", "materials": [{"*": "Material.default"}], "textures": ["Texture.default"], "part_visibility": [{"*": True}, {"antler*": "!query.is_baby"}]}; js(p, o)
    p = f"{BED}/RP/animations/la_animals.animation.json"; o = rd(p); step = lambda ph: {"rotation": [f"math.cos(query.modified_distance_moved * 38.17 + {ph}) * 50 * query.modified_move_speed", 0, 0]}
    o["animations"]["animation.la.bird.walk"] = {"loop": True, "bones": {"right_leg": step(0), "left_leg": step(180), "tail": {"rotation": ["math.sin(query.life_time * 90) * 4", 0, 0]}}}
    o["animations"]["animation.la.sloth.rear"] = {"loop": True, "bones": {"body": {"rotation": [-46, 0, 0]}, "head": {"rotation": [34, 0, 0]}, "right_front_leg": {"rotation": [-12, 0, 0]}, "left_front_leg": {"rotation": [-12, 0, 0]}}}; js(p, o)
    print("wrote", ", ".join(f"{n} (skin 128x{t})" for n, (_, _, t) in shapes.items()))

if __name__ == "__main__": main()
