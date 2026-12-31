package slimeknights.tconstruct.compat;

//? if <1.18 {
/*import com.google.common.collect.Multimap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

// Methods of the items that depend on the stack, which the Fabric API has since 1.18
public interface OldFabricItem {
  private Item self() {
    return (Item) this;
  }

  default Multimap<Attribute,AttributeModifier> getAttributeModifiers(ItemStack stack, EquipmentSlot slot) {
    return self().getDefaultAttributeModifiers(slot);
  }

  default boolean isSuitableFor(ItemStack stack, BlockState state) {
    return self().isCorrectToolForDrops(state);
  }

  default ItemStack getRecipeRemainder(ItemStack stack) {
    return self().hasCraftingRemainingItem() ? new ItemStack(self().getCraftingRemainingItem()) : ItemStack.EMPTY;
  }

  static ItemStack remainder(ItemStack stack) {
    Item item = stack.getItem();
    if (item instanceof OldFabricItem fabric) {
      return fabric.getRecipeRemainder(stack);
    }
    return item.hasCraftingRemainingItem() ? new ItemStack(item.getCraftingRemainingItem()) : ItemStack.EMPTY;
  }
}
*///?}
