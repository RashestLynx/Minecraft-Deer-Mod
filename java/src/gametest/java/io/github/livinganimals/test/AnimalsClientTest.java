package io.github.livinganimals.test;

import net.minecraft.world.phys.Vec3;
import io.github.livinganimals.LivingAnimals;
import io.github.livinganimals.beast.Beasts;
import io.github.livinganimals.beast.Bola;
import io.github.livinganimals.beast.BrownBear;
import io.github.livinganimals.beast.Companion;
import io.github.livinganimals.beast.DireWolf;
import io.github.livinganimals.beast.Giant;
import io.github.livinganimals.beast.Giants;
import io.github.livinganimals.beast.Mammoth;
import io.github.livinganimals.beast.Ringtail;
import io.github.livinganimals.beast.ScoutOwl;
import io.github.livinganimals.beast.WildAnimal;
import io.github.livinganimals.beast.WildAnimal.Kind;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

/** Pictures of every animal in the real game, a ride on a mammoth, and the trophy and the horn with real clicks. */
public class AnimalsClientTest implements FabricClientGameTest {
	private static final int Y = -60;

	private static void check(boolean ok, String message) {
		if (!ok) throw new AssertionError(message);
	}

	private static <T extends Mob> T put(ServerLevel l, EntityType<T> type, double x, double z, float turn) {
		T m = type.create(l, EntitySpawnReason.COMMAND);
		m.setNoAi(true);
		m.snapTo(x, Y, z, turn, 0);
		m.setYBodyRot(turn);
		m.setYHeadRot(turn);
		m.setPersistenceRequired();
		l.addFreshEntity(m);
		return m;
	}

	private static ServerPlayer player(ServerLevel l) {
		return l.players().getFirst();
	}

	private static void clear(ServerLevel l) {
		for (Entity e : l.getEntities((Entity) null, player(l).getBoundingBox().inflate(80), e -> !(e instanceof ServerPlayer))) e.discard();
	}

	private static void look(ServerLevel l, double x, double z, float down) {
		player(l).teleportTo(l, x, Y, z, Set.of(), 0, down, true);
	}

	private static void picture(ClientGameTestContext context, String name) {
		context.runOnClient(mc -> { if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); });
		context.waitTicks(30);
		context.takeScreenshot(name);
		context.runOnClient(mc -> { if (mc.gui.hud.isHidden()) mc.gui.hud.toggle(); });
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext w = context.worldBuilder().create()) {
			TestServerContext server = w.getServer();
			server.runCommand("time set 6000");
			server.runCommand("gamemode creative @a");
			context.getInput().resizeWindow(1280, 720);
			context.runOnClient(mc -> {
				mc.options.setCameraType(CameraType.FIRST_PERSON);
				for (String skin : List.of("deer/deer", "deer/fawn", "reindeer/reindeer", "reindeer/calf")) check(mc.getResourceManager().getResource(LivingAnimals.id("textures/entity/" + skin + ".png")).isPresent(), "no skin " + skin);
				for (var i : BuiltInRegistries.ITEM) {
					var id = BuiltInRegistries.ITEM.getKey(i);
					if (id.getNamespace().equals(LivingAnimals.ID)) check(Language.getInstance().has(i.getDescriptionId()), "no name for " + id);
				}
				for (var t : BuiltInRegistries.ENTITY_TYPE)
					if (BuiltInRegistries.ENTITY_TYPE.getKey(t).getNamespace().equals(LivingAnimals.ID)) check(Language.getInstance().has(t.getDescriptionId()), "no name for " + t);
			});

			server.runOnServer(s -> {
				ServerLevel l = s.overworld();
				look(l, 0.5, -3.5, 10);
				List<EntityType<? extends Mob>> front = List.of(Beasts.DIRE_WOLF, Beasts.SABERTOOTH, Beasts.HYENA, Beasts.NIGHT_STALKER);
				for (int i = 0; i < front.size(); i++) put(l, front.get(i), 5.3 - i * 3, 2.2, 205);
				put(l, Beasts.CAVE_BEAR, 10.8, 6.5, 215);
				put(l, BrownBear.TYPE, 6.3, 6.5, 215);
				put(l, Beasts.MAMMOTH, 0.9, 8, 215);
				put(l, Beasts.MAMMOTH, -4.4, 6.5, 215).young();
				put(l, Ringtail.TYPE, 1.9, -0.6, 235);
				put(l, ScoutOwl.TYPE, -0.6, -0.6, 190);
			});
			context.waitTicks(40);
			picture(context, "animals");
			server.runCommand("time set 18000");
			picture(context, "night");
			server.runCommand("time set 6000");

			server.runOnServer(s -> {
				ServerLevel l = s.overworld();
				clear(l);
				look(l, 0.5, -4.5, 9);
				put(l, WildAnimal.TYPES.get(Kind.WILD_BOAR), 3.2, 0.8, 215);
				put(l, WildAnimal.TYPES.get(Kind.WILD_BOAR), 2, 2, 215).setBaby(true);
				put(l, WildAnimal.TYPES.get(Kind.GIANT_BEAVER), 0.6, 0.2, 235);
				put(l, Beasts.TERROR_BIRD, -2.2, 1.4, 160);
				put(l, WildAnimal.TYPES.get(Kind.WOOLLY_RHINO), 8.8, 5.5, 225);
				put(l, WildAnimal.TYPES.get(Kind.MOOSE), 4.6, 8, 215);
				put(l, WildAnimal.TYPES.get(Kind.MOOSE), 1.6, 6.5, 215).setBaby(true);
				put(l, WildAnimal.TYPES.get(Kind.GROUND_SLOTH), -1.5, 7.5, 200);
				put(l, WildAnimal.TYPES.get(Kind.GROUND_SLOTH), -8.8, 6.5, 150).setAggressive(true);
			});
			context.waitTicks(40);
			picture(context, "new-animals");

			server.runOnServer(s -> {
				ServerLevel l = s.overworld();
				clear(l);
				look(l, 0.5, -3.5, 8);
				float turn = 90;
				int i = 0;
				for (Kind k : Kind.values()) put(l, WildAnimal.TYPES.get(k), 8 - i++ * 3.6, 4, turn);
				put(l, Beasts.TERROR_BIRD, -9.5, 4, turn);
				var pockets = player(l).getInventory();
				i = 0;
				for (Kind k : Kind.values()) pockets.setItem(i++, item(k.id + "_spawn_egg"));
				pockets.setItem(i, item("terror_bird_spawn_egg"));
			});
			context.waitTicks(40);
			context.takeScreenshot("new-animals-side");
			server.runOnServer(s -> player(s.overworld()).getInventory().clearContent());

			server.runOnServer(s -> {
				ServerLevel l = s.overworld();
				clear(l);
				look(l, 0.5, -4, 8);
				ServerPlayer p = player(l);
				put(l, Beasts.DIRE_WOLF, 4.4, 2, 200).tame(p);
				DireWolf pup = put(l, Beasts.DIRE_WOLF, 2, 1, 200);
				pup.young();
				pup.tame(p);
				put(l, Beasts.DIRE_WOLF, -0.4, 1.2, 200).addEffect(new MobEffectInstance(Bola.TANGLED, 4000));
				Companion cat = put(l, Beasts.SABERTOOTH, 1.6, 4.4, 200);
				cat.tame(p);
				cat.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
				Mammoth m = put(l, Beasts.MAMMOTH, -3.6, 5, 225);
				m.tame(p);
				m.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
				p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CHEST));
				m.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
				check(m.packed(), "the mammoth took no chest");
				p.getInventory().clearContent();
			});
			context.waitTicks(20);
			picture(context, "taming");

			server.runOnServer(s -> {
				ServerLevel l = s.overworld();
				clear(l);
				look(l, 0.5, -3, 6);
				String[] sets = {"wolf_fur", "bear_fur", "mammoth_wool"};
				for (int i = 0; i < 3; i++) {
					ArmorStand stand = new ArmorStand(l, 2.5 - i * 2, Y, 1.5);
					stand.setYRot(180);
					stand.setYBodyRot(180);
					stand.setYHeadRot(180);
					stand.setItemSlot(EquipmentSlot.HEAD, item(sets[i] + "_helmet"));
					stand.setItemSlot(EquipmentSlot.CHEST, item(sets[i] + "_chestplate"));
					stand.setItemSlot(EquipmentSlot.LEGS, item(sets[i] + "_leggings"));
					stand.setItemSlot(EquipmentSlot.FEET, item(sets[i] + "_boots"));
					l.addFreshEntity(stand);
				}
				var pockets = player(l).getInventory();
				var show = List.of(Beasts.FANG_DAGGER, Beasts.TUSK_CLUB, Bola.ITEM, Giants.HORN, Beasts.WOLF_PELT, Beasts.BEAR_PELT, Beasts.MAMMOTH_WOOL, Beasts.GAME_MEAT, Beasts.COOKED_GAME_MEAT);
				for (int i = 0; i < 9; i++) pockets.setItem(i, new ItemStack(show.get(i)));
			});
			context.waitTicks(30);
			context.takeScreenshot("fur-clothes");

			server.runOnServer(s -> {
				ServerLevel l = s.overworld();
				clear(l);
				player(l).getInventory().clearContent();
				look(l, 0.5, -6, 0);
				int i = 0;
				for (Giant.Kind k : Giant.Kind.values()) put(l, Giants.type(k), 9 - i++ * 6, 8, 205);
				put(l, EntityTypes.PIG, 0.5, 3, 90);
			});
			context.waitTicks(20);
			picture(context, "giants");

			server.runOnServer(s -> {
				ServerLevel l = s.overworld();
				clear(l);
				for (int x = -5; x <= 5; x++) for (int y = 0; y < 5; y++) l.setBlockAndUpdate(new BlockPos(x, Y + y, 6), Blocks.OAK_PLANKS.defaultBlockState());
				int i = 0;
				for (Giant.Kind k : Giant.Kind.values()) l.setBlockAndUpdate(new BlockPos(3 - 2 * i++, Y + 1, 5), Giants.TROPHIES.get(k).defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
				player(l).getInventory().setItem(8, new ItemStack(Giants.HORN));
				look(l, -0.5, 2.5, 0);
			});
			server.runCommand("gamemode survival @a");
			context.waitTicks(40);
			context.getInput().pressKey(o -> o.keyUse);
			context.waitTicks(20);
			context.takeScreenshot("trophies");
			server.runOnServer(s -> check(player(s.overworld()).getAttached(Giants.POWER) == Giant.Kind.ELDER_BEAR, "the click on the bear gave no power: " + player(s.overworld()).getAttached(Giants.POWER)));

			// A horn under the open sky brings the giant whose time it is.
			server.runOnServer(s -> {
				ServerLevel l = s.overworld();
				look(l, 0.5, -30, 0);
				player(l).getInventory().setSelectedSlot(8);
			});
			server.runCommand("gamemode creative @a");
			context.getInput().pressKey(o -> o.keyHotbarSlots[8]);
			context.waitTicks(40);
			context.getInput().pressKey(o -> o.keyUse);
			context.waitTicks(10);
			server.runOnServer(s -> {
				Giant came = null;
				for (Entity e : s.overworld().getAllEntities()) if (e instanceof Giant g) came = g;
				check(came != null && came.wild(), "nobody answers the horn");
				clear(s.overworld());
				came.discard();
			});

			server.runCommand("gamemode survival @a");
			server.runOnServer(s -> {
				ServerLevel l = s.overworld();
				ServerPlayer p = player(l);
				look(l, 0.5, -30, 0);
				Mammoth m = put(l, Beasts.MAMMOTH, 0.5, -28, 0);
				m.setNoAi(false);
				m.tame(p);
				m.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
				for (int i = 0; i <= Mammoth.THROWS; i++) {
					p.startRiding(m, true, true);
					m.buck(p, l);
				}
				check(p.getVehicle() == m && m.broken(), "the mammoth still throws its rider");
				p.setHealth(20);
			});
			context.waitTicks(20);
			context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
			double from = context.computeOnClient(mc -> mc.player.getZ());
			context.getInput().holdKeyFor(o -> o.keyUp, 60);
			picture(context, "mammoth-ride");
			double to = context.computeOnClient(mc -> mc.player.getZ());
			check(to - from > 4, "the mammoth does not go where it is steered: " + (to - from));
			context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
		}
	}

	private static ItemStack item(String name) {
		return new ItemStack(BuiltInRegistries.ITEM.getValue(LivingAnimals.id(name)));
	}
}
