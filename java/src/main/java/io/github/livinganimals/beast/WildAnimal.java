package io.github.livinganimals.beast;

import io.github.livinganimals.LivingAnimals;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;

/** The animals that graze. None hunts anybody, but all of them except the beaver can defend themselves. */
public class WildAnimal extends Animal {
	public enum Kind {
		/** Sees badly: it charges whoever runs near it, and nobody who walks. */
		WOOLLY_RHINO("woolly_rhino", 50, 9, 0.24, 0.8, 1.5, 1.7, 3, 1, 2),
		/** Slow. Stands up on its hind legs to fight. */
		GROUND_SLOTH("ground_sloth", 60, 10, 0.17, 0.9, 1, 1.3, 4, 1, 2),
		/** At home in the water. Leaves gnawed sticks behind. */
		GIANT_BEAVER("giant_beaver", 16, 3, 0.22, 0, 0, 1.3, 4, 1, 3),
		/** Lets nobody near its calf. */
		MOOSE("moose", 36, 8, 0.25, 0.4, 1, 1.5, 4, 1, 2),
		/** Comes in groups, and hurting one brings the others. */
		WILD_BOAR("wild_boar", 14, 4, 0.26, 0, 0.3, 1.4, 6, 3, 5);

		public final String id;
		private final double health, damage, speed, firm, push, rush;
		private final int weight, fewest, most;
		public final TagKey<Item> food;
		private final TagKey<Biome> lands;

		Kind(String id, double health, double damage, double speed, double firm, double push, double rush, int weight, int fewest, int most) {
			this.id = id;
			this.health = health;
			this.damage = damage;
			this.speed = speed;
			this.firm = firm;
			this.push = push;
			this.rush = rush;
			this.weight = weight;
			this.fewest = fewest;
			this.most = most;
			food = TagKey.create(Registries.ITEM, LivingAnimals.id(id + "_food"));
			lands = TagKey.create(Registries.BIOME, LivingAnimals.id("spawns_" + id));
		}
	}

	/** How near somebody may run to a rhino, and come to a moose and its calf. */
	public static final int HEARS = 14, CALF = 8;
	public static final Map<Kind, EntityType<WildAnimal>> TYPES = new EnumMap<>(Kind.class);

	static {
		type(Kind.WOOLLY_RHINO, 1.6F, 1.8F);
		type(Kind.GROUND_SLOTH, 1.7F, 2);
		type(Kind.GIANT_BEAVER, 1, 1);
		type(Kind.MOOSE, 1.3F, 2.3F);
		type(Kind.WILD_BOAR, 0.9F, 1);
	}

	private static void type(Kind kind, float wide, float tall) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, LivingAnimals.id(kind.id));
		TYPES.put(kind, Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
			EntityType.Builder.<WildAnimal>of((t, l) -> new WildAnimal(t, l, kind), MobCategory.CREATURE).sized(wide, tall).eyeHeight(tall * 0.8F).clientTrackingRange(10).build(key)));
	}

	public final Kind kind;
	/** Ticks until a beaver leaves the next stick. */
	private int gnaws;
	/** How far it has stood up. Only the picture needs it. */
	private float up, upBefore;

	private WildAnimal(EntityType<? extends WildAnimal> type, Level level, Kind kind) {
		super(type, level);
		this.kind = kind;
		gnaws = 6000 + random.nextInt(6000);
		if (kind == Kind.GIANT_BEAVER) setPathfindingMalus(PathType.WATER, 0);
		if (level instanceof ServerLevel) goals();
	}

	static void init() {
		TYPES.forEach((kind, type) -> {
			FabricDefaultAttributeRegistry.register(type, Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, kind.health).add(Attributes.ATTACK_DAMAGE, kind.damage).add(Attributes.MOVEMENT_SPEED, kind.speed)
				.add(Attributes.KNOCKBACK_RESISTANCE, kind.firm).add(Attributes.ATTACK_KNOCKBACK, kind.push).add(Attributes.FOLLOW_RANGE, 24).add(Attributes.STEP_HEIGHT, 1));
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
			BiomeModifications.addSpawn(BiomeSelectors.tag(kind.lands), MobCategory.CREATURE, type, kind.weight, kind.fewest, kind.most);
			Item egg = LivingAnimals.egg(type);
			CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(e -> e.accept(egg));
		});
	}

	/** Not in registerGoals: the game calls that before the kind is known. */
	private void goals() {
		boolean fights = kind != Kind.GIANT_BEAVER;
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new PanicGoal(this, 1.5) {
			@Override
			public boolean canUse() {
				return (!fights || isBaby()) && super.canUse();
			}
		});
		if (fights) goalSelector.addGoal(2, new MeleeAttackGoal(this, kind.rush, true));
		goalSelector.addGoal(3, new BreedGoal(this, 1));
		goalSelector.addGoal(4, new TemptGoal(this, 1.1, this::isFood, false));
		goalSelector.addGoal(5, new FollowParentGoal(this, 1.2));
		goalSelector.addGoal(6, fights ? new WaterAvoidingRandomStrollGoal(this, 0.8) : new RandomStrollGoal(this, 0.8));
		goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8));
		goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		if (!fights) return;
		targetSelector.addGoal(1, new HurtByTargetGoal(this) {
			/** A young one only calls the others. */
			@Override
			public void start() {
				super.start();
				if (!isBaby()) return;
				alertOthers();
				stop();
			}

			@Override
			protected void alertOther(Mob other, LivingEntity who) {
				if (other.getType() == getType() && !other.isBaby()) super.alertOther(other, who);
			}
		}.setAlertOthers());
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 5, true, false, (who, level) -> minds(who)));
	}

	/** Whether this one is too much for it, without having done anything. */
	public boolean minds(LivingEntity who) {
		if (isBaby()) return false;
		return switch (kind) {
			case WOOLLY_RHINO -> who.isSprinting() && distanceToSqr(who) < HEARS * HEARS;
			case MOOSE -> level().getEntitiesOfClass(WildAnimal.class, getBoundingBox().inflate(16, 6, 16), a -> a.kind == Kind.MOOSE && a.isBaby() && a.distanceToSqr(who) < CALF * CALF).size() > 0;
			default -> false;
		};
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (kind != Kind.GIANT_BEAVER || isBaby() || !(level() instanceof ServerLevel level) || --gnaws > 0) return;
		gnaws = 6000 + random.nextInt(6000);
		gnaw(level);
	}

	public void gnaw(ServerLevel level) {
		spawnAtLocation(level, new ItemStack(Items.STICK, 1 + random.nextInt(2)));
		playSound(SoundEvents.AXE_STRIP, 0.6F, 1.4F);
	}

	@Override
	public void tick() {
		super.tick();
		if (kind != Kind.GROUND_SLOTH || !level().isClientSide()) return;
		upBefore = up;
		up = Math.clamp(up + (isAggressive() && !isBaby() ? 0.12F : -0.12F), 0.0F, 1.0F);
	}

	public float up(float partial) {
		return Mth.lerp(partial, upBefore, up);
	}

	@Override
	protected float getWaterSlowDown() {
		return kind == Kind.GIANT_BEAVER ? 0.96F : super.getWaterSlowDown();
	}

	@Override
	public boolean isFood(ItemStack s) {
		return s.is(kind.food);
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
		return TYPES.get(kind).create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return switch (kind) {
			case WOOLLY_RHINO -> SoundEvents.RAVAGER_AMBIENT;
			case GROUND_SLOTH -> SoundEvents.PANDA_AMBIENT;
			case GIANT_BEAVER -> SoundEvents.FOX_SNIFF;
			case MOOSE -> SoundEvents.LLAMA_AMBIENT;
			case WILD_BOAR -> SoundEvents.HOGLIN_AMBIENT;
		};
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return switch (kind) {
			case WOOLLY_RHINO -> SoundEvents.RAVAGER_HURT;
			case GROUND_SLOTH -> SoundEvents.PANDA_HURT;
			case GIANT_BEAVER -> SoundEvents.FOX_HURT;
			case MOOSE -> SoundEvents.LLAMA_HURT;
			case WILD_BOAR -> SoundEvents.HOGLIN_HURT;
		};
	}

	@Override
	protected SoundEvent getDeathSound() {
		return switch (kind) {
			case WOOLLY_RHINO -> SoundEvents.RAVAGER_DEATH;
			case GROUND_SLOTH -> SoundEvents.PANDA_DEATH;
			case GIANT_BEAVER -> SoundEvents.FOX_DEATH;
			case MOOSE -> SoundEvents.LLAMA_DEATH;
			case WILD_BOAR -> SoundEvents.HOGLIN_DEATH;
		};
	}

	@Override
	public int getAmbientSoundInterval() {
		return 240;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * switch (kind) {
			case WOOLLY_RHINO -> 1.2F;
			case GROUND_SLOTH -> 0.55F;
			case GIANT_BEAVER -> 0.7F;
			case MOOSE -> 0.6F;
			case WILD_BOAR -> 1.4F;
		};
	}
}
