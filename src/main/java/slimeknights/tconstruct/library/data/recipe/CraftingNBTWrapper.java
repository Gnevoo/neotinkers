package slimeknights.tconstruct.library.data.recipe;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

import javax.annotation.Nullable;

/**
 * Helper to add data components to vanilla recipe results.
 * <p>
 * In 1.20.1 this added raw NBT to the serialized recipe JSON; in 1.21 recipe results are {@link ItemStack}s carrying
 * {@link net.minecraft.core.component.DataComponentMap data components}, so this wrapper applies the given
 * {@link DataComponentPatch} directly to the recipe's stored result before passing it to the base output. The result
 * stack returned by {@link Recipe#getResultItem(net.minecraft.core.HolderLookup.Provider)} is the backing field for
 * shaped/shapeless recipes, so applying components mutates the result that will be serialized and later assembled.
 */
public record CraftingNBTWrapper(RecipeOutput base, DataComponentPatch components) implements RecipeOutput {
  @Override
  public Advancement.Builder advancement() {
    return base.advancement();
  }

  //? if >=26.3 {
  /*@Override
  public <S> net.minecraft.core.HolderGetter<S> lookup(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends S>> key) {
    return base.lookup(key);
  }

  @Override
  public <S> java.util.stream.Stream<net.minecraft.core.Holder.Reference<S>> listContextElements(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends S>> key) {
    return base.listContextElements(key);
  }
  *///?} elif >=1.21.2 {
  /*@Override
  public void includeRootAdvancement() {
    base.includeRootAdvancement();
  }
  *///?}

  @Override
  public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
    if (!components.isEmpty()) {
      // getResultItem returns the stored result field for shaped/shapeless recipes, ignoring the provider
      ItemStack result = /*? if >=1.21.2 {*//*slimeknights.mantle.recipe.helper.RecipeHelper.getResultItem(recipe, null)*//*?} elif >=1.19.4 {*/recipe.getResultItem(null)/*?} else {*//*recipe.getResultItem()*//*?}*/;
      if (result != null && !result.isEmpty()) {
        result.applyComponents(components);
      }
    }
    base.accept(id, recipe, advancement);
  }

  //? if <1.20.3 {
  /*// Applies the patch to the recipe's result JSON, writing the item tag as result NBT
  private void applyResultComponents(com.google.gson.JsonObject json) {
    com.google.gson.JsonObject result = net.minecraft.util.GsonHelper.getAsJsonObject(json, "result", null);
    if (result == null || !result.has("item")) {
      return;
    }
    ItemStack stack = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new ResourceLocation(net.minecraft.util.GsonHelper.getAsString(result, "item"))), net.minecraft.util.GsonHelper.getAsInt(result, "count", 1));
    stack.applyComponents(components);
    net.minecraft.nbt.CompoundTag tag = stack.getTag();
    if (tag != null && !tag.isEmpty()) {
      result.add("nbt", net.minecraft.nbt.NbtOps.INSTANCE.convertTo(com.mojang.serialization.JsonOps.INSTANCE, tag));
    }
  }
  *///?}

  //? if <1.20.2 {
  /*@Override
  public void accept(net.minecraft.data.recipes.FinishedRecipe finished) {
    if (components.isEmpty()) {
      base.accept(finished);
      return;
    }
    net.fabricmc.fabric.api.resource.conditions.v1.ConditionJsonProvider[] conditions = net.fabricmc.fabric.impl.datagen.FabricDataGenHelper.consumeConditions(finished);
    net.minecraft.data.recipes.FinishedRecipe wrapped = new net.minecraft.data.recipes.FinishedRecipe() {
      @Override
      public void serializeRecipeData(com.google.gson.JsonObject json) {
        finished.serializeRecipeData(json);
        applyResultComponents(json);
      }

      @Override
      public ResourceLocation getId() {
        return finished.getId();
      }

      @Override
      public net.minecraft.world.item.crafting.RecipeSerializer<?> getType() {
        return finished.getType();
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
    base.accept(wrapped);
  }
  *///?} elif <1.20.3 {
  /*@Override
  public void accept(net.minecraft.data.recipes.FinishedRecipe finished) {
    if (components.isEmpty()) {
      base.accept(finished);
      return;
    }
    net.fabricmc.fabric.api.resource.conditions.v1.ConditionJsonProvider[] conditions = net.fabricmc.fabric.impl.datagen.FabricDataGenHelper.consumeConditions(finished);
    net.minecraft.data.recipes.FinishedRecipe wrapped = new net.minecraft.data.recipes.FinishedRecipe() {
      @Override
      public void serializeRecipeData(com.google.gson.JsonObject json) {
        finished.serializeRecipeData(json);
        applyResultComponents(json);
      }

      @Override
      public ResourceLocation id() {
        return finished.id();
      }

      @Override
      public net.minecraft.world.item.crafting.RecipeSerializer<?> type() {
        return finished.type();
      }

      @Nullable
      @Override
      public net.minecraft.advancements.AdvancementHolder advancement() {
        return finished.advancement();
      }
    };
    if (conditions != null) {
      net.fabricmc.fabric.impl.datagen.FabricDataGenHelper.addConditions(wrapped, conditions);
    }
    base.accept(wrapped);
  }
  *///?}

  /** Creates a wrapped recipe output, applying the given data components to results passed through it */
  public static RecipeOutput wrap(RecipeOutput base, DataComponentPatch components) {
    return new CraftingNBTWrapper(base, components);
  }
}
