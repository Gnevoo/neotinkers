package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.tools.logic.ToolEvents;

/** Applies the break speed modifiers of the player's tool to the destroy progress of a block, see {@link ToolEvents#modifyBreakSpeed(Player, BlockState, BlockPos, float)} */
@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin {
  @ModifyExpressionValue(
    method = "getDestroyProgress",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;)F")
  )
  private float tconstruct$modifyBreakSpeed(float speed, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) Player player, @Local(argsOnly = true) BlockPos pos) {
    return ToolEvents.modifyBreakSpeed(player, state, pos, speed);
  }
}
