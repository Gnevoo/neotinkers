package slimeknights.tconstruct.library.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;

/** Called when a kama tries to harvest a crop */
@FunctionalInterface
public interface ToolHarvestCallback {
  Event<ToolHarvestCallback> EVENT = EventFactory.createArrayBacked(ToolHarvestCallback.class, listeners -> context -> {
    for (ToolHarvestCallback listener : listeners) {
      TriState result = listener.onHarvest(context);
      if (result != TriState.DEFAULT) {
        return result;
      }
    }
    return TriState.DEFAULT;
  });

  /**
   * Called when a kama tries to harvest a crop
   * @param context  Harvest context
   * @return  {@link TriState#TRUE} if you handled the harvest yourself, {@link TriState#FALSE} if the block cannot be harvested, or {@link TriState#DEFAULT} to pass to vanilla logic
   */
  TriState onHarvest(Context context);

  /**
   * Context of a harvest attempt
   * @param stack    Item stack being used
   * @param tool     Tool being used
   * @param context  Item context, note this is the original context, so some information (such as position) may not be accurate
   * @param level    Level the harvest happens in
   * @param state    Block state being harvested
   * @param pos      Position being harvested
   * @param source   Source of the interaction
   */
  record Context(ItemStack stack, IToolStackView tool, UseOnContext context, ServerLevel level, BlockState state, BlockPos pos, InteractionSource source) {
    /**
     * Creates a harvest context, taking the item from the player's slot if there is a player
     * @param tool     Tool being used
     * @param context  Item context, note this is the original context, so some information (such as position) may not be accurate
     * @param level    Level the harvest happens in
     * @param state    Block state being harvested
     * @param pos      Position being harvested
     * @param source   Source of the interaction
     * @return  Harvest context
     */
    public static Context of(IToolStackView tool, UseOnContext context, ServerLevel level, BlockState state, BlockPos pos, InteractionSource source) {
      Player player = context.getPlayer();
      ItemStack stack = player != null ? player.getItemBySlot(source.getSlot(context.getHand())) : context.getItemInHand();
      return new Context(stack, tool, context, level, state, pos, source);
    }

    /** Gets the player performing the harvest, may be null */
    @Nullable
    public Player player() {
      return context.getPlayer();
    }
  }
}
