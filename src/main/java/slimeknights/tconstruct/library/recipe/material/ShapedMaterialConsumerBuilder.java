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

    //? if >=1.21.2 {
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
  }
}
