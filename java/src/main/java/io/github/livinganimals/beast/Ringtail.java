package io.github.livinganimals.beast;

import io.github.livinganimals.LivingAnimals;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

/** A small thief that runs off with food left on the ground, and from everybody who does not sneak. */
public class Ringtail extends Animal {
	private static final TagKey<Item> FOOD = TagKey.create(Registries.ITEM, LivingAnimals.id("ringtail_food"));
	private static final TagKey<Biome> SPAWNS = TagKey.create(Registries.BIOME, LivingAnimals.id("spawns_ringtail"));
	private static final ResourceKey<EntityType<?>> KEY = ResourceKey.create(Registries.ENTITY_TYPE, LivingAnimals.id("ringtail"));
	public static final EntityType<Ringtail> TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, KEY,
		EntityType.Builder.<Ringtail>of(Ringtail::new, MobCategory.CREATURE).sized(0.6F, 0.6F).clientTrackingRange(10).build(KEY));

	public Ringtail(EntityType<? extends Ringtail> type, Level level) {
		super(type, level);
	}

	static void init() {
		FabricDefaultAttributeRegistry.register(TYPE, Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 8).add(Attributes.MOVEMENT_SPEED, 0.26));
		SpawnPlacements.register(TYPE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.tag(SPAWNS), MobCategory.CREATURE, TYPE, 5, 1, 2);
		Item egg = LivingAnimals.egg(TYPE);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(e -> e.accept(egg));
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new PanicGoal(this, 1.6));
		goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 6, 1.1, 1.4, p -> !p.isShiftKeyDown() && !((Player) p).isCreative()));
		goalSelector.addGoal(3, new BreedGoal(this, 1));
		goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1));
		goalSelector.addGoal(8, new RandomLookAroundGoal(this));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (level().isClientSide() || isNoAi() || tickCount % 10 != 0) return;
		ItemEntity best = null;
		for (ItemEntity i : level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(9, 3, 9)))
			if (i.getItem().has(DataComponents.FOOD) && (best == null || distanceToSqr(i) < distanceToSqr(best))) best = i;
		if (best == null) return;
		if (distanceToSqr(best) >= 2.2) {
			getNavigation().moveTo(best, 1.25);
			return;
		}
		ItemStack left = best.getItem().copy();
		left.shrink(1);
		if (left.isEmpty()) best.discard();
		else best.setItem(left);
		heal(2);
		playSound(SoundEvents.FOX_EAT, 1, 1.2F);
	}

	@Override
	public boolean isFood(ItemStack s) {
		return s.is(FOOD);
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
		return TYPE.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.FOX_SNIFF;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource d) {
		return SoundEvents.FOX_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.FOX_DEATH;
	}
}
