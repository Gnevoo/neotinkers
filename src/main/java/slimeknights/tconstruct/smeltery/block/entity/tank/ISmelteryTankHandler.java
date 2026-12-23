package slimeknights.tconstruct.smeltery.block.entity.tank;

import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.library.fluid.TankStorage;

import javax.annotation.Nullable;
import java.util.List;

public interface ISmelteryTankHandler {
  /**
   * Updates the fluids in the tank with data from the packet, should only be called client side
   */
  void updateFluidsFromPacket(List<FluidStack> fluids);

  /**
   * Gets the smeltery tank
   * @return  Tank instance
   */
  SmelteryTank<?> getTank();

  /**
   * Gets the fluid storage for this smeltery. Provided here as the smeltery itself does not expose this
   * @return  Fluid storage, or null if the structure is not currently formed
   */
  @Nullable
  TankStorage getFluidCapability();

  /**
   * Called when the tank adds or removes a fluid to notify listeners
   * @param type   Type of the change
   * @param fluid  Fluid changed, may be empty if multiple fluids change (order change for example)
   */
  default void notifyFluidsChanged(FluidChange type, FluidStack fluid) {}

  /** Simple enum to make {@link #notifyFluidsChanged(FluidChange, FluidStack)} more readible */
  enum FluidChange {
    /** Fluid was added to the tank */
    ADDED,
    /** Fluid size changed */
    CHANGED,
    /** Fluid was removed from the block */
    REMOVED,
    /** Sent client side to signify the bottom most fluid is different */
    ORDER_CHANGED
  }
}
