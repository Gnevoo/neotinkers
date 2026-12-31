package slimeknights.tconstruct.library.tools.item.armor;

import lombok.Getter;
import net.minecraft.resources.ResourceLocation;
//? if >=1.21.5 {
/*import net.minecraft.world.item.equipment.ArmorType;
*///?} else {
import net.minecraft.world.item.ArmorItem;
//?}
import net.minecraft.world.item.Item;
import slimeknights.tconstruct.library.tools.definition.ModifiableArmorMaterial;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;


/** Armor model that applies multiple texture layers in order */
public class MultilayerArmorItem extends ModifiableArmorItem {
  /** Name of the armor model */
  @Getter
  private final ResourceLocation modelName;

  public MultilayerArmorItem(ModifiableArmorMaterial material, ArmorItem.Type slot, Item.Properties properties) {
    this(material, slot, properties, material.getId());
  }

  public MultilayerArmorItem(ModifiableArmorMaterial material, ArmorItem.Type slot, Item.Properties properties, ResourceLocation name) {
    super(material, slot, properties);
    this.modelName = name;
  }

  public MultilayerArmorItem(DummyArmorMaterial material, ArmorItem.Type slot, Item.Properties properties, ToolDefinition toolDefinition) {
    this(material, slot, properties, toolDefinition, material.getId());
  }

  public MultilayerArmorItem(DummyArmorMaterial material, ArmorItem.Type slot, Item.Properties properties, ToolDefinition toolDefinition, ResourceLocation name) {
    super(material, slot, properties, toolDefinition);
    this.modelName = name;
  }
}
