package slimeknights.tconstruct.library.tools.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;
import slimeknights.mantle.item.action.ToolAction;
import slimeknights.mantle.item.action.ToolActions;

import static org.assertj.core.api.Assertions.assertThat;

public class ToolItemHarvestTest extends ToolItemTest {

  /** Checks if the tool stack can perform the given action */
  private static boolean canPerformAction(ItemStack stack, ToolAction action) {
    return ((DurableToolItem) stack.getItem()).canPerformAction(stack, action);
  }

  @Test
  void getToolTypes_notBroken_ok() {
    assertThat(IsTestItemBroken()).isFalse();
    assertThat(canPerformAction(testItemStack, ToolActions.PICKAXE_DIG)).isTrue();
  }

  @Test
  void getToolTypes_broken_none() {

    breakTool(testItemStack);

    assertThat(IsTestItemBroken()).isTrue();
    assertThat(canPerformAction(testItemStack, ToolActions.PICKAXE_DIG)).isFalse();
  }

  @Test
  void getHarvestLevel_notBroken_ok() {
    assertThat(IsTestItemBroken()).isFalse();
    assertThat(testItemStack.isCorrectToolForDrops(Blocks.STONE.defaultBlockState())).isTrue();
  }

  @Test
  void getHarvestLevel_broken_none() {
    breakTool(testItemStack);
    assertThat(IsTestItemBroken()).isTrue();
    assertThat(testItemStack.isCorrectToolForDrops(Blocks.STONE.defaultBlockState())).isFalse();
  }
}
