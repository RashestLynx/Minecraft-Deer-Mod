import { system, world } from "@minecraft/server";

/**
 * The settings of this world. An operator changes them with, for example, /scriptevent living_animals:giants off
 * dangerousAnimals: wolves, sabertooths, cave bears, hyenas, terror birds and mammoths turn up by themselves
 * dangerousNights: more of them after dark, and night stalkers
 * giants: one of the four giants comes with every cycle of the moon
 */
export const config = { dangerousAnimals: true, dangerousNights: true, giants: true };
const NAMES = { animals: "dangerousAnimals", nights: "dangerousNights", giants: "giants" };

export function load() {
  for (const k in config) config[k] = world.getDynamicProperty("living_animals:" + k) ?? true;
}

system.afterEvents.scriptEventReceive.subscribe(
  ({ id, message, sourceEntity }) => {
    const k = NAMES[id.split(":")[1]], on = message.trim().toLowerCase();
    if (!k || !/^(on|off)$/.test(on)) return;
    config[k] = on === "on";
    world.setDynamicProperty("living_animals:" + k, config[k]);
    sourceEntity?.sendMessage?.(`Living Animals: ${k} is ${on}`);
  },
  { namespaces: ["living_animals"] },
);
