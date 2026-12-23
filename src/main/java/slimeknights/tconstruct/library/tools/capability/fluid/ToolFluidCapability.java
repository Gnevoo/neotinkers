package slimeknights.tconstruct.library.tools.capability.fluid;

import lombok.RequiredArgsConstructor;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.fluid.FluidAction;
import slimeknights.tconstruct.library.fluid.TankStorage;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.IModDataView;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Iterator;

/**
 * Logic to make a tool a fluid storage
 */
@RequiredArgsConstructor
public class ToolFluidCapability extends FluidModifierHookIterator<ModifierEntry> implements TankStorage {
  /** Key to set in volatile mod data to enable the fluid storage */
  public static final ResourceLocation TOTAL_TANKS = TConstruct.getResource("total_tanks");

  /** Modifier hook instance to make a fluid modifier */
  public static final ModuleHook<FluidModifierHook> HOOK = ModifierHooks.register(TConstruct.getResource("fluid"), FluidModifierHook.class, FluidModifierHookMerger::new, new FluidModifierHook() {
    @Override
    public int getTanks(IModDataView volatileData, ModifierEntry modifier) {
      return 0;
    }

    @Override
    public boolean isFluidValid(IToolStackView tool, ModifierEntry modifier, int tank, FluidStack fluid) {
      return false;
    }

    @Override
    public int fill(IToolStackView tool, ModifierEntry modifier, FluidStack resource, FluidAction action) {
      return 0;
    }

    @Override
    public FluidStack drain(IToolStackView tool, ModifierEntry modifier, FluidStack resource, FluidAction action) {
      return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(IToolStackView tool, ModifierEntry modifier, int maxDrain, FluidAction action) {
      return FluidStack.EMPTY;
    }
  });

  private final Item item;
  private final ContainerItemContext context;

  public ToolFluidCapability(ContainerItemContext context) {
    this(context.getItemVariant().getItem(), context);
  }

  /** Finds the fluid storage for the given tool stack, or null if the tool has no tanks */
  @Nullable
  public static Storage<FluidVariant> find(ItemStack stack, ContainerItemContext context) {
    if (ModifierUtil.getVolatileInt(stack, TOTAL_TANKS) > 0) {
      return new ToolFluidCapability(stack.getItem(), context);
    }
    return null;
  }

  /** Gets a single-item copy of the current variant if it still matches this tool */
  private ItemStack getCopy() {
    ItemVariant variant = context.getItemVariant();
    if (variant.isBlank() || !variant.isOf(item) || context.getAmount() <= 0) {
      return ItemStack.EMPTY;
    }
    return variant.toStack();
  }


  /* Basic inventory */

  @Override
  public int getTanks() {
    ItemStack copy = getCopy();
    return copy.isEmpty() ? 0 : ToolStack.from(copy).getVolatileData().getInt(TOTAL_TANKS);
  }

  @Override
  protected Iterator<ModifierEntry> getIterator(IToolStackView tool) {
    return tool.getModifierList().iterator();
  }

  @Override
  protected FluidModifierHook getHook(ModifierEntry entry) {
    indexEntry = entry;
    return entry.getHook(HOOK);
  }

  @Override
  public FluidStack getFluidInTank(int tank) {
    ItemStack copy = getCopy();
    if (!copy.isEmpty()) {
      ToolStack tool = ToolStack.from(copy);
      FluidModifierHook hook = findHook(tool, tank);
      if (hook != null) {
        return hook.getFluidInTank(tool, indexEntry, tank - startIndex);
      }
    }
    return FluidStack.EMPTY;
  }

  @Override
  public int getTankCapacity(int tank) {
    ItemStack copy = getCopy();
    if (!copy.isEmpty()) {
      ToolStack tool = ToolStack.from(copy);
      FluidModifierHook hook = findHook(tool, tank);
      if (hook != null) {
        return hook.getTankCapacity(tool, indexEntry, tank - startIndex);
      }
    }
    return 0;
  }

  public boolean isFluidValid(int tank, FluidStack stack) {
    ItemStack copy = getCopy();
    if (!copy.isEmpty()) {
      ToolStack tool = ToolStack.from(copy);
      FluidModifierHook hook = findHook(tool, tank);
      if (hook != null) {
        return hook.isFluidValid(tool, indexEntry, tank - startIndex, stack);
      }
    }
    return false;
  }

  @Override
  public int fill(FluidStack resource, TransactionContext transaction) {
    if (resource.isEmpty()) {
      return 0;
    }
    ItemStack copy = getCopy();
    if (copy.isEmpty()) {
      return 0;
    }
    ToolStack tool = ToolStack.from(copy);
    int filled = fill(tool, resource, FluidAction.EXECUTE);
    if (filled > 0) {
      tool.updateStack(copy);
      try (Transaction nested = transaction.openNested()) {
        if (context.exchange(ItemVariant.of(copy), 1, nested) == 1) {
          nested.commit();
          return filled;
        }
      }
    }
    return 0;
  }

  @Override
  public FluidStack drain(FluidStack resource, TransactionContext transaction) {
    if (resource.isEmpty()) {
      return FluidStack.EMPTY;
    }
    ItemStack copy = getCopy();
    if (copy.isEmpty()) {
      return FluidStack.EMPTY;
    }
    ToolStack tool = ToolStack.from(copy);
    FluidStack drained = drain(tool, resource, FluidAction.EXECUTE);
    if (!drained.isEmpty()) {
      tool.updateStack(copy);
      try (Transaction nested = transaction.openNested()) {
        if (context.exchange(ItemVariant.of(copy), 1, nested) == 1) {
          nested.commit();
          return drained;
        }
      }
    }
    return FluidStack.EMPTY;
  }

  @Override
  public FluidStack drain(int maxDrain, TransactionContext transaction) {
    if (maxDrain <= 0) {
      return FluidStack.EMPTY;
    }
    ItemStack copy = getCopy();
    if (copy.isEmpty()) {
      return FluidStack.EMPTY;
    }
    ToolStack tool = ToolStack.from(copy);
    FluidStack drained = drain(tool, maxDrain, FluidAction.EXECUTE);
    if (!drained.isEmpty()) {
      tool.updateStack(copy);
      try (Transaction nested = transaction.openNested()) {
        if (context.exchange(ItemVariant.of(copy), 1, nested) == 1) {
          nested.commit();
          return drained;
        }
      }
    }
    return FluidStack.EMPTY;
  }

  /** Adds the tanks from the fluid modifier to the tool */
  public static void addTanks(ModifierEntry modifier, ModDataNBT volatileData, FluidModifierHook hook) {
    volatileData.putInt(TOTAL_TANKS, hook.getTanks(volatileData, modifier) + volatileData.getInt(TOTAL_TANKS));
  }

  /**
   * Interface for modifiers with fluid storage to return.
   * @deprecated We are considering removing this interface in favor of a much simpler tool tank implementation.
   * For most use-cases {@link ToolTankHelper} is sufficient. If it does not cover your usecase, please leave a comment on <a href="https://github.com/SlimeKnights/TinkersConstruct/issues/5353">GitHub #5353</a>.
   */
  @SuppressWarnings("unused")
  @Deprecated
  public interface FluidModifierHook {
    /**
     * Determines how many fluid tanks are used by this modifier
     * @param volatileData  Tool data to check
     * @param modifier      Modifier to consider
     * @return  Number of tanks used
     */
    default int getTanks(IModDataView volatileData, ModifierEntry modifier) {
      return 1;
    }

    /**
     * Gets the fluid in the given tank
     * @param tool      Tool instance
     * @param modifier  Entry instance
     * @param tank      Tank index
     * @return  Fluid in the given tank
     */
    default FluidStack getFluidInTank(IToolStackView tool, ModifierEntry modifier, int tank) {
      return FluidStack.EMPTY;
    }

    /**
     * Gets the max capacity for the given tank
     * @param tool      Tool instance
     * @param modifier  Entry instance
     * @param tank      Tank index
     * @return  Capacity of the given tank
     */
    default int getTankCapacity(IToolStackView tool, ModifierEntry modifier, int tank) {
      return 0;
    }

    /**
     * Checks if the fluid is valid for the given tank
     * @param tool      Tool instance
     * @param modifier  Entry instance
     * @param tank      Tank index
     * @param fluid  Fluid to insert
     * @return  True if the fluid is valid
     */
    default boolean isFluidValid(IToolStackView tool, ModifierEntry modifier, int tank, FluidStack fluid) {
      return true;
    }

    /**
     * Fills fluid into tanks
     * @param tool      Tool instance
     * @param modifier  Entry instance
     * @param resource  FluidStack representing the Fluid and maximum amount of fluid to be filled. If you want to store this stack, make a copy
     * @param action   If SIMULATE, fill will only be simulated.
     * @return Amount of resource that was (or would have been, if simulated) filled.
     */
    int fill(IToolStackView tool, ModifierEntry modifier, FluidStack resource, FluidAction action);

    /**
     * Drains fluid out of tanks, distribution is left entirely to the storage.
     * @param tool      Tool instance
     * @param modifier  Entry instance
     * @param resource  FluidStack representing the Fluid and maximum amount of fluid to be drained.
     * @param action    If SIMULATE, drain will only be simulated.
     * @return FluidStack representing the Fluid and amount that was (or would have been, if
     * simulated) drained.
     */
    FluidStack drain(IToolStackView tool, ModifierEntry modifier, FluidStack resource, FluidAction action);

    /**
     * Drains fluid out of internal tanks, distribution is left entirely to the storage.
     * @param tool      Tool instance
     * @param modifier  Entry instance
     * @param maxDrain  Maximum amount of fluid to drain.
     * @param action    If SIMULATE, drain will only be simulated.
     * @return FluidStack representing the Fluid and amount that was (or would have been, if
     * simulated) drained.
     */
    FluidStack drain(IToolStackView tool, ModifierEntry modifier, int maxDrain, FluidAction action);
  }

  /** Logic to merge multiple fluid hooks */
  @RequiredArgsConstructor
  private static class FluidModifierHookMerger extends FluidModifierHookIterator<FluidModifierHook> implements FluidModifierHook {
    private final Collection<FluidModifierHook> modules;

    @Override
    protected Iterator<FluidModifierHook> getIterator(IToolStackView tool) {
      return modules.iterator();
    }

    @Override
    protected FluidModifierHook getHook(FluidModifierHook entry) {
      return entry;
    }

    /** Gets the given hook */
    @Nullable
    private FluidModifierHook findHook(IToolStackView tool, ModifierEntry modifier, int tank) {
      indexEntry = modifier;
      return this.findHook(tool, tank);
    }

    @Override
    public int getTanks(IModDataView volatileData, ModifierEntry modifier) {
      int sum = 0;
      for (FluidModifierHook module : modules) {
        sum += module.getTanks(volatileData, modifier);
      }
      return sum;
    }

    @Override
    public FluidStack getFluidInTank(IToolStackView tool, ModifierEntry modifier, int tank) {
      FluidModifierHook hook = findHook(tool, modifier, tank);
      if (hook != null) {
        return hook.getFluidInTank(tool, modifier, tank - startIndex);
      }
      return FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(IToolStackView tool, ModifierEntry modifier, int tank) {
      FluidModifierHook hook = findHook(tool, modifier, tank);
      if (hook != null) {
        return hook.getTankCapacity(tool, modifier, tank - startIndex);
      }
      return 0;
    }

    @Override
    public boolean isFluidValid(IToolStackView tool, ModifierEntry modifier, int tank, FluidStack fluid) {
      FluidModifierHook hook = findHook(tool, modifier, tank);
      if (hook != null) {
        return hook.isFluidValid(tool, modifier, tank - startIndex, fluid);
      }
      return false;
    }

    @Override
    public int fill(IToolStackView tool, ModifierEntry modifier, FluidStack resource, FluidAction action) {
      indexEntry = modifier;
      return fill(tool, resource, action);
    }

    @Override
    public FluidStack drain(IToolStackView tool, ModifierEntry modifier, FluidStack resource, FluidAction action) {
      indexEntry = modifier;
      return drain(tool, resource, action);
    }

    @Override
    public FluidStack drain(IToolStackView tool, ModifierEntry modifier, int maxDrain, FluidAction action) {
      indexEntry = modifier;
      return drain(tool, maxDrain, action);
    }
  }
}
