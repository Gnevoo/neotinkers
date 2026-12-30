package slimeknights.tconstruct.library.utils;

//? if >=1.21.2 {
/*import lombok.RequiredArgsConstructor;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import slimeknights.mantle.recipe.helper.IngredientHelper;

/^* Tiers of the vanilla tools, in the same order as the enum that vanilla had before 1.21.2 ^/
@RequiredArgsConstructor
public enum Tiers implements Tier {
  WOOD(ToolMaterial.WOOD),
  STONE(ToolMaterial.STONE),
  IRON(ToolMaterial.IRON),
  DIAMOND(ToolMaterial.DIAMOND),
  GOLD(ToolMaterial.GOLD),
  NETHERITE(ToolMaterial.NETHERITE);

  private final ToolMaterial material;

  @Override
  public int getUses() {
    return material.durability();
  }

  @Override
  public float getSpeed() {
    return material.speed();
  }

  @Override
  public float getAttackDamageBonus() {
    return material.attackDamageBonus();
  }

  @Override
  public TagKey<Block> getIncorrectBlocksForDrops() {
    return material.incorrectBlocksForDrops();
  }

  @Override
  public int getEnchantmentValue() {
    return material.enchantmentValue();
  }

  @Override
  public Ingredient getRepairIngredient() {
    return IngredientHelper.of(material.repairItems());
  }
}
*///?}
