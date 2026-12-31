package slimeknights.tconstruct.library.utils;

//? if >=26.1 {
/*import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Optional;

/^* Helpers for the changes to items in newer versions of Minecraft ^/
public class ItemCompat {
  private ItemCompat() {}

  /^* Gets the item left behind after crafting with the given stack, empty if there is none ^/
  public static ItemStack getRemainder(ItemStack stack) {
    ItemStackTemplate remainder = stack.getCraftingRemainder();
    return remainder == null ? ItemStack.EMPTY : remainder.create();
  }

  /^* Gets what the stack changes in a component: null if it does not touch it, empty if it removes it ^/
  @Nullable
  @SuppressWarnings("unchecked")
  public static <T> Optional<T> getPatched(ItemStack stack, DataComponentType<T> type) {
    /^? if >=26.3 {^/
    /^net.minecraft.core.component.DataComponentPatch.SplitResult split = stack.getComponentsPatch().split();
    if (split.removed().contains(type)) {
      return Optional.empty();
    }
    T value = split.added().get(type);
    return value == null ? null : Optional.of(value);
    ^//^?} else {^/
    for (Map.Entry<DataComponentType<?>,Optional<?>> entry : stack.getComponentsPatch().entrySet()) {
      if (entry.getKey() == type) {
        return (Optional<T>) entry.getValue();
      }
    }
    return null;
    /^?}^/
  }

  /^* Gets the tool of the loot context, null if there is none ^/
  @Nullable
  public static ItemStack getTool(LootContext context) {
    ItemInstance tool = context./^? if >=26.3 {^//^getOptional^//^?} else {^/getOptionalParameter/^?}^/(LootContextParams.TOOL);
    if (tool instanceof ItemStackTemplate template) {
      return template.create();
    }
    return (ItemStack) tool;
  }
}
*///?}
