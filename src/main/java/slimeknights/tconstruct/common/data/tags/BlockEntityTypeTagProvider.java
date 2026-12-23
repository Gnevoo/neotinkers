package slimeknights.tconstruct.common.data.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import slimeknights.mantle.datagen.MantleTags;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;

import java.util.concurrent.CompletableFuture;

@SuppressWarnings("removal")
public class BlockEntityTypeTagProvider extends FabricTagProvider.BlockEntityTypeTagProvider {
  @SuppressWarnings("deprecation")
  public BlockEntityTypeTagProvider(FabricDataOutput packOutput, CompletableFuture<Provider> lookupProvider) {
    super(packOutput, lookupProvider);
  }

  /** Creates a RL for iron chests */
  private static void ironchest(FabricTagBuilder appender, String name) {
    ResourceLocation chest = ResourceLocation.fromNamespaceAndPath("ironchest", name + "_chest");
    appender.addOptional(chest).addOptional(chest.withPrefix("trapped_"));
    if (!"dirt".equals(name)) {
      appender.addOptional(ResourceLocation.fromNamespaceAndPath("ironshulkerbox", name + "_shulker_box"));
    }
  }

  @Override
  protected void addTags(Provider provider) {
    FabricTagBuilder sideInventories = getOrCreateTagBuilder(TinkerTags.TileEntityTypes.SIDE_INVENTORIES);
    sideInventories.add(
      BlockEntityType.CHEST, BlockEntityType.TRAPPED_CHEST, BlockEntityType.BARREL, BlockEntityType.SHULKER_BOX,
      BlockEntityType.DISPENSER, BlockEntityType.DROPPER, BlockEntityType.HOPPER);
    // TODO 1.21: verify if BlockEntityType.CHISELED_BOOKSHELF has fixed the bug where setItem(ItemStack.EMPTY) doesn't work so it can be whitelisted.
    sideInventories.addOptional(ResourceLocation.fromNamespaceAndPath("immersiveengineering", "woodencrate"));
    ironchest(sideInventories, "iron");
    ironchest(sideInventories, "gold");
    ironchest(sideInventories, "diamond");
    ironchest(sideInventories, "copper");
    ironchest(sideInventories, "crystal");
    ironchest(sideInventories, "obsidian");
    ironchest(sideInventories, "dirt");

    // these block entities don't fully sync the fluid to client, so show simplified information
    getOrCreateTagBuilder(MantleTags.BlockEntities.HIDES_GAUGE_AMOUNT).add(TinkerSmeltery.faucet.get(), TinkerSmeltery.channel.get());
  }

  @Override
  public String getName() {
    return "Neo Tinkers' Block Entity Type Tags";
  }
}
