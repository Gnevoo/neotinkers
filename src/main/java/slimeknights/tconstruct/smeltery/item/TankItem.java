package slimeknights.tconstruct.smeltery.item;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.fluid.FluidTransferHelper;
import slimeknights.mantle.fluid.tooltip.FluidTooltipHandler;
import slimeknights.mantle.fluid.transfer.FluidContainerTransferManager;
import slimeknights.mantle.fluid.transfer.IFluidContainerTransfer.TransferDirection;
import slimeknights.mantle.fluid.transfer.IFluidContainerTransfer.TransferResult;
import slimeknights.mantle.item.BlockTooltipItem;
import slimeknights.mantle.registration.object.EnumObject;
import slimeknights.mantle.util.CustomDataHelper;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.fluid.FluidTank;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.library.utils.LegacyData;
import slimeknights.tconstruct.library.utils.NBTTags;
import slimeknights.tconstruct.library.utils.TagUtil;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.block.component.SearedTankBlock.TankType;
import slimeknights.tconstruct.smeltery.block.entity.component.TankBlockEntity;

import java.util.List;
import java.util.function.Consumer;

public class TankItem extends BlockTooltipItem /*? if (<1.18.2) || (>=1.19 <1.19.3) {*//*implements slimeknights.tconstruct.compat.OldFabricItem *//*?}*/{
  public static final String FLUID_ID = TConstruct.makeTranslationKey("item", "tank.fluid_id");
  /** Sub-key used by {@link FluidTank} to store the fluid stack within the tank compound */
  private static final String TAG_FLUID = "Fluid";

  private final boolean limitStackSize;
  public TankItem(Block blockIn, Properties builder, boolean limitStackSize) {
    super(blockIn, builder);
    this.limitStackSize = limitStackSize;
  }

  /** Checks if the tank item is filled */
  private static boolean isFilled(ItemStack stack) {
    // has a container if not empty
    //? if >=1.21.5 {
    /*return slimeknights.mantle.util.NbtCompat.contains(CustomDataHelper.read(stack), NBTTags.TANK, Tag.TAG_COMPOUND);
    *///?} else {
    return CustomDataHelper.read(stack).contains(NBTTags.TANK, Tag.TAG_COMPOUND);
    //?}
  }

  /** Updates the max stack size component when a stack-limited tank is filled or emptied */
  private static void updateMaxStackSize(ItemStack stack, boolean filled) {
    //? if >=1.20.5 {
    if (stack.getItem() instanceof TankItem tankItem && tankItem.limitStackSize) {
      stack.set(DataComponents.MAX_STACK_SIZE, filled ? 16 : tankItem.getDefaultMaxStackSize());
    }
    //?}
  }

  //? if <1.20.5 {
  /*/^* Gets the stack size, which the stack asks its item for as there are no components to save it in ^/
  public int getMaxStackSize(ItemStack stack) {
    return limitStackSize && isFilled(stack) ? Math.min(16, getMaxStackSize()) : getMaxStackSize();
  }
  *///?}

  //? if >=1.20.5 {
  /*? if <1.21.9 {*/@Override/*?}*/
  public void verifyComponentsAfterLoad(ItemStack stack) {
    // tank items saved by 1.20.1 hold the fluid in the legacy format
    CustomData data = stack.get(DataComponents.CUSTOM_DATA);
    if (data != null && data/*? if >=1.21.9 {*//*.copyTag()*//*?}*/.contains(NBTTags.TANK)) {
      CompoundTag tag = data.copyTag();
      CompoundTag tank = tag.getCompound(NBTTags.TANK);
      if (LegacyData.isLegacyFluid(tank)) {
        tag.put(NBTTags.TANK, LegacyData.upgradeTank(tank));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      }
      if (limitStackSize && stack.getMaxStackSize() > 16) {
        stack.set(DataComponents.MAX_STACK_SIZE, 16);
      }
    }
  }
  //?} else {
  /*@Override
  public /^? if <1.17 {^//^boolean^//^?} else {^/void/^?}^/ verifyTagAfterLoad(CompoundTag tag) {
    // tank items saved by 1.20.1 hold the fluid in the legacy format
    if (tag.contains(NBTTags.TANK, Tag.TAG_COMPOUND)) {
      CompoundTag tank = tag.getCompound(NBTTags.TANK);
      if (LegacyData.isLegacyFluid(tank)) {
        tag.put(NBTTags.TANK, LegacyData.upgradeTank(tank));
      }
    }
    //? if <1.17
    /^return true;^/
  }
  *///?}

  //? if >=26.1 {
  /*@Override
  public net.minecraft.world.item.ItemStackTemplate getCraftingRemainder(ItemStack stack) {
    return isFilled(stack) ? new net.minecraft.world.item.ItemStackTemplate(this) : null;
  }
  *///?} else {
  @Override
  public ItemStack getRecipeRemainder(ItemStack stack) {
    return isFilled(stack) ? new ItemStack(this) : ItemStack.EMPTY;
  }
  //?}

  //? if >=1.21.5 {
  /*@Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> consumer, TooltipFlag flag) {
    List<Component> list = new java.util.ArrayList<>();
    appendHoverTextList(stack, context, list, flag);
    list.forEach(consumer);
  }
  *///?}
  //? if <1.21.5
  @Override
  public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    if (stack.has(DataComponents.CUSTOM_DATA)) {
      FluidTank tank = getTank(stack);
      if (tank.getFluidAmount() > 0) {
        FluidStack fluid = tank.getFluid();
        tooltip.add(fluid.getHoverName().plainCopy().withStyle(ChatFormatting.GRAY));
        if (flag.isAdvanced()) {
          tooltip.add(Component.translatable(FLUID_ID, Loadables.FLUID.getKey(fluid.getFluid())).withStyle(ChatFormatting.DARK_GRAY));
        }
        FluidTooltipHandler.appendMaterial(fluid, tooltip);
      }
    }
    else {
      //? if >=1.21.5 {
      /*super.appendHoverText(stack, context, net.minecraft.world.item.component.TooltipDisplay.DEFAULT, tooltip::add, flag);
      *///?} else {
      super.appendHoverText(stack, context, tooltip, flag);
      //?}
    }
  }

  /** Checks if the given stack has fluid transfer */
  public static boolean mayHaveFluid(ItemStack stack) {
    return FluidContainerTransferManager.INSTANCE.mayHaveTransfer(stack) || ContainerItemContext.withConstant(stack).find(FluidStorage.ITEM) != null;
  }

  @Override
  public boolean overrideStackedOnOther(ItemStack held, Slot slot, ClickAction action, Player player) {
    // take over right click, assuming the target has an item. If not, then we want to place 1 item in the slot
    if (action == ClickAction.SECONDARY && slot.allowModification(player)) {
      ItemStack slotStack = slot.getItem();
      // if it's the same item, we might want to transfer fluid or just move 1 item; overrideOtherStackedOnMe will handle deciding which to take
      if (!slotStack.isEmpty() && held.getItem() != slotStack.getItem() && mayHaveFluid(slotStack)) {
        // target must be stack size 1, if not then it's not safe to modify it
        if (slotStack.getCount() == 1) {
          // transfer fluid - work with just 1 tank at a time
          FluidTank tank = getTank(held);
          TransferResult result = FluidTransferHelper.interactWithStack(tank, slotStack, TransferDirection.REVERSE);
          // update held tank and slot item if something changed
          if (result != null) {
            // play sound
            if (player.level().isClientSide) {
              player.playSound(result.getSound());
            }
            // update stack
            slot.set(FluidTransferHelper.getOrTransferFilled(player, slotStack, result.stack()));
            // deal with remainder
            if (held.getCount() == 1) {
              setTank(held, tank);
            } else {
              // if we have multiple, toss the update anywhere
              ItemStack split = held.split(1);
              setTank(split, tank);
              if (!player.getInventory().add(split)) {
                player.drop(split, false);
              }
            }
          }
        } else {
          // we don't try filling items with a larger stack size as our transfer logic does not support that
          // however, supposing that item accepts it in their stack on me logic, let them respond
          // this won't run twice as we will be returning true regardless
          /*? if >=1.19.3 {*/if (slotStack.isItemEnabled(player.level().enabledFeatures()))/*?}*/ {
            AbstractContainerMenu menu = player.containerMenu;
            /*? if <1.17 {*//*slotStack.getItem().overrideOtherStackedOnMe(slotStack, held*//*?} else {*/slotStack.overrideOtherStackedOnMe(held/*?}*/, slot, action, player, new SlotAccess() {
              @Override
              public ItemStack get() {
                return menu.getCarried();
              }

              @Override
              public boolean set(ItemStack stack) {
                menu.setCarried(stack);
                return true;
              }
            });
          }
        }
        return true;
      }
    }
    return false;
  }

  /** Updates the item the player is holding from the old instance */
  public static void updateHeldItem(Player player, ItemStack held, ItemStack result) {
    if (player.containerMenu.getCarried() == held) {
      player.containerMenu.setCarried(FluidTransferHelper.getOrTransferFilled(player, held, result));
    } else if (!player.getInventory().add(result)) {
      player.drop(result, false);
    }
  }

  @Override
  public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack held, Slot slot, ClickAction action, Player player, SlotAccess pAccess) {
    // take over right click, unless there is no held item (we still want split stack support)
    if (action == ClickAction.SECONDARY && slot.allowModification(player) && !held.isEmpty() && mayHaveFluid(held)) {
      // if both tanks are empty, just do standard stack operations; makes it nice and easy to move just 1 item at a time
      if (!isFilled(stack) && ItemStack.isSameItemSameComponents(stack, held)) {
        return false;
      }
      if (stack.getCount() == 1) {
        FluidTank tank = getTank(stack);
        TransferResult result = FluidTransferHelper.interactWithStack(tank, held, TransferDirection.AUTO);
        if (result != null) {
          // play sound
          if (player.level().isClientSide) {
            player.playSound(result.getSound());
          }
          // update tank
          setTank(stack, tank);
          // update held item, assuming its actually held
          updateHeldItem(player, held, result.stack());
        }
      }
      return true;
    }
    return false;
  }

  /** Removes the tank from the given stack */
  private static void removeTank(ItemStack stack) {
    CustomData data = stack.get(DataComponents.CUSTOM_DATA);
    if (data != null) {
      CompoundTag nbt = data.copyTag();
      nbt.remove(NBTTags.TANK);
      if (nbt.isEmpty()) {
        stack.remove(DataComponents.CUSTOM_DATA);
      } else {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(nbt));
      }
    }
    updateMaxStackSize(stack, false);
  }

  /**
   * Sets the tank to the given stack
   * @param stack  Stack
   * @param tank   Tank instance
   * @return  Stack with tank
   */
  public static ItemStack setTank(ItemStack stack, FluidTank tank) {
    if (tank.isEmpty()) {
      removeTank(stack);
    } else {
      CustomData.update(DataComponents.CUSTOM_DATA, stack, nbt -> nbt.put(NBTTags.TANK, tank.writeToNBT(TagUtil.registryAccess(), new CompoundTag())));
      updateMaxStackSize(stack, true);
    }
    return stack;
  }

  /**
   * Sets the tank to the given stack
   * @param stack  Stack
   * @param fluid  Fluid
   * @return  Stack with tank
   */
  public static ItemStack setTank(ItemStack stack, FluidStack fluid) {
    if (fluid.isEmpty()) {
      removeTank(stack);
    } else {
      CompoundTag tag = new CompoundTag();
      tag.put(TAG_FLUID, fluid.save(TagUtil.registryAccess()));
      CustomData.update(DataComponents.CUSTOM_DATA, stack, nbt -> nbt.put(NBTTags.TANK, tag));
      updateMaxStackSize(stack, true);
    }
    return stack;
  }

  /** Creates a stack with the given fluid and amount, not validated. */
  private static ItemStack setTank(ItemLike item, ResourceLocation fluid, int amount) {
    ItemStack stack = new ItemStack(item);
    Fluid value = BuiltInRegistries.FLUID.get(fluid);
    return setTank(stack, new FluidStack(value, amount));
  }

  /**
   * Gets the tank for a single item of the given stack.
   * @param stack  Tank stack
   * @return  Tank stored in the stack
   */
  public static FluidTank getTank(ItemStack stack) {
    FluidTank tank = new FluidTank(TankBlockEntity.getCapacity(stack.getItem()));
    CompoundTag nbt = CustomDataHelper.read(stack);
    if (nbt.contains(NBTTags.TANK, Tag.TAG_COMPOUND)) {
      tank.readFromNBT(TagUtil.registryAccess(), nbt.getCompound(NBTTags.TANK));
    }
    return tank;
  }

  /**
   * Gets a string variant name for the given stack
   * @param stack  Stack instance to check
   * @return  String variant name
   */
  public static String getSubtype(ItemStack stack) {
    // fluid is stored under the "Fluid" sub-key with the fluid ID in "id" (FluidStack codec format)
    //? if >=1.21.5 {
    /*return CustomDataHelper.read(stack).getCompoundOrEmpty(NBTTags.TANK).getCompoundOrEmpty(TAG_FLUID).getStringOr("id", "");
    *///?} else {
    return CustomDataHelper.read(stack).getCompound(NBTTags.TANK).getCompound(TAG_FLUID).getString("id");
    //?}
  }

  /** Adds filled variants of all standard tank items to the given consumer */
  @SuppressWarnings("deprecation")
  public static void addFilledVariants(Consumer<ItemStack> output) {
    BuiltInRegistries.FLUID.holders().filter(holder -> {
      Fluid fluid = holder.value();
      return fluid.isSource(fluid.defaultFluidState()) && !holder.is(TinkerTags.Fluids.HIDE_IN_CREATIVE_TANKS);
    }).forEachOrdered(holder -> {
      // use an ingot variety for metals
      TankType tank, gauge;
      if (holder.is(TinkerTags.Fluids.METAL_TOOLTIPS)) {
        tank = TankType.INGOT_TANK;
        gauge = TankType.INGOT_GAUGE;
      } else {
        tank = TankType.FUEL_TANK;
        gauge = TankType.FUEL_GAUGE;
      }
      ResourceLocation fluidName = holder.key().location();
      output.accept(setTank(TinkerSmeltery.searedLantern, fluidName, FluidValues.LANTERN_CAPACITY));
      output.accept(fillTank(TinkerSmeltery.searedTank, tank, fluidName));
      output.accept(fillTank(TinkerSmeltery.searedTank, gauge, fluidName));
      output.accept(setTank(TinkerSmeltery.scorchedLantern, fluidName, FluidValues.LANTERN_CAPACITY));
      output.accept(fillTank(TinkerSmeltery.scorchedTank, tank, fluidName));
      output.accept(fillTank(TinkerSmeltery.scorchedTank, gauge, fluidName));
    });
  }

  /** Fills a tank stack with the given fluid */
  public static ItemStack fillTank(EnumObject<TankType,? extends ItemLike> tank, TankType type, Fluid fluid) {
    return setTank(new ItemStack(tank.get(type)), new FluidStack(fluid, type.getCapacity()));
  }

  /** Fills a tank stack with the given fluid */
  public static ItemStack fillTank(EnumObject<TankType,? extends ItemLike> tank, TankType type, ResourceLocation fluid) {
    return setTank(tank.get(type), fluid, type.getCapacity());
  }
}
