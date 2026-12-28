# Minecraft Deer Mod

Deer to hunt, venison to cook, and rare reindeer you can tame, saddle and fly. One mod, two editions: **Java** (Fabric) and **Bedrock** (add-on).

[![Watch the Deer Mod video](https://i.ytimg.com/vi/78KXSYT-q6Y/maxresdefault.jpg)](https://www.youtube.com/watch?v=78KXSYT-q6Y)

**[Watch the video on YouTube](https://www.youtube.com/watch?v=78KXSYT-q6Y)** (0:58) · [Short](https://www.youtube.com/shorts/FIrRqvJJDuo) (0:39)

![Deer, a fawn, and reindeer](screenshots/lineup.png)
![Flying a reindeer](screenshots/flying.png)

*Screenshots are from the Java version.*

## Download

| | For | Direct download |
|---|---|---|
| **Java** (1.1.0) | Minecraft Java Edition 26.4.1 with [Fabric](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api) | **[⬇ deer-mod-java-26.4.1-v1.1.0.jar](https://github.com/RashestLynx/Minecraft-Deer-Mod/raw/main/dist/deer-mod-java-26.4.1-v1.1.0.jar)** |
| **Java** (1.1.0) | Minecraft Java Edition 1.21.11, the version Living Seasons is for, with [Fabric](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api) | **[⬇ deer-mod-java-1.21.11-v1.1.0.jar](https://github.com/RashestLynx/Minecraft-Deer-Mod/raw/main/dist/deer-mod-java-1.21.11-v1.1.0.jar)** |
| **Bedrock** (1.2.0) | Bedrock 1.26.30 or newer | **[⬇ deer-mod-bedrock-v1.2.0.mcaddon](https://github.com/RashestLynx/Minecraft-Deer-Mod/raw/main/dist/deer-mod-bedrock-v1.2.0.mcaddon)** |

**With [Living Seasons](https://github.com/RashestLynx/Minecraft-Living-Season):** use both. Take Living Seasons 3.0.0 or newer; older ones have the deer built in. Deer then have their young from May to July and are scarce in winter, and reindeer turn up on its deep snow.

**With the [Stone Age Mod](https://github.com/RashestLynx/Stone-Age-Mod):** the deer and reindeer are already in it, so don't install both.

## What is new

| Java | Bedrock | |
|---|---|---|
| **1.1.0** | **1.2.0** | Works together with Living Seasons 3.0.0. Reindeer can also appear on deep snow. A second Java file, for Minecraft 1.21.11 |

## Install

**Java Edition 26.4.1 or 1.21.11**

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for your Minecraft version.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and [the Deer Mod jar](https://github.com/RashestLynx/Minecraft-Deer-Mod/raw/main/dist/deer-mod-java-26.4.1-v1.1.0.jar) in your `.minecraft/mods` folder. For 1.21.11 take [this jar](https://github.com/RashestLynx/Minecraft-Deer-Mod/raw/main/dist/deer-mod-java-1.21.11-v1.1.0.jar) and the Fabric API for 1.21.11.
3. Start the game with the Fabric profile. On a server, install both files on the server and on every player's game.

**Bedrock Edition 1.26.30 or newer** (Windows, phone, tablet; version 1.1.0 was tested on 1.26.71)

1. Download and open [the .mcaddon file](https://github.com/RashestLynx/Minecraft-Deer-Mod/raw/main/dist/deer-mod-bedrock-v1.2.0.mcaddon). Minecraft imports it.
2. Turn on **Deer Mod** under Behavior Packs in your world's settings. No experiments are needed.

Animals appear naturally as you explore. For a quick look, use the spawn eggs in the Creative inventory.

## How to play

| | Deer | Reindeer |
|---|---|---|
| **Found in** | Forests, taiga, plains | Snowy biomes, alone and rare |
| **Behavior** | Runs from players and wolves. Sneak to get close | Calm |
| **Eats** | Apple, wheat, carrot | Golden carrot, glow lichen, sweet berries |
| **Drops** | 1-3 venison, 0-2 leather | 2-3 venison, 0-2 leather, its saddle |

- **Venison:** cook it in a furnace, smoker or campfire. It is as filling as steak. An animal that dies on fire drops it already cooked.
- **Taming:** feed a reindeer its favorite food. Each try has a 1 in 3 chance.
- **Saddling:** use a saddle on a tame reindeer. Shears take it off.
- **Flying:** hold jump to take off and climb. Forward flies where you look. Look down and fly to the ground to land; on the ground it rides like a horse.
- **Snow and chimes:** a flying reindeer sheds snowflakes and chimes softly.
- **Falling off:** dismounting in mid-air gives you slow falling, and reindeer never take fall damage.

## Build from source

- `java/`: the Fabric mod. Needs JDK 25. `./gradlew build` makes the jar, `./gradlew runClient` starts the game, `./gradlew runGameTest` runs the rule tests, and `./gradlew runClientGameTest` flies a reindeer in the real game.
- `java-1.21.11/`: the same mod for Minecraft 1.21.11. Builds and tests the same way.
- `bedrock/`: the generated add-on packs. Don't edit these by hand.
- `tools/gen_assets.py`: models, textures and icons shared by both editions. Needs Python and Pillow.
- `tools/reindeer_flight.js`: the Bedrock script for taking off and landing.
- `tools/living_seasons.js`: the Bedrock script that finds animals a place on the snow and dry grass of Living Seasons. `node tools/test_living_seasons.mjs` tests it.
- `tools/gen_bedrock.py`: rebuilds `bedrock/` and the `.mcaddon`.

All models and textures are original. Not an official Minecraft product; not approved by or associated with Mojang or Microsoft.

## License

[MIT](LICENSE)
