package slimeknights.tconstruct.library.tools.helper;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
//? if >=1.17
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.item.action.ToolActions;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.mining.HarvestEnchantmentsModifierHook;
import slimeknights.tconstruct.library.tools.context.ToolHarvestContext;
import slimeknights.tconstruct.library.tools.definition.module.ToolHooks;
import slimeknights.tconstruct.library.tools.definition.module.aoe.AreaOfEffectIterator.AOEMatchType;
import slimeknights.tconstruct.library.tools.definition.module.mining.IsEffectiveToolHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.utils.BlockSideHitListener;
import slimeknights.tconstruct.library.utils.Util;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Objects;

/**
 * External logic for the ToolCore that handles mining calculations and breaking blocks.
 * TODO: needs big updates
 */
public class ToolHarvestLogic {
  /** If true, one of our tools is breaking blocks. Only used by the server thread. */
  private static boolean breaking = false;

  private ToolHarvestLogic() {}

  /**
   * Gets the amount of damage this tool should take for the given block state
   * @param tool   Tool to check
   * @param state  State to check
   * @return  Damage to deal
   */
  public static int getDamage(IToolStackView tool, Level world, BlockPos pos, BlockState state) {
    if (state.getDestroySpeed(world, pos) == 0 || !tool.hasTag(TinkerTags.Items.HARVEST)) {
      // tools that can shear take damage from instant break for non-fire
      return (!state.is(BlockTags.FIRE) && ModifierUtil.canPerformAction(tool, ToolActions.SHEARS_DIG)) ? 1 : 0;
    }
    // if it lacks the harvest tag, it takes double damage (swords for instance)
    return tool.hasTag(TinkerTags.Items.HARVEST_PRIMARY) ? 1 : 2;
  }

  /**
   * Actually removes a block from the world. Cloned from {@link net.minecraft.server.level.ServerPlayerGameMode}
   * @param tool     Tool used in breaking
   * @param context  Harvest context
   * @return  State the block was removed with, which may differ from the context state after {@link Block#playerWillDestroy}. Null if not removed
   */
  @Nullable
  private static BlockState removeBlock(IToolStackView tool, ToolHarvestContext context) {
    Boolean removed = null;
    if (!tool.isBroken()) {
      for (ModifierEntry entry : tool.getModifierList()) {
        removed = entry.getHook(ModifierHooks.REMOVE_BLOCK).removeBlock(tool, entry, context);
        if (removed != null) {
          break;
        }
      }
    }
    // if not removed by any modifier, remove as vanilla does
    BlockState state = context.getState();
    ServerLevel world = context.getWorld();
    BlockPos pos = context.getPos();
    if (removed == null) {
      // break logic of the block: particles for others, piglin anger, game event, the other half of beds, doors and tall plants
      ServerPlayer player = context.getPlayer();
      if (player != null) {
        //? if >=1.20.3 {
        state = state.getBlock().playerWillDestroy(world, pos, state, player);
        //?} else {
        /*state.getBlock().playerWillDestroy(world, pos, state, player);
        *///?}
      }
      removed = world.removeBlock(pos, false);
    }
    // if removed by anything, finally destroy it
    if (removed) {
      state.getBlock().destroy(world, pos, state);
      return state;
    }
    return null;
  }

  /** Asks other mods if the player may break the block, notifying them if not */
  private static boolean canBreakBlock(ServerLevel world, ServerPlayer player, BlockPos pos, BlockState state) {
    if (/*? if <1.17 {*//*(state.getBlock() instanceof net.minecraft.world.level.block.CommandBlock || state.getBlock() instanceof net.minecraft.world.level.block.StructureBlock || state.getBlock() instanceof net.minecraft.world.level.block.JigsawBlock)*//*?} else {*/state.getBlock() instanceof GameMasterBlock/*?}*/ && !player.canUseGameMasterBlocks()) {
      return false;
    }
    BlockEntity blockEntity = world.getBlockEntity(pos);
    if (PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(world, player, pos, state, blockEntity)) {
      return true;
    }
    PlayerBlockBreakEvents.CANCELED.invoker().onBlockBreakCanceled(world, player, pos, state, blockEntity);
    return false;
  }

  /**
   * Called to break a block using this tool
   * @param tool      Tool instance
   * @param stack     Stack instance for vanilla functions
   * @param context   Harvest context
   * @param approved  If true, other mods already allowed to break this block, so they are not asked again
   * @return  True if broken
   */
  protected static boolean breakBlock(IToolStackView tool, ItemStack stack, ToolHarvestContext context, boolean approved) {
    ServerPlayer player = Objects.requireNonNull(context.getPlayer());
    ServerLevel world = context.getWorld();
    BlockPos pos = context.getPos();
    BlockState state = context.getState();
    if (!approved && !canBreakBlock(world, player, pos, state)) {
      return false;
    }
    // checked after other mods, as these may change the block or the player
    if (player.blockActionRestricted(world, pos, player.gameMode.getGameModeForPlayer())) {
      return false;
    }
    // fetch before removing the block, so it is around for the drops and listeners
    BlockEntity blockEntity = world.getBlockEntity(pos);

    // creative just removes the block
    if (player.isCreative()) {
      BlockState removedState = removeBlock(tool, context);
      if (removedState != null) {
        PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(world, player, pos, removedState, blockEntity);
      }
      return true;
    }

    // determine damage to do
    int damage = getDamage(tool, world, pos, state);

    // remove the block
    boolean canHarvest = context.canHarvest();
    BlockState removedState = removeBlock(tool, context);
    boolean removed = removedState != null;
    if (removed) {
      PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(world, player, pos, removedState, blockEntity);
    }

    // harvest drops, using the state from playerWillDestroy like vanilla (e.g. cracked decorated pots)
    Block block = state.getBlock();
    if (removed && canHarvest) {
      block.playerDestroy(world, player, pos, removedState, blockEntity, stack);
      // Loot generation runs the PROCESS_LOOT modifier hooks via ModifierLootModifier, which builds its own tool stack
      // view from the held stack; the melting modifier uses that view to fill the tool tank. Our view was read before
      // those edits, so resync it here or the hooks and damage below would flush the older data back and undo them.
      if (tool instanceof ToolStack toolStack) {
        toolStack.refreshFromStack();
      }
    }

    // handle modifiers if not broken
    // broken means we are using "empty hand"
    if (removed && !tool.isBroken()) {
      for (ModifierEntry entry : tool.getModifierList()) {
        entry.getHook(ModifierHooks.BLOCK_BREAK).afterBlockBreak(tool, entry, context);
      }
      ToolDamageUtil.damageAnimated(tool, damage, player, EquipmentSlot.MAINHAND);
    }

    return removed;
  }

  /**
   * Breaks a secondary block
   * @param tool      Tool instance
   * @param stack     Stack instance for vanilla functions
   * @param context   Tool harvest context
   * @return true if a block was broken.
   */
  public static boolean breakExtraBlock(IToolStackView tool, ItemStack stack, ToolHarvestContext context) {
    // break the actual block
    if (breakBlock(tool, stack, context, false)) {
      Level world = context.getWorld();
      BlockPos pos = context.getPos();
      // need to send the event to tell the client a block was broken
      // normally this is sent within one of the block breaking hooks that is called on both sides, suppressing the packet being sent to the breaking player
      // we only break the center block client side, so need to send the event directly
      // TODO: in theory, we can use this to reduce the number of sounds playing on breaking a lot of blocks, would require sending a custom packet if we want the particles still
      world.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(context.getState()));
      TinkerNetwork.getInstance().sendVanillaPacket(Objects.requireNonNull(context.getPlayer()), new ClientboundBlockUpdatePacket(world, pos));
      return true;
    }
    return false;
  }

  /**
   * Breaks a block with the tool in the main hand in place of vanilla, along with any extra blocks of the tool.
   * Called by {@link net.minecraft.server.level.ServerPlayerGameMode#destroyBlock(BlockPos)} once other mods allowed to break it.
   * @param player  Player instance
   * @param pos     Position to break
   * @return  True if the block break is overridden.
   */
  public static boolean handleBlockBreak(ServerPlayer player, BlockPos pos) {
    ItemStack stack = player.getMainHandItem();
    // listeners of our own breaks may break more blocks, these are not to be expanded again
    if (breaking || !stack.is(TinkerTags.Items.HARVEST)) {
      return false;
    }
    breaking = true;
    try {
      breakMainBlock(stack, player, pos);
      return true;
    } finally {
      breaking = false;
    }
  }

  /** Breaks the block targeted by the player */
  private static void breakMainBlock(ItemStack stack, ServerPlayer player, BlockPos pos) {
    // if broken, clear the item stack temporarily then break
    ToolStack tool = ToolStack.from(stack);
    Direction sideHit = BlockSideHitListener.getSideHit(player);
    ServerLevel world = player.serverLevel();
    BlockState state = world.getBlockState(pos);
    if (tool.isBroken()) {
      // no harvest context
      player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
      ToolHarvestContext context = new ToolHarvestContext(world, player, state, pos, sideHit,
        !player.isCreative() && player.hasCorrectToolForDrops(state), false);
      breakBlock(tool, ItemStack.EMPTY, context, true);
      player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    } else {
      // run standard breaking logic
      runBlockBreak(stack, tool, state, pos, sideHit, player, null);
    }
  }

  /**
   * Called serverside to break a block and run all relevant hooks
   * @param stack    Stack used for breaking
   * @param tool     Tool for the stack
   * @param pos      Position being broken
   * @param sideHit  Side of the block being broken
   * @param player   Player breaking the block
   * @return Number of blocks broken
   */
  public static int runBlockBreak(ItemStack stack, IToolStackView tool, BlockState state, BlockPos pos, Direction sideHit, ServerPlayer player, @Nullable Projectile projectile) {
    // create contexts
    ServerLevel world = player.serverLevel();

    // add in harvest info
    // must not be broken, and the tool definition must be effective
    ToolHarvestContext context = new ToolHarvestContext(world, player, projectile, state, pos, sideHit,
                                                        !player.isCreative() && player.hasCorrectToolForDrops(state),
                                                        IsEffectiveToolHook.isEffective(tool, state));
    // tell modifiers we are about to harvest, lets them add for instance modifiers conditioned on harvesting
    for (ModifierEntry entry : tool.getModifierList()) {
      entry.getHook(ModifierHooks.BLOCK_HARVEST).startHarvest(tool, entry, context);
    }
    // let armor change enchantments
    // TODO: should we have a hook for non-enchantment armor responses?
    ItemEnchantments originalEnchantments = HarvestEnchantmentsModifierHook.updateHarvestEnchantments(tool, stack, context);
    // need to calculate the iterator before we break the block, as we need the reference hardness from the center
    UseOnContext useContext = new UseOnContext(world, player, InteractionHand.MAIN_HAND, stack, Util.createTraceResult(pos, sideHit, false));
    Iterable<BlockPos> extraBlocks = context.isEffective() ? tool.getHook(ToolHooks.AOE_ITERATOR).getBlocks(tool, useContext, state, AOEMatchType.BREAKING) : Collections.emptyList();

    // actually break the block, run AOE if successful
    int harvested = 0;
    // vanilla already asked other mods about the block targeted by the player, but nobody did for projectiles
    if (breakBlock(tool, stack, context, projectile == null)) {
      harvested += 1;
      for (BlockPos extraPos : extraBlocks) {
        BlockState extraState = world.getBlockState(extraPos);
        // prevent calling that stuff for air blocks, could lead to unexpected behaviour since it fires events
        // this should never actually happen, but just in case some AOE is odd
        if (!extraState.isAir()) {
          // prevent mutable position leak, breakBlock has a few places wanting immutable
          if (breakExtraBlock(tool, stack, context.forPosition(extraPos.immutable(), extraState))) {
            harvested += 1;
          }
        }
      }
    }
    // restore the enchantments harvest changed
    if (originalEnchantments != null) {
      HarvestEnchantmentsModifierHook.restoreEnchantments(stack, originalEnchantments);
    }
    // alert modifiers we finished harvesting. Always run even if we broke nothing as it's important for cleanup
    for (ModifierEntry entry : tool.getModifierList()) {
      entry.getHook(ModifierHooks.BLOCK_HARVEST).finishHarvest(tool, entry, context, harvested);
    }
    return harvested;
  }

  /** Handles {@link net.minecraft.world.item.Item#mineBlock(net.minecraft.world.item.ItemStack, net.minecraft.world.level.Level, net.minecraft.world.level.block.state.BlockState, net.minecraft.core.BlockPos, net.minecraft.world.entity.LivingEntity)} for modifiable items */
  public static boolean mineBlock(ItemStack stack, Level worldIn, BlockState state, BlockPos pos, LivingEntity entityLiving) {
    if (!stack.is(TinkerTags.Items.HARVEST)) {
      return false;
    }
    ToolStack tool = ToolStack.from(stack);
    if (tool.isBroken()) {
      return false;
    }

    if (worldIn instanceof ServerLevel level) {
      // must not be broken, and the tool definition must be effective
      boolean isEffective = IsEffectiveToolHook.isEffective(tool, state);
      ToolHarvestContext context = new ToolHarvestContext(level, entityLiving, state, pos, Direction.UP, true, isEffective);
      for (ModifierEntry entry : tool.getModifierList()) {
        entry.getHook(ModifierHooks.BLOCK_BREAK).afterBlockBreak(tool, entry, context);
      }
      ToolDamageUtil.damageAnimated(tool, ToolHarvestLogic.getDamage(tool, worldIn, pos, state), entityLiving, EquipmentSlot.MAINHAND);
    }

    return true;
  }
}
