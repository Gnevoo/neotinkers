package slimeknights.tconstruct.library.fluid;

/**
 * Whether an effect that consumes fluid runs or only tells how much fluid it would use.
 * Effects change the world, so they cannot rely on a {@link net.fabricmc.fabric.api.transfer.v1.transaction.Transaction} to undo a simulation.
 */
public enum FluidAction {
  EXECUTE,
  SIMULATE;

  public boolean execute() {
    return this == EXECUTE;
  }

  public boolean simulate() {
    return this == SIMULATE;
  }
}
