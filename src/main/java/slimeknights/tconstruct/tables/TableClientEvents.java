package slimeknights.tconstruct.tables;

import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.entity.BlockEntity;
import slimeknights.mantle.client.render.InventoryBlockEntityRenderer;
import slimeknights.tconstruct.shared.block.entity.TableBlockEntity;
import slimeknights.tconstruct.tables.block.entity.chest.TinkersChestBlockEntity;
import slimeknights.tconstruct.tables.client.inventory.CraftingStationScreen;
import slimeknights.tconstruct.tables.client.inventory.ModifierWorktableScreen;
import slimeknights.tconstruct.tables.client.inventory.PartBuilderScreen;
import slimeknights.tconstruct.tables.client.inventory.TinkerChestScreen;
import slimeknights.tconstruct.tables.client.inventory.TinkerStationScreen;
import slimeknights.tconstruct.tables.item.TinkersChestBlockItem;

/**
 * Client setup of Tinkers' tables
 */
public class TableClientEvents {
  /** Registers the block entity renderers, screens and colors */
  public static void init() {
    BlockEntityRendererProvider<TableBlockEntity/*? if >=1.21.9 {*//*, slimeknights.mantle.client.render.DirectBlockEntityRenderer.State<TableBlockEntity>*//*?}*/> tableRenderer = InventoryBlockEntityRenderer::new;
    BlockEntityRenderers.register(TinkerTables.craftingStationTile.get(), tableRenderer);
    BlockEntityRenderers.register(TinkerTables.tinkerStationTile.get(), tableRenderer);
    BlockEntityRenderers.register(TinkerTables.modifierWorktableTile.get(), tableRenderer);
    BlockEntityRenderers.register(TinkerTables.partBuilderTile.get(), tableRenderer);

    MenuScreens.register(TinkerTables.craftingStationContainer.get(), CraftingStationScreen::new);
    MenuScreens.register(TinkerTables.tinkerStationContainer.get(), TinkerStationScreen::new);
    MenuScreens.register(TinkerTables.partBuilderContainer.get(), PartBuilderScreen::new);
    MenuScreens.register(TinkerTables.modifierWorktableContainer.get(), ModifierWorktableScreen::new);
    MenuScreens.register(TinkerTables.tinkerChestContainer.get(), TinkerChestScreen::new);

    ColorProviderRegistry.BLOCK.register((state, world, pos, index) -> {
      if (world != null && pos != null) {
        BlockEntity te = world.getBlockEntity(pos);
        if (te instanceof TinkersChestBlockEntity chest) {
          return chest.getColor();
        }
      }
      return -1;
    }, TinkerTables.tinkersChest.get());

    ColorProviderRegistry.ITEM.register((stack, index) -> TinkersChestBlockItem.getColor(stack), TinkerTables.tinkersChest.asItem());
  }
}
