package slimeknights.tconstruct.mixin.old;

//? if <1.17 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.compat.old.OldItemStack;
import slimeknights.tconstruct.compat.old.OldTools;

// before the one of Fabric, which returns its own result right after
@Mixin(value = ItemStack.class, priority = 500)
public abstract class OldItemStackMixin implements OldItemStack {
  @Shadow
  public abstract Item getItem();

  @ModifyReturnValue(method = "getDestroySpeed", at = @At("RETURN"))
  private float tconstruct$getDestroySpeed(float original, BlockState state) {
    return OldTools.getDestroySpeed(getItem(), state, original);
  }

  @ModifyReturnValue(method = "isCorrectToolForDrops", at = @At("RETURN"))
  private boolean tconstruct$isCorrectToolForDrops(boolean original, BlockState state) {
    return OldTools.isCorrectToolForDrops(getItem(), state, original);
  }
}
*///?}
