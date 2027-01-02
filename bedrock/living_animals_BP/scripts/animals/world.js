import { BlockTypes, BlockVolume, EquipmentSlot, world } from "@minecraft/server";

/** What the animals want to know about the land around them. */
export let dim;
let lightTypes = [];

export const rnd = (n) => Math.floor(Math.random() * n);
const PLANTS = new Set(("allium azure_bluet beetroot blue_orchid brown_mushroom bush carrots closed_eyeblossom cornflower dandelion deadbush fern firefly_bush " +
  "golden_dandelion large_fern leaf_litter lilac lily_of_the_valley melon_stem open_eyeblossom orange_tulip oxeye_daisy peony pink_petals pink_tulip pitcher_crop poppy " +
  "potatoes pumpkin_stem red_mushroom red_tulip rose_bush short_dry_grass short_grass sunflower sweet_berry_bush tall_dry_grass tall_grass torchflower " +
  "torchflower_crop wheat white_tulip wildflowers").split(" ").map((n) => "minecraft:" + n));
export const isPlant = (t) => PLANTS.has(t);
export const isSnow = (t) => t === "minecraft:snow_layer" || t === "ls:snow";
export const players = () => world.getAllPlayers().filter((p) => p.isValid && p.dimension.id === "minecraft:overworld");

export function load() {
  dim = world.getDimension("overworld");
  lightTypes = BlockTypes.getAll().map((b) => b.id).filter((id) => LIGHT.test(id));
}

export function puff(id, x, y, z) {
  try {
    dim.spawnParticle(id, { x, y, z });
  } catch (e) {
    /* not loaded */
  }
}

/** Any roof will do, glass and leaves included. */
export function roofOver(at) {
  try {
    return !!dim.getBlockAbove(at, { includeLiquidBlocks: true, includePassableBlocks: true, excludeTypes: ["minecraft:snow_layer"] });
  } catch (e) {
    return true;
  }
}
export function underRoof(p) {
  const { x, y, z } = p.getHeadLocation();
  return roofOver({ x: Math.floor(x), y: Math.floor(y), z: Math.floor(z) });
}

const LIGHT = /^minecraft:(torch|lantern|copper_torch|.*copper_lantern|campfire|glowstone|sea_lantern|shroomlight|lit_pumpkin|lit_redstone_lamp|lava|flowing_lava|fire|beacon|.*froglight|lit_.*furnace|end_rod|soul_torch|soul_lantern|soul_campfire)$/;
export function lights(x0, y0, z0, x1, y1, z1) {
  try {
    return dim.containsBlock(new BlockVolume({ x: x0, y: y0, z: z0 }, { x: x1, y: y1, z: z1 }), { includeTypes: lightTypes }, true);
  } catch (e) {
    return false;
  }
}

const CAMPFIRES = ["minecraft:campfire", "minecraft:soul_campfire"];
/** Whether a campfire burns here. */
export function hearth(x0, y0, z0, x1, y1, z1) {
  try {
    const area = new BlockVolume({ x: x0, y: y0, z: z0 }, { x: x1, y: y1, z: z1 });
    for (const p of dim.getBlocks(area, { includeTypes: CAMPFIRES }, true).getBlockLocationIterator()) if (!dim.getBlock(p).permutation.getState("extinguished")) return true;
  } catch (e) {
    /* the edge of the loaded world */
  }
  return false;
}

const TORCH = /^minecraft:(torch|soul_torch|copper_torch)$/;
export function holdsTorch(p) {
  const worn = p.getComponent("minecraft:equippable");
  return !!worn && [EquipmentSlot.Mainhand, EquipmentSlot.Offhand].some((s) => TORCH.test(worn.getEquipment(s)?.typeId ?? ""));
}
