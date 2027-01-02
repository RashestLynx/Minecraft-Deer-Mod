#!/usr/bin/env python3
"""Checks that everything the Bedrock packs point at is there.   python tools/check_bedrock.py"""
import glob, json, os, re, sys
ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")); B, R = (f"{ROOT}/bedrock/living_animals_{s}" for s in ("BP", "RP"))
bad = []
def need(ok, what):
    if not ok: bad.append(what)
def read(p):
    with open(p, encoding="utf8") as fh: return json.load(fh)
def every(base, sub): return [(os.path.relpath(p, base).replace("\\", "/"), read(p)) for p in sorted(glob.glob(f"{base}/{sub}/**/*.json", recursive=True))]
def walk(o):
    yield o
    for v in (o.values() if isinstance(o, dict) else o if isinstance(o, list) else ()): yield from walk(v)
def strings(o): return [x for x in walk(o) if isinstance(x, str)]
def image(p): return os.path.exists(f"{R}/{p}.png")
OURS = re.compile(r"(living_animals|deermod):\w+")
items = {o["minecraft:item"]["description"]["identifier"]: o["minecraft:item"]["components"] for _, o in every(B, "items")}
blocks = {o["minecraft:block"]["description"]["identifier"]: o["minecraft:block"] for _, o in every(B, "blocks")}
ents = {o["minecraft:entity"]["description"]["identifier"]: o["minecraft:entity"] for _, o in every(B, "entities")}
icons, terrain = read(f"{R}/textures/item_texture.json")["texture_data"], read(f"{R}/textures/terrain_texture.json")["texture_data"]
geos = {g["description"]["identifier"]: {b["name"] for b in g["bones"]} for _, o in every(R, "models") for g in o["minecraft:geometry"]}
anims = {k: v for _, o in every(R, "animations") for k, v in o["animations"].items()}; ctrls = {k for _, o in every(R, "animation_controllers") for k in o["animation_controllers"]}
rcs = {k: v for _, o in every(R, "render_controllers") for k, v in o["render_controllers"].items()}
sounds = read(f"{R}/sounds/sound_definitions.json")["sound_definitions"]; lang = dict(l.split("=", 1) for l in open(f"{R}/texts/en_US.lang", encoding="utf8").read().splitlines() if "=" in l)
clients = {o["minecraft:client_entity"]["description"]["identifier"]: o["minecraft:client_entity"]["description"] for _, o in every(R, "entity")}
scripts = "\n".join(open(p, encoding="utf8").read() for p in glob.glob(f"{B}/scripts/**/*.js", recursive=True))
for k, v in {**icons, **terrain}.items():
    for t in strings(v): need(image(t), f"picture {t} of {k}")
for i, c in items.items():
    ic = c["minecraft:icon"]; need((ic if isinstance(ic, str) else next(iter(ic.values()))) in icons, f"icon of {i}"); need(f"item.{i}" in lang, f"name of {i}")
    if "minecraft:wearable" in c: need(os.path.exists(f"{R}/attachables/la_{i.split(':')[1]}.json"), f"how {i} is worn")
for b, o in blocks.items():
    need(f"tile.{b}.name" in lang, f"name of {b}")
    for c in walk(o):
        if isinstance(c, dict) and "minecraft:geometry" in c: g = c["minecraft:geometry"]; need((g if isinstance(g, str) else g["identifier"]) in geos, f"shape of {b}")
        if isinstance(c, dict) and isinstance(c.get("texture"), str): need(c["texture"] in terrain, f"texture of {b}")
known = set(items) | set(blocks) | {e + "_spawn_egg" for e in ents}
for e, o in ents.items():
    groups, events = set(o.get("component_groups", {})), set(o.get("events", {})); c = clients.get(e); need(c, f"looks of {e}"); need(f"entity.{e}.name" in lang, f"name of {e}")
    for x in walk(o):
        if not isinstance(x, dict): continue
        for side in ("add", "remove"):
            for g in (x.get(side) or {}).get("component_groups", []) if isinstance(x.get(side), dict) else []: need(g in groups, f"{e}: group {g}")
        for g in (x.get("event"), x.get("trigger") if isinstance(x.get("trigger"), str) else None):
            if isinstance(g, str) and OURS.fullmatch(g): need(g in events, f"{e}: event {g}")
        for g in x.get("set_property", {}): need(g in o["description"].get("properties", {}), f"{e}: property {g}")
    for s in strings(o):
        if s.startswith("loot_tables/"): need(os.path.exists(f"{B}/{s}") or s.endswith("/saddle.json"), f"{e}: {s}")
    if not c: continue
    for g in c["geometry"].values(): need(g in geos or not g.startswith(("geometry.la.", "geometry.deermod.")), f"{e}: {g}")
    for t in c["textures"].values(): need(image(t) or not ("la_" in t or "deermod" in t), f"{e}: {t}")
    bones = set().union(*(geos.get(g, set()) for g in c["geometry"].values()))
    for a in c.get("animations", {}).values():
        need(a in anims or a in ctrls or re.match(r"(animation|controller\.animation)\.(common|actor|humanoid|item)", a), f"{e}: {a}")
        if bones and a in anims and "deermod" in a: need(set(anims[a].get("bones", {})) <= bones, f"{e}: bones of {a}")
    for r in c["render_controllers"]:
        n = r if isinstance(r, str) else next(iter(r)); need(n in rcs or n == "controller.render.default" or n.startswith("controller.render.item"), f"{e}: {n}")
        for vis in rcs.get(n, {}).get("part_visibility", []):
            for bone in vis: need("*" in bone or bone in bones, f"{e}: bone {bone}")
    for p in re.findall(r"query\.property\('([^']+)'\)", json.dumps([c, [rcs.get(r) for r in c["render_controllers"] if isinstance(r, str)]])): need(p in o["description"].get("properties", {}), f"{e}: property {p} is asked for")
    if o["description"].get("is_spawnable"): need(c.get("spawn_egg", {}).get("texture") in icons, f"egg of {e}"); need(f"item.spawn_egg.entity.{e}.name" in lang, f"name of the egg of {e}")
for base, sub in ((B, "recipes"), (B, "loot_tables"), (B, "spawn_rules"), (R, "attachables")):
    for p, o in every(base, sub):
        for s in strings(o):
            if OURS.fullmatch(s) and not (sub == "recipes" and s == next(v for k, v in o.items() if k.startswith("minecraft:"))["description"]["identifier"]): need(s in known or s in ents, f"{p}: {s}")
            if s.startswith("textures/") and "la_" in s: need(image(s), f"{p}: {s}")
for k, v in sounds.items():
    for s in v["sounds"]: n = s if isinstance(s, str) else s["name"]; need("beasts" not in n or os.path.exists(f"{R}/{n}.ogg"), f"sound {n}")
for s in set(re.findall(r'"(la\.beast\.\w+)"', scripts + json.dumps([read(f"{R}/sounds.json"), [o for _, o in every(B, "entities")]]))): need(s in sounds, f"sound {s}")
events = set().union(*(o.get("events", {}) for o in ents.values())); props = set().union(*(o["description"].get("properties", {}) for o in ents.values()))
for s in set(re.findall(r'(?:triggerEvent\(|\? |: )"(living_animals:[\w]+)"(?=[ )])', scripts)): need(s in events or s.startswith("minecraft:") or s.endswith("pack_"), f"scripts: event {s}")
for s in set(re.findall(r'getProperty\("([\w:]+)"\)', scripts)): need(s in props, f"scripts: property {s}")
for s in set(re.findall(r'"(living_animals:\w+)"', scripts)) - events - props - known - set(ents): print("only in scripts:", s)
print("\n".join(sorted(set(bad))) or f"all there: {len(ents)} entities, {len(items)} items, {len(blocks)} blocks"); sys.exit(bool(bad))
