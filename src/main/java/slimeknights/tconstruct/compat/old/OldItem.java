package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import slimeknights.mantle.compat.item.StackedItem;

// Methods that the items have since 1.17
public interface OldItem extends StackedItem {
  default boolean isBarVisible(ItemStack stack) {
    return stack.isDamaged();
  }

  default int getBarWidth(ItemStack stack) {
    return Math.round(13f - stack.getDamageValue() * 13f / stack.getMaxDamage());
  }

  default int getBarColor(ItemStack stack) {
    float max = stack.getMaxDamage();
    return Mth.hsvToRgb(Math.max(0f, (max - stack.getDamageValue()) / max) / 3f, 1f, 1f);
  }

  default void onDestroyed(ItemEntity entity) {}

  default boolean canFitInsideContainerItems() {
    return !((Item) this instanceof BlockItem item && item.getBlock() instanceof ShulkerBoxBlock);
  }
}
*///?}
