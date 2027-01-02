package io.github.livinganimals.beast;

import io.github.livinganimals.LivingAnimals;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

/** Lives in the woods, and goes for whoever walks right up to it without sneaking. */
public class BrownBear extends PolarBear {
	private static final TagKey<Biome> SPAWNS = TagKey.create(Registries.BIOME, LivingAnimals.id("spawns_brown_bear"));
	private static final ResourceKey<EntityType<?>> KEY = ResourceKey.create(Registries.ENTITY_TYPE, LivingAnimals.id("brown_bear"));
	public static final EntityType<BrownBear> TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, KEY,
		EntityType.Builder.<BrownBear>of(BrownBear::new, MobCategory.CREATURE).sized(1.4F, 1.4F).clientTrackingRange(10).build(KEY));

	public BrownBear(EntityType<? extends BrownBear> type, Level level) {
		super(type, level);
	}

	static void init() {
		FabricDefaultAttributeRegistry.register(TYPE, PolarBear.createAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.ATTACK_DAMAGE, 6));
		SpawnPlacements.register(TYPE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
			(type, level, why, pos, random) -> level.getBlockState(pos.below()).isValidSpawn(level, pos.below(), type) && level.getRawBrightness(pos, 0) > 7);
		BiomeModifications.addSpawn(BiomeSelectors.tag(SPAWNS), MobCategory.CREATURE, TYPE, 3, 1, 2);
		Item egg = LivingAnimals.egg(TYPE);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(e -> e.accept(egg));
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 20, true, false, (p, level) -> !isBaby() && p.distanceToSqr(this) < 49 && !p.isShiftKeyDown()));
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
		return TYPE.create(level, EntitySpawnReason.BREEDING);
	}
}
