import { world, system } from "@minecraft/server";
import { later } from "./later.js";
import * as W from "./world.js";

/** The owl that keeps watch. */
const OWL = "living_animals:scout_owl";
const WORDS = {
  "tame": "The owl is yours. It shows you every enemy it sees.",
  "sees.0": "Your owl sees danger to the north: %s",
  "sees.1": "Your owl sees danger to the east: %s",
  "sees.2": "Your owl sees danger to the south: %s",
  "sees.3": "Your owl sees danger to the west: %s"
};
const far = (a, b) => Math.hypot(a.x - b.x, a.y - b.y, a.z - b.z);

function pay(p, id) {
  if (p.getGameMode() === "Creative") return;
  const bag = p.getComponent("minecraft:inventory").container, s = bag.getItem(p.selectedSlotIndex);
  if (s?.typeId !== id) return;
  if (s.amount > 1) {
    s.amount--;
    bag.setItem(p.selectedSlotIndex, s);
  } else bag.setItem(p.selectedSlotIndex, undefined);
}

/** How far it sees, how often it looks, and ticks between two warnings. */
const SEES = 32, EVERY = 60, WARNS = 400;
const MEAT = new Set(["living_animals:game_meat", "deermod:venison", ...["beef", "porkchop", "mutton", "chicken", "rabbit"].map((n) => "minecraft:" + n)]);
const owls = new Map();
const puff = (e, what) => {
  for (let i = 0; i < 5; i++) e.dimension.spawnParticle(what, { x: e.location.x + Math.random() - 0.5, y: e.location.y + 0.8 + Math.random() * 0.4, z: e.location.z + Math.random() - 0.5 });
};
export const ownerOf = (e) => e.getDynamicProperty("living_animals:hand");

export function tame(e, p) {
  e.setDynamicProperty("living_animals:hand", p.id);
  e.getComponent("minecraft:tameable")?.tame(p);
  e.triggerEvent("living_animals:tamed");
  e.addTag("la_tame");
  puff(e, "minecraft:heart_particle");
  p.onScreenDisplay.setActionBar(WORDS.tame);
}

/** A click on an owl. Whether it was ours. */
export function touched({ player: p, target: e, itemStack }) {
  if (e.typeId !== OWL) return false;
  const mine = ownerOf(e), h = e.getComponent("minecraft:health"), feeds = MEAT.has(itemStack?.typeId) && (!mine || h.currentValue < h.effectiveMax);
  if (!feeds && mine !== p.id) return false;
  later(0, () => {
    if (!p.isValid || !e.isValid) return;
    if (!feeds) return void e.triggerEvent(e.getProperty("living_animals:sits") ? "living_animals:fly" : "living_animals:sit");
    pay(p, itemStack.typeId);
    e.dimension.playSound("mob.parrot.eat", e.location, { pitch: 0.7 });
    if (mine) h.setCurrentValue(Math.min(h.effectiveMax, h.currentValue + 4));
    else if (W.rnd(5) === 0) tame(e, p);
    else puff(e, "minecraft:basic_smoke_particle");
  });
  return true;
}

/** Shows every enemy around, and calls when there is a new one. */
export function scout(e, p) {
  const foes = e.dimension.getEntities({ location: p.location, maxDistance: SEES, families: ["monster"], excludeTags: ["la_tame"] });
  let o = owls.get(e.id);
  if (!o) owls.set(e.id, (o = { warned: 0, seen: new Set() }));
  const fresh = foes.some((f) => !o.seen.has(f.id));
  o.seen = new Set(foes.map((f) => f.id));
  // Nothing glows through walls here, so a mark dances over each of them.
  for (const f of foes) {
    const h = f.getHeadLocation();
    for (let i = 0; i < 3; i++) later(1 + i * 18, () => f.isValid && f.dimension.spawnParticle("minecraft:villager_angry", { x: f.location.x, y: h.y + 0.9, z: f.location.z }));
  }
  if (!fresh || o.warned > system.currentTick) return foes.length;
  o.warned = system.currentTick + WARNS;
  const near = foes.sort((a, b) => far(a.location, p.location) - far(b.location, p.location))[0].location;
  const way = ((Math.round(Math.atan2(near.x - p.location.x, p.location.z - near.z) / (Math.PI / 2)) % 4) + 4) % 4;
  e.dimension.playSound("la.beast.hoot", e.location, { volume: 2, pitch: 1.1 });
  p.onScreenDisplay.setActionBar(WORDS[`sees.${way}`].replace("%s", foes.length));
  return foes.length;
}

export function tick() {
  const t = system.currentTick;
  if (t % EVERY) return;
  for (const p of world.getAllPlayers()) for (const e of p.dimension.getEntities({ type: OWL, tags: ["la_tame"], location: p.location, maxDistance: SEES })) if (ownerOf(e) === p.id && !e.getProperty("living_animals:sits")) scout(e, p);
}
