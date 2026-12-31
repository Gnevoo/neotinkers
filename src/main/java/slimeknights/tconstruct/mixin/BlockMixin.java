package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import slimeknights.tconstruct.tools.logic.ModifierEvents;

/** Multiplies the experience of blocks depending on the player that breaks them */
@Mixin(Block.class)
public class BlockMixin {
  /** Multiplier for the block being broken, blocks only drop experience in the server thread */
  @Unique
  private static double tconstruct$experienceMultiplier = 1;

  @WrapOperation(
    method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;spawnAfterBreak(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;Z" + /*? if >=26.4 {*//*"Lnet/minecraft/world/entity/Entity;)V"*//*?} else {*/")V"/*?}*/))
  private static void tconstruct$setMultiplier(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience, /*? if >=26.4 {*//*Entity breaker, *//*?}*/Operation<Void> original, BlockState stateArg, Level levelArg, BlockPos posArg, BlockEntity blockEntity, Entity entity) {
    if (entity instanceof Player player) {
      tconstruct$experienceMultiplier = ModifierEvents.getBlockExperienceMultiplier(player);
      try {
        original.call(state, level, pos, tool, dropExperience/*? if >=26.4 {*//*, breaker*//*?}*/);
      } finally {
        tconstruct$experienceMultiplier = 1;
      }
    } else {
      original.call(state, level, pos, tool, dropExperience/*? if >=26.4 {*//*, breaker*//*?}*/);
    }
  }

  @ModifyVariable(method = "popExperience", at = @At("HEAD"), argsOnly = true)
  private int tconstruct$multiplyExperience(int amount) {
    return (int) (amount * tconstruct$experienceMultiplier);
  }
}
