import { system, world } from "@minecraft/server";

/** Ticks this world has been played. Nights slept through do not count. */
export const now = { food: 0 };
const SAVE = 100;

export function load() {
  now.food = world.getDynamicProperty("living_animals:played") ?? 0;
}

export function tick() {
  now.food++;
  if (system.currentTick % SAVE === 0) world.setDynamicProperty("living_animals:played", now.food);
}
