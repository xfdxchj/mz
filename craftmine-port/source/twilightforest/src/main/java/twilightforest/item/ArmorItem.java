package twilightforest.item;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import twilightforest.init.TFArmorMaterials;

public class ArmorItem extends Item {
	private final EquipmentSlot equipmentSlot;

	public enum Type {
		HELMET(ArmorType.HELMET),
		CHESTPLATE(ArmorType.CHESTPLATE),
		LEGGINGS(ArmorType.LEGGINGS),
		BOOTS(ArmorType.BOOTS);

		private final ArmorType armorType;
		Type(ArmorType armorType) { this.armorType = armorType; }
		public int getDurability(int multiplier) { return this.armorType.getDurability(multiplier); }
		public EquipmentSlot getSlot() { return this.armorType.getSlot(); }
	}

	public ArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
		super(applyArmorProperties(material.value(), type, properties));
		this.equipmentSlot = type.getSlot();
	}

	private static Properties applyArmorProperties(ArmorMaterial material, Type type, Properties properties) {
		return properties
			.durability(type.getDurability(material.durability()))
			.attributes(material.createAttributes(type.armorType))
			.component(DataComponents.EQUIPPABLE, Equippable.builder(type.getSlot())
				.setEquipSound(material.equipSound())
				.setAsset(material.assetId())
				.setDispensable(true)
				.setSwappable(true)
				.setDamageOnHurt(true)
				.build());
	}

	public EquipmentSlot getEquipmentSlot() {
		return this.equipmentSlot;
	}

	public static ItemAttributeModifiers.Builder defaultArmorProperties(Type type) {
		ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
		for (ItemAttributeModifiers.Entry entry : TFArmorMaterials.TRAVELLERS.get().createAttributes(type.armorType).modifiers()) {
			builder.add(entry.attribute(), entry.modifier(), entry.slot());
		}
		return builder;
	}
}
