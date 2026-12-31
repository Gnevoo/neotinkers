package slimeknights.tconstruct.mixin.old;

//? if <1.17 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.compat.old.CauldronInteraction;

@Mixin(CauldronBlock.class)
public abstract class OldCauldronMixin {
  @Inject(method = "use", at = @At("HEAD"), cancellable = true)
  private void tconstruct$interact(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
    ItemStack stack = player.getItemInHand(hand);
    if (!stack.isEmpty()) {
      InteractionResult result = (state.getValue(CauldronBlock.LEVEL) > 0 ? CauldronInteraction.WATER : CauldronInteraction.EMPTY)
        .get(stack.getItem()).interact(state, level, pos, player, hand, stack);
      if (result != InteractionResult.PASS) {
        cir.setReturnValue(result);
      }
    }
  }
}
*///?}
