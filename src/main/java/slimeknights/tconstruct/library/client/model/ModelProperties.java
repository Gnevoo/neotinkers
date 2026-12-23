package slimeknights.tconstruct.library.client.model;

import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.util.typed.TypedMap.Key;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.nbt.MaterialIdNBT;

/** Model data properties used in Tinker's Construct */
public class ModelProperties {
  /** Property for fluid stack in a fluid model */
  public static final Key<FluidStack> FLUID_STACK = new Key<>() {};
  /** Maximum size for a fluid tank in a tank model */
  public static final Key<Integer> TANK_CAPACITY = new Key<>() {};
  /** Model property for a single material on a tool part. */
  public static final Key<MaterialVariantId> MATERIAL = new Key<>() {};
  /** Model property for the materials list on a tool. */
  public static final Key<MaterialIdNBT> MATERIALS = new Key<>() {};
}
