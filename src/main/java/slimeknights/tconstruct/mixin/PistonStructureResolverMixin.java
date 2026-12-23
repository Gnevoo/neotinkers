package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.utils.StickyBlock;

/** Makes pistons support {@link StickyBlock} */
@Mixin(PistonStructureResolver.class)
public abstract class PistonStructureResolverMixin {
  @Shadow
  private static boolean isSticky(BlockState state) {
    throw new AssertionError();
  }

  @ModifyReturnValue(method = "isSticky", at = @At("RETURN"))
  private static boolean tconstruct$isSticky(boolean original, BlockState state) {
    return state.getBlock() instanceof StickyBlock block ? block.isSticky(state) : original;
  }

  @ModifyReturnValue(method = "canStickToEachOther", at = @At("RETURN"))
  private static boolean tconstruct$canStickToEachOther(boolean original, BlockState first, BlockState second) {
    if (first.getBlock() instanceof StickyBlock || second.getBlock() instanceof StickyBlock) {
      return tconstruct$canStickTo(first, second) && tconstruct$canStickTo(second, first);
    }
    return original;
  }

  /** Checks if the first block accepts sticking to the second. Vanilla blocks accept anything as long as one of them is sticky. */
  private static boolean tconstruct$canStickTo(BlockState state, BlockState other) {
    return state.getBlock() instanceof StickyBlock block ? block.canStickTo(state, other) : isSticky(state) || isSticky(other);
  }
}
