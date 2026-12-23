package slimeknights.tconstruct.library.recipe.ingredient;

import net.minecraft.resources.ResourceLocation;
import java.util.List;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.recipe.helper.LoadableIngredientSerializer;
import slimeknights.mantle.util.RegistryHelper;
import slimeknights.tconstruct.TConstruct;

import javax.annotation.Nullable;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

/** Item ingredient matching items with a block form in the given tag */
public class BlockTagIngredient implements CustomIngredient {
  public static final ResourceLocation ID = TConstruct.getResource("block_tag");
  /** Loadable for parsing and serializing this ingredient */
  public static final RecordLoadable<BlockTagIngredient> LOADABLE = RecordLoadable.create(
    Loadables.BLOCK_TAG.requiredField("tag", i -> i.tag),
    BlockTagIngredient::new);
  /** Ingredient type instance */
  public static final CustomIngredientSerializer<BlockTagIngredient> TYPE = new LoadableIngredientSerializer<>(ID, LOADABLE);

  private final TagKey<Block> tag;
  @Nullable
  private Set<Item> matchingItems;

  public BlockTagIngredient(TagKey<Block> tag) {
    this.tag = tag;
  }

  @Override
  public boolean test(@Nullable ItemStack stack) {
    return stack != null && getMatchingItems().contains(stack.getItem());
  }

  @Override
  public boolean requiresTesting() {
    return false;
  }

  /** Gets the ordered matching items set */
  @SuppressWarnings("deprecation")
  private Set<Item> getMatchingItems() {
    if (matchingItems == null) {
      matchingItems = RegistryHelper.getTagValueStream(BuiltInRegistries.BLOCK, tag)
                                    .map(Block::asItem)
                                    .filter(item -> item != Items.AIR)
                                    .collect(Collectors.toCollection(LinkedHashSet::new));
    }
    return matchingItems;
  }

  @Override
  public List<ItemStack> getMatchingStacks() {
    return getMatchingItems().stream().map(ItemStack::new).toList();
  }

  @SuppressWarnings("deprecation")
  @Override
  public CustomIngredientSerializer<?> getSerializer() {
    return TYPE;
  }
}
