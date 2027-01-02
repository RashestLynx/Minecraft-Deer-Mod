package io.github.livinganimals.test;

import net.minecraft.world.phys.Vec3;
import io.github.livinganimals.beast.BrownBear;
import io.github.livinganimals.beast.Ringtail;
import io.github.livinganimals.beast.Beasts;
import io.github.livinganimals.beast.Bola;
import io.github.livinganimals.beast.Sabertooth;
import io.github.livinganimals.beast.ScoutOwl;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Owls, ringtails and brown bears, and a ride on a sabertooth. */
public class SmallAnimalTest {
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

	private static Player person(GameTestHelper h, int x, int z) {
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		BlockPos at = h.absolutePos(new BlockPos(x, 2, z));
		p.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
		return p;
	}

	@GameTest(maxTicks = 100)
	public void anOwlIsWonOverAndKeepsWatch(GameTestHelper h) {
		ServerLevel level = h.getLevel();
		ScoutOwl owl = put(h, ScoutOwl.TYPE, 1, 1);
		Player p = person(h, 1, 1);
		for (int i = 0; i < 200 && !owl.isTame(); i++) {
			p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BEEF));
			owl.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
		}
		check(h, owl.isTame() && owl.isOwnedBy(p), "raw meat wins an owl over");
		Mob husk = put(h, EntityTypes.HUSK, 6, 6);
		husk.setNoAi(true);
		h.runAfterDelay(5, () -> {
			int seen = owl.scout(level, p);
			check(h, seen >= 1 && husk.hasEffect(MobEffects.GLOWING), "it marks an enemy: " + seen);
			h.succeed();
		});
	}

	@GameTest
	public void aTameSabertoothIsRidden(GameTestHelper h) {
		Sabertooth cat = put(h, Beasts.SABERTOOTH, 3, 3);
		cat.setNoAi(true);
		Player p = person(h, 2, 3);
		p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BEEF, 5));
		cat.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
		check(h, cat.trust() == 0, "it takes nothing while its legs are free");
		cat.addEffect(new MobEffectInstance(Bola.TANGLED, 100));
		cat.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
		check(h, cat.trust() == 1, "tangled it does");
		cat.tame(p);
		p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SADDLE));
		cat.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
		check(h, cat.isSaddled(), "it carries a saddle");
		p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		cat.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
		check(h, p.getVehicle() == cat && cat.getControllingPassenger() == p && cat.getMaxHealth() == 60, "and a rider");
		h.succeed();
	}

	@GameTest(maxTicks = 300)
	public void aRingtailSteals(GameTestHelper h) {
		Ringtail thief = put(h, Ringtail.TYPE, 1, 1);
		BlockPos at = h.absolutePos(new BlockPos(5, 2, 5));
		ItemEntity apples = new ItemEntity(h.getLevel(), at.getX() + 0.5, at.getY(), at.getZ() + 0.5, new ItemStack(Items.APPLE, 2));
		ItemEntity stones = new ItemEntity(h.getLevel(), at.getX() + 0.5, at.getY(), at.getZ() + 0.5, new ItemStack(Items.COBBLESTONE, 2));
		h.getLevel().addFreshEntity(apples);
		h.getLevel().addFreshEntity(stones);
		check(h, thief.isFood(new ItemStack(Items.EGG)) && !thief.isFood(new ItemStack(Items.WHEAT)), "it breeds with eggs, not with wheat");
		h.succeedWhen(() -> {
			check(h, apples.isRemoved(), "it eats both apples");
			check(h, stones.getItem().getCount() == 2, "and leaves the stones");
		});
	}

	@GameTest(maxTicks = 200)
	public void aBrownBearWantsRoom(GameTestHelper h) {
		BrownBear bear = put(h, BrownBear.TYPE, 2, 2);
		check(h, bear.getMaxHealth() == 40, "a brown bear is strong");
		check(h, bear.getBreedOffspring(h.getLevel(), bear) instanceof BrownBear, "its cub is a brown bear");
		bear.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(person(h, 4, 4)), 1000);
		var near = h.getLevel().getEntitiesOfClass(ItemEntity.class, bear.getBoundingBox().inflate(4));
		check(h, near.stream().anyMatch(e -> e.getItem().is(Items.LEATHER)) && near.stream().anyMatch(e -> e.getItem().is(Items.BEEF)), "it leaves leather and meat");
		h.succeed();
	}
}
