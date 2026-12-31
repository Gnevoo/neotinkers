package slimeknights.tconstruct.compat;

//? if <1.19.3 {
/*import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenCustomHashSet;
import net.fabricmc.fabric.api.client.itemgroup.FabricItemGroupBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nullable;

// Creative tabs that list their own items, with the methods that Fabric API has since 1.19.3
public final class CreativeTabs {
  private static final List<Tab> TABS = new ArrayList<>();

  private CreativeTabs() {}

  public static Builder builder(ResourceLocation id) {
    return new Builder(id);
  }

  // Adds the items of our tabs to the search
  public static void addToSearch(List<ItemStack> stacks) {
    TABS.forEach(tab -> tab.items.accept(FeatureFlagSet.DEFAULT, new ListOutput(stacks, TabVisibility.SEARCH_TAB_ONLY), false));
  }

  // Everything that the search finds
  public static NonNullList<ItemStack> searchItems() {
    NonNullList<ItemStack> stacks = NonNullList.create();
    for (Item item : Registry.ITEM) {
      item.fillItemCategory(CreativeModeTab.TAB_SEARCH, stacks);
    }
    addToSearch(stacks);
    return stacks;
  }

  // Set that only has one of each item and tag
  public static Set<ItemStack> stackSet() {
    return new ObjectLinkedOpenCustomHashSet<>(new Hash.Strategy<>() {
      @Override
      public int hashCode(@Nullable ItemStack stack) {
        return stack == null ? 0 : 31 * stack.getItem().hashCode() + Objects.hashCode(stack.getTag());
      }

      @Override
      public boolean equals(@Nullable ItemStack first, @Nullable ItemStack second) {
        return first == second || first != null && second != null && first.isEmpty() == second.isEmpty() && ItemStack.isSameItemSameTags(first, second);
      }
    });
  }

  // The experiments of the game do not exist yet
  public enum FeatureFlagSet { DEFAULT }

  public enum TabVisibility { PARENT_AND_SEARCH_TABS, PARENT_TAB_ONLY, SEARCH_TAB_ONLY }

  @FunctionalInterface
  public interface Generator {
    void accept(FeatureFlagSet features, Output output, boolean operator);
  }

  public interface Output {
    void accept(ItemStack stack, TabVisibility visibility);

    default void accept(ItemStack stack) {
      accept(stack, TabVisibility.PARENT_AND_SEARCH_TABS);
    }

    default void accept(ItemLike item, TabVisibility visibility) {
      accept(new ItemStack(item), visibility);
    }

    default void accept(ItemLike item) {
      accept(new ItemStack(item), TabVisibility.PARENT_AND_SEARCH_TABS);
    }
  }

  // Leaves out what is only for the other list
  private record ListOutput(List<ItemStack> stacks, TabVisibility list) implements Output {
    @Override
    public void accept(ItemStack stack, TabVisibility visibility) {
      if (visibility == TabVisibility.PARENT_AND_SEARCH_TABS || visibility == list) {
        stacks.add(stack);
      }
    }
  }

  public record Tab(ResourceLocation id, CreativeModeTab tab, Generator items) {
    public List<ItemStack> stacks() {
      List<ItemStack> stacks = new ArrayList<>();
      items.accept(FeatureFlagSet.DEFAULT, new ListOutput(stacks, TabVisibility.PARENT_TAB_ONLY), false);
      return stacks;
    }
  }

  public static List<Tab> tabs() {
    return Collections.unmodifiableList(TABS);
  }

  public static final class Builder {
    private final ResourceLocation id;
    private Supplier<ItemStack> icon = () -> ItemStack.EMPTY;
    private Generator items = (features, output, operator) -> {};

    private Builder(ResourceLocation id) {
      this.id = id;
    }

    // the tab makes its name with its id, which is the same one
    public Builder title(Component title) {
      return this;
    }

    public Builder icon(Supplier<ItemStack> icon) {
      this.icon = icon;
      return this;
    }

    public Builder displayItems(Generator items) {
      this.items = items;
      return this;
    }

    public CreativeModeTab build() {
      CreativeModeTab tab = FabricItemGroupBuilder.create(id).icon(icon).appendItems(stacks -> items.accept(FeatureFlagSet.DEFAULT, new ListOutput(stacks, TabVisibility.PARENT_TAB_ONLY), false)).build();
      TABS.add(new Tab(id, tab, items));
      return tab;
    }
  }
}
*///?}
