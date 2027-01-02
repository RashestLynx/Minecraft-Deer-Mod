// node tools/test_animals.mjs: runs the scripts of the animals in a pretend world. The events are those of the real entity files.
import { mkdtempSync, mkdirSync, writeFileSync, cpSync, rmSync, readdirSync, readFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";
const root = fileURLToPath(new URL("./animals/BP/", import.meta.url));
const dir = mkdtempSync(join(tmpdir(), "animals-")), mc = join(dir, "node_modules/@minecraft/server");
process.on("exit", () => rmSync(dir, { recursive: true, force: true }));
mkdirSync(mc, { recursive: true });
writeFileSync(join(dir, "package.json"), '{"type":"module"}');
writeFileSync(join(mc, "package.json"), '{"type":"module","exports":"./index.js"}');
writeFileSync(join(mc, "index.js"), `const G = globalThis.PRETEND; export const { world, system, BlockTypes } = G;
export const Difficulty = { Peaceful: "Peaceful" }, ButtonState = { Pressed: "Pressed" }, InputButton = { Jump: "Jump" }, EquipmentSlot = { Mainhand: "Mainhand", Offhand: "Offhand" };
export class ItemStack { constructor(typeId, amount = 1) { this.typeId = typeId; this.amount = amount; } hasComponent() { return false; } }
export class BlockVolume { constructor(a, b) { this.a = a; this.b = b; } }
export class MolangVariableMap { setVector3() {} }`);
cpSync(join(root, "scripts"), dir, { recursive: true });
const FILES = Object.fromEntries(readdirSync(join(root, "entities")).map((f) => JSON.parse(readFileSync(join(root, "entities", f)))["minecraft:entity"]).map((e) => [e.description.identifier, e]));

// ---- the pretend world: flat grass at y 64, with whatever blocks a test puts there
let failed = 0, tick = 0, ids = 0, time = 6000, absolute = 100000, difficulty = "Normal";
const ok = (yes, claim, seen = "") => { if (!yes) failed++; console.log(`${yes ? "ok  " : "FAIL"} ${claim}${yes ? "" : `  (${seen})`}`); };
const listeners = {}, timers = [], intervals = [], blocks = new Map(), all = [], sounds = [], saved = new Map();
const signal = (n) => ({ subscribe: (f) => (listeners[n] ??= []).push(f) });
const signals = () => new Proxy({}, { get: (_, n) => signal(n) });
const fire = (n, e) => { for (const f of listeners[n] ?? []) f(e); return e; };
const at3 = (p) => `${Math.floor(p.x)},${Math.floor(p.y)},${Math.floor(p.z)}`;
const typeAt = (p) => blocks.get(at3(p)) ?? (p.y < 64 ? "minecraft:grass_block" : "minecraft:air");
const block = (p) => { const l = { x: Math.floor(p.x), y: Math.floor(p.y), z: Math.floor(p.z) }, typeId = typeAt(l); return { ...l, location: l, typeId, isAir: typeId === "minecraft:air", below: () => block({ ...l, y: l.y - 1 }), permutation: { getState: () => false } }; };
const inside = (v) => [...blocks].filter(([k]) => { const [x, y, z] = k.split(",").map(Number); return x >= v.a.x && x <= v.b.x && y >= v.a.y && y <= v.b.y && z >= v.a.z && z <= v.b.z; });
const gap = (a, b) => Math.hypot(a.x - b.x, a.y - b.y, a.z - b.z);
let biome = "minecraft:taiga";
class Entity {
  constructor(typeId, location) {
    Object.assign(this, { typeId, location: { ...location }, id: String(++ids), isValid: true, nameTag: "", tags: new Set(), props: {}, dyn: {}, events: [], effects: {}, isOnGround: true, dimension: overworld, health: 20, max: 20, riders: [], turn: { x: 0, y: 0 } });
    const f = FILES[typeId];
    if (f) { for (const [k, v] of Object.entries(f.description.properties ?? {})) this.props[k] = v.default ?? false; this.max = this.health = f.components["minecraft:health"]?.max ?? 20; this.family = f.components["minecraft:type_family"]?.family ?? []; }
    else this.family = { "minecraft:player": ["player"], "minecraft:zombie": ["monster", "mob"], "deermod:deer": ["deer", "mob"] }[typeId] ?? ["mob"];
    if (f) this.triggerEvent("minecraft:entity_spawned", true);
  }
  triggerEvent(name, quiet) {
    const e = FILES[this.typeId]?.events?.[name];
    if (!e) { if (!quiet) throw new Error(`${this.typeId} has no event ${name}`); return; }
    this.events.push(name);
    const run = (x) => {
      for (const s of x.sequence ?? []) if (!s.filters) run(s);
      if (x.randomize) run(x.randomize[0]);
      Object.assign(this.props, Object.fromEntries(Object.entries(x.set_property ?? {}).filter(([, v]) => typeof v !== "string")));
      for (const g of x.add?.component_groups ?? []) { const fam = FILES[this.typeId].component_groups[g]["minecraft:type_family"], h = FILES[this.typeId].component_groups[g]["minecraft:health"]; if (fam) this.family = fam.family; if (h) { this.max = h.max ?? h.value; this.health = Math.min(this.health, this.max); } }
      if (typeof x.trigger === "string") this.triggerEvent(x.trigger);
    };
    run(e);
  }
  getProperty(k) { if (!(k in this.props)) throw new Error(`${this.typeId} has no property ${k}`); return this.props[k]; }
  getDynamicProperty(k) { return this.dyn[k]; } setDynamicProperty(k, v) { if (v === undefined) delete this.dyn[k]; else this.dyn[k] = v; }
  hasTag(t) { return this.tags.has(t); } addTag(t) { this.tags.add(t); } removeTag(t) { this.tags.delete(t); }
  matches({ families = [] }) { return families.every((f) => this.family.includes(f)); }
  getHeadLocation() { return { ...this.location, y: this.location.y + 1.5 }; } getRotation() { return this.turn; }
  addEffect(n, duration, o = {}) { this.effects[n] = { duration, amplifier: o.amplifier ?? 0 }; } removeEffect(n) { delete this.effects[n]; } getEffect(n) { return this.effects[n]; }
  applyDamage(n, by) { this.health -= n; this.lastHit = n; fire("entityHurt", { hurtEntity: this, damageSource: by ?? {} }); if (this.health <= 0) { fire("entityDie", { deadEntity: this }); this.remove(); } return true; }
  applyImpulse(v) { this.impulse = v; } applyKnockback(v) { this.pushed = v; } setOnFire(s) { this.burns = s; } teleport(p) { this.location = { ...p }; }
  remove() { this.isValid = false; const i = all.indexOf(this); if (i >= 0) all.splice(i, 1); }
  hasComponent(n) { return n === "minecraft:is_baby" && !!this.young; }
  getComponent(n) {
    const me = this;
    if (n === "minecraft:health") return { get currentValue() { return me.health; }, get effectiveMax() { return me.max; }, setCurrentValue: (v) => (me.health = v), resetToMaxValue: () => (me.health = me.max) };
    if (n === "minecraft:movement") return { setCurrentValue: (v) => (me.speed = v), resetToDefaultValue: () => (me.speed = undefined) };
    if (n === "minecraft:tameable") return { tame: (p) => (me.tamedBy = p.id) };
    if (n === "minecraft:rideable") return { getRiders: () => me.riders, ejectRider: (r) => { me.riders = []; r.mount = undefined; } };
    if (n === "minecraft:riding") return me.mount && { entityRidingOn: me.mount };
    if (n === "minecraft:inventory") return me.bag && { container: { size: 9, getItem: (i) => me.bag[i], setItem: (i, s) => (me.bag[i] = s) } };
    if (n === "minecraft:equippable") return { getEquipment: (s) => (s === "Mainhand" ? me.bag?.[0] : undefined) };
    return undefined;
  }
}
const overworld = {
  id: "minecraft:overworld", getBlock: block, getTopmostBlock: ({ x, z }) => { const ys = [...blocks.keys()].map((k) => k.split(",").map(Number)).filter(([a, , c]) => a === Math.floor(x) && c === Math.floor(z)).map((k) => k[1]); return block({ x, y: Math.max(63, ...ys), z }); },
  getBlockAbove: (p) => { for (let y = p.y + 1; y < 120; y++) if (typeAt({ ...p, y }) !== "minecraft:air") return block({ ...p, y }); }, getBlockFromRay: () => undefined, getBiome: () => ({ id: biome }),
  containsBlock: (v, { includeTypes }) => inside(v).some(([, t]) => includeTypes.includes(t)),
  getBlocks: (v, { includeTypes }) => ({ getBlockLocationIterator: () => inside(v).filter(([, t]) => includeTypes.includes(t)).map(([k]) => { const [x, y, z] = k.split(",").map(Number); return { x, y, z }; }) }),
  getEntities: (q = {}) => {
    const l = all.filter((e) => e.isValid && (!q.type || e.typeId === q.type) && (q.families ?? []).every((f) => e.family.includes(f)) && !(q.excludeFamilies ?? []).some((f) => e.family.includes(f)) && !(q.excludeTypes ?? []).includes(e.typeId) && (q.tags ?? []).every((t) => e.tags.has(t)) && !(q.excludeTags ?? []).some((t) => e.tags.has(t)) && (q.maxDistance === undefined || gap(e.location, q.location) <= q.maxDistance));
    return q.closest ? l.sort((a, b) => gap(a.location, q.location) - gap(b.location, q.location)).slice(0, q.closest) : l;
  },
  getPlayers: (q = {}) => overworld.getEntities({ ...q, type: "minecraft:player" }), playSound: (id) => sounds.push(id), spawnParticle() {}, runCommand() {},
  spawnItem: (s) => dropped.push(s.typeId), spawnEntity: (type, p) => { const e = new Entity(type, p); all.push(e); return e; },
};
const dropped = [], rules = { doMobSpawning: true };
globalThis.PRETEND = {
  system: { get currentTick() { return tick; }, runInterval: (f) => intervals.push(f), runTimeout: (f, n) => timers.push([tick + Math.max(1, n), f]), afterEvents: signals(), beforeEvents: signals() },
  world: { afterEvents: signals(), beforeEvents: signals(), gameRules: rules, getDimension: () => overworld, getAllPlayers: () => overworld.getPlayers(), getTimeOfDay: () => time, getAbsoluteTime: () => absolute, getDifficulty: () => difficulty, getDynamicProperty: (k) => saved.get(k), setDynamicProperty: (k, v) => saved.set(k, v) },
  BlockTypes: { getAll: () => ["minecraft:torch", "minecraft:lantern", "minecraft:campfire", "minecraft:glowstone", "minecraft:stone"].map((id) => ({ id })) },
};
const run = (n) => { for (let i = 0; i < n; i++) { tick++; for (const f of intervals) f(); for (const t of timers.filter(([at]) => at <= tick)) { timers.splice(timers.indexOf(t), 1); t[1](); } } };
const spawn = (n, x = 0, z = 0) => overworld.spawnEntity(n.includes(":") ? n : "living_animals:" + n, { x, y: 64, z });
function person(x = 0, z = 0) {
  const p = spawn("minecraft:player", x, z);
  Object.assign(p, { mode: "Survival", bag: [], selectedSlotIndex: 0, isSneaking: false, said: [], cool: 0, getGameMode: () => p.mode, onScreenDisplay: { setActionBar: (t) => p.said.push(t) }, sendMessage: (t) => p.said.push(t), playSound: (s) => sounds.push(s), getItemCooldown: () => p.cool, startItemCooldown: (_, n) => (p.cool = n) });
  return p;
}
const hold = (p, id, amount = 64) => (p.bag[0] = id && { typeId: id, amount, hasComponent: () => false });
function click(p, e) { const r = fire("playerInteractWithEntity", { player: p, target: e, itemStack: p.bag[0], cancel: false }).cancel; run(4); return r; }
const clear = () => { for (const e of [...all]) e.remove(); blocks.clear(); sounds.length = dropped.length = 0; time = 6000; difficulty = "Normal"; rules.doMobSpawning = false; };
const load = (f) => import(pathToFileURL(join(dir, f)));

await load("animals.js");
const Beasts = await load("animals/beasts.js"), Giants = await load("animals/giants.js"), { now } = await load("animals/clock.js"), { config } = await load("animals/config.js");
const comps = {}; fire("startup", { blockComponentRegistry: { registerCustomComponent: (n, c) => (comps[n] = c) } });
fire("worldLoad", {});

// ---- hunters
clear(); let p = person(), w = spawn("dire_wolf", 6), w2 = spawn("dire_wolf", 9); w.triggerEvent("living_animals:lead"); run(80);
ok(sounds.includes("la.beast.howl") && w2.effects.speed, "the leader of a pack howls when it sees somebody, and the pack runs faster", sounds);
ok(w.events.some((e) => e.endsWith(":pack_1")), "each wolf knows how big the pack is", w.events);
hold(p, "minecraft:torch"); run(20); ok(p.hasTag("la_fire") && p.hasTag("la_lit"), "a torch in the hand keeps them off");
hold(p); run(20); ok(!p.hasTag("la_fire"), "without it they come again");
blocks.set("3,64,0", "minecraft:campfire"); run(20); ok(p.hasTag("la_fire"), "so does a campfire"); blocks.clear();
hold(p, "minecraft:beef"); run(50); ok(p.hasTag("la_meat"), "hyenas smell raw meat");
clear(); p = person(); let c = spawn("sabertooth", 16); run(20); ok(c.getProperty("living_animals:stalking") && c.speed === 0.16, "a sabertooth creeps up from afar");
c.location.x = 5; run(20); ok(c.impulse && !c.getProperty("living_animals:stalking"), "and leaps when it is near");
p.health = 20; fire("entityHitEntity", { damagingEntity: c, hitEntity: p }); ok(p.lastHit === 10, "its leap hits harder", p.lastHit);
clear(); p = person(); let m = spawn("mammoth", 4), m2 = spawn("mammoth", 12); m.applyDamage(3, { damagingEntity: p }); ok(m2.events.includes("living_animals:charge") && p.hasTag("la_foe"), "hurt one mammoth and the herd charges");
run(620); ok(m2.events.includes("living_animals:settle") && !p.hasTag("la_foe"), "until it calms down");
clear(); p = person(); let n = spawn("night_stalker", 10); n.addTag("la_wild"); time = 18000; run(50); ok(n.isValid && sounds.includes("mob.warden.heartbeat"), "a night stalker makes the heart beat");
fire("entityHitEntity", { damagingEntity: n, hitEntity: p }); ok(p.effects.darkness, "and its bite takes the sight"); time = 6000; run(20); ok(!n.isValid, "daylight ends it");
clear(); w = spawn("dire_wolf"); w.addTag("la_wild"); difficulty = "Peaceful"; run(20); ok(!w.isValid, "peaceful worlds have no hunters");

clear(); p = person(); let b = spawn("terror_bird", 20); run(20); ok(sounds.includes("mob.phantom.idle"), "a terror bird sees somebody from afar by day");
clear(); p = person(); b = spawn("terror_bird", 20); time = 18000; run(20); ok(!sounds.includes("mob.phantom.idle") && b.events.includes("living_animals:at_night"), "at night it is drowsy"); b.applyDamage(1, { damagingEntity: p }); ok(b.getProperty("living_animals:furious"), "until somebody hurts it");
clear(); p = person(); p.isSprinting = true; run(10); ok(p.hasTag("la_running"), "rhinos notice who runs"); p.isSprinting = false; run(10); ok(!p.hasTag("la_running"), "and not who walks");
let calf = spawn("moose", 4); run(10); ok(!p.hasTag("la_calf"), "a grown moose lets people near"); calf.young = true; run(10); ok(p.hasTag("la_calf"), "but not near its calf"); calf.location.x = 12; run(10); ok(!p.hasTag("la_calf"), "unless they are far enough");

// ---- where they come from
const some = (b, night) => new Set(Array.from({ length: 400 }, () => Beasts.pick(b, night)));
ok(some("minecraft:taiga", false).has("living_animals:dire_wolf") && some("minecraft:savanna", true).has("living_animals:hyena") && some("minecraft:ice_plains", false).has("living_animals:mammoth"), "each lives in its own lands");
ok([...some("minecraft:ocean", true)].every((x) => !x) && !some("minecraft:plains", false).has("living_animals:night_stalker"), "none at sea, and no stalkers by day");
ok(some("minecraft:plains", false).has("living_animals:terror_bird") && some("minecraft:mesa", false).has("living_animals:terror_bird") && !some("minecraft:plains", true).has("living_animals:terror_bird") && !some("minecraft:ice_plains", false).has("living_animals:terror_bird"), "terror birds hunt in the open by day");
clear(); p = person(); rules.doMobSpawning = true; time = 18000; run(16000); let came = all.filter((e) => e.hasTag("la_wild"));
ok(came.length >= 2 && came.length <= 11 && came.every((e) => gap(e.location, p.location) > 15), "at night some turn up, out of reach and not too many", came.map((e) => e.typeId));
clear(); p = person(); rules.doMobSpawning = true; config.dangerousAnimals = config.dangerousNights = config.giants = false; time = 18000; run(12000); ok(!all.some((e) => e.hasTag("la_wild")), "none when they are turned off"); config.dangerousAnimals = config.dangerousNights = config.giants = true;
fire("scriptEventReceive", { id: "living_animals:giants", message: "off" }); ok(config.giants === false && saved.get("living_animals:giants") === false, "an operator can turn them off"); fire("scriptEventReceive", { id: "living_animals:giants", message: "on" });

// ---- taming
clear(); p = person(); w = spawn("dire_wolf", 2); hold(p, "minecraft:beef"); click(p, w); ok(/bola/.test(p.said.at(-1)), "a free wolf lets nobody near", p.said);
const bola = (e) => fire("projectileHitEntity", { projectile: spawn("bola"), location: e.location, dimension: overworld, source: p, getEntityHit: () => ({ entity: e }) });
bola(w); ok(w.effects.slowness?.amplifier === 20, "a bola holds it");
for (let i = 0; i < 5; i++) { bola(w); click(p, w); run(260); }
ok(w.getProperty("living_animals:tame") && w.tamedBy === p.id && p.bag[0].amount < 64, "after five meals it is tame", [w.dyn, p.said.slice(-3)]);
hold(p); click(p, w); ok(/guards/.test(p.said.at(-1)) && w.dyn["living_animals:post"], "a click and it guards the place", p.said.at(-1)); run(20); ok(w.events.includes("living_animals:lie"), "where it lies down");
click(p, w); ok(/follows/.test(p.said.at(-1)), "another and it follows");
clear(); p = person(); w = spawn("dire_wolf", 2); hold(p, "minecraft:beef"); bola(w); click(p, w); w.applyDamage(1, { damagingEntity: p }); ok(!w.dyn["living_animals:trust"], "whoever hurts it starts all over");
clear(); p = person(); m = spawn("mammoth", 3); hold(p, "minecraft:wheat"); click(p, m); ok(/Too old/.test(p.said.at(-1)), "a grown mammoth is never tamed");
m.remove(); m = spawn("mammoth", 3); m.triggerEvent("living_animals:young"); for (let i = 0; i < 6; i++) { click(p, m); run(420); } ok(m.getProperty("living_animals:tame") && m.dyn["living_animals:grows"], "a calf is, after six meals", p.said.slice(-2));
m.setDynamicProperty("living_animals:grows", 15); run(30); ok(!m.getProperty("living_animals:young"), "and grows up");
hold(p, "minecraft:saddle", 1); click(p, m); hold(p, "minecraft:chest", 1); click(p, m); ok(m.getProperty("living_animals:saddled") && m.getProperty("living_animals:packed"), "it carries a saddle and chests");
hold(p); m.riders = [p]; p.mount = m; for (let i = 0; i < 6; i++) { run(120); m.riders = [p]; p.mount = m; } ok(m.getProperty("living_animals:broken"), "it throws its rider off until it is used to being ridden", p.said.slice(-2));
run(40); let z = spawn("minecraft:zombie", 3, 2.6); fire("playerButtonInput", { player: p, button: "Jump", newButtonState: "Pressed" }); ok(z.lastHit === 12 && z.pushed, "then it strikes with its tusks", z.lastHit);
m.riders = []; p.mount = undefined; run(8); m.applyDamage(999, {}); ok(dropped.includes("minecraft:saddle") && dropped.includes("minecraft:chest"), "its saddle and chests are not lost when it dies", dropped);
clear(); p = person(); c = spawn("sabertooth", 2); hold(p, "deermod:venison"); for (let i = 0; i < 7; i++) { bola(c); click(p, c); run(260); } ok(c.getProperty("living_animals:tame"), "a sabertooth takes seven meals", p.said.slice(-2));
clear(); p = person(); let o = spawn("scout_owl", 2); hold(p, "minecraft:beef"); for (let i = 0; i < 64 && !o.hasTag("la_tame"); i++) click(p, o); ok(o.hasTag("la_tame"), "meat wins an owl"); spawn("minecraft:zombie", 10); run(70); ok(p.said.some((s) => /danger to the east: 1/.test(s)), "which tells where the danger is", p.said.slice(-2));

// ---- giants
const CYCLE = 192000, KINDS = ["storm_wolf", "ember_sabertooth", "elder_bear", "frost_mammoth"];
for (let i = 0; i < 5; i++) { now.food = CYCLE * i + 10; ok(Giants.kindNow() === "living_animals:" + KINDS[i % 4], `moon ${i + 1} brings the ${KINDS[i % 4]}`, Giants.kindNow()); }
KINDS.forEach((k, i) => {
  clear(); now.food = CYCLE * (i + 4) + 100; p = person(); hold(p, "living_animals:hunting_horn", 1); p.cool = 0; fire("itemUse", { source: p, itemStack: p.bag[0] });
  const g = all.find((e) => e.typeId === "living_animals:" + k); ok(g, `the horn calls the ${k}`, p.said); if (!g) return;
  g.location = { x: 2.5, y: 64, z: 0 }; p.health = p.max = 500; g.isOnGround = k !== "ember_sabertooth"; run(90); ok(g.events.includes("living_animals:rear"), "  it winds up"); run(5); g.isOnGround = true; run(70);
  ok(p.health < 500 && g.events.includes("living_animals:land") && g.speed === undefined, "  and strikes", p.health);
  if (!i) { g.health = 5; run(20); ok(all.some((e) => e.typeId === "living_animals:dire_wolf"), "  badly hurt, it calls wolves"); }
  g.applyDamage(9999, { damagingEntity: p }); p.cool = 0; fire("itemUse", { source: p, itemStack: p.bag[0] }); ok(/already fallen/.test(p.said.at(-1)), "  once it fell no other comes", p.said.at(-1));
});
p.location.y = 64; for (const [k, e] of [["storm_wolf", "speed"], ["ember_sabertooth", "fire_resistance"], ["elder_bear", "strength"], ["frost_mammoth", "resistance"]]) { comps["living_animals:trophy"].onPlayerInteract({ player: p, block: { typeId: `living_animals:${k}_trophy` } }); ok(Object.keys(p.effects).filter((x) => /speed|resist|strength/.test(x)).join() === e, `the trophy of the ${k} gives ${e}`, Object.keys(p.effects)); }
comps["living_animals:trophy"].onPlayerInteract({ player: p, block: { typeId: "living_animals:frost_mammoth_trophy" } }); ok(!p.effects.resistance, "touched again it takes it back");
console.log(failed ? `${failed} FAILED` : "all ok"); process.exit(failed ? 1 : 0);
