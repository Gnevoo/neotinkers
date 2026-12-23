package slimeknights.tconstruct.shared;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import slimeknights.mantle.inventory.BaseContainerMenu;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.Sounds;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.events.LivingJumpCallback;
import slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity;
import slimeknights.tconstruct.smeltery.menu.HeatingStructureContainerMenu;
import slimeknights.tconstruct.world.TinkerWorld;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CommonsEvents {
  /** Registers the listeners of events */
  public static void init() {
    LivingJumpCallback.EVENT.register(CommonsEvents::onLivingJump);
    UseBlockCallback.EVENT.register(CommonsEvents::openSpectatorMenu);
  }

  /** Boosts jumps from slimy blocks */
  private static void onLivingJump(LivingEntity entity) {
    // check if we jumped from a slime block
    Level level = entity.level();
    BlockPos pos = entity.blockPosition();
    if (level.isEmptyBlock(pos)) {
      pos = pos.below();
    }
    BlockState state = level.getBlockState(pos);
    Block block = state.getBlock();

    if (TinkerWorld.congealedSlime.contains(block)) {
      bounce(entity, 0.25f);
    } else if (state.is(TinkerTags.Blocks.SLIMY_SOIL)) {
      bounce(entity, 0.06f);
    }
  }

  /** Handles opening our containers as the vanilla logic does not grant TE access */
  private static InteractionResult openSpectatorMenu(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
    if (player.isSpectator()) {
      BlockPos pos = hit.getBlockPos();
      BlockState state = level.getBlockState(pos);
      // only handle our blocks, no guarantee this will work with other mods
      if (TConstruct.MOD_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace())) {
        MenuProvider provider = state.getMenuProvider(level, pos);
        if (provider != null) {
          if (player instanceof ServerPlayer serverPlayer) {
            // smelteries and foundries need the melting slot count in the open data
            if (provider instanceof HeatingStructureBlockEntity structure) {
              HeatingStructureContainerMenu.open(serverPlayer, structure);
            } else {
              serverPlayer.openMenu(provider);
              if (player.containerMenu instanceof BaseContainerMenu<?> menu) {
                menu.syncOnOpen(serverPlayer);
              }
            }
          }
          return InteractionResult.SUCCESS;
        }
      }
    }
    return InteractionResult.PASS;
  }

  private static void bounce(Entity entity, float amount) {
    entity.setDeltaMovement(entity.getDeltaMovement().add(0.0D, amount, 0.0D));
    entity.playSound(Sounds.SLIMY_BOUNCE.getSound(), 0.5f + amount, 1f);
  }
}
