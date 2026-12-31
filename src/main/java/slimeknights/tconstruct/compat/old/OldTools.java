package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.compat.tag.TagKey;
import slimeknights.tconstruct.TConstruct;
import javax.annotation.Nullable;

// The tools of the game mine our blocks as their tags say. Before 1.17 they only looked at the material of the block
public final class OldTools {
  private OldTools() {}

  // Gets the tag of the blocks that the tool mines, null if it is another thing or the block is not ours
  @Nullable
  private static TagKey<Block> tag(Item tool, BlockState state) {
    if (!(tool instanceof TieredItem) || !TConstruct.MOD_ID.equals(net.minecraft.core.Registry.BLOCK.getKey(state.getBlock()).getNamespace())) {
      return null;
    }
    return tool instanceof PickaxeItem ? OldBlockTags.MINEABLE_WITH_PICKAXE : tool instanceof AxeItem ? OldBlockTags.MINEABLE_WITH_AXE
      : tool instanceof ShovelItem ? OldBlockTags.MINEABLE_WITH_SHOVEL : tool instanceof HoeItem ? OldBlockTags.MINEABLE_WITH_HOE : null;
  }

  public static float getDestroySpeed(Item tool, BlockState state, float original) {
    TagKey<Block> tag = tag(tool, state);
    return tag != null && state.is(tag) ? Math.max(original, ((TieredItem)tool).getTier().getSpeed()) : original;
  }

  public static boolean isCorrectToolForDrops(Item tool, BlockState state, boolean original) {
    TagKey<Block> tag = tag(tool, state);
    if (tag == null) {
      return original;
    }
    int needed = state.is(OldBlockTags.NEEDS_DIAMOND_TOOL) ? 3 : state.is(OldBlockTags.NEEDS_IRON_TOOL) ? 2 : state.is(OldBlockTags.NEEDS_STONE_TOOL) ? 1 : 0;
    return !state.requiresCorrectToolForDrops() || state.is(tag) && ((TieredItem)tool).getTier().getLevel() >= needed;
  }
}
*///?}
