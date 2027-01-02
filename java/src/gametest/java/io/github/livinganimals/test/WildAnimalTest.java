package io.github.livinganimals.test;

import io.github.livinganimals.beast.Beasts;
import io.github.livinganimals.beast.TerrorBird;
import io.github.livinganimals.beast.WildAnimal;
import io.github.livinganimals.beast.WildAnimal.Kind;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;

/** Rhinos, sloths, beavers, moose, boars and terror birds. */
public class WildAnimalTest {
	private static void check(GameTestHelper h, boolean ok, String claim) {
		if (!ok) h.fail(Component.literal("not true: " + claim));
	}

	private static <T extends Mob> T put(GameTestHelper h, EntityType<T> type, int x, int z) {
		for (int i = 0; i < 8; i++) for (int k = 0; k < 8; k++) h.setBlock(i, 1, k, Blocks.STONE);
		T m = type.create(h.getLevel(), EntitySpawnReason.COMMAND);
		BlockPos at = h.absolutePos(new BlockPos(x, 2, z));
		m.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
		m.setPersistenceRequired();
		h.getLevel().addFreshEntity(m);
		return m;
	}

	private static WildAnimal put(GameTestHelper h, Kind kind, int x, int z) {
		return put(h, WildAnimal.TYPES.get(kind), x, z);
	}

	private static Player person(GameTestHelper h, int x, int z) {
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		BlockPos at = h.absolutePos(new BlockPos(x, 2, z));
		p.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
		return p;
	}

	@GameTest
	public void aRhinoChargesWhoRuns(GameTestHelper h) {
		WildAnimal rhino = put(h, Kind.WOOLLY_RHINO, 1, 1);
		rhino.setNoAi(true);
		Player p = person(h, 6, 6);
		check(h, !rhino.minds(p), "walking past a rhino is safe");
		p.setSprinting(true);
		check(h, rhino.minds(p), "running past it is not");
		p.setPos(rhino.getX() + 20, rhino.getY(), rhino.getZ());
		check(h, !rhino.minds(p), "far away it does not notice");
		h.succeed();
	}

	@GameTest
	public void aMooseGuardsItsCalf(GameTestHelper h) {
		WildAnimal moose = put(h, Kind.MOOSE, 1, 1);
		moose.setNoAi(true);
		Player p = person(h, 5, 5);
		check(h, !moose.minds(p), "a moose alone minds nobody");
		WildAnimal calf = put(h, Kind.MOOSE, 3, 3);
		calf.setNoAi(true);
		calf.setBaby(true);
		check(h, moose.minds(p), "with a calf it does");
		check(h, !calf.minds(p), "the calf itself does not");
		h.succeed();
	}

	@GameTest(maxTicks = 200)
	public void boarsHelpEachOther(GameTestHelper h) {
		WildAnimal a = put(h, Kind.WILD_BOAR, 1, 1), b = put(h, Kind.WILD_BOAR, 3, 1), beaver = put(h, Kind.GIANT_BEAVER, 1, 6);
		LivingEntity golem = h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, new BlockPos(5, 2, 5));
		float before = golem.getHealth();
		h.runAfterDelay(5, () -> a.hurtServer(h.getLevel(), h.getLevel().damageSources().mobAttack(golem), 1));
		h.succeedWhen(() -> {
			check(h, b.getTarget() == golem, "hurting one boar brings the other");
			check(h, golem.getHealth() < before, "and they hit");
			check(h, beaver.getTarget() == null, "the beaver keeps out of it");
		});
	}

	@GameTest(maxTicks = 200)
	public void aSlothFightsBack(GameTestHelper h) {
		WildAnimal sloth = put(h, Kind.GROUND_SLOTH, 2, 2);
		LivingEntity golem = h.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, new BlockPos(5, 2, 5));
		float before = golem.getHealth();
		h.runAfterDelay(5, () -> {
			check(h, !sloth.isAggressive(), "it is peaceful");
			sloth.hurtServer(h.getLevel(), h.getLevel().damageSources().mobAttack(golem), 1);
		});
		h.succeedWhen(() -> check(h, sloth.isAggressive() && golem.getHealth() <= before - 5, "it stands up and hits hard"));
	}

	@GameTest
	public void aBeaverLeavesSticks(GameTestHelper h) {
		WildAnimal beaver = put(h, Kind.GIANT_BEAVER, 3, 3);
		beaver.gnaw(h.getLevel());
		check(h, h.getLevel().getEntitiesOfClass(ItemEntity.class, beaver.getBoundingBox().inflate(3)).stream().anyMatch(e -> e.getItem().is(Items.STICK)), "a beaver leaves a stick");
		h.succeed();
	}

	@GameTest
	public void eachHasYoungAndFood(GameTestHelper h) {
		Item[] food = {Items.WHEAT, Items.MELON_SLICE, Items.APPLE, Items.SWEET_BERRIES, Items.CARROT};
		for (Kind k : Kind.values()) {
			WildAnimal a = put(h, k, 3, 3);
			check(h, a.isFood(new ItemStack(food[k.ordinal()])) && !a.isFood(new ItemStack(Items.BEEF)), k.id + " eats plants");
			check(h, a.getBreedOffspring(h.getLevel(), a) instanceof WildAnimal young && young.kind == k, "the young of a " + k.id + " is one too");
			a.discard();
		}
		h.succeed();
	}

	@GameTest
	public void theyLeaveMeat(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		for (EntityType<? extends Mob> t : new EntityType[]{WildAnimal.TYPES.get(Kind.WOOLLY_RHINO), WildAnimal.TYPES.get(Kind.GROUND_SLOTH), WildAnimal.TYPES.get(Kind.GIANT_BEAVER), WildAnimal.TYPES.get(Kind.MOOSE), WildAnimal.TYPES.get(Kind.WILD_BOAR), Beasts.TERROR_BIRD}) {
			Mob m = put(h, t, 3, 3);
			m.hurtServer(l, l.damageSources().playerAttack(person(h, 1, 1)), 1000);
			var left = l.getEntitiesOfClass(ItemEntity.class, m.getBoundingBox().inflate(3));
			check(h, left.stream().anyMatch(e -> e.getItem().is(t == WildAnimal.TYPES.get(Kind.WILD_BOAR) ? Items.PORKCHOP : Beasts.GAME_MEAT)), t + " leaves meat");
			left.forEach(ItemEntity::discard);
		}
		h.succeed();
	}

	@GameTest
	public void aTerrorBirdSeesFar(GameTestHelper h) {
		TerrorBird bird = put(h, Beasts.TERROR_BIRD, 1, 1);
		bird.setNoAi(true);
		Player p = person(h, 1, 1);
		// The same whatever the hour of the test world is.
		int near = Beasts.night(h.getLevel()) ? TerrorBird.NEAR_AT_NIGHT : TerrorBird.NEAR;
		p.setPos(bird.getX() + near - 1, bird.getY(), bird.getZ());
		check(h, bird.dares(p, h.getLevel()), "it goes for somebody near");
		p.setPos(bird.getX() + near + 2, bird.getY(), bird.getZ());
		check(h, !bird.dares(p, h.getLevel()), "but not for somebody far away");
		h.succeed();
	}

	private static boolean lives(GameTestHelper h, Kind kind, ResourceKey<Biome> biome) {
		var b = h.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(biome).value();
		return b.getAttributes().applyModifier(EnvironmentAttributes.NATURAL_MOB_SPAWNS, MobSpawnSettings.EMPTY).getMobsToSpawn(MobCategory.CREATURE).unwrap().stream().anyMatch(w -> w.value().type() == WildAnimal.TYPES.get(kind));
	}

	@GameTest
	public void eachHasItsLands(GameTestHelper h) {
		check(h, lives(h, Kind.WOOLLY_RHINO, Biomes.SNOWY_PLAINS) && !lives(h, Kind.WOOLLY_RHINO, Biomes.DESERT), "rhinos in the snow");
		check(h, lives(h, Kind.GROUND_SLOTH, Biomes.SAVANNA) && !lives(h, Kind.GROUND_SLOTH, Biomes.TAIGA), "sloths on the savanna");
		check(h, lives(h, Kind.GIANT_BEAVER, Biomes.RIVER) && !lives(h, Kind.GIANT_BEAVER, Biomes.DESERT), "beavers at the river");
		check(h, lives(h, Kind.MOOSE, Biomes.TAIGA) && !lives(h, Kind.MOOSE, Biomes.SAVANNA), "moose in the taiga");
		check(h, lives(h, Kind.WILD_BOAR, Biomes.FOREST) && !lives(h, Kind.WILD_BOAR, Biomes.SNOWY_PLAINS), "boars in the forest");
		h.succeed();
	}
}
