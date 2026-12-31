package slimeknights.tconstruct.compat.old.client;

//? if <1.17 {
/*import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;

// The renderers of block entities were classes with an argument
public abstract class SimpleBlockEntityRenderer<T extends BlockEntity> extends BlockEntityRenderer<T> {
  protected SimpleBlockEntityRenderer() {
    super(BlockEntityRenderDispatcher.instance);
  }
}
*///?}
