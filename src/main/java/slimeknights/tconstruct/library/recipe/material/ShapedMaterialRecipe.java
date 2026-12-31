package slimeknights.tconstruct.library.recipe.material;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;
import slimeknights.mantle.recipe.helper.LoggingRecipeSerializer;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.recipe.ingredient.MaterialValueIngredient;
import slimeknights.tconstruct.tables.TinkerTables;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Shaped recipe with a number of {@link slimeknights.tconstruct.library.recipe.ingredient.MaterialValueIngredient} to set the material of the result.
 * @deprecated use {@link ShapedMaterialsRecipe}, which requires specifying the ingredients for each part.
 */
@Deprecated
public class ShapedMaterialRecipe extends ShapedRecipe {
  private MaterialValueIngredient material;
  private final List<MaterialVariantId> extraMaterials;
  //? if <1.20.3 {
  /*private final ShapedRecipePattern pattern;
  *///?}
  //? if <1.19.4 {
  /*private final boolean showNotification;
  *///?}
  //? if >=26.1
  /*private final ItemStack result;*/
  public ShapedMaterialRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification, List<MaterialVariantId> extraMaterials) {
    //? if >=26.1 {
    /*super(new net.minecraft.world.item.crafting.Recipe.CommonInfo(showNotification), new net.minecraft.world.item.crafting.CraftingRecipe.CraftingBookInfo(category, group), pattern, net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(result));
    this.result = result;
    this.extraMaterials = extraMaterials;
    *///?} elif >=1.20.3 {
    super(group, category, pattern, result, showNotification);
    this.extraMaterials = extraMaterials;
    //?} elif >=1.20.2 {
    /*super(group, category, pattern.width(), pattern.height(), pattern.ingredients(), result, showNotification);
    this.pattern = pattern;
    this.extraMaterials = extraMaterials;
    *///?} else {
    /*this(new net.minecraft.resources.ResourceLocation("tconstruct", "unknown"), group, category, pattern, result, showNotification, extraMaterials);
    *///?}
  }

  public ShapedMaterialRecipe(ShapedRecipe recipe, List<MaterialVariantId> extraMaterials) {
    //? if >=1.20.3 {
    this(recipe.getGroup(), recipe.category(), recipe.pattern, recipe.result/*? if >=26.1 {*//*.create()*//*?}*/, recipe.showNotification(), extraMaterials);
    //?} elif >=1.19.4 {
    /*this(recipe.getGroup(), recipe.category(), ShapedRecipePattern.fromShaped(recipe), recipe.result, recipe.showNotification(), extraMaterials);
    *///?} else {
    /*this(recipe.getGroup(), recipe.category(), ShapedRecipePattern.fromShaped(recipe), recipe.result, true, extraMaterials);
    *///?}
  }

  //? if <1.19.4 {
  /*public ShapedMaterialRecipe(net.minecraft.resources.ResourceLocation id, String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification, List<MaterialVariantId> extraMaterials) {
    super(id, group, category, pattern.width(), pattern.height(), pattern.ingredients(), result);
    this.pattern = pattern;
    this.showNotification = showNotification;
    this.extraMaterials = extraMaterials;
  }

  private ShapedMaterialRecipe withId(net.minecraft.resources.ResourceLocation id) {
    return new ShapedMaterialRecipe(id, getGroup(), category(), pattern, result, showNotification, extraMaterials);
  }
  *///?} elif <1.20.2 {
  /*public ShapedMaterialRecipe(net.minecraft.resources.ResourceLocation id, String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification, List<MaterialVariantId> extraMaterials) {
    super(id, group, category, pattern.width(), pattern.height(), pattern.ingredients(), result, showNotification);
    this.pattern = pattern;
    this.extraMaterials = extraMaterials;
  }

  private ShapedMaterialRecipe withId(net.minecraft.resources.ResourceLocation id) {
    return new ShapedMaterialRecipe(id, getGroup(), category(), pattern, result, showNotification(), extraMaterials);
  }
  *///?}

  /** Gets the material to match */
  @Nullable
  public MaterialValueIngredient getMaterial() {
    if (material == null) {
      // assume all material ingredients match the same stat type
      for (Ingredient ingredient : /*? if >=1.21.2 {*//*slimeknights.mantle.recipe.helper.RecipeHelper.getIngredients(this)*//*?} else {*/getIngredients()/*?}*/) {
        // collect all ingredients that match
        CustomIngredient custom = ingredient.getCustomIngredient();
        if (custom instanceof MaterialValueIngredient materialValue) {
          if (material == null) {
            material = materialValue;
          } else {
            // ensure the stat type matches, and expand the range
            material = material.merge(materialValue);
          }
        }
      }
      // if we found no materials, that is also an issue
      if (material == null) {
        TConstruct.LOG.error("No material ingredient found for material shaped recipe, this indicates a broken recipe");
      }
    }
    return material;
  }

  @Nullable
  private MaterialVariantId findMaterial(CraftingInput inventory) {
    MaterialValueIngredient material = getMaterial();
    if (material == null) {
      return null;
    }
    // ensure same material in all slots
    MaterialVariantId firstMaterial = null;
    for (int i = 0; i < inventory.size(); i++) {
      ItemStack stack = inventory.getItem(i);
      if (!stack.isEmpty()) {
        // ignore anything that does not meet our requirements
        MaterialVariantId matchedMaterial = material.getMaterial(stack);
        if (matchedMaterial != null) {
          // first match is set
          if (firstMaterial == null) {
            firstMaterial = matchedMaterial;
          } else if (!firstMaterial.matchesVariant(matchedMaterial)) {
            // if same material but different variants, just discard the variant
            if (firstMaterial.getId().equals(matchedMaterial.getId())) {
              firstMaterial = firstMaterial.getId();
            } else {
              // if different materials, no match
              return null;
            }
          }
        }
      }
    }
    return firstMaterial;
  }

  @Override
  public boolean matches(CraftingInput inventory, Level level) {
    if (!super.matches(inventory, level)) {
      return false;
    }

    // must have a material to match, no mixing
    return findMaterial(inventory) != null;
  }

  /** Sets the material for the given stack */
  public void setMaterial(ItemStack stack, MaterialVariantId material) {
    ShapedMaterialsRecipe.setMaterial(stack, material, extraMaterials);
  }

  //? if <1.19.4 {
  /*@Override
  public ItemStack assemble(CraftingInput inventory) {
    return assemble(inventory, (net.minecraft.core.RegistryAccess) null);
  }

  *///?}
  /*? if >=1.19.4 {*/@Override/*?}*/
  /*? if >=26.1 {*//*public ItemStack assemble(CraftingInput inventory)*//*?} else {*/public ItemStack assemble(CraftingInput inventory, HolderLookup.Provider registryAccess)/*?}*/ {
    ItemStack stack = super.assemble(inventory/*? if >=1.19.4 <26.1 {*/, registryAccess/*?}*/);
    MaterialVariantId material = findMaterial(inventory);
    if (material != null) {
      setMaterial(stack, material);
    }
    return stack;
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return TinkerTables.shapedMaterialRecipeSerializer.get();
  }

  public static class Serializer implements LoggingRecipeSerializer<ShapedMaterialRecipe> {
    /** Codec for the list of extra materials */
    static final Codec<List<MaterialVariantId>> EXTRA_MATERIALS = ShapedMaterialsRecipe.Serializer.EXTRA_MATERIALS;
    /** Field key for the extra materials list */
    static final String MATERIAL_FIELD_KEY = ShapedMaterialsRecipe.Serializer.EXTRA_MATERIALS_KEY;

    private static final MapCodec<ShapedMaterialRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
      Codec.STRING.optionalFieldOf("group", "").forGetter(ShapedRecipe::getGroup),
      CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(ShapedRecipe::category),
      ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
      /*? if >=1.20.5 {*/ItemStack.STRICT_CODEC/*?} elif >=1.20.3 {*//*ItemStack.ITEM_WITH_COUNT_CODEC*//*?} else {*//*slimeknights.mantle.compat.recipe.ShapedRecipePattern.ITEM_WITH_COUNT_CODEC*//*?}*/.fieldOf("result").forGetter(r -> r.result),
      Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(/*? if <1.19.4 {*//*r -> r.showNotification*//*?} else {*/ShapedRecipe::showNotification/*?}*/),
      EXTRA_MATERIALS.optionalFieldOf(MATERIAL_FIELD_KEY, List.of()).forGetter(r -> r.extraMaterials)
    ).apply(inst, ShapedMaterialRecipe::new));

    //? if >=1.20.5 {
    @Override
    public MapCodec<ShapedMaterialRecipe> codec() {
      return CODEC;
    }
    //?} elif >=1.20.2 {
    /*@Override
    public Codec<ShapedMaterialRecipe> codec() {
      return CODEC.codec();
    }
    *///?} else {
    /*@Override
    public Codec<ShapedMaterialRecipe> codec() {
      return CODEC.codec();
    }

    @Override
    public ShapedMaterialRecipe fromJson(net.minecraft.resources.ResourceLocation id, com.google.gson.JsonObject json) {
      return CODEC.codec().parse(com.mojang.serialization.JsonOps.INSTANCE, json)
        .getOrThrow(false, msg -> { throw new com.google.gson.JsonParseException(msg); })
        .withId(id);
    }

    @Override
    public ShapedMaterialRecipe fromNetwork(net.minecraft.resources.ResourceLocation id, net.minecraft.network.FriendlyByteBuf buffer) {
      return LoggingRecipeSerializer.super.fromNetwork(id, buffer).withId(id);
    }
    *///?}

    @Override
    @Nullable
    public ShapedMaterialRecipe fromNetworkSafe(RegistryFriendlyByteBuf buffer) {
      String group = buffer.readUtf();
      CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
      ShapedRecipePattern pattern = ShapedRecipePattern.STREAM_CODEC.decode(buffer);
      ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
      boolean showNotification = buffer.readBoolean();
      List<MaterialVariantId> extraMaterials = ShapedMaterialsRecipe.Serializer.EXTRA_MATERIALS_STREAM.decode(buffer);
      return new ShapedMaterialRecipe(group, category, pattern, result, showNotification, extraMaterials);
    }

    @Override
    public void toNetworkSafe(RegistryFriendlyByteBuf buffer, ShapedMaterialRecipe recipe) {
      buffer.writeUtf(recipe.getGroup());
      buffer.writeEnum(recipe.category());
      ShapedRecipePattern.STREAM_CODEC.encode(buffer, recipe.pattern);
      ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
      buffer.writeBoolean(/*? if <1.19.4 {*//*recipe.showNotification*//*?} else {*/recipe.showNotification()/*?}*/);
      ShapedMaterialsRecipe.Serializer.EXTRA_MATERIALS_STREAM.encode(buffer, recipe.extraMaterials);
    }
  }
}
