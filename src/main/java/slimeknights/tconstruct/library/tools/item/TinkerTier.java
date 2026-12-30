package slimeknights.tconstruct.library.tools.item;

//? if <1.21.2 {
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/** Dummy tier implementation to allow Tinkers' Construct to make modifiable items extend TieredItem, for piglin compat */
public enum TinkerTier implements Tier {
  INSTANCE;

  @Override
  public int getUses() {
    return 0;
  }

  @Override
  public float getSpeed() {
    return 0;
  }

  @Override
  public float getAttackDamageBonus() {
    return 0;
  }

  //? if >=1.20.5 {
  @Override
  public TagKey<Block> getIncorrectBlocksForDrops() {
    // we override isCorrectToolForDrops on the item, so this is unused; return the vanilla "needs nothing" set
    return BlockTags.INCORRECT_FOR_WOODEN_TOOL;
  }
  //?} else {
  /*@Override
  public int getLevel() {
    return 0;
  }
  *///?}

  @Override
  public int getEnchantmentValue() {
    return 0;
  }

  @Override
  public Ingredient getRepairIngredient() {
    return Ingredient.EMPTY;
  }
}
//?}
