package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.world.level.BlockGetter;

// Methods that the worlds have since 1.17
public interface OldBlockGetter {
  private BlockGetter self() {
    return (BlockGetter) this;
  }
  // worlds started at 0
  default int getMinBuildHeight() {
    return 0;
  }
}
*///?}
