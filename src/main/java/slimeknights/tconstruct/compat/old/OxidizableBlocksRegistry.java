package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.library.tools.item.IModifiable;

// Blocks that weather and that the honeycombs keep, the registry that the Fabric API has since 1.17
public final class OxidizableBlocksRegistry {
  private OxidizableBlocksRegistry() {}

  public static void registerOxidizableBlockPair(Block less, Block more) {
    WeatheringCopper.NEXT.put(less, more);
    WeatheringCopper.PREVIOUS.put(more, less);
  }

  public static void registerWaxableBlockPair(Block unwaxed, Block waxed) {
    WeatheringCopper.WAX_ON.put(unwaxed, waxed);
    WeatheringCopper.WAX_OFF.put(waxed, unwaxed);
  }

  // The honeycombs and the axes of the game did nothing to the blocks
  public static void init() {
    UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
      ItemStack held = player.getItemInHand(hand);
      BlockPos pos = hit.getBlockPos();
      BlockState state = level.getBlockState(pos);
      if (player.isSpectator() || !level.mayInteract(player, pos)) {
        return InteractionResult.PASS;
      }
      Block result;
      SoundEvent sound;
      boolean comb = held.getItem() == Items.HONEYCOMB;
      if (comb) {
        result = WeatheringCopper.WAX_ON.get(state.getBlock());
        sound = SoundEvents.HONEY_BLOCK_PLACE;
      } else if (held.getItem() instanceof AxeItem && !(held.getItem() instanceof IModifiable)) {
        result = WeatheringCopper.WAX_OFF.getOrDefault(state.getBlock(), WeatheringCopper.PREVIOUS.get(state.getBlock()));
        sound = SoundEvents.AXE_STRIP;
      } else {
        return InteractionResult.PASS;
      }
      if (result == null) {
        return InteractionResult.PASS;
      }
      level.playSound(player, pos, sound, SoundSource.BLOCKS, 1f, 1f);
      if (!level.isClientSide) {
        level.setBlock(pos, result.withPropertiesOf(state), 11);
        if (!player.abilities.instabuild) {
          if (comb) {
            held.shrink(1);
          } else {
            held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
          }
        }
      }
      return InteractionResult.sidedSuccess(level.isClientSide);
    });
  }
}
*///?}
