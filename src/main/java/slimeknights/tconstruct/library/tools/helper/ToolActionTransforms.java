package slimeknights.tconstruct.library.tools.helper;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
//? if <26.3
import net.minecraft.world.item.AxeItem;
//? if <26.3
import net.minecraft.world.item.HoeItem;
//? if >=1.17
import net.minecraft.world.item.HoneycombItem;
//? if <26.3
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import slimeknights.mantle.item.action.ToolAction;
import slimeknights.mantle.item.action.ToolActions;

//? if >=26.3 {
/*import net.minecraft.core.component.BlockTransformer;
import net.minecraft.world.item.component.BlockTransformers;
*///?}

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Changes that tools make to blocks on right click, such as stripping logs or tilling dirt.
 * Reads the same maps as the vanilla tools, so it includes any block that other mods register through the Fabric API.
 */
public final class ToolActionTransforms {
  private ToolActionTransforms() {}

  /** Checks if the action changes the block at the position of the context */
  public static boolean canTransform(BlockState state, UseOnContext context, ToolAction action) {
    //? if >=26.3 {
    /*return find(state, context, action) != null;
    *///?} else {
    if (action == ToolActions.HOE_TILL) {
      return getTilling(state, context) != null;
    }
    return getTransformed(state, action) != null;
    //?}
  }

  /**
   * Changes the block at the position of the context. The block only changes on the server, sounds and tool damage are up to the caller.
   * @return  True if the action changes the block
   */
  public static boolean transform(BlockState state, UseOnContext context, ToolAction action) {
    Level level = context.getLevel();
    //? if >=26.3 {
    /*Transform transform = find(state, context, action);
    if (transform == null) {
      return false;
    }
    BlockState transformed = transform.state;
    BlockPos pos = context.getClickedPos();
    // tilling rooted dirt drops the roots
    if (transform.data != null && transform.data.loot().isPresent() && level instanceof net.minecraft.server.level.ServerLevel server) {
      Block.dropFromBlockInteractLootTable(server, transform.data.loot().get(), pos, state, server.getBlockEntity(pos), context.getItemInHand(), context.getPlayer(),
        (world, stack) -> transform.data.dropStrategy().pop(world, pos, context.getClickedFace(), stack));
    }
    *///?} else {
    if (action == ToolActions.HOE_TILL) {
      Consumer<UseOnContext> tilling = getTilling(state, context);
      if (tilling == null) {
        return false;
      }
      if (!level.isClientSide) {
        tilling.accept(context);
      }
      return true;
    }

    BlockState transformed = getTransformed(state, action);
    if (transformed == null) {
      return false;
    }
    BlockPos pos = context.getClickedPos();
    //?}
    if (action == ToolActions.SHOVEL_DOUSE) {
      CampfireBlock.dowse(/*? if <1.17 {*//*level*//*?} else {*/context.getPlayer(), level/*?}*/, pos, state);
    }
    if (!level.isClientSide) {
      level.setBlock(pos, transformed, Block.UPDATE_ALL_IMMEDIATE);
      level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(context.getPlayer(), transformed));
    }
    return true;
  }

  //? if >=26.3 {
  /*/^* Result of using a tool, with the entry of the game it comes from if any ^/
  private record Transform(BlockState state, @Nullable BlockTransformer.BlockTransformData data) {}

  /^* Finds what the action does to the block, null if it does nothing. All tools read their changes from the same registry ^/
  @Nullable
  private static Transform find(BlockState state, UseOnContext context, ToolAction action) {
    net.minecraft.resources.ResourceKey<BlockTransformer> key;
    BlockTransformer.TransformParticle particle = null;
    if (action == ToolActions.HOE_TILL) {
      key = BlockTransformers.HOE;
    } else if (action == ToolActions.SHOVEL_FLATTEN) {
      key = BlockTransformers.SHOVEL;
    } else if (action == ToolActions.AXE_STRIP) {
      // the changes of the axe are only told apart by their particle
      key = BlockTransformers.AXE;
      particle = BlockTransformer.TransformParticle.NONE;
    } else if (action == ToolActions.AXE_SCRAPE) {
      key = BlockTransformers.AXE;
      particle = BlockTransformer.TransformParticle.SCRAPE;
    } else if (action == ToolActions.AXE_WAX_OFF) {
      key = BlockTransformers.AXE;
      particle = BlockTransformer.TransformParticle.WAX_OFF;
    } else if (action == ToolActions.SHOVEL_DOUSE && state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT)) {
      return new Transform(state.setValue(CampfireBlock.LIT, false), null);
    } else {
      return null;
    }
    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    var transformer = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK_TRANSFORMER).get(key);
    if (transformer.isPresent()) {
      for (BlockTransformer.BlockTransformData data : transformer.get().value().transforms()) {
        if ((particle == null || data.particle() == particle) && !data.disallowedFaces().contains(context.getClickedFace())) {
          BlockState transformed = data.blockStateProvider().value().getOptionalState(level, level.getRandom(), pos);
          if (transformed != null) {
            return new Transform(data.updateFromNeighbors() ? Block.updateFromNeighbourShapes(transformed, level, pos) : transformed, data);
          }
        }
      }
    }
    return null;
  }
  *///?} else {
  /** Gets the action to till the block, null if it cannot be tilled */
  @Nullable
  private static Consumer<UseOnContext> getTilling(BlockState state, UseOnContext context) {
    //? if <1.17 {
    /*BlockState tilled = HoeItem.TILLABLES.get(state.getBlock());
    if (tilled == null || context.getClickedFace() == net.minecraft.core.Direction.DOWN || !context.getLevel().getBlockState(context.getClickedPos().above()).isAir()) {
      return null;
    }
    return ctx -> ctx.getLevel().setBlock(ctx.getClickedPos(), tilled, 11);
    *///?} else {
    Pair<Predicate<UseOnContext>,Consumer<UseOnContext>> tilling = HoeItem.TILLABLES.get(state.getBlock());
    return tilling != null && tilling.getFirst().test(context) ? tilling.getSecond() : null;
    //?}
  }

  /** Gets the state after using the action, null if it does nothing to the block */
  @Nullable
  private static BlockState getTransformed(BlockState state, ToolAction action) {
    if (action == ToolActions.AXE_STRIP) {
      return withProperties(/*? if <1.17 {*//*AxeItem.STRIPABLES*//*?} else {*/AxeItem.STRIPPABLES/*?}*/.get(state.getBlock()), state);
    }
    if (action == ToolActions.AXE_SCRAPE) {
      return WeatheringCopper.getPrevious(state).orElse(null);
    }
    if (action == ToolActions.AXE_WAX_OFF) {
      return withProperties(/*? if <1.17 {*//*WeatheringCopper.WAX_OFF*//*?} else {*/HoneycombItem.WAX_OFF_BY_BLOCK.get()/*?}*/.get(state.getBlock()), state);
    }
    if (action == ToolActions.SHOVEL_FLATTEN) {
      return ShovelItem.FLATTENABLES.get(state.getBlock());
    }
    if (action == ToolActions.SHOVEL_DOUSE && state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT)) {
      return state.setValue(CampfireBlock.LIT, false);
    }
    return null;
  }

  /** Gets the state of the block with the properties it shares with the original */
  @Nullable
  private static BlockState withProperties(@Nullable Block block, BlockState original) {
    return block == null ? null : block.withPropertiesOf(original);
  }
  //?}
}
