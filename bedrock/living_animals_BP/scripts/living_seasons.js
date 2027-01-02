// Living Seasons covers the ground with snow and dry grass of its own, and spawn rules cannot name blocks of a pack
// that may not be there. So where that ground lies, this finds deer and reindeer a place now and then.
import { system, world } from "@minecraft/server";

const EVERY = 400; // ticks between tries, one place for each player
const NEAR = 24, FAR = 44; // blocks from the player: out of sight of a spawn, inside the loaded land
export const KINDS = [
  { id: "deermod:reindeer", ground: /^ls:(snow|frozen_ground|dry_grass)$/, biome: /^minecraft:(ice_plains|ice_mountains|cold_taiga|grove|snowy_slopes)/, chance: 0.1, herd: [1, 1], most: 1, within: 96 },
  { id: "deermod:deer", ground: /^ls:dry_grass$/, biome: /^minecraft:(?!cold_|ice_|legacy_frozen|frozen)(\w*forest\w*|\w*taiga\w*|plains|sunflower_plains)$/, chance: 0.3, herd: [2, 3], most: 4, within: 64 },
];

/** Tries one place near this player. How many animals came. */
export function visit(player, random = Math.random) {
  const { dimension, location } = player;
  if (dimension.id !== "minecraft:overworld") return 0;
  const way = random() * Math.PI * 2, far = NEAR + random() * (FAR - NEAR);
  try {
    const ground = dimension.getTopmostBlock({ x: Math.floor(location.x + Math.cos(way) * far), z: Math.floor(location.z + Math.sin(way) * far) });
    if (!ground?.typeId.startsWith("ls:")) return 0;
    const biome = dimension.getBiome(ground.location).id;
    const kind = KINDS.find((k) => k.ground.test(ground.typeId) && k.biome.test(biome));
    if (!kind || random() >= kind.chance) return 0;
    if (dimension.getEntities({ type: kind.id, location: ground.location, maxDistance: kind.within }).length >= kind.most) return 0;
    const [least, most] = kind.herd, n = least + Math.floor(random() * (most - least + 1));
    for (let i = 0; i < n; i++) dimension.spawnEntity(kind.id, { x: ground.x + 0.5, y: ground.y + 1, z: ground.z + 0.5 });
    return n;
  } catch {
    return 0; // not loaded
  }
}

system.runInterval(() => {
  const time = world.getTimeOfDay();
  if (time < 12000 && world.gameRules.doMobSpawning) for (const player of world.getAllPlayers()) visit(player);
}, EVERY);
