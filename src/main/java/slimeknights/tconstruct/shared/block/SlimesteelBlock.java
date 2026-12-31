package slimeknights.tconstruct.shared.block;

import net.minecraft.world.level.block.SlimeBlock;
import slimeknights.tconstruct.library.utils.StickyBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;

public class SlimesteelBlock extends Block implements StickyBlock {
  public SlimesteelBlock(Properties properties) {
    super(properties);
  }

  @Override
  public boolean isSticky(BlockState state) {
    return false;
  }

  @Override
  public boolean canStickTo(BlockState state, BlockState other) {
    return other.getBlock() instanceof SlimeBlock;
  }

  @Override
  public void fallOn(Level worldIn, /*? if >=1.17 {*/BlockState state, /*?}*/BlockPos pos, Entity entityIn, /*? if >=1.21.5 {*//*double*//*?} else {*/float/*?}*/ fallDistance) {
    if (entityIn.isSuppressingBounce()) {
      super.fallOn(worldIn, /*? if >=1.17 {*/state, /*?}*/pos, entityIn, fallDistance);
    } else {
      entityIn.causeFallDamage(fallDistance, 0.0F/*? if >=1.17 {*/, worldIn.damageSources().fall()/*?}*/);
    }
  }

  //? if >=26.2 {
  /*@Override
  public float getBounceRestitution() {
    // Minecraft bounces the entity
    return 0.75f;
  }
  *///?} else {
  @Override
  public void updateEntityAfterFallOn(BlockGetter worldIn, Entity entity) {
    if (entity.isSuppressingBounce()) {
      super.updateEntityAfterFallOn(worldIn, entity);
    } else {
      Vec3 vector3d = entity.getDeltaMovement();
      if (vector3d.y < 0) {
        double d0 = entity instanceof LivingEntity ? 0.75 : 0.6;
        entity.setDeltaMovement(vector3d.x, -vector3d.y * d0, vector3d.z);
      }
    }
  }
  //?}

  @Override
  protected boolean isPathfindable(BlockState state, PathComputationType type) {
    return false;
  }
}
