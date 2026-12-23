package slimeknights.tconstruct.plugin.jei.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import mezz.jei.api.fabric.constants.FabricTypes;
import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.world.level.material.Fluid;
import slimeknights.mantle.fluid.FluidStack;

import java.util.Collection;
import java.util.List;

/**
 * Utility for converting between Mantle's millibucket {@link FluidStack} and JEI's Fabric {@link IJeiFluidIngredient}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JeiFluids {
  /** JEI ingredient type for Fabric fluid stacks. */
  public static final IIngredientTypeWithSubtypes<Fluid, IJeiFluidIngredient> TYPE = FabricTypes.FLUID_STACK;

  /** Converts a {@link FluidStack} to a JEI fluid ingredient with its amount in droplets. */
  public static IJeiFluidIngredient of(FluidStack fluid) {
    return new Ingredient(fluid.toVariant(), FluidStack.toDroplets(fluid.getAmount()));
  }

  /**
   * Converts a collection of {@link FluidStack} to JEI fluid ingredients, preserving order and size so focus links keep their indices.
   * Empty stacks are kept as a blank fluid variant with amount 0.
   */
  public static List<IJeiFluidIngredient> of(Collection<FluidStack> fluids) {
    return fluids.stream().map(JeiFluids::of).toList();
  }

  /** Converts a JEI fluid ingredient to a {@link FluidStack} with its amount in millibuckets. */
  public static FluidStack toStack(IJeiFluidIngredient ingredient) {
    return FluidStack.of(ingredient.getFluidVariant(), FluidStack.fromDroplets(ingredient.getAmount()));
  }

  /** Gets the currently displayed fluid in a JEI recipe slot, or {@link FluidStack#EMPTY} if absent. */
  public static FluidStack getDisplayed(IRecipeSlotView slot) {
    return slot.getDisplayedIngredient(TYPE).map(JeiFluids::toStack).orElse(FluidStack.EMPTY);
  }

  /** Record implementation of {@link IJeiFluidIngredient}. */
  private record Ingredient(FluidVariant getFluidVariant, long getAmount) implements IJeiFluidIngredient {}
}
