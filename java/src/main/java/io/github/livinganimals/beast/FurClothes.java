package io.github.livinganimals.beast;

import io.github.livinganimals.LivingAnimals;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

/** Clothes made of what an animal wore. The harder it is to bring down, the better. Powder snow freezes nobody who wears a piece. */
public class FurClothes {
	private static final List<Item> ALL = new ArrayList<>();

	static void init() {
		fur("wolf_fur", 8, 1, 4, 3, 1);
		fur("bear_fur", 15, 2, 6, 5, 2);
		fur("mammoth_wool", 20, 3, 7, 6, 3);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(e -> ALL.forEach(e::accept));
	}

	private static void fur(String name, int lasts, int head, int chest, int legs, int feet) {
		TagKey<Item> repairs = TagKey.create(Registries.ITEM, LivingAnimals.id("repairs/" + name));
		ArmorMaterial m = new ArmorMaterial(lasts, Map.of(ArmorType.HELMET, head, ArmorType.CHESTPLATE, chest, ArmorType.LEGGINGS, legs, ArmorType.BOOTS, feet), 12,
			SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0, repairs, ResourceKey.create(EquipmentAssets.ROOT_ID, LivingAnimals.id(name)));
		for (ArmorType type : List.of(ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS))
			ALL.add(Beasts.item(name + "_" + type.getName(), Item::new, new Item.Properties().humanoidArmor(m, type)));
	}
}
