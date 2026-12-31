package slimeknights.tconstruct.library.recipe.material;

import lombok.NoArgsConstructor;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import slimeknights.mantle.recipe.data.ConsumerWrapperBuilder;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Special variant of {@link ConsumerWrapperBuilder} for {@link ShapedMaterialRecipe}.
 * @deprecated use {@link MaterialsConsumerBuilder}, which requires specifying the ingredients for each part.
 */
@Deprecated
@NoArgsConstructor(staticName = "wrap")
public class ShapedMaterialConsumerBuilder {
  private final List<MaterialVariantId> materials = new ArrayList<>();

  /** Adds a material to the builder */
  public ShapedMaterialConsumerBuilder material(MaterialVariantId material) {
    materials.add(material);
    return this;
  }

  /** Builds the wrapped output */
  public RecipeOutput build(RecipeOutput output) {
    return new Wrapped(output, List.copyOf(materials));
  }

  private record Wrapped(RecipeOutput original, List<MaterialVariantId> materials) implements RecipeOutput {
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

    @Override
    public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
      if (recipe instanceof ShapedRecipe shaped) {
        original.accept(id, new ShapedMaterialRecipe(shaped, materials), advancement);
      } else {
        TConstruct.LOG.error("Shaped material consumer builder for {} expected a shaped recipe but got {}", id, recipe.getClass().getName());
        throw new IllegalStateException("Shaped material consumer builder for " + id + " expected a shaped recipe");
      }
    }

    //? if <1.20.2 {
    /*@Override
    public void accept(net.minecraft.data.recipes.FinishedRecipe finished) {
      net.fabricmc.fabric.api.resource.conditions.v1.ConditionJsonProvider[] conditions = net.fabricmc.fabric.impl.datagen.FabricDataGenHelper.consumeConditions(finished);
      net.minecraft.data.recipes.FinishedRecipe wrapped = new net.minecraft.data.recipes.FinishedRecipe() {
        @Override
        public void serializeRecipeData(com.google.gson.JsonObject json) {
          finished.serializeRecipeData(json);
          // extra materials list, omitted when empty like the codec
          if (!materials.isEmpty()) {
            com.google.gson.JsonArray extra = new com.google.gson.JsonArray();
            for (MaterialVariantId material : materials) {
              extra.add(new com.google.gson.JsonPrimitive(material.toString()));
            }
            json.add("extra_materials", extra);
          }
        }

        @Override
        public ResourceLocation getId() {
          return finished.getId();
        }

        @Override
        public net.minecraft.world.item.crafting.RecipeSerializer<?> getType() {
          return slimeknights.tconstruct.tables.TinkerTables.shapedMaterialRecipeSerializer.get();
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
          // extra materials list, omitted when empty like the codec
          if (!materials.isEmpty()) {
            com.google.gson.JsonArray extra = new com.google.gson.JsonArray();
            for (MaterialVariantId material : materials) {
              extra.add(new com.google.gson.JsonPrimitive(material.toString()));
            }
            json.add("extra_materials", extra);
          }
        }

        @Override
        public ResourceLocation id() {
          return finished.id();
        }

        @Override
        public net.minecraft.world.item.crafting.RecipeSerializer<?> type() {
          return slimeknights.tconstruct.tables.TinkerTables.shapedMaterialRecipeSerializer.get();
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
  }
}
