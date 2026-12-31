package slimeknights.tconstruct.tables.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import slimeknights.tconstruct.tables.block.entity.chest.AbstractChestBlockEntity;

import javax.annotation.Nullable;

/**
 * Shared block logic for all chest types
 */
public class ChestBlock extends TabbedTableBlock {
  private static final VoxelShape SHAPE = Shapes.or(
    Block.box(0.0D, 15.0D, 0.0D, 16.0D, 16.0D, 16.0D), //top
    Block.box(1.0D, 3.0D, 1.0D, 15.0D, 16.0D, 15.0D), //middle
    Block.box(0.5D, 0.0D, 0.5D, 2.5D, 15.0D, 2.5D), //leg
    Block.box(13.5D, 0.0D, 0.5D, 15.5D, 15.0D, 2.5D), //leg
    Block.box(13.5D, 0.0D, 13.5D, 15.5D, 15.0D, 15.5D), //leg
    Block.box(0.5D, 0.0D, 13.5D, 2.5D, 15.0D, 15.5D) //leg
                                                        );

  private final BlockEntitySupplier<? extends BlockEntity> blockEntity;
  private final boolean dropsItems;
  public ChestBlock(Properties builder, BlockEntitySupplier<? extends BlockEntity> blockEntity, boolean dropsItems) {
    super(builder);
    this.blockEntity = blockEntity;
    this.dropsItems = dropsItems;
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
    return blockEntity.create(pPos, pState);
  }

  @Override
  public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
    super.setPlacedBy(worldIn, pos, state, placer, stack);
    // check if we also have an inventory

    CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
    if (customData != null) {
      CompoundTag tag = customData.copyTag();
      if (tag.contains("TinkerData", Tag.TAG_COMPOUND)) {
        CompoundTag tinkerData = tag.getCompound("TinkerData");
        BlockEntity te = worldIn.getBlockEntity(pos);
        if (te instanceof AbstractChestBlockEntity chest) {
          chest.readInventory(tinkerData, worldIn.registryAccess());
        }
      }
    }
    //? if <1.20.5 {
    /*// the chest block entity does not read DYED_COLOR in this version, so copy the color on placement
    if (worldIn.getBlockEntity(pos) instanceof slimeknights.tconstruct.tables.block.entity.chest.TinkersChestBlockEntity chest) {
      net.minecraft.world.item.component.DyedItemColor dyed = stack.get(DataComponents.DYED_COLOR);
      if (dyed != null) {
        chest.setColor(dyed.rgb());
      }
    }
    *///?}
  }

  @SuppressWarnings("deprecation")
  @Override
  @Deprecated
  public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  //? if <1.20.5 {
  /*@Override
  public net.minecraft.world.InteractionResult use(BlockState state, Level worldIn, BlockPos pos, Player player, InteractionHand handIn, BlockHitResult hit) {
    ItemInteractionResult itemResult = this.useItemOn(player.getItemInHand(handIn), state, worldIn, pos, player, handIn, hit);
    if (itemResult == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION && handIn == InteractionHand.MAIN_HAND) {
      // the default block interaction, which opens the GUI through InventoryBlock#use in this version
      return super.use(state, worldIn, pos, player, handIn, hit);
    }
    return itemResult.result();
  }
  *///?}

  //? if >=1.20.5 {
  @Override
  //?}
  protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level worldIn, BlockPos pos, Player player, InteractionHand handIn, BlockHitResult hit) {
    BlockEntity te = worldIn.getBlockEntity(pos);
    Inventory playerInventory = player.getInventory();
    //? if >=1.21.5 {
    /*ItemStack heldItem = playerInventory.getSelectedItem();
    *///?} else {
    ItemStack heldItem = playerInventory.getSelected();
    //?}

    if (!heldItem.isEmpty() && te instanceof AbstractChestBlockEntity chest && chest.canInsert(player, heldItem)) {
      ItemStack rest = insertItem(chest.getItemHandler(), heldItem);
      if (rest.isEmpty() || rest.getCount() < heldItem.getCount()) {
        //? if >=1.21.5 {
        /*playerInventory.setSelectedItem(rest);
        *///?} else {
        playerInventory.items.set(playerInventory.selected, rest);
        //?}
        return ItemInteractionResult.SUCCESS;
      }
    }

    // fall through to opening the GUI
    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  }

  //? if >=1.20.3 {
  @Override
  public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
  //?} else {
  /*@Override
  public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
  *///?}
    // chests keeping their inventory in the dropped item lose it in creative as no loot is generated
    // so like a shulker box, drop the same item as the loot table when a creative player breaks a non-empty chest
    if (!dropsItems && !level.isClientSide && player.isCreative() && level instanceof ServerLevel serverLevel
        && level.getBlockEntity(pos) instanceof AbstractChestBlockEntity chest && !chest.getItemHandler().isEmpty()) {
      for (ItemStack stack : Block.getDrops(state, serverLevel, pos, chest/*? if >=26.4 {*//*, player, ItemStack.EMPTY*//*?}*/)) {
        ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
        itemEntity.setDefaultPickUpDelay();
        level.addFreshEntity(itemEntity);
      }
    }
    //? if >=1.20.3 {
    return super.playerWillDestroy(level, pos, state, player);
    //?} else {
    /*super.playerWillDestroy(level, pos, state, player);
    *///?}
  }

  /**
   * Inserts as much of the stack as fits into the container, respecting the slot filters and limits.
   * @param container  Inventory to insert into
   * @param stack      Stack to insert
   * @return  Leftover stack that did not fit
   */
  private static ItemStack insertItem(Container container, ItemStack stack) {
    ItemStack remaining = stack.copy();
    int slots = container.getContainerSize();
    for (int slot = 0; slot < slots && !remaining.isEmpty(); slot++) {
      ItemStack existing = container.getItem(slot);
      int limit = /*? if >=1.20.5 {*/container.getMaxStackSize(remaining)/*?} else {*//*Math.min(container.getMaxStackSize(), remaining.getMaxStackSize())*//*?}*/;
      if (!existing.isEmpty()) {
        if (!ItemStack.isSameItemSameComponents(existing, remaining)) {
          continue;
        }
        limit -= existing.getCount();
      }
      if (limit <= 0) {
        continue;
      }
      int moved = Math.min(remaining.getCount(), limit);
      if (!container.canPlaceItem(slot, remaining.copyWithCount(moved))) {
        continue;
      }
      if (existing.isEmpty()) {
        container.setItem(slot, remaining.copyWithCount(moved));
      } else {
        container.setItem(slot, existing.copyWithCount(existing.getCount() + moved));
      }
      remaining.shrink(moved);
    }
    return remaining;
  }

  @Override
  protected void dropInventoryItems(BlockState state, Level worldIn, BlockPos pos, Container inventory) {
    if (dropsItems) {
      super.dropInventoryItems(state, worldIn, pos, inventory);
    }
  }
}
