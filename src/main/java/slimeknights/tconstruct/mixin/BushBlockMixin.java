package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
//? if <1.21.5
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.world.block.SlimeDirtBlock;

/** Lets both vanilla and slime plants grow on slime dirt */
@Mixin(/*? if >=1.21.5 {*//*net.minecraft.world.level.block.VegetationBlock*//*?} else {*/BushBlock/*?}*/.class)
public abstract class BushBlockMixin {
  @ModifyReturnValue(method = "canSurvive", at = @At("RETURN"))
  private boolean tconstruct$growOnSlimeDirt(boolean original, BlockState state, LevelReader level, BlockPos pos) {
    return original || level.getBlockState(pos.below()).getBlock() instanceof SlimeDirtBlock;
  }
}
