package twilightforest.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.core.Holder;
import twilightforest.TwilightForestMod;
import twilightforest.data.tags.ItemTagGenerator;

import java.util.EnumMap;
import java.util.Map;

public final class TFArmorMaterials {

	private static Map<ArmorType, Integer> defense(int boots, int leggings, int chestplate, int helmet, int body) {
		Map<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
		map.put(ArmorType.BOOTS, boots);
		map.put(ArmorType.LEGGINGS, leggings);
		map.put(ArmorType.CHESTPLATE, chestplate);
		map.put(ArmorType.HELMET, helmet);
		map.put(ArmorType.BODY, body);
		return map;
	}

	private static ArmorMaterial material(int durability, Map<ArmorType, Integer> defense, int enchantability, net.minecraft.core.Holder<SoundEvent> equipSound, float toughness, float knockbackResistance, TagKey<Item> repairTag, String asset) {
		return new ArmorMaterial(durability, defense, enchantability, equipSound, toughness, knockbackResistance, repairTag, ResourceKey.create(Registries.EQUIPMENT_ASSET, TwilightForestMod.prefix(asset)));
	}

	public static final Holder<ArmorMaterial> NAGA = Holder.direct(material(21, defense(3, 6, 7, 2, 8), 15, SoundEvents.ARMOR_EQUIP_GENERIC, 0.5F, 0.0F, ItemTagGenerator.REPAIRS_NAGA_ARMOR, "naga_scale"));
	public static final Holder<ArmorMaterial> IRONWOOD = Holder.direct(material(20, defense(2, 5, 7, 2, 5), 15, SoundEvents.ARMOR_EQUIP_GENERIC, 0.0F, 0.0F, ItemTagGenerator.REPAIRS_IRONWOOD_TOOLS, "ironwood"));
	public static final Holder<ArmorMaterial> FIERY = Holder.direct(material(25, defense(4, 7, 9, 4, 13), 10, SoundEvents.ARMOR_EQUIP_GENERIC, 1.5F, 0.0F, ItemTagGenerator.REPAIRS_FIERY_TOOLS, "fiery"));
	public static final Holder<ArmorMaterial> TRAVELLERS = Holder.direct(material(12, defense(2, 3, 4, 2, 4), 0, SoundEvents.ARMOR_EQUIP_GENERIC, 0.0F, 0.0F, ItemTagGenerator.REPAIRS_TRAVELLERS_GEAR, "travellers"));
	public static final Holder<ArmorMaterial> STEELEAF = Holder.direct(material(10, defense(3, 6, 8, 3, 11), 9, SoundEvents.ARMOR_EQUIP_GENERIC, 0.0F, 0.0F, ItemTagGenerator.REPAIRS_STEELEAF_TOOLS, "steeleaf"));
	public static final Holder<ArmorMaterial> KNIGHTMETAL = Holder.direct(material(15, defense(3, 6, 8, 3, 11), 8, TFSounds.KNIGHTMETAL_EQUIP, 1.0F, 0.0F, ItemTagGenerator.REPAIRS_KNIGHTMETAL_TOOLS, "knightmetal"));
	public static final Holder<ArmorMaterial> PHANTOM = Holder.direct(material(15, defense(3, 6, 8, 3, 10), 8, SoundEvents.ARMOR_EQUIP_GENERIC, 2.5F, 0.0F, ItemTagGenerator.REPAIRS_KNIGHTMETAL_TOOLS, "phantom"));
	public static final Holder<ArmorMaterial> YETI = Holder.direct(material(17, defense(3, 6, 7, 4, 11), 15, SoundEvents.ARMOR_EQUIP_GENERIC, 3.0F, 0.0F, ItemTagGenerator.REPAIRS_YETI_ARMOR, "yeti"));
	public static final Holder<ArmorMaterial> ARCTIC = Holder.direct(material(17, defense(2, 5, 7, 2, 7), 8, SoundEvents.ARMOR_EQUIP_GENERIC, 2.0F, 0.0F, ItemTagGenerator.REPAIRS_ARCTIC_ARMOR, "arctic"));
}
