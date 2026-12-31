package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.compat.tag.TagKey;
import java.util.Map;
import java.util.function.BiConsumer;

// Tags that the game has since 1.17. The tools of the game say which blocks are in them, so the blocks of other mods are too
public final class OldBlockTags {
  private OldBlockTags() {}

  public static final TagKey<Block> MINEABLE_WITH_AXE = tag("mineable/axe");
  public static final TagKey<Block> MINEABLE_WITH_HOE = tag("mineable/hoe");
  public static final TagKey<Block> MINEABLE_WITH_PICKAXE = tag("mineable/pickaxe");
  public static final TagKey<Block> MINEABLE_WITH_SHOVEL = tag("mineable/shovel");
  public static final TagKey<Block> NEEDS_DIAMOND_TOOL = tag("needs_diamond_tool");
  public static final TagKey<Block> NEEDS_IRON_TOOL = tag("needs_iron_tool");
  public static final TagKey<Block> NEEDS_STONE_TOOL = tag("needs_stone_tool");
  public static final TagKey<Block> DIRT = tag("dirt");

  private static TagKey<Block> tag(String name) {
    return TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(name));
  }

  // Finds the tags of every block
  public static void collect(BiConsumer<ResourceLocation,ResourceLocation> add) {
    Map<TagKey<Block>,Item> tools = Map.of(MINEABLE_WITH_AXE, Items.NETHERITE_AXE, MINEABLE_WITH_HOE, Items.NETHERITE_HOE,
      MINEABLE_WITH_PICKAXE, Items.NETHERITE_PICKAXE, MINEABLE_WITH_SHOVEL, Items.NETHERITE_SHOVEL);
    for (Map.Entry<TagKey<Block>,Item> entry : tools.entrySet()) {
      ItemStack tool = new ItemStack(entry.getValue());
      for (Block block : Registry.BLOCK) {
        if (entry.getValue().getDestroySpeed(tool, block.defaultBlockState()) > 1f) {
          add.accept(entry.getKey().location(), Registry.BLOCK.getKey(block));
        }
      }
    }
    for (Block block : Registry.BLOCK) {
      BlockState state = block.defaultBlockState();
      if (state.requiresCorrectToolForDrops() && !Items.WOODEN_PICKAXE.isCorrectToolForDrops(state)) {
        TagKey<Block> needed = Items.STONE_PICKAXE.isCorrectToolForDrops(state) ? NEEDS_STONE_TOOL
          : Items.IRON_PICKAXE.isCorrectToolForDrops(state) ? NEEDS_IRON_TOOL
          : Items.DIAMOND_PICKAXE.isCorrectToolForDrops(state) ? NEEDS_DIAMOND_TOOL : null;
        if (needed != null) {
          add.accept(needed.location(), Registry.BLOCK.getKey(block));
        }
      }
    }
  }
}
*///?}
