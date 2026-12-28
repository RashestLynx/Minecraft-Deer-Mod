// node tools/test_living_seasons.mjs: checks our own logic for animals on Living Seasons ground against a pretend world.
import { mkdtempSync, mkdirSync, writeFileSync, copyFileSync, rmSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";
const dir = mkdtempSync(join(tmpdir(), "deer-")), mc = join(dir, "node_modules/@minecraft/server");
process.on("exit", () => rmSync(dir, { recursive: true, force: true }));
mkdirSync(mc, { recursive: true });
writeFileSync(join(dir, "package.json"), '{"type":"module"}');
writeFileSync(join(mc, "package.json"), '{"type":"module","exports":"./index.js"}');
writeFileSync(join(mc, "index.js"), "export const system = { runInterval() {} }, world = {};");
copyFileSync(fileURLToPath(new URL("./living_seasons.js", import.meta.url)), join(dir, "living_seasons.js"));
const { visit } = await import(pathToFileURL(join(dir, "living_seasons.js")));
let failed = 0;
const ok = (yes, claim, seen = "") => { if (!yes) failed++; console.log(`${yes ? "ok  " : "FAIL"} ${claim}  (${seen})`); };
function year(typeId, biome, id = "minecraft:overworld") {
  const live = [];
  const dimension = { id, getTopmostBlock: ({ x, z }) => ({ typeId, x, y: 70, z, location: { x, y: 70, z } }), getBiome: () => ({ id: biome }), spawnEntity: (type) => live.push(type), getEntities: ({ type }) => live.filter((t) => t === type) };
  for (let i = 0; i < 1000; i++) visit({ dimension, location: { x: 0, y: 70, z: 0 } });
  return live;
}
const all = (l, id, least, most) => l.length >= least && l.length <= most && l.every((t) => t === id);
let l;
ok(all((l = year("ls:snow", "minecraft:ice_plains")), "deermod:reindeer", 1, 1), "one reindeer on the snow of Living Seasons", l);
ok(all((l = year("ls:snow", "minecraft:cold_taiga_hills")), "deermod:reindeer", 1, 1), "in cold taiga too", l);
ok(all((l = year("ls:dry_grass", "minecraft:birch_forest")), "deermod:deer", 2, 6), "deer on dry grass in a forest", l);
ok(!(l = year("ls:snow", "minecraft:forest")).length, "none on snow in a forest: deer stay on grass", l);
ok(!(l = year("ls:dry_grass", "minecraft:desert")).length, "none in a desert", l);
ok(!(l = year("minecraft:grass_block", "minecraft:forest")).length, "ground of the game itself is left to the game", l);
ok(!(l = year("ls:snow", "minecraft:ice_plains", "minecraft:nether")).length, "only in the overworld", l);
console.log(failed ? `${failed} FAILED` : "all ok"); process.exit(failed ? 1 : 0);
