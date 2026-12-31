package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Map;

// What the items do in a cauldron, as the game has since 1.17. OldCauldronMixin asks it first
public interface CauldronInteraction {
  Map<Item,CauldronInteraction> EMPTY = newMap();
  Map<Item,CauldronInteraction> WATER = newMap();

  InteractionResult interact(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack);

  private static Map<Item,CauldronInteraction> newMap() {
    Object2ObjectOpenHashMap<Item,CauldronInteraction> map = new Object2ObjectOpenHashMap<>();
    map.defaultReturnValue((state, level, pos, player, hand, stack) -> InteractionResult.PASS);
    return map;
  }
}
*///?}
