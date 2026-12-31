package slimeknights.tconstruct.world.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import slimeknights.tconstruct.world.TinkerWorld;


public class SlimeTallGrassBlock extends BushBlock {
  //? if >=1.20.3 <26.3 {
  public static final MapCodec<SlimeTallGrassBlock> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
    propertiesCodec(),
    StringRepresentable.fromEnum(FoliageType::values).fieldOf("foliage").forGetter(SlimeTallGrassBlock::getFoliageType)
  ).apply(inst, SlimeTallGrassBlock::new));
  //?}

  private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D);

  @Getter
  private final FoliageType foliageType;
  public SlimeTallGrassBlock(Properties properties, FoliageType foliageType) {
    super(properties);
    this.foliageType = foliageType;
  }

  //? if >=1.21.5 <26.3 {
/*// BushBlock made codec() public in 1.21.5 and narrowed the return type to MapCodec<BushBlock>
@Override
@SuppressWarnings("unchecked")
public MapCodec<BushBlock> codec() {
  return (MapCodec<BushBlock>)(MapCodec<?>)CODEC;
}
*///?} elif >=1.20.3 <1.21.5 {
  @Override
  protected MapCodec<? extends BushBlock> codec() {
    return CODEC;
  }
  //?}

  //? if <1.19 {
  /*@Override
  public OffsetType getOffsetType() {
    return foliageType.isNether() ? OffsetType.XZ : OffsetType.XYZ;
  }
  *///?}

  @Override
  public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  @Override
  protected boolean mayPlaceOn(BlockState state, BlockGetter worldIn, BlockPos pos) {
    Block block = state.getBlock();
    return TinkerWorld.slimeDirt.contains(block) || TinkerWorld.vanillaSlimeGrass.contains(block) || TinkerWorld.earthSlimeGrass.contains(block) || TinkerWorld.skySlimeGrass.contains(block) || TinkerWorld.enderSlimeGrass.contains(block) || TinkerWorld.ichorSlimeGrass.contains(block);
  }
}
