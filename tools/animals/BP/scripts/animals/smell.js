/** What hyenas smell: raw meat and fish from the farthest, any other food from less far. 0 is nothing. */
export const FOOD = 1, RAW = 2;
const MEAT = new Set(["minecraft:beef", "minecraft:porkchop", "minecraft:mutton", "minecraft:chicken", "minecraft:rabbit", "minecraft:cod", "minecraft:salmon", "minecraft:tropical_fish", "minecraft:pufferfish", "deermod:venison", "living_animals:game_meat"]);
/** Food that is no good to people. */
const ODD = new Set(["minecraft:rotten_flesh", "minecraft:spider_eye", "minecraft:poisonous_potato", "minecraft:chorus_fruit", "minecraft:suspicious_stew"]);

const smellOf = (item) => (!item ? 0 : MEAT.has(item.typeId) ? RAW : ODD.has(item.typeId) || item.hasComponent("minecraft:food") ? FOOD : 0);

/** The strongest smell in a container. */
export function smellIn(c) {
  let far = 0;
  for (let i = 0; i < (c?.size ?? 0) && far < RAW; i++) {
    const item = c.getItem(i);
    if (item) far = Math.max(far, smellOf(item));
  }
  return far;
}
