import { world, system, Difficulty } from "@minecraft/server";
import { config } from "./config.js";
import { holdsTorch, players } from "./world.js";
import * as W from "./world.js";
import { preyOf } from "./prey.js";
import * as Taming from "./taming.js";
import { FOOD, RAW, smellIn } from "./smell.js";

/**
 * The animals that hunt people. What they do is in their own files; here is what those cannot see: who has a fire, how
 * big the pack is, what time it is. They do not come with the game's own monsters: every few seconds each player has a
 * small chance that some turn up out of sight, a larger one after dark.
 */
const WOLF = "living_animals:dire_wolf", CAT = "living_animals:sabertooth", BEAR = "living_animals:cave_bear", STALKER = "living_animals:night_stalker", HYENA = "living_animals:hyena", MAMMOTH = "living_animals:mammoth", BIRD = "living_animals:terror_bird", MOOSE = "living_animals:moose";
const KINDS = new Set([WOLF, CAT, BEAR, STALKER, HYENA, BIRD]);
const FIRE = 8, PACK = 16, HOWL = 600, CREEPS = 9, HERD = 32, ANGRY = 600;
const EVERY = 200, BY_DAY = 3, BY_NIGHT = 8, AROUND = 80, NEAR = 26, FAR = 48;
const DAY_CHANCE = 0.05, NIGHT_CHANCE = 0.22, CAVE_CHANCE = 0.05;
const GROUND = /^(minecraft:(grass_block|dirt|coarse_dirt|podzol|mycelium|.*dirt|mud|moss_block|sand|red_sand|gravel|clay|snow|snow_block|powder_snow|stone|deepslate|granite|diorite|andesite|tuff|calcite|dripstone_block|sandstone|red_sandstone|.*terracotta)|ls:(dry_grass|frozen_ground|burned_ground|dune_sand|glacier))$/;
/** What each one is doing. */
const minds = new Map();
/** Who hurt a mammoth, and until when the herd is after them. */
const foes = new Map();

const dark = () => {
  const t = world.getTimeOfDay();
  return t >= 13000 && t < 23000;
};
export const night = () => config.dangerousNights && dark();
/** From how far each notices people by day, who is safe from it, and whether it hunts deer. The same as in entities/. */
const SENSES = { [WOLF]: [20, { safe: "la_fire", deer: true }], [CAT]: [24, { deer: true }], [BEAR]: [8, {}], [HYENA]: [16, { safe: "la_fire" }], [STALKER]: [28, { safe: "la_lit" }], [BIRD]: [24, {}] };
const far = (a, b) => Math.hypot(a.x - b.x, a.y - b.y, a.z - b.z);
const cell = ({ x, y, z }) => [Math.floor(x), Math.floor(y), Math.floor(z)];

function mark(p, tag, on) {
  if (on !== p.hasTag(tag)) on ? p.addTag(tag) : p.removeTag(tag);
}

/** How somebody smells to a hyena: what is in the pockets. */
export const smells = (p) => smellIn(p.getComponent("minecraft:inventory")?.container);

export function tick() {
  const t = system.currentTick;
  if (t % 10 === 0)
    for (const p of world.getAllPlayers()) {
      const [x, y, z] = cell(p.location), up = p.dimension.id === "minecraft:overworld", torch = holdsTorch(p);
      mark(p, "la_fire", torch || (up && W.hearth(x - FIRE, y - 3, z - FIRE, x + FIRE, y + 3, z + FIRE)));
      mark(p, "la_lit", torch || (up && W.lights(x - 5, y - 3, z - 5, x + 5, y + 4, z + 5)));
      if (t >= (foes.get(p.id) ?? 0)) foes.delete(p.id);
      mark(p, "la_foe", foes.has(p.id));
      // A rhino charges whoever runs, and a moose whoever comes near its calf.
      mark(p, "la_running", p.isSprinting);
      mark(p, "la_calf", p.dimension.getEntities({ type: MOOSE, location: p.location, maxDistance: 8 }).some((m) => m.hasComponent("minecraft:is_baby")));
    }
  if (t % 40 === 0)
    for (const p of world.getAllPlayers()) {
      const far = smells(p);
      mark(p, "la_food", far >= FOOD);
      mark(p, "la_meat", far >= RAW);
    }
  if (t % 10 === 5) for (const e of W.dim.getEntities({ families: ["beast"] })) think(e, t);
  if (t % 2 === 0) for (const e of W.dim.getEntities({ type: CAT })) pounce(e, t);
  if (t % 200 === 0) for (const [id, m] of minds) if (t - m.seen > 200) minds.delete(id);
  if (t % EVERY === 0) look();
}

function think(e, t) {
  let m = minds.get(e.id);
  if (!m) minds.set(e.id, (m = { howl: t + 60, rest: 0, pack: -1, dark: undefined }));
  m.seen = t;
  if (e.hasTag("la_wild") && !e.nameTag && !e.getDynamicProperty("living_animals:trust") && (world.getDifficulty() === Difficulty.Peaceful || !(e.typeId === STALKER ? config.dangerousNights : config.dangerousAnimals))) return e.remove();
  if (e.typeId === WOLF || e.typeId === MAMMOTH || e.typeId === CAT) {
    Taming.think(e, t);
    if (Taming.isTame(e) || (e.typeId === WOLF && Taming.isYoung(e))) return;
  }
  if (e.typeId === MAMMOTH) {
    if (m.charge && t > m.charge) {
      m.charge = 0;
      e.triggerEvent("living_animals:settle");
    }
    return;
  }
  const at = e.location, n = night();
  if (m.dark !== n) e.triggerEvent((m.dark = n) ? "living_animals:at_night" : "living_animals:by_day");
  const [sees, how] = SENSES[e.typeId], mad = e.getProperty("living_animals:furious");
  const prey = preyOf(e, mad ? Math.max(sees, 24) : e.typeId === BEAR ? (n ? 12 : sees) : e.typeId === BIRD ? (n ? 4 : sees) : n ? sees * 1.6 : sees, mad ? {} : how);
  if (e.typeId === WOLF) {
    const pack = e.dimension.getEntities({ type: WOLF, location: at, maxDistance: PACK }).filter((w) => w.id !== e.id && !Taming.isTame(w)), size = Math.min(3, pack.length);
    if (m.pack !== size) e.triggerEvent(`living_animals:pack_${(m.pack = size)}`);
    if (!e.getProperty("living_animals:leader") || t < m.howl || !(prey || (n && Math.random() < 0.017))) return;
    m.howl = t + HOWL;
    e.dimension.playSound("la.beast.howl", at, { volume: 4, pitch: 0.95 + Math.random() * 0.1 });
    if (prey)
      for (const w of [e, ...pack]) {
        w.addEffect("speed", 300, { amplifier: 0, showParticles: false });
        w.addEffect("resistance", 300, { amplifier: 0, showParticles: false });
      }
  } else if (e.typeId === CAT) {
    const gap = prey ? far(prey.location, at) : 0, creep = gap > CREEPS && !e.getProperty("living_animals:furious");
    if (e.getProperty("living_animals:stalking") !== creep || m.slow === undefined) {
      m.slow = creep;
      e.triggerEvent(creep ? "living_animals:creep" : "living_animals:run");
      pace(e, creep ? 0.16 : undefined);
    }
    m.prey = prey;
  } else if (e.typeId === BEAR) {
    if (prey && !m.angry) e.dimension.playSound("mob.polarbear.warning", at, { volume: 1.5, pitch: 0.7 });
    m.angry = !!prey;
  } else if (e.typeId === HYENA) {
    if (prey && !m.angry) e.dimension.playSound("la.beast.laugh", at, { volume: 1.5, pitch: 0.95 + Math.random() * 0.1 });
    m.angry = !!prey;
  } else if (e.typeId === BIRD) {
    if (prey && !m.angry) e.dimension.playSound("mob.phantom.idle", at, { volume: 1.5, pitch: 0.8 });
    m.angry = !!prey;
  } else if (!dark() && e.hasTag("la_wild") && !e.nameTag && !W.roofOver({ x: Math.floor(at.x), y: Math.floor(at.y) + 1, z: Math.floor(at.z) })) {
    W.puff("minecraft:large_explosion", at.x, at.y + 0.6, at.z);
    e.remove();
  } else if (prey?.typeId === "minecraft:player" && far(prey.location, at) < 16 && t % 40 < 10) prey.playSound("mob.warden.heartbeat", { volume: 1, pitch: 1 });
}

/** Its speed for now, or its own again. */
export function pace(e, speed) {
  const legs = e.getComponent("minecraft:movement");
  if (speed === undefined) legs?.resetToDefaultValue();
  else legs?.setCurrentValue(speed);
}

/** Near enough, a sabertooth leaps. It runs past that distance in no time, so this is looked at more often. */
function pounce(e, t) {
  const m = minds.get(e.id), prey = m?.prey;
  if (!prey?.isValid || Taming.isTame(e)) return;
  const at = e.location, gap = far(prey.location, at);
  if (t < m.rest || Taming.isTangled(e) || gap < 3 || gap > 7 || !e.isOnGround || Math.abs(prey.location.y - at.y) > 3) return;
  m.rest = t + 100;
  const dx = prey.location.x - at.x, dz = prey.location.z - at.z, flat = Math.hypot(dx, dz) || 1, push = Math.min(1.1, 0.25 + flat * 0.13);
  e.triggerEvent("living_animals:run");
  pace(e);
  m.leapt = t;
  e.applyImpulse({ x: (dx / flat) * push, y: 0.42, z: (dz / flat) * push });
  e.dimension.playSound("la.beast.roar", at, { volume: 1.6, pitch: 0.95 + Math.random() * 0.1 });
}

/** A hurt one minds neither fire nor light for a while. */
export function hurt({ hurtEntity: e, damageSource }) {
  if (e?.isValid && (e.typeId === WOLF || e.typeId === MAMMOTH || e.typeId === CAT)) {
    if (Taming.isTame(e)) return;
    Taming.hurt(e, damageSource?.damagingEntity);
    if (e.typeId === WOLF && Taming.isYoung(e)) return;
  }
  if (e?.typeId === MAMMOTH && damageSource?.damagingEntity) return charge(e, damageSource.damagingEntity);
  if (KINDS.has(e?.typeId) && e.isValid && damageSource?.damagingEntity) e.triggerEvent("living_animals:furious");
}

Taming.onCharge((e, who) => charge(e, who));
Taming.onAngry((e) => (minds.get(e.id)?.charge ?? 0) > system.currentTick);

/** The whole herd goes for whoever hurt one of them, even when that one is dead already. */
function charge(e, who) {
  if (who.typeId === MAMMOTH) return;
  const t = system.currentTick, at = e.location;
  if (who.typeId === "minecraft:player") {
    foes.set(who.id, t + ANGRY);
    mark(who, "la_foe", true);
  }
  who.dimension.playSound("la.beast.trumpet", at, { volume: 3, pitch: 0.95 + Math.random() * 0.1 });
  for (const other of who.dimension.getEntities({ type: MAMMOTH, location: at, maxDistance: HERD })) {
    if (Taming.isTame(other)) continue;
    let m = minds.get(other.id);
    if (!m) minds.set(other.id, (m = {}));
    m.seen = t;
    m.charge = t + ANGRY;
    other.triggerEvent("living_animals:charge");
  }
}

export function bit({ damagingEntity, hitEntity }) {
  // With the leap behind it, a bite does 10 instead of 6. The game takes off what the bite itself has done.
  if (damagingEntity?.typeId === CAT && hitEntity?.isValid && system.currentTick - (minds.get(damagingEntity.id)?.leapt ?? -99) <= 20) hitEntity.applyDamage(10, { cause: "entityAttack", damagingEntity });
  if (damagingEntity?.typeId === MAMMOTH && damagingEntity.isValid && hitEntity?.isValid) {
    const a = damagingEntity.location, b = hitEntity.location, d = Math.hypot(b.x - a.x, b.z - a.z) || 1;
    hitEntity.applyKnockback({ x: ((b.x - a.x) / d) * 1.6, z: ((b.z - a.z) / d) * 1.6 }, 0.45);
  }
  if (damagingEntity?.typeId === STALKER && hitEntity?.isValid) hitEntity.addEffect("darkness", 80, { showParticles: false });
}

// ---------------------------------------------------------------- where they come from

function look() {
  if ((!config.dangerousAnimals && !config.dangerousNights) || world.getDifficulty() === Difficulty.Peaceful || !world.gameRules.doMobSpawning) return;
  const n = night(), first = world.getAbsoluteTime() < 24000;
  for (const p of players()) {
    if (p.getGameMode() === "Spectator") continue;
    // The very first night is a gentle one.
    const most = !n || first ? BY_DAY : BY_NIGHT, [x, y, z] = cell(p.location);
    // A peaceful herd keeps no hunters away, nor do tame ones.
    if (W.dim.getEntities({ families: ["beast"], excludeTypes: [MAMMOTH], excludeTags: ["la_tame"], location: p.location, maxDistance: AROUND }).length >= most) continue;
    const top = W.dim.getTopmostBlock({ x, z })?.y ?? y;
    if (y < top - 8 && y < 60) {
      if (config.dangerousAnimals && Math.random() < CAVE_CHANCE) {
        const at = cave(p);
        if (at) bring(BEAR, at, 1);
      }
      continue;
    }
    if (Math.random() >= (n ? NIGHT_CHANCE : DAY_CHANCE)) continue;
    const at = spot(p, NEAR, FAR);
    if (!at) continue;
    const kind = pick(biome(at), n);
    if (!kind) continue;
    if (kind === BIRD && !fits(at.x, at.y, at.z, NEAR, 3)) continue;
    if (kind === MAMMOTH && (W.dim.getEntities({ type: MAMMOTH, excludeTags: ["la_tame"], location: p.location, maxDistance: AROUND }).length || !fits(at.x, at.y, at.z, NEAR, 3))) continue;
    const many = kind === WOLF ? (first ? 2 : 2 + W.rnd(3)) : kind === HYENA ? (first ? 2 : 3 + W.rnd(2)) : kind === MAMMOTH ? 2 + W.rnd(2) : kind === BIRD && !first ? 1 + W.rnd(2) : 1;
    bring(kind, at, Math.min(many, most));
  }
}

const biome = (at) => {
  try {
    return W.dim.getBiome(at).id;
  } catch (e) {
    return "";
  }
};

/** Who lives here and is out at this hour. */
export function pick(id, n) {
  if (/mushroom|ocean|river/.test(id)) return undefined;
  const snow = /frozen|cold|ice|snowy|grove|_peaks|_slopes/.test(id), woods = /forest|taiga|grove|birch|pale_garden/.test(id), open = /plains|savanna|meadow/.test(id), all = [];
  const add = (kind, times) => {
    for (; times > 0; times--) all.push(kind);
  };
  if (config.dangerousAnimals) {
    add(WOLF, snow || woods ? (n ? 4 : 1) : n && open ? 2 : 0);
    add(CAT, snow || open ? 2 : 0);
    add(BEAR, woods || /hills|_peaks|_slopes|mountain/.test(id) ? 1 : 0);
    add(HYENA, n && /desert|savanna|mesa|badlands/.test(id) ? 5 : 0);
    add(MAMMOTH, snow && !/stony/.test(id) ? 2 : 0);
    add(BIRD, !n && !snow && (open || /mesa|badlands/.test(id)) ? 2 : 0);
  }
  add(STALKER, n ? 3 : 0);
  return all[W.rnd(all.length)];
}

const open = (b) => !!b && (b.isAir || W.isPlant(b.typeId) || W.isSnow(b.typeId));

/** Room for something as big as a bear, or taller, on natural ground and away from any light and anybody. */
function fits(x, y, z, near, tall = 2) {
  try {
    if (!GROUND.test(W.dim.getBlock({ x, y: y - 1, z })?.typeId ?? "")) return false;
    for (let dx = -1; dx <= 1; dx++) for (let dz = -1; dz <= 1; dz++) for (let dy = dx || dz ? 1 : 0; dy < tall; dy++) if (!open(W.dim.getBlock({ x: x + dx, y: y + dy, z: z + dz }))) return false;
  } catch (e) {
    return false;
  }
  const at = { x: x + 0.5, y, z: z + 0.5 };
  if (players().some((p) => far(p.location, at) < near * 0.9)) return false;
  return !W.lights(x - 8, y - 3, z - 8, x + 8, y + 5, z + 8) && !W.hearth(x - 12, y - 3, z - 12, x + 12, y + 3, z + 12);
}

/** The first free place above the ground, under snow and plants. */
function ground(x, z) {
  let b = W.dim.getTopmostBlock({ x, z });
  for (let i = 0; b && i < 4 && open(b); i++) b = b.below();
  return b ? b.y + 1 : undefined;
}

export function spot(p, near, wide, tall = 2) {
  for (let i = 0; i < 8; i++) {
    const turn = Math.random() * Math.PI * 2, out = near + Math.random() * (wide - near), x = Math.floor(p.location.x + Math.cos(turn) * out), z = Math.floor(p.location.z + Math.sin(turn) * out);
    let y;
    try {
      y = ground(x, z);
    } catch (e) {
      continue;
    }
    if (y !== undefined && Math.abs(y - p.location.y) < 24 && fits(x, y, z, near, tall)) return { x, y, z };
  }
  return undefined;
}

function cave(p) {
  const [a, b, c] = cell(p.location);
  for (let i = 0; i < 24; i++) {
    const x = a + W.rnd(49) - 24, z = c + W.rnd(49) - 24;
    let y = b + W.rnd(9) - 4;
    try {
      if (!W.dim.getBlock({ x, y, z })?.isAir) continue;
      for (let k = 0; k < 6 && W.dim.getBlock({ x, y: y - 1, z })?.isAir; k++) y--;
      if (y < (W.dim.getTopmostBlock({ x, z })?.y ?? y) - 6 && fits(x, y, z, 14)) return { x, y, z };
    } catch (e) {
      /* asleep */
    }
  }
  return undefined;
}

/** Puts them there. The first wolf of a pack leads it. The last of three mammoths is a calf, and so is one wolf in some of the bigger packs. */
export function bring(kind, { x, y, z }, n) {
  const wide = kind === MAMMOTH ? 6 : 3;
  const came = [];
  for (let i = 0; i < n; i++) {
    let at = { x: x + 0.5, y, z: z + 0.5 };
    for (let k = 0; i && k < 6; k++) {
      const a = x + W.rnd(2 * wide + 1) - wide, c = z + W.rnd(2 * wide + 1) - wide, b = y > 60 ? ground(a, c) : y;
      if (b === undefined || Math.abs(b - y) > 3 || !fits(a, b, c, 10, wide > 3 ? 3 : 2)) continue;
      at = { x: a + 0.5, y: b, z: c + 0.5 };
      break;
    }
    try {
      const e = W.dim.spawnEntity(kind, at);
      e.addTag("la_wild");
      if (kind === WOLF && n > 1 && i === 0) e.triggerEvent("living_animals:lead");
      if (kind === MAMMOTH && i === 2) e.triggerEvent("living_animals:young");
      if (kind === WOLF && i === 3 && W.rnd(2)) e.triggerEvent("living_animals:young");
      came.push(e);
    } catch (err) {
      break;
    }
  }
  return came;
}
