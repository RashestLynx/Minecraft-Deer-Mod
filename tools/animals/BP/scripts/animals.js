// The wild animals: who has a fire, how big the pack is, what time it is. Data files cannot see that.
import { system, world } from "@minecraft/server";
import * as Beasts from "./animals/beasts.js";
import * as Clock from "./animals/clock.js";
import * as Config from "./animals/config.js";
import * as Giants from "./animals/giants.js";
import * as Owl from "./animals/owl.js";
import * as Taming from "./animals/taming.js";
import * as World from "./animals/world.js";

system.beforeEvents.startup.subscribe(({ blockComponentRegistry }) => Giants.register(blockComponentRegistry));

world.afterEvents.worldLoad.subscribe(() => {
  for (const part of [Config, Clock, World]) part.load();
  for (const part of [Clock, Beasts, Taming, Giants, Owl]) system.runInterval(part.tick, 1);
});

world.beforeEvents.playerInteractWithEntity.subscribe((e) => {
  if (Owl.touched(e) || Taming.touched(e)) e.cancel = true;
});
world.afterEvents.entityHurt.subscribe(Beasts.hurt);
world.afterEvents.entityDie.subscribe(({ deadEntity }) => {
  Taming.died(deadEntity);
  Giants.died(deadEntity);
});
world.afterEvents.entityHitEntity.subscribe(Beasts.bit);
world.afterEvents.itemUse.subscribe(({ source, itemStack }) => Giants.used(source, itemStack));
