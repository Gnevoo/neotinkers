package slimeknights.tconstruct.fixture;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import slimeknights.tconstruct.test.TestHelper;
import slimeknights.tconstruct.tools.stats.HandleMaterialStats;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;
import slimeknights.tconstruct.tools.stats.StatlessMaterialStats;

public class MaterialItemFixture {

  public static ToolPartItem MATERIAL_ITEM, MATERIAL_ITEM_2, MATERIAL_ITEM_HEAD, MATERIAL_ITEM_HANDLE, MATERIAL_ITEM_EXTRA;

  private MaterialItemFixture() {
  }

  private static boolean init = false;
  public static void init() {
    if (init) {
      return;
    }
    init = true;
    MATERIAL_ITEM = new ToolPartItem(TestHelper.itemProperties("test_material"), MaterialStatsFixture.STATS_TYPE);
    MATERIAL_ITEM_2 = new ToolPartItem(TestHelper.itemProperties("test_material_2"), MaterialStatsFixture.STATS_TYPE_2);
    MATERIAL_ITEM_HEAD = new ToolPartItem(TestHelper.itemProperties("test_head"), HeadMaterialStats.ID);
    MATERIAL_ITEM_HANDLE = new ToolPartItem(TestHelper.itemProperties("test_handle"), HandleMaterialStats.ID);
    MATERIAL_ITEM_EXTRA = new ToolPartItem(TestHelper.itemProperties("test_extra"), StatlessMaterialStats.BINDING.getIdentifier());
    Registry.register(BuiltInRegistries.ITEM, TestHelper.id("test_material"), MATERIAL_ITEM);
    Registry.register(BuiltInRegistries.ITEM, TestHelper.id("test_material_2"), MATERIAL_ITEM_2);
    Registry.register(BuiltInRegistries.ITEM, TestHelper.id("test_head"), MATERIAL_ITEM_HEAD);
    Registry.register(BuiltInRegistries.ITEM, TestHelper.id("test_handle"), MATERIAL_ITEM_HANDLE);
    Registry.register(BuiltInRegistries.ITEM, TestHelper.id("test_extra"), MATERIAL_ITEM_EXTRA);
    slimeknights.tconstruct.test.BaseMcTest.bindComponents();
  }
}
