package slimeknights.tconstruct.library.recipe.material;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import slimeknights.mantle.recipe.data.ConsumerWrapperBuilder;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Special variant of {@link ConsumerWrapperBuilder} for {@link ShapedMaterialsRecipe} and {@link ShapelessMaterialsRecipe}.
 * <p>
 * Wraps a {@link RecipeOutput}, converting any vanilla {@link ShapedRecipe} or {@link ShapelessRecipe} passed through it
 * into the matching materials recipe with the configured parts and extra materials.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class MaterialsConsumerBuilder {
  private final String parts;
  private final int partCount;
  private final List<MaterialVariantId> materials = new ArrayList<>();

  /** Creates a new shaped recipe with the given ingredients as parts */
  public static MaterialsConsumerBuilder shaped(String parts) {
    if (parts.isEmpty()) {
      throw new IllegalArgumentException("Parts may not be empty");
    }
    return new MaterialsConsumerBuilder(parts, 0);
  }

  /** Creates a new shapeless recipe with the first ingredients as parts */
  public static MaterialsConsumerBuilder shapeless(int parts) {
    if (parts <= 0) {
      throw new IllegalArgumentException("Parts must be greater than 0");
    }
    return new MaterialsConsumerBuilder("", parts);
  }

  /** Adds a material to the builder */
  public MaterialsConsumerBuilder material(MaterialVariantId material) {
    materials.add(material);
    return this;
  }

  /** Builds the wrapped output */
  public RecipeOutput build(RecipeOutput output) {
    return new Wrapped(output, List.copyOf(materials), parts, partCount);
  }

  private record Wrapped(RecipeOutput original, List<MaterialVariantId> materials, String parts, int partCount) implements RecipeOutput {
    @Override
    public Advancement.Builder advancement() {
      return original.advancement();
    }

    //? if >=26.3 {
    /*@Override
    public <S> net.minecraft.core.HolderGetter<S> lookup(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends S>> key) {
      return original.lookup(key);
    }

    @Override
    public <S> java.util.stream.Stream<net.minecraft.core.Holder.Reference<S>> listContextElements(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends S>> key) {
      return original.listContextElements(key);
    }
    *///?} elif >=1.21.2 {
    /*@Override
    public void includeRootAdvancement() {
      original.includeRootAdvancement();
    }
    *///?}

    //? if >=1.20.3 {
    @Override
    public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
      Recipe<?> wrapped;
      if (partCount > 0) {
        // shapeless: wrap the vanilla shapeless recipe, the first partCount ingredients are the parts
        if (recipe instanceof ShapelessRecipe shapeless) {
          wrapped = new ShapelessMaterialsRecipe(shapeless, partCount, materials);
        } else {
          throw error(/*? if >=1.21.2 {*//*id.location()*//*?} else {*/id/*?}*/, recipe, "shapeless");
        }
      } else {
        // shaped: wrap the vanilla shaped recipe, mapping the part pattern symbols to ingredients
        if (recipe instanceof ShapedRecipe shaped) {
          wrapped = new ShapedMaterialsRecipe(shaped, parts, materials);
        } else {
          throw error(/*? if >=1.21.2 {*//*id.location()*//*?} else {*/id/*?}*/, recipe, "shaped");
        }
      }
      original.accept(id, wrapped, advancement);
    }
    //?}

    //? if <1.20.3 {
    /*// Appends the "parts" field for a shapeless recipe, the first partCount ingredients are the parts
    private void addShapelessParts(com.google.gson.JsonObject json) {
      com.google.gson.JsonArray ingredients = net.minecraft.util.GsonHelper.getAsJsonArray(json, "ingredients", null);
      if (ingredients == null) {
        throw new IllegalStateException("Material consumer builder expected a shapeless recipe");
      }
      com.google.gson.JsonArray partsArray = new com.google.gson.JsonArray();
      for (int i = 0; i < partCount; i++) {
        partsArray.add(ingredients.get(i));
      }
      json.add("parts", partsArray);
    }

    // Appends the "parts" field for a shaped recipe, resolving each symbol from the recipe key
    private void addShapedParts(com.google.gson.JsonObject json) {
      com.google.gson.JsonObject key = net.minecraft.util.GsonHelper.getAsJsonObject(json, "key", new com.google.gson.JsonObject());
      com.google.gson.JsonArray partsArray = new com.google.gson.JsonArray();
      for (int i = 0; i < parts.length(); i++) {
        com.google.gson.JsonElement ingredient = key.get(String.valueOf(parts.charAt(i)));
        if (ingredient == null) {
          throw new IllegalStateException("Parts references symbol '" + parts.charAt(i) + "' but it's not defined in the key");
        }
        partsArray.add(ingredient);
      }
      json.add("parts", partsArray);
    }

    // Appends the "extra_materials" field, omitted when empty like the codec
    private void addExtraMaterials(com.google.gson.JsonObject json) {
      if (!materials.isEmpty()) {
        com.google.gson.JsonArray extra = new com.google.gson.JsonArray();
        for (MaterialVariantId material : materials) {
          extra.add(new com.google.gson.JsonPrimitive(material.toString()));
        }
        json.add("extra_materials", extra);
      }
    }
    *///?}

    //? if <1.20.2 {
    /*@Override
    public void accept(net.minecraft.data.recipes.FinishedRecipe finished) {
      net.fabricmc.fabric.api.resource.conditions.v1.ConditionJsonProvider[] conditions = net.fabricmc.fabric.impl.datagen.FabricDataGenHelper.consumeConditions(finished);
      net.minecraft.data.recipes.FinishedRecipe wrapped = new net.minecraft.data.recipes.FinishedRecipe() {
        @Override
        public void serializeRecipeData(com.google.gson.JsonObject json) {
          finished.serializeRecipeData(json);
          if (partCount > 0) {
            addShapelessParts(json);
          } else {
            addShapedParts(json);
          }
          addExtraMaterials(json);
        }

        @Override
        public ResourceLocation getId() {
          return finished.getId();
        }

        @Override
        public net.minecraft.world.item.crafting.RecipeSerializer<?> getType() {
          return partCount > 0 ? slimeknights.tconstruct.tables.TinkerTables.shapelessMaterialsRecipeSerializer.get() : slimeknights.tconstruct.tables.TinkerTables.shapedMaterialsRecipeSerializer.get();
        }

        @Nullable
        @Override
        public com.google.gson.JsonObject serializeAdvancement() {
          return finished.serializeAdvancement();
        }

        @Nullable
        @Override
        public ResourceLocation getAdvancementId() {
          return finished.getAdvancementId();
        }
      };
      if (conditions != null) {
        net.fabricmc.fabric.impl.datagen.FabricDataGenHelper.addConditions(wrapped, conditions);
      }
      original.accept(wrapped);
    }
    *///?} elif <1.20.3 {
    /*@Override
    public void accept(net.minecraft.data.recipes.FinishedRecipe finished) {
      net.fabricmc.fabric.api.resource.conditions.v1.ConditionJsonProvider[] conditions = net.fabricmc.fabric.impl.datagen.FabricDataGenHelper.consumeConditions(finished);
      net.minecraft.data.recipes.FinishedRecipe wrapped = new net.minecraft.data.recipes.FinishedRecipe() {
        @Override
        public void serializeRecipeData(com.google.gson.JsonObject json) {
          finished.serializeRecipeData(json);
          if (partCount > 0) {
            addShapelessParts(json);
          } else {
            addShapedParts(json);
          }
          addExtraMaterials(json);
        }

        @Override
        public ResourceLocation id() {
          return finished.id();
        }

        @Override
        public net.minecraft.world.item.crafting.RecipeSerializer<?> type() {
          return partCount > 0 ? slimeknights.tconstruct.tables.TinkerTables.shapelessMaterialsRecipeSerializer.get() : slimeknights.tconstruct.tables.TinkerTables.shapedMaterialsRecipeSerializer.get();
        }

        @Nullable
        @Override
        public AdvancementHolder advancement() {
          return finished.advancement();
        }
      };
      if (conditions != null) {
        net.fabricmc.fabric.impl.datagen.FabricDataGenHelper.addConditions(wrapped, conditions);
      }
      original.accept(wrapped);
    }
    *///?}

    /** Logs a useful error before failing the conversion */
    private static IllegalStateException error(ResourceLocation id, Recipe<?> recipe, String type) {
      TConstruct.LOG.error("Material consumer builder for {} expected a {} recipe but got {}", id, type, recipe.getClass().getName());
      return new IllegalStateException("Material consumer builder for " + id + " expected a " + type + " recipe");
    }
  }
}
