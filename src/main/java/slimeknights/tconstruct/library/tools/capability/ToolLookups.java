package slimeknights.tconstruct.library.tools.capability;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.minecraft.world.item.Item;
import slimeknights.tconstruct.library.tools.capability.fluid.ToolFluidCapability;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** Registers item API lookups for modifiable tool items */
public final class ToolLookups {
  private ToolLookups() {}

  /** Registers fluid storage and block item provider lookups for the given tool items */
  public static void register(Item... items) {
    FluidStorage.ITEM.registerForItems(ToolFluidCapability::find, items);
    BlockItemProviderCapability.LOOKUP.registerForItems((stack, context) -> new BlockItemProviderModifierHook.CapabilityImpl(ToolStack.from(stack)), items);
  }
}
