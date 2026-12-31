package slimeknights.tconstruct.tools.menu;

import lombok.Getter;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
//? if >=1.20 {
import net.minecraft.world.inventory.TransientCraftingContainer;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.fluid.FluidTransferHelper;
import slimeknights.mantle.fluid.transfer.IFluidContainerTransfer.TransferDirection;
import slimeknights.mantle.fluid.transfer.IFluidContainerTransfer.TransferResult;
import slimeknights.mantle.inventory.EmptyContainer;
import slimeknights.mantle.inventory.SmartContainerSlot;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.config.Config;
import slimeknights.tconstruct.common.config.Config.ToolSyncType;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.fluid.TankStorage;
import slimeknights.tconstruct.library.tools.capability.fluid.ToolTankHelper;
import slimeknights.tconstruct.library.tools.capability.inventory.ToolInventoryCapability;
import slimeknights.tconstruct.library.tools.capability.inventory.ToolInventoryCapability.CraftingType;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolDataComponents;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.TinkerTools;
import slimeknights.tconstruct.tools.network.ToolContainerFluidUpdatePacket;

import javax.annotation.Nullable;

/** Container for a tool inventory */
public class ToolContainerMenu extends AbstractContainerMenu {
  /** Size of a single slot */
  public static final int SLOT_SIZE = 18;
  /** Y start of the repeat slots background */
  public static final int TITLE_SIZE = 13;
  /** Y start of the repeat slots background */
  public static final int UI_START = 4;
  /** Max number of rows in the repeat slots background */
  public static final int REPEAT_BACKGROUND_START = UI_START + TITLE_SIZE;

  /** Stack containing the tool being rendered */
  @Getter
  private final ItemStack stack;
  /** Tool hosting this tank */
  @Getter
  private final IToolStackView tool;
  /** Item container being rendered */
  @Getter
  private final Container itemHandler;
  /** Tank in the tool */
  @Getter
  private final ToolFluidHandler tank;
  @Getter
  private final Player player;
  @Getter
  private final int slotIndex;
  @Getter
  private final boolean showOffhand;
  @Nullable @Getter
  private final CraftingContainer craftingContainer;
  @Nullable
  private final ResultContainer resultContainer;
  /** Start index of the tool slots */
  @Getter
  private final int toolInventoryStart;
  /** Index of the first player inventory slot */
  @Getter
  private final int playerInventoryStart;

  public ToolContainerMenu(int id, Inventory playerInventory, ItemStack stack, Container itemHandler, int slotIndex) {
    this(TinkerTools.toolContainer.get(), id, playerInventory, stack, itemHandler, slotIndex);
  }

  protected ToolContainerMenu(@Nullable MenuType<?> type, int id, Inventory playerInventory, ItemStack stack, Container handler, int slotIndex) {
    this(type, id, playerInventory, stack, handler, slotIndex, CraftingType.fromStack(stack), ModifierUtil.checkVolatileFlag(stack, ToolInventoryCapability.INCLUDE_OFFHAND));
  }

  /** Creates a new instance of this container on the client side */
  public static ToolContainerMenu forClient(int id, Inventory inventory, OpenData data) {
    int slotIndex = data.slotIndex();
    // when syncing the full stack, overwrite the spot in the inventory
    ItemStack stack;
    if (data.syncType() == ToolSyncType.FULL_STACK) {
      stack = data.stack();
      inventory.setItem(slotIndex, stack);
    } else {
      stack = inventory.getItem(slotIndex);
    }

    // with minimal syncing, key details are in the packet
    CraftingType craftingType;
    boolean includeOffhand;
    int size;
    if (data.syncType() == ToolSyncType.MINIMAL) {
      size = data.size();
      craftingType = data.craftingType();
      includeOffhand = data.includeOffhand();
    } else {
      size = ModifierUtil.getVolatileInt(stack, ToolInventoryCapability.TOTAL_SLOTS);
      craftingType = CraftingType.fromStack(stack);
      includeOffhand = ModifierUtil.checkVolatileFlag(stack, ToolInventoryCapability.INCLUDE_OFFHAND);
    }
    // if the stack looks like it could be our tool, fetch the inventory from it
    Container handler;
    if (stack.has(ToolDataComponents.TOOL_DATA.get()) && stack.is(TinkerTags.Items.MODIFIABLE)) {
      ToolInventoryCapability found = ToolInventoryCapability.find(stack);
      handler = found != null ? found : EmptyContainer.INSTANCE;
      // wrong number of slots means something went wrong, use a dummy
      if (handler.getContainerSize() != size) {
        handler = new SimpleContainer(size);
      }
    } else {
      // stack doesn't look right? use a dummy
      handler = new SimpleContainer(size);
    }
    return new ToolContainerMenu(TinkerTools.toolContainer.get(), id, inventory, stack, handler, slotIndex, craftingType, includeOffhand);
  }

  protected ToolContainerMenu(@Nullable MenuType<?> type, int id, Inventory playerInventory, ItemStack stack, Container handler, int slotIndex, CraftingType craftingType, boolean includeOffhand) {
    super(type, id);
    this.stack = stack;
    this.tool = ToolStack.from(stack);
    this.itemHandler = handler;
    this.player = playerInventory.player;
    this.tank = new ToolFluidHandler(tool, player.level().isClientSide ? null : player);
    this.slotIndex = slotIndex;

    // if requested, add 3x3 crafting area
    int slots = itemHandler.getContainerSize();
    int craftingOffset = (slots == 0 ? REPEAT_BACKGROUND_START : UI_START) + 1;
    if (craftingType == CraftingType.FULL) {
      this.craftingContainer = new /*? if <1.20 {*//*CraftingContainer*//*?} else {*/TransientCraftingContainer/*?}*/(this, 3, 3);
      this.resultContainer = new ResultContainer();
      this.addSlot(new ResultSlot(this.player, this.craftingContainer, resultContainer, 0, 124, craftingOffset + 18));
      for (int r = 0; r < 3; ++r) {
        for (int c = 0; c < 3; ++c) {
          this.addSlot(new Slot(this.craftingContainer, c + r * 3, 30 + c * 18, craftingOffset + r * 18/*? if >=26.4 {*//*, Slot.Section.INPUT*//*?}*/));
        }
      }
      // if no 3x3, check if 2x2 was requested
    } else if (craftingType == CraftingType.INVENTORY) {
      this.craftingContainer = new /*? if <1.20 {*//*CraftingContainer*//*?} else {*/TransientCraftingContainer/*?}*/(this, 2, 2);
      this.resultContainer = new ResultContainer();
      this.addSlot(new ResultSlot(this.player, this.craftingContainer, resultContainer, 0, 108, craftingOffset + 10));
      for(int r = 0; r < 2; ++r) {
        for(int c = 0; c < 2; ++c) {
          this.addSlot(new Slot(this.craftingContainer, c + r * 2, 52 + c * 18, craftingOffset + r * 18/*? if >=26.4 {*//*, Slot.Section.INPUT*//*?}*/));
        }
      }
    } else {
      this.craftingContainer = null;
      this.resultContainer = null;
    }
    this.toolInventoryStart = this.slots.size();

    // add tool slots
    int yOffset = REPEAT_BACKGROUND_START + getCraftingHeight() * SLOT_SIZE + 1;
    for (int i = 0; i < slots; i++) {
      this.addSlot(new ToolContainerSlot(itemHandler, i, 8 + (i % 9) * SLOT_SIZE, yOffset + (i / 9) * SLOT_SIZE));
    }
    // add offhand if requested
    this.showOffhand = includeOffhand;
    if (this.showOffhand) {
      int x = 8 + (slots % 9) * SLOT_SIZE;
      int y = yOffset + (slots / 9) * SLOT_SIZE;
      if (slotIndex == Inventory.SLOT_OFFHAND) {
        this.addSlot(new ReadOnlySlot(playerInventory, 40, x, y/*? if >=26.4 {*//*, Slot.Section.EQUIPMENT*//*?}*/));
      } else {
        this.addSlot(new Slot(playerInventory, 40, x, y/*? if >=26.4 {*//*, Slot.Section.EQUIPMENT*//*?}*/));
      }
      slots++;
    }

    this.playerInventoryStart = this.slots.size();

    // add player slots
    yOffset += TITLE_SIZE + ((slots + 8) / 9) * SLOT_SIZE;
    if (tank.getCapacity() > 0) {
      yOffset += 14;
    }
    for(int r = 0; r < 3; ++r) {
      for(int c = 0; c < 9; ++c) {
        int index = c + r * 9 + 9;
        if (index == slotIndex) {
          this.addSlot(new ReadOnlySlot(playerInventory, index, 8 + c * 18, yOffset + r * 18/*? if >=26.4 {*//*, Slot.Section.INVENTORY*//*?}*/));
        } else {
          this.addSlot(new Slot(        playerInventory, index, 8 + c * 18, yOffset + r * 18/*? if >=26.4 {*//*, Slot.Section.INVENTORY*//*?}*/));
        }
      }
    }
    yOffset += 58; // 3 slots + 4 pixel divider
    for(int c = 0; c < 9; ++c) {
      if (c == slotIndex) {
        this.addSlot(new ReadOnlySlot(playerInventory, c, 8 + c * 18, yOffset/*? if >=26.4 {*//*, Slot.Section.HOTBAR*//*?}*/));
      } else {
        this.addSlot(new Slot(        playerInventory, c, 8 + c * 18, yOffset/*? if >=26.4 {*//*, Slot.Section.HOTBAR*//*?}*/));
      }
    }
  }

  /** Gets the height of the crafting area in slots */
  public int getCraftingHeight() {
    return craftingContainer != null ? craftingContainer.getHeight() : 0;
  }

  @Override
  public boolean stillValid(Player playerIn) {
    // if the stack ever leaves the slot, close the menu, as we have no way to recover then and dupes are likely
    return player == playerIn && !stack.isEmpty() && player.getInventory().getItem(slotIndex) == stack;
  }

  @Override
  public ItemStack quickMoveStack(Player playerIn, int index) {
    ItemStack result = ItemStack.EMPTY;
    Slot slot = this.slots.get(index);
    if (slot.hasItem()) {
      ItemStack slotStack = slot.getItem();
      result = slotStack.copy();
      int end = this.slots.size();
      // if its in a crafting slot, move it anywhere
      if (index < toolInventoryStart) {
        if (!this.moveItemStackTo(slotStack, toolInventoryStart, end, true)) {
          return ItemStack.EMPTY;
        }
        if (index == 0) {
          slot.onQuickCraft(slotStack, result);
        }
        // if its in the tool inventory, move to player inventory
      } else if (index < playerInventoryStart) {
        if (!this.moveItemStackTo(slotStack, playerInventoryStart, end, true)) {
          return ItemStack.EMPTY;
        }
        // if its in the player inventory, move to the tool inventory
      } else if (!this.moveItemStackTo(slotStack, toolInventoryStart, playerInventoryStart, false)) {
        return ItemStack.EMPTY;
      }
      // if we moved the whole stack, clear the slot
      if (slotStack.isEmpty()) {
        slot.set(ItemStack.EMPTY);
      } else {
        slot.setChanged();
      }
      // if we moved nothing, give up
      if (slotStack.getCount() == result.getCount()) {
        return ItemStack.EMPTY;
      }
      // drop the crafted result if it didn't entirely move
      slot.onTake(player, slotStack);
      if (toolInventoryStart > 0 && index == 0) {
        player.drop(slotStack, false);
      }

    }
    return result;
  }

  @Override
  public void slotsChanged(Container pContainer) {
    super.slotsChanged(pContainer);
    if (craftingContainer != null && resultContainer != null) {
      //? if >=1.21 {
      /*? if >=1.21.2 {*//*if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) *//*?}*/CraftingMenu.slotChangedCraftingGrid(this, /*? if >=1.21.2 {*//*serverLevel*//*?} else {*/player.level()/*?}*/, player, craftingContainer, resultContainer, (RecipeHolder<CraftingRecipe>) null);
      //?} else {
      /*CraftingMenu.slotChangedCraftingGrid(this/^? if <1.17 {^//^.containerId^//^?}^/, player.level(), player, craftingContainer, resultContainer);
      *///?}
    }
  }

  @Override
  public void removed(Player pPlayer) {
    super.removed(pPlayer);
    if (resultContainer != null) {
      resultContainer.clearContent();
    }
    if (craftingContainer != null) {
      clearContainer(pPlayer, /*? if <1.17 {*//*pPlayer.level, *//*?}*/craftingContainer);
    }
  }

  @Override
  public boolean clickMenuButton(Player player, int id) {
    ItemStack held = getCarried();
    if ((id == 0 || id == 1) && !held.isEmpty() && !player.isSpectator()) {
      if (!player.level().isClientSide) {
        TransferResult result = FluidTransferHelper.interactWithStack(tank, held, id == 0 ? TransferDirection.FILL_ITEM : TransferDirection.EMPTY_ITEM);
        setCarried(FluidTransferHelper.handleUIResult(player, held, result));
      }
      return true;
    }
    return false;
  }

  /** Data sent to the client when opening a tool inventory menu */
  public record OpenData(int slotIndex, ToolSyncType syncType, ItemStack stack, int size, CraftingType craftingType, boolean includeOffhand) {
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenData> STREAM_CODEC = StreamCodec.ofMember(OpenData::encode, OpenData::decode);

    /** Builds opening data from the held tool stack */
    public static OpenData fromStack(ItemStack stack, int slotIndex) {
      ToolSyncType syncType = Config.COMMON.toolInventorySync.get();
      return switch (syncType) {
        case FULL_STACK -> new OpenData(slotIndex, syncType, stack, 0, CraftingType.NONE, false);
        case MINIMAL -> new OpenData(slotIndex, syncType, ItemStack.EMPTY,
          ModifierUtil.getVolatileInt(stack, ToolInventoryCapability.TOTAL_SLOTS),
          CraftingType.fromStack(stack),
          ModifierUtil.checkVolatileFlag(stack, ToolInventoryCapability.INCLUDE_OFFHAND));
        case DISABLED -> new OpenData(slotIndex, syncType, ItemStack.EMPTY, 0, CraftingType.NONE, false);
      };
    }

    private void encode(RegistryFriendlyByteBuf buf) {
      buf.writeVarInt(slotIndex);
      buf.writeEnum(syncType);
      if (syncType == ToolSyncType.FULL_STACK) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack);
      } else if (syncType == ToolSyncType.MINIMAL) {
        buf.writeVarInt(size);
        buf.writeEnum(craftingType);
        buf.writeBoolean(includeOffhand);
      }
    }

    private static OpenData decode(RegistryFriendlyByteBuf buf) {
      int slotIndex = buf.readVarInt();
      ToolSyncType syncType = buf.readEnum(ToolSyncType.class);
      if (syncType == ToolSyncType.FULL_STACK) {
        return new OpenData(slotIndex, syncType, ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), 0, CraftingType.NONE, false);
      } else if (syncType == ToolSyncType.MINIMAL) {
        return new OpenData(slotIndex, syncType, ItemStack.EMPTY, buf.readVarInt(), buf.readEnum(CraftingType.class), buf.readBoolean());
      }
      return new OpenData(slotIndex, syncType, ItemStack.EMPTY, 0, CraftingType.NONE, false);
    }
  }

  private static class ToolContainerSlot extends SmartContainerSlot {
    public ToolContainerSlot(Container container, int index, int xPosition, int yPosition) {
      super(container, index, xPosition, yPosition );
    }

    @Override
    public int getMaxStackSize() {
      return container instanceof ToolInventoryCapability toolInv ? toolInv.getSlotLimit(getContainerSlot()) : super.getMaxStackSize();
    }

    @Override
    public void set(ItemStack stack) {
      this.container.setItem(getContainerSlot(), stack);
    }

    @Override
    public void setChanged() {
      this.container.setItem(getContainerSlot(), getItem());
    }
  }

  /** Logic handling the fluid tank in the UI, editing the held tool in place */
  public static class ToolFluidHandler extends SnapshotParticipant<FluidStack> implements TankStorage {
    private final IToolStackView tool;
    @Nullable
    private final Player player;

    private ToolFluidHandler(IToolStackView tool, @Nullable Player player) {
      this.tool = tool;
      this.player = player;
    }

    /** Gets the current fluid in the tool tank */
    public FluidStack getFluid() {
      return ToolTankHelper.TANK_HELPER.getFluid(tool);
    }

    /** Sets the fluid in the tool tank directly */
    public void setFluid(FluidStack fluid) {
      ToolTankHelper.TANK_HELPER.setFluid(tool, fluid);
    }

    /** Gets the tank capacity of the tool */
    public int getCapacity() {
      return ToolTankHelper.TANK_HELPER.getCapacity(tool);
    }

    @Override
    public int getTanks() {
      return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
      return tank == 0 ? getFluid() : FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
      return tank == 0 ? getCapacity() : 0;
    }

    @Override
    public int fill(FluidStack resource, TransactionContext transaction) {
      if (resource.isEmpty()) {
        return 0;
      }
      FluidStack fluid = getFluid();
      if (!fluid.isEmpty() && !FluidStack.isSameFluidSameComponents(fluid, resource)) {
        return 0;
      }
      int capacity = getCapacity();
      int filled = Math.min(capacity - fluid.getAmount(), resource.getAmount());
      if (filled > 0) {
        updateSnapshots(transaction);
        setFluid(resource.copyWithAmount(fluid.getAmount() + filled));
      }
      return filled;
    }

    @Override
    public FluidStack drain(FluidStack resource, TransactionContext transaction) {
      if (resource.isEmpty()) {
        return FluidStack.EMPTY;
      }
      FluidStack fluid = getFluid();
      if (fluid.isEmpty() || !FluidStack.isSameFluidSameComponents(fluid, resource)) {
        return FluidStack.EMPTY;
      }
      return drain(fluid, resource.getAmount(), transaction);
    }

    @Override
    public FluidStack drain(int maxDrain, TransactionContext transaction) {
      if (maxDrain <= 0) {
        return FluidStack.EMPTY;
      }
      FluidStack fluid = getFluid();
      if (fluid.isEmpty()) {
        return FluidStack.EMPTY;
      }
      return drain(fluid, maxDrain, transaction);
    }

    private FluidStack drain(FluidStack fluid, int maxDrain, TransactionContext transaction) {
      int drained = Math.min(maxDrain, fluid.getAmount());
      if (drained <= 0) {
        return FluidStack.EMPTY;
      }
      FluidStack result = fluid.copyWithAmount(drained);
      updateSnapshots(transaction);
      setFluid(fluid.copyWithAmount(fluid.getAmount() - drained));
      return result;
    }

    @Override
    protected FluidStack createSnapshot() {
      return getFluid();
    }

    @Override
    protected void readSnapshot(FluidStack snapshot) {
      setFluid(snapshot);
    }

    @Override
    protected void onFinalCommit() {
      if (player != null) {
        TinkerNetwork.getInstance().sendTo(new ToolContainerFluidUpdatePacket(getFluid()), player);
      }
    }
  }
}
