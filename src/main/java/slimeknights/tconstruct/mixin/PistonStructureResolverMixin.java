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
  //? if >=1.17 {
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
  //?} else {
  /*@Shadow
  private static boolean isSticky(net.minecraft.world.level.block.Block block) {
    throw new AssertionError();
  }

  // the game only gives the block, and ours do not look at the state
  @ModifyReturnValue(method = "isSticky", at = @At("RETURN"))
  private static boolean tconstruct$isSticky(boolean original, net.minecraft.world.level.block.Block block) {
    return block instanceof StickyBlock sticky ? sticky.isSticky(block.defaultBlockState()) : original;
  }

  @ModifyReturnValue(method = "canStickToEachOther", at = @At("RETURN"))
  private static boolean tconstruct$canStickToEachOther(boolean original, net.minecraft.world.level.block.Block first, net.minecraft.world.level.block.Block second) {
    if (first instanceof StickyBlock || second instanceof StickyBlock) {
      return tconstruct$canStickTo(first, second) && tconstruct$canStickTo(second, first);
    }
    return original;
  }

  private static boolean tconstruct$canStickTo(net.minecraft.world.level.block.Block block, net.minecraft.world.level.block.Block other) {
    return block instanceof StickyBlock sticky ? sticky.canStickTo(block.defaultBlockState(), other.defaultBlockState()) : isSticky(block) || isSticky(other);
  }
  *///?}
}
