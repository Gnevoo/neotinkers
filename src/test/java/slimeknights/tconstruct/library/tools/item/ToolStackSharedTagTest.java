package slimeknights.tconstruct.library.tools.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.Test;
import slimeknights.tconstruct.library.tools.nbt.ToolDataComponents;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.test.TestHelper;

import static org.assertj.core.api.Assertions.assertThat;

/** Tool stacks read the component of the item stack directly, so make sure they never change it in place. It's shared by all copies of the stack */
class ToolStackSharedTagTest extends ToolItemTest {
  private static final ResourceLocation KEY = TestHelper.id("shared_tag");

  @Test
  void reading_keepsComponent() {
    CompoundTag original = ToolDataComponents.getTag(testItemStack);
    ToolStack tool = ToolStack.from(testItemStack);
    tool.getStats();
    tool.getMaterials();
    tool.getModifiers();
    tool.getVolatileData();
    tool.getDamage();
    assertThat(ToolDataComponents.getTag(testItemStack)).isSameAs(original);
  }

  @Test
  void damage_onlyChangesOwnStack() {
    ItemStack copy = testItemStack.copy();
    //? if >=1.20.5
    assertThat(ToolDataComponents.getTag(copy)).isSameAs(ToolDataComponents.getTag(testItemStack));

    ToolStack.from(testItemStack).setDamage(1);
    assertThat(ToolStack.from(testItemStack).getDamage()).isEqualTo(1);
    assertThat(ToolStack.from(copy).getDamage()).isZero();
  }

  @Test
  void persistentData_onlyChangesOwnStack() {
    ItemStack copy = testItemStack.copy();
    ToolStack.from(testItemStack).getPersistentData().putInt(KEY, 5);
    assertThat(ToolStack.from(testItemStack).getPersistentData().getInt(KEY)).isEqualTo(5);
    assertThat(ToolStack.from(copy).getPersistentData().contains(KEY)).isFalse();
  }

  @Test
  void restrictedData_onlyChangesOwnStack() {
    ItemStack copy = testItemStack.copy();
    ToolStack tool = ToolStack.from(testItemStack);
    tool.getRestrictedNBT().putInt("raw_data", 5);
    assertThat(tool.getRestrictedNBT().getInt("raw_data")).isEqualTo(5);
    assertThat(ToolStack.from(copy).getRestrictedNBT().getInt("raw_data")).isZero();
  }

  @Test
  void copyFrom_isIndependent() {
    ToolStack tool = ToolStack.copyFrom(testItemStack);
    tool.setDamage(1);
    assertThat(ToolStack.from(testItemStack).getDamage()).isZero();
  }

  @Test
  void copyStack_isIndependent() {
    ToolStack tool = ToolStack.from(testItemStack);
    ItemStack copy = tool.copyStack(testItemStack);
    ToolStack.from(copy).setDamage(1);
    assertThat(ToolStack.from(testItemStack).getDamage()).isZero();
  }
}
