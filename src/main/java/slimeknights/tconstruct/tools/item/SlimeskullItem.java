package slimeknights.tconstruct.tools.item;

import lombok.Getter;
import net.minecraft.client.model.Model;
import net.minecraft.resources.ResourceLocation;
//? if >=1.21.5 {
/*import net.minecraft.world.item.equipment.ArmorType;
*///?} else {
import net.minecraft.world.item.ArmorItem;
//?}
import net.minecraft.world.item.Item;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.tools.definition.ModifiableArmorMaterial;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;


/** This item is mainly to return the proper model for a slimeskull */
public class SlimeskullItem extends ModifiableArmorItem {
  /** Model ID for our slimeskull. You may want your own for a custom slimeskull */
  public static final ResourceLocation MODEL_LOCATION = TConstruct.getResource("slimeskull");

  /** Name of the armor model */
  @Getter
  private final ResourceLocation modelName;

  public SlimeskullItem(ModifiableArmorMaterial material, ResourceLocation name, Item.Properties properties) {
    super(material, ArmorItem.Type.HELMET, properties);
    this.modelName = name;
  }

  public SlimeskullItem(ModifiableArmorMaterial material, Item.Properties properties) {
    this(material, material.getId(), properties);
  }
}
