package slimeknights.tconstruct.smeltery.block;

import slimeknights.tconstruct.library.utils.PathTypeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.util.CombatHelper;
import slimeknights.tconstruct.common.TinkerDamageTypes;
import slimeknights.tconstruct.shared.block.KnightMetalBlock;

/** Combination of {@link FluidCannonBlock} with {@link KnightMetalBlock} */
public class KnightMetalFluidCannonBlock extends FluidCannonBlock implements PathTypeBlock {
  public KnightMetalFluidCannonBlock(Properties properties, int capacity, float power, float velocity, float inaccuracy) {
    super(properties, capacity, power, velocity, inaccuracy);
  }

  @Override
  public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
    return KnightMetalBlock.SHAPE;
  }

  @Nullable
  @Override
  public PathType getPathType(BlockState state) {
    return PathType.DAMAGE_OTHER;
  }

  //? if >=1.21.9 {
  /*@Override
  public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier applier, boolean flag) {
    entity.hurt(CombatHelper.damageSource(level, TinkerDamageTypes.KNIGHTMETAL), KnightMetalBlock.BLOCK_DAMAGE);
  }
  *///?} elif >=1.21.5 {
  /*@Override
  public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier applier) {
    entity.hurt(CombatHelper.damageSource(level, TinkerDamageTypes.KNIGHTMETAL), KnightMetalBlock.BLOCK_DAMAGE);
  }
  *///?} else {
  @Override
  public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
    entity.hurt(CombatHelper.damageSource(level, TinkerDamageTypes.KNIGHTMETAL), KnightMetalBlock.BLOCK_DAMAGE);
  }
  //?}
}
