package slimeknights.tconstruct.smeltery.block.component;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.fluid.FluidTransferHelper;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.library.utils.NBTTags;
import slimeknights.tconstruct.smeltery.block.entity.ITankBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.component.TankBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.component.TankBlockEntity.ITankBlock;
import slimeknights.tconstruct.smeltery.item.TankItem;

import javax.annotation.Nullable;
import java.util.Locale;
import java.util.function.ToIntFunction;

public class SearedTankBlock extends SearedBlock implements ITankBlock, EntityBlock {
  public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);
  public static final ToIntFunction<BlockState> LIGHT_GETTER = state -> state.getValue(SearedTankBlock.LIGHT);

  private final int capacity;
  public SearedTankBlock(Properties properties, int capacity, PushReaction pushReaction) {
    super(properties/*? if >=1.20 {*/.pushReaction(pushReaction)/*?}*/, true);
    this.capacity = capacity;
    /*? if <1.20 {*//*this.pushReaction = pushReaction;*//*?}*/
    registerDefaultState(defaultBlockState().setValue(LIGHT, 0));
  }

  //? if <1.20 {
  /*private final PushReaction pushReaction;

  @Override
  public PushReaction getPistonPushReaction(BlockState state) {
    return pushReaction;
  }
  *///?}

  @Override
  public int getCapacity() {
    return capacity;
  }

  public SearedTankBlock(Properties properties, int capacity) {
    this(properties, capacity, PushReaction.BLOCK);
  }

  @Override
  protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(LIGHT);
  }

  @Deprecated
  @Override
  public float getShadeBrightness(BlockState state, BlockGetter worldIn, BlockPos pos) {
    return 1.0F;
  }

  @Override
  @Nullable
  public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
    return new TankBlockEntity(pPos, pState, this);
  }

  //? if <1.20.5 {
  /*@Override
  public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
    if (hand == InteractionHand.MAIN_HAND) {
      return this.useWithoutItem(state, world, pos, player, hit);
    }
    return InteractionResult.PASS;
  }
  *///?}

  //? if >=1.20.5 {
  @Override
  //?}
  protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
    if (FluidTransferHelper.interactWithTank(world, pos, player, InteractionHand.MAIN_HAND, hit)) {
      return InteractionResult.SUCCESS;
    }
    //? if >=1.20.5 {
    return super.useWithoutItem(state, world, pos, player, hit);
    //?} else {
    /*return InteractionResult.PASS;
    *///?}
  }

  /** Helper for setting the light level on placement */
  public static BlockState setLightLevel(BlockState state, BlockPlaceContext context) {
    ItemStack stack = context.getItemInHand();
    FluidStack fluid = TankItem.getTank(stack).getFluid();
    if (!fluid.isEmpty()) {
      state = state.setValue(LIGHT, FluidVariantAttributes.getLuminance(fluid.toVariant()));
    }
    return state;
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return setLightLevel(this.defaultBlockState(), context);
  }

  @Override
  public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
    CompoundTag nbt = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    if (nbt.contains(NBTTags.TANK) && world.getBlockEntity(pos) instanceof TankBlockEntity tank) {
      tank.updateTank(nbt.getCompound(NBTTags.TANK));
    }
    super.setPlacedBy(world, pos, state, placer, stack);
  }

  @Deprecated
  @Override
  public boolean hasAnalogOutputSignal(BlockState state) {
    return true;
  }

  @Deprecated
  @Override
  public int getAnalogOutputSignal(BlockState blockState, Level worldIn, BlockPos pos/*? if >=1.21.9 {*//*, net.minecraft.core.Direction direction*//*?}*/) {
    return ITankBlockEntity.getComparatorInputOverride(worldIn, pos);
  }

  @Override
  public ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state/*? if >=1.21.4 {*//*, boolean includeData*//*?} else {*//*?}*/) {
    return ITankBlockEntity.getCloneItemStack(new ItemStack(this), world, pos);
  }

  public enum TankType implements StringRepresentable {
    FUEL_TANK(TankBlockEntity.DEFAULT_CAPACITY),
    FUEL_GAUGE(TankBlockEntity.DEFAULT_CAPACITY),
    INGOT_TANK(FluidValues.INGOT * 48),
    INGOT_GAUGE(FluidValues.INGOT * 48);

    private final int capacity;

    TankType(int capacity) {
      this.capacity = capacity;
    }

    public int getCapacity() {
      return capacity;
    }

    @Override
    public String getSerializedName() {
      return this.toString().toLowerCase(Locale.US);
    }
  }
}
