package slimeknights.tconstruct.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.modifiers.ModifierManager;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.tools.item.IModifiable;

/** Tests that the data packs of the mod load completely */
public class DataGameTests implements FabricGameTest {
  private static void assertRecipes(GameTestHelper helper, RecipeType<?> type, int minimum) {
    long count = helper.getLevel().getRecipeManager().getRecipes().stream().filter(recipe -> recipe.value().getType() == type).count();
    helper.assertTrue(count >= minimum, "Only " + count + " recipes of type " + type);
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void recipesLoad(GameTestHelper helper) {
    assertRecipes(helper, TinkerRecipeTypes.MELTING.get(), 100);
    assertRecipes(helper, TinkerRecipeTypes.CASTING_TABLE.get(), 100);
    assertRecipes(helper, TinkerRecipeTypes.CASTING_BASIN.get(), 20);
    assertRecipes(helper, TinkerRecipeTypes.ALLOYING.get(), 5);
    assertRecipes(helper, TinkerRecipeTypes.PART_BUILDER.get(), 10);
    assertRecipes(helper, TinkerRecipeTypes.TINKER_STATION.get(), 100);
    assertRecipes(helper, TinkerRecipeTypes.MATERIAL.get(), 20);
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void materialsAndModifiersLoad(GameTestHelper helper) {
    helper.assertTrue(MaterialRegistry.isFullyLoaded(), "Materials are not loaded");
    int materials = MaterialRegistry.getMaterials().size();
    helper.assertTrue(materials >= 30, "Only " + materials + " materials");
    long modifiers = ModifierManager.INSTANCE.getAllValues().count();
    helper.assertTrue(modifiers >= 150, "Only " + modifiers + " modifiers");
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void allToolsHaveDefinitions(GameTestHelper helper) {
    for (Item item : BuiltInRegistries.ITEM) {
      if (item instanceof IModifiable tool && BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(TConstruct.MOD_ID)) {
        helper.assertTrue(tool.getToolDefinition().isDataLoaded(), "No definition for " + item);
      }
    }
    helper.succeed();
  }

  /** The game closes if a tab lists an item twice */
  @GameTest(template = EMPTY_STRUCTURE)
  public void creativeTabsBuild(GameTestHelper helper) {
    var parameters = new CreativeModeTab.ItemDisplayParameters(helper.getLevel().enabledFeatures(), true, helper.getLevel().registryAccess());
    for (CreativeModeTab tab : BuiltInRegistries.CREATIVE_MODE_TAB) {
      if (BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab).getNamespace().equals(TConstruct.MOD_ID)) {
        tab.buildContents(parameters);
        helper.assertFalse(tab.getDisplayItems().isEmpty(), "Empty tab " + tab.getDisplayName().getString());
      }
    }
    helper.succeed();
  }

  /** The game closes if a block creates a block entity whose type does not list the block */
  @GameTest(template = EMPTY_STRUCTURE)
  public void blockEntitiesAcceptTheirBlocks(GameTestHelper helper) {
    BlockPos pos = helper.absolutePos(BlockPos.ZERO);
    for (Block block : BuiltInRegistries.BLOCK) {
      if (block instanceof EntityBlock entityBlock && BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(TConstruct.MOD_ID)) {
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
          BlockEntity blockEntity = entityBlock.newBlockEntity(pos, state);
          helper.assertTrue(blockEntity == null || blockEntity.getType().isValid(state), "Invalid block entity for " + state);
        }
      }
    }
    helper.succeed();
  }
}
