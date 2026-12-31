package slimeknights.tconstruct.library.tools.capability.inventory;

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import lombok.RequiredArgsConstructor;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import slimeknights.mantle.inventory.EmptyContainer;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.recipe.partbuilder.Pattern;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.definition.module.display.ToolNameHook;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.menu.ToolContainerMenu;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.IntStream;

/** Inventory container for a tool with item slots */
@RequiredArgsConstructor
public class ToolInventoryCapability extends InventoryModifierHookIterator<ModifierEntry> implements Container {
  /** Boolean key to set in volatile mod data for the total slot count across all modifiers */
  public static final ResourceLocation TOTAL_SLOTS = TConstruct.getResource("total_item_slots");
  /** Boolean key to set in volatile mod data to show the offand in the inventory menu */
  public static final ResourceLocation INCLUDE_OFFHAND = TConstruct.getResource("inventory_show_offhand");
  /** Boolean key to set to enable the 3x3 crafting table in the tool inventory */
  public static final ResourceLocation CRAFTING_TABLE = TConstruct.getResource("crafting_table");
  /** Boolean key to set to enable the 2x2 crafting table in the tool inventory */
  public static final ResourceLocation INVENTORY_CRAFTING = TConstruct.getResource("inventory_crafting");

  /** Modifier hook instance to make an inventory modifier */
  public static final ModuleHook<InventoryModifierHook> HOOK = ModifierHooks.register(TConstruct.getResource("inventory"), InventoryModifierHook.class, InventoryModifierHookMerger::new, new InventoryModifierHook() {
    @Override
    public int getSlots(IToolStackView tool, ModifierEntry modifier) {
      return 0;
    }

    @Override
    public ItemStack getStack(IToolStackView tool, ModifierEntry modifier, int slot) {
      return ItemStack.EMPTY;
    }

    @Override
    public void setStack(IToolStackView tool, ModifierEntry modifier, int slot, ItemStack stack) {}

    @Override
    public int getSlotLimit(IToolStackView tool, ModifierEntry modifier, int slot) {
      return 0;
    }

    @Override
    public boolean isItemValid(IToolStackView tool, ModifierEntry modifier, int slot, ItemStack stack) {
      return false;
    }

    @Override
    public StackMatch findStack(IToolStackView tool, ModifierEntry modifier, Predicate<ItemStack> predicate) {
      return StackMatch.EMPTY;
    }

    @Override
    public List<ItemStack> getAllStacks(IToolStackView tool, ModifierEntry modifier, List<ItemStack> stackList) {
      return List.of();
    }
  });

  /** Supplier to the tool instance */
  private final Supplier<? extends IToolStackView> tool;
  /** Cache of all stacks that have been parsed thus far */
  private ItemStack[] cachedStacks;

  /** Cached slot count */
  private int slots = -1;

  /** Finds the inventory for the given tool stack, or null if the tool has no slots */
  @Nullable
  public static ToolInventoryCapability find(ItemStack stack) {
    if (!stack.isEmpty() && stack.getItem() instanceof IModifiable && ModifierUtil.getVolatileInt(stack, TOTAL_SLOTS) > 0) {
      ToolStack tool = ToolStack.from(stack);
      return new ToolInventoryCapability(() -> tool);
    }
    return null;
  }

  @Override
  public int getContainerSize() {
    if (slots == -1) {
      slots = tool.get().getVolatileData().getInt(TOTAL_SLOTS);
    }
    return slots;
  }

  @Override
  public boolean isEmpty() {
    int size = getContainerSize();
    for (int i = 0; i < size; i++) {
      if (!getItem(i).isEmpty()) {
        return false;
      }
    }
    return true;
  }


  /* Basic inventory */

  @Override
  protected Iterator<ModifierEntry> getIterator(IToolStackView tool) {
    // iterate in reverse order, as that allows us to put shield strap/tool belt later in the UI without breaking the keybind
    return new ReversedListIterator<>(tool.getModifierList());
  }

  @Override
  protected InventoryModifierHook getHook(ModifierEntry entry) {
    indexEntry = entry;
    return entry.getHook(HOOK);
  }

  /** If true, the given stack is blacklisted from being stored in a tool */
  public static boolean isBlacklisted(ItemStack stack) {
    return !stack.getItem().canFitInsideContainerItems()
      || stack.is(TinkerTags.Items.TOOL_INVENTORY_BLACKLIST)
      || (stack.getItem() instanceof IModifiable && ModifierUtil.getVolatileInt(stack, TOTAL_SLOTS) > 0)
      || stack.has(DataComponents.CONTAINER)
      || stack.has(DataComponents.BUNDLE_CONTENTS);
  }

  @Override
  public boolean canPlaceItem(int slot, ItemStack stack) {
    // no nesting inventories
    if (!stack.isEmpty() && isBlacklisted(stack)) {
      return false;
    }
    IToolStackView tool = this.tool.get();
    InventoryModifierHook inventory = findHook(tool, slot);
    if (inventory != null) {
      return inventory.isItemValid(tool, indexEntry, slot - startIndex, stack);
    }
    return false;
  }

  /** Gets the max stack size for the given slot */
  public int getSlotLimit(int slot) {
    IToolStackView tool = this.tool.get();
    InventoryModifierHook inventory = findHook(tool, slot);
    if (inventory != null) {
      return inventory.getSlotLimit(tool, indexEntry, slot - startIndex);
    }
    return 0;
  }


  /* Item stack cache */

  /** Caches the stack in the given slot */
  private void cacheStack(int slot, ItemStack stack) {
    if (slot >= 0) {
      int slots = getContainerSize();
      if (slot < slots) {
        if (cachedStacks == null) {
          cachedStacks = new ItemStack[slots];
        }
        cachedStacks[slot] = stack;
      }
    }
  }

  /** Gets the stack cached in the given slot */
  @Nullable
  private ItemStack getCachedStack(int slot) {
    if (cachedStacks != null && slot >= 0 && slot < getContainerSize()) {
      return cachedStacks[slot];
    }
    return null;
  }

  /** Sets a stack into the given inventory, caching it */
  private void setAndCache(InventoryModifierHook inventory, int localSlot, int globalSlot, ItemStack stack) {
    inventory.setStack(tool.get(), indexEntry, localSlot, stack);
    // cache the stack to save lookup times later
    cacheStack(globalSlot, stack);
  }


  /* Get and set */

  @Override
  public void setItem(int slot, ItemStack stack) {
    InventoryModifierHook inventory = findHook(tool.get(), slot);
    if (inventory != null) {
      setAndCache(inventory, slot - startIndex, slot, stack);
    }
  }

  /** Gets a stack from the given inventory, caching it */
  private ItemStack getAndCache(InventoryModifierHook inventory, int localSlot, int globalSlot) {
    ItemStack stack = inventory.getStack(tool.get(), indexEntry, localSlot);
    cacheStack(globalSlot, stack);
    return stack;
  }

  /** Gets the stack from cache, if failing parses it */
  private ItemStack getCached(InventoryModifierHook inventory, int localSlot, int globalSlot) {
    ItemStack stack = getCachedStack(globalSlot);
    if (stack == null) {
      stack = getAndCache(inventory, localSlot, globalSlot);
    }
    return stack;
  }

  @Override
  public ItemStack getItem(int slot) {
    ItemStack cached = getCachedStack(slot);
    if (cached != null) {
      return cached;
    }
    InventoryModifierHook inventory = findHook(tool.get(), slot);
    if (inventory != null) {
      return getAndCache(inventory, slot - startIndex, slot);
    }
    return ItemStack.EMPTY;
  }

  @Override
  public ItemStack removeItem(int slot, int amount) {
    if (amount <= 0) {
      return ItemStack.EMPTY;
    }
    IToolStackView tool = this.tool.get();
    InventoryModifierHook inventory = findHook(tool, slot);
    if (inventory == null) {
      return ItemStack.EMPTY;
    }
    int localSlot = slot - startIndex;
    ItemStack current = getCached(inventory, localSlot, slot);
    if (current.isEmpty()) {
      return ItemStack.EMPTY;
    }
    int removed = Math.min(amount, current.getCount());
    ItemStack result = current.copyWithCount(removed);
    if (removed == current.getCount()) {
      setAndCache(inventory, localSlot, slot, ItemStack.EMPTY);
    } else {
      current.shrink(removed);
      inventory.setStack(tool, indexEntry, localSlot, current);
    }
    return result;
  }

  @Override
  public ItemStack removeItemNoUpdate(int slot) {
    IToolStackView tool = this.tool.get();
    InventoryModifierHook inventory = findHook(tool, slot);
    if (inventory == null) {
      return ItemStack.EMPTY;
    }
    int localSlot = slot - startIndex;
    ItemStack current = getCached(inventory, localSlot, slot);
    if (current.isEmpty()) {
      return ItemStack.EMPTY;
    }
    setAndCache(inventory, localSlot, slot, ItemStack.EMPTY);
    return current;
  }

  @Override
  public void setChanged() {
    if (cachedStacks != null) {
      IToolStackView tool = this.tool.get();
      for (int i = 0; i < cachedStacks.length; i++) {
        ItemStack stack = cachedStacks[i];
        if (stack != null) {
          InventoryModifierHook inventory = findHook(tool, i);
          if (inventory != null) {
            inventory.setStack(tool, indexEntry, i - startIndex, stack);
          }
        }
      }
    }
  }

  @Override
  public boolean stillValid(Player player) {
    return true;
  }

  @Override
  public void clearContent() {
    int size = getContainerSize();
    for (int i = 0; i < size; i++) {
      setItem(i, ItemStack.EMPTY);
    }
  }

  /** Interface for an inventory modifier to use */
  @SuppressWarnings("unused")
  public interface InventoryModifierHook {
    /** Gets the number of item slots used by the given tool. The number returned here must also be added into volatile data under {@link #TOTAL_SLOTS} */
    int getSlots(IToolStackView tool, ModifierEntry modifier);

    /** Sets the stack in the given slot */
    ItemStack getStack(IToolStackView tool, ModifierEntry modifier, int slot);

    /** Sets the stack in the given slot */
    void setStack(IToolStackView tool, ModifierEntry modifier, int slot, ItemStack stack);

    /** Gets the max stack size for the given slot */
    default int getSlotLimit(IToolStackView tool, ModifierEntry modifier, int slot) {
      return 64;
    }

    /** Checks if the item is valid for the given slot */
    default boolean isItemValid(IToolStackView tool, ModifierEntry modifier, int slot, ItemStack stack) {
      return true;
    }

    /** Gets the pattern to render when the given slot is empty */
    @Nullable
    default Pattern getPattern(IToolStackView tool, ModifierEntry modifier, int slot, boolean hasStack) {
      return null;
    }

    /**
     * Finds a matching stack in the inventory
     * @param predicate  Predicate to test
     * @return Match containing slot and stack, or {@link StackMatch#EMPTY} if not found.
     */
    default StackMatch findStack(IToolStackView tool, ModifierEntry modifier, Predicate<ItemStack> predicate) {
      for (int i = 0; i < getSlots(tool, modifier); i++) {
        ItemStack stack = getStack(tool, modifier, i);
        if (!stack.isEmpty() && predicate.test(stack)) {
          return new StackMatch(stack, i);
        }
      }
      return StackMatch.EMPTY;
    }

    /** Parses all stacks in NBT into the passed list */
    @CanIgnoreReturnValue
    default List<ItemStack> getAllStacks(IToolStackView tool, ModifierEntry modifier, List<ItemStack> stackList) {
      for (int i = 0; i < getSlots(tool, modifier); i++) {
        ItemStack stack = getStack(tool, modifier, i);
        if (!stack.isEmpty()) {
          stackList.add(stack);
        }
      }
      return stackList;
    }
  }

  /** Result of searching the inventory */
  public record StackMatch(ItemStack stack, int slot) {
    public static final StackMatch EMPTY = new StackMatch(ItemStack.EMPTY, -1);

    /** Checks if this match is empty */
    public boolean isEmpty() {
      return slot == -1;
    }
  }

  /** Merger for inventory modifier hooks */
  @RequiredArgsConstructor
  private static class InventoryModifierHookMerger extends InventoryModifierHookIterator<InventoryModifierHook> implements InventoryModifierHook {
    private final Collection<InventoryModifierHook> modules;

    @Override
    protected Iterator<InventoryModifierHook> getIterator(IToolStackView tool) {
      return modules.iterator();
    }

    @Override
    protected InventoryModifierHook getHook(InventoryModifierHook hook) {
      return hook;
    }

    /** Gets the inventory instance for the given slot index */
    @Nullable
    private InventoryModifierHook findHook(IToolStackView tool, ModifierEntry modifier, int slot) {
      indexEntry = modifier;
      return this.findHook(tool, slot);
    }

    @Override
    public int getSlots(IToolStackView tool, ModifierEntry modifier) {
      int sum = 0;
      for (InventoryModifierHook module : modules) {
        sum += module.getSlots(tool, modifier);
      }
      return sum;
    }

    @Override
    public ItemStack getStack(IToolStackView tool, ModifierEntry modifier, int slot) {
      InventoryModifierHook module = findHook(tool, modifier, slot);
      if (module != null) {
        return module.getStack(tool, modifier, slot - startIndex);
      }
      return ItemStack.EMPTY;
    }

    @Override
    public void setStack(IToolStackView tool, ModifierEntry modifier, int slot, ItemStack stack) {
      InventoryModifierHook module = findHook(tool, modifier, slot);
      if (module != null) {
        module.setStack(tool, modifier, slot - startIndex, stack);
      }
    }

    @Override
    public int getSlotLimit(IToolStackView tool, ModifierEntry modifier, int slot) {
      InventoryModifierHook module = findHook(tool, modifier, slot);
      if (module != null) {
        return module.getSlotLimit(tool, modifier, slot - startIndex);
      }
      return 0;
    }

    @Override
    public boolean isItemValid(IToolStackView tool, ModifierEntry modifier, int slot, ItemStack stack) {
      InventoryModifierHook module = findHook(tool, modifier, slot);
      if (module != null) {
        return module.isItemValid(tool, modifier, slot - startIndex, stack);
      }
      return false;
    }

    @Nullable
    @Override
    public Pattern getPattern(IToolStackView tool, ModifierEntry modifier, int slot, boolean hasStack) {
      InventoryModifierHook module = findHook(tool, modifier, slot);
      if (module != null) {
        return module.getPattern(tool, modifier, slot - startIndex, hasStack);
      }
      return null;
    }

    @Override
    public StackMatch findStack(IToolStackView tool, ModifierEntry modifier, Predicate<ItemStack> predicate) {
      int start = 0;
      for (InventoryModifierHook module : modules) {
        StackMatch match = module.findStack(tool, modifier, predicate);
        if (!match.isEmpty()) {
          return start == 0 ? match : new StackMatch(match.stack, match.slot + start);
        }
        start += module.getSlots(tool, modifier);
      }
      return StackMatch.EMPTY;
    }

    @Override
    public List<ItemStack> getAllStacks(IToolStackView tool, ModifierEntry modifier, List<ItemStack> stackList) {
      for (InventoryModifierHook module : modules) {
        module.getAllStacks(tool, modifier, stackList);
      }
      return stackList;
    }
  }

  /* Helpers */

  /** Adds the given number of slots to the data */
  public static void addSlots(ModDataNBT volatileData, int count) {
    volatileData.putInt(TOTAL_SLOTS, volatileData.getInt(TOTAL_SLOTS) + count);
  }


  /** Opens the tool inventory container if an inventory is present on the given tool */
  public static InteractionResult tryOpenContainer(ItemStack stack, IToolStackView tool, Player player, EquipmentSlot slotType) {
    return tryOpenContainer(stack, tool, tool.getDefinition(), player, slotType);
  }

  /** Opens the tool inventory container if an inventory is present on the given tool */
  public static InteractionResult tryOpenContainer(ItemStack stack, @Nullable IToolStackView tool, ToolDefinition definition, Player player, EquipmentSlot slotType) {
    return tryOpenContainer(stack, tool, definition, player, switch (slotType) {
      // mainhand is the hotbar selected slot
      //? if >=1.21.5 {
      /*case MAINHAND -> player.getInventory().getSelectedSlot();
      *///?} else {
      case MAINHAND -> player.getInventory().selected;
      //?}
      // offhand is its own slot
      case OFFHAND -> Inventory.SLOT_OFFHAND;
      // armor starts from the end of inventory
      default -> Inventory.INVENTORY_SIZE + slotType.getIndex();
    });
  }

  /** Opens the tool inventory container if an inventory is present on the given tool */
  public static InteractionResult tryOpenContainer(ItemStack stack, @Nullable IToolStackView tool, ToolDefinition definition, Player player, int slotIndex) {
    ToolInventoryCapability found = find(stack);
    Container handler = found != null ? found : EmptyContainer.INSTANCE;
    // open if we have any slots or we have a crafting table
    if (handler.getContainerSize() > 0 || ModifierUtil.checkVolatileFlag(stack, CRAFTING_TABLE) || ModifierUtil.checkVolatileFlag(stack, INVENTORY_CRAFTING)) {
      if (player instanceof ServerPlayer serverPlayer) {
        Component title = ToolNameHook.getName(definition, stack, tool);
        //? if >=1.20.5 {
        serverPlayer.openMenu(new ExtendedScreenHandlerFactory<ToolContainerMenu.OpenData>() {
          @Override
          public Component getDisplayName() {
            return title;
          }

          @Override
          public AbstractContainerMenu createMenu(int id, Inventory inventory, Player p) {
            return new ToolContainerMenu(id, inventory, stack, handler, slotIndex);
          }

          @Override
          public ToolContainerMenu.OpenData getScreenOpeningData(ServerPlayer p) {
            return ToolContainerMenu.OpenData.fromStack(stack, slotIndex);
          }
        });
        //?} else {
        /*serverPlayer.openMenu(new ExtendedScreenHandlerFactory() {
          @Override
          public Component getDisplayName() {
            return title;
          }

          @Override
          public AbstractContainerMenu createMenu(int id, Inventory inventory, Player p) {
            return new ToolContainerMenu(id, inventory, stack, handler, slotIndex);
          }

          @Override
          public void writeScreenOpeningData(ServerPlayer p, net.minecraft.network.FriendlyByteBuf buf) {
            ToolContainerMenu.OpenData.STREAM_CODEC.encode(slimeknights.mantle.compat.network.RegistryFriendlyByteBuf.wrap(buf), ToolContainerMenu.OpenData.fromStack(stack, slotIndex));
          }
        });
        *///?}
      }
      return InteractionResult.sidedSuccess(player.level().isClientSide);
    }
    return InteractionResult.PASS;
  }

  /** Called when a tool item entity is destroyed to drop its inventory items. */
  public static void onDestroyed(ItemEntity entity) {
    if (!entity.level().isClientSide) {
      ToolInventoryCapability handler = find(entity.getItem());
      if (handler != null && handler.getContainerSize() > 0) {
        //? if >=1.20.5 <26.1 {
        ItemUtils.onContainerDestroyed(entity, IntStream.range(0, handler.getContainerSize()).mapToObj(handler::getItem).filter(stack -> !stack.isEmpty()).toList());
        //?} else {
        /*/^? if <1.17 {^//^slimeknights.tconstruct.compat.old.OldUtil^//^?} else {^/ItemUtils/^?}^/.onContainerDestroyed(entity, IntStream.range(0, handler.getContainerSize()).mapToObj(handler::getItem).filter(stack -> !stack.isEmpty()));
        *///?}
      }
    }
  }

  /** Iterator that goes through a list in reverse order */
  private static class ReversedListIterator<T> implements Iterator<T> {
    /** List to iterate */
    private final List<T> list;
    /** Index of the next element */
    private int index;

    public ReversedListIterator(List<T> list) {
      this.list = list;
      this.index = list.size() - 1;
    }

    @Override
    public boolean hasNext() {
      return index >= 0;
    }

    @Override
    public T next() {
      T element = list.get(index);
      index--;
      return element;
    }
  }


  /** Crafting table type for the UI */
  public enum CraftingType {
    FULL, INVENTORY, NONE;

    /** Gets the crafting type for the given stack */
    public static CraftingType fromStack(ItemStack stack) {
      if (ModifierUtil.checkVolatileFlag(stack, CRAFTING_TABLE)) {
        return FULL;
      }
      if (ModifierUtil.checkVolatileFlag(stack, INVENTORY_CRAFTING)) {
        return INVENTORY;
      }
      return NONE;
    }
  }
}
