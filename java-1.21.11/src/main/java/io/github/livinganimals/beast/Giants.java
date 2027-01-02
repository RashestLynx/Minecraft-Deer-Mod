package io.github.livinganimals.beast;

import com.mojang.serialization.Codec;
import io.github.livinganimals.LivingAnimals;
import io.github.livinganimals.AnimalConfig;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** When the four giants come, who has fallen, and the powers their trophies give. */
public class Giants {
	/** Ticks between two looks, the chance of one coming at each, and how old a world has to be for that. */
	private static final int EVERY = 200, YOUNG = 72000;
	private static final float CHANCE = 0.012F;
	/** Each has one cycle of the moon, eight days, and then it is the next one's turn. */
	public static final int CYCLE = 8 * 24000;
	/** By itself it comes only when its time has been going for a while. */
	private static final double DEEP = 0.3;
	private static final int NEAR = 26, FAR = 44, HEARD = 100;

	/** How many cycles had passed when each of them last fell. */
	public static final AttachmentType<List<Double>> FELL = AttachmentRegistry.create(LivingAnimals.id("giants_fell"), b -> b.persistent(Codec.DOUBLE.listOf()));
	/** Whose power somebody has switched on. */
	public static final AttachmentType<Giant.Kind> POWER = AttachmentRegistry.create(LivingAnimals.id("power"),
		b -> b.persistent(net.minecraft.util.StringRepresentable.fromEnum(Giant.Kind::values)).copyOnDeath());

	public static final Map<Giant.Kind, Block> TROPHIES = new EnumMap<>(Giant.Kind.class);
	public static final Item HORN = Items.registerItem(ResourceKey.create(Registries.ITEM, LivingAnimals.id("hunting_horn")), Horn::new, new Item.Properties().stacksTo(1));

	private static class Horn extends Item {
		Horn(Properties props) {
			super(props);
		}

		@Override
		public InteractionResult use(Level level, Player who, InteractionHand hand) {
			if (level instanceof ServerLevel server) {
				level.playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 24, 0.8F);
				who.displayClientMessage(call(server, who), false);
			}
			who.getCooldowns().addCooldown(who.getItemInHand(hand), 200);
			return InteractionResult.SUCCESS;
		}
	}

	public static void init() {
		for (Giant.Kind k : Giant.Kind.values()) {
			Block b = Blocks.register(ResourceKey.create(Registries.BLOCK, LivingAnimals.id(k.getSerializedName() + "_trophy")), p -> new TrophyBlock(p, k),
				BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.8F).sound(SoundType.WOOD).noOcclusion());
			Items.registerBlock(b);
			TROPHIES.put(k, b);
		}
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(e -> TROPHIES.values().forEach(e::accept));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(e -> e.accept(HORN));
	}

	/** How many cycles of the moon this world has seen. */
	private static double total(ServerLevel level) {
		return level.getServer().overworld().getGameTime() / (double) CYCLE;
	}

	/** Whose time it is. */
	public static Giant.Kind now(ServerLevel level) {
		return Giant.Kind.values()[(int) (total(level) % 4)];
	}

	private static double into(ServerLevel level) {
		return total(level) % 1;
	}

	/** One fell since its time began. */
	public static boolean fallen(ServerLevel level, Giant.Kind kind) {
		List<Double> fell = level.getServer().overworld().getAttachedOrElse(FELL, List.of());
		return kind.ordinal() < fell.size() && total(level) - fell.get(kind.ordinal()) <= into(level);
	}

	/** It is its time, and none has fallen in it yet. */
	public static boolean may(ServerLevel level, Giant.Kind kind) {
		return now(level) == kind && !fallen(level, kind);
	}

	static void fell(ServerLevel level, Giant g) {
		if (now(level) != g.kind) return;
		List<Double> fell = new ArrayList<>(level.getServer().overworld().getAttachedOrElse(FELL, List.of()));
		while (fell.size() < 4) fell.add(-100.0);
		fell.set(g.kind.ordinal(), total(level));
		level.getServer().overworld().setAttached(FELL, List.copyOf(fell));
		tell(level, g, Component.translatable("living_animals.giant.slain", g.getDisplayName()));
	}

	private static void tell(ServerLevel level, Giant g, Component what) {
		for (ServerPlayer p : level.players()) if (p.distanceToSqr(g) < HEARD * HEARD) p.displayClientMessage(what, false);
	}

	private static boolean out(ServerLevel level) {
		for (var e : level.getAllEntities()) if (e instanceof Giant g && g.wild() && g.isAlive()) return true;
		return false;
	}

	/** Blows the horn: what comes of it. */
	public static Component call(ServerLevel level, Player who) {
		Giant.Kind kind = now(level);
		if (!AnimalConfig.INSTANCE.giants) return Component.translatable("living_animals.giant.off");
		if (level.getDifficulty() == Difficulty.PEACEFUL) return Component.translatable("living_animals.giant.peaceful");
		if (level.dimension() != Level.OVERWORLD || !level.canSeeSky(BlockPos.containing(who.getEyePosition()))) return Component.translatable("living_animals.giant.surface");
		if (fallen(level, kind)) return Component.translatable("living_animals.giant.gone", type(kind).getDescription());
		if (out(level)) return Component.translatable("living_animals.giant.here");
		return come(level, who, 600) ? Component.translatable("living_animals.giant.comes." + kind.getSerializedName()) : Component.translatable("living_animals.giant.nowhere");
	}

	/** Brings the giant whose time it is, out of sight of this one. */
	private static boolean come(ServerLevel level, Player who, int tries) {
		var kind = type(now(level));
		BlockPos at = Beasts.spot(level, who, level.getRandom(), NEAR, FAR, kind, tries);
		if (at == null) return false;
		List<Beast> came = Beasts.bring(level, kind, at, 1);
		if (came.isEmpty()) return false;
		Giant g = (Giant) came.getFirst();
		level.playSound(null, g.getX(), g.getY(), g.getZ(), g.voice(), SoundSource.HOSTILE, 5, 0.6F);
		return true;
	}

	public static net.minecraft.world.entity.EntityType<Giant> type(Giant.Kind kind) {
		return Beasts.GIANTS.get(kind);
	}

	public static void tick(ServerLevel level) {
		if (level.getGameTime() % EVERY != 100 || level.getGameTime() < YOUNG || !AnimalConfig.INSTANCE.giants || level.getDifficulty() == Difficulty.PEACEFUL || into(level) < DEEP) return;
		if (!level.getGameRules().get(GameRules.SPAWN_MOBS) || !level.getGameRules().get(GameRules.SPAWN_MONSTERS) || fallen(level, now(level))) return;
		for (ServerPlayer p : level.players()) {
			if (p.isSpectator() || p.isCreative() || level.getRandom().nextFloat() >= CHANCE || !level.canSeeSky(BlockPos.containing(p.getEyePosition()))) continue;
			var biome = level.getBiome(p.blockPosition());
			if (biome.is(BiomeTags.IS_OCEAN) || out(level)) continue;
			Giant.Kind kind = now(level);
			if (!come(level, p, 12)) continue;
			Component what = Component.translatable("living_animals.giant.comes." + kind.getSerializedName());
			for (ServerPlayer o : level.players()) if (o.distanceToSqr(p) < HEARD * HEARD) o.displayClientMessage(what, false);
			return;
		}
	}

	/** At a trophy: switches its power on, or off if it was on. Only one at a time. */
	public static void touch(ServerPlayer p, Giant.Kind kind) {
		Giant.Kind was = p.getAttached(POWER);
		if (was != null) p.removeEffect(effect(was));
		if (was == kind) p.removeAttached(POWER);
		else p.setAttached(POWER, kind);
		keep(p);
		p.displayClientMessage(Component.translatable("living_animals.giant.power." + (was == kind ? "off" : kind.getSerializedName())), true);
	}

	public static Holder<MobEffect> effect(Giant.Kind kind) {
		return switch (kind) {
			case STORM_WOLF -> MobEffects.SPEED;
			case EMBER_SABERTOOTH -> MobEffects.FIRE_RESISTANCE;
			case ELDER_BEAR -> MobEffects.STRENGTH;
			case FROST_MAMMOTH -> MobEffects.RESISTANCE;
		};
	}

	/** Keeps the power going. */
	public static void keep(ServerPlayer p) {
		Giant.Kind kind = p.getAttached(POWER);
		if (kind == null || !p.isAlive()) return;
		MobEffectInstance has = p.getEffect(effect(kind));
		// More than ten seconds, or the game would make the screen or the picture blink.
		if (has == null || has.getAmplifier() == 0 && has.getDuration() != -1 && has.getDuration() < 300) p.addEffect(new MobEffectInstance(effect(kind), 600, 0, true, false, true));
	}
}
