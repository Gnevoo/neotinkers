package slimeknights.tconstruct.mixin.client;

//? if <1.19.3 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.searchtree.SearchRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.compat.CreativeTabs;

// The search only had the items that say their tab, ours come from the lists of the tabs and change with the materials
@Mixin(CreativeModeInventoryScreen.class)
abstract class CreativeModeInventoryScreenMixin {
  @Unique
  private static int tconstruct$searchSize = -1;

  @Inject(method = "init", at = @At("HEAD"))
  private void tconstruct$updateSearch(CallbackInfo ci) {
    NonNullList<ItemStack> stacks = CreativeTabs.searchItems();
    // making the search is slow, so it only happens when the materials gave other items
    if (stacks.size() != tconstruct$searchSize) {
      tconstruct$searchSize = stacks.size();
      //? if <1.19 {
      /^for (SearchRegistry.Key<ItemStack> key : java.util.List.of(SearchRegistry.CREATIVE_NAMES, SearchRegistry.CREATIVE_TAGS)) {
        net.minecraft.client.searchtree.MutableSearchTree<ItemStack> tree = Minecraft.getInstance().getSearchTree(key);
        tree.clear();
        stacks.forEach(tree::add);
        tree.refresh();
      }
      ^///?} else {
      Minecraft.getInstance().populateSearchTree(SearchRegistry.CREATIVE_NAMES, stacks);
      Minecraft.getInstance().populateSearchTree(SearchRegistry.CREATIVE_TAGS, stacks);
      //?}
    }
  }

  @Inject(method = "refreshSearchResults", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;scrollOffs:F"))
  private void tconstruct$showAll(CallbackInfo ci) {
    CreativeModeInventoryScreen screen = (CreativeModeInventoryScreen)(Object)this;
    if (screen.searchBox.getValue().isEmpty()) {
      CreativeTabs.addToSearch(screen.getMenu().items);
    }
  }
}
*///?}
