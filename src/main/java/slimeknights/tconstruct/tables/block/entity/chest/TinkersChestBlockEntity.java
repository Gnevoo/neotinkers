package slimeknights.tconstruct.tables.block.entity.chest;

import lombok.Getter;
import lombok.experimental.Accessors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.6 {
/*import net.minecraft.world.level.storage.ValueOutput;
*///?}
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.tables.TinkerTables;
import slimeknights.tconstruct.tables.block.entity.inventory.AbstractChestItemHandler;

/**
 * Chest holding 64 slots of 16 items each
 */
public class TinkersChestBlockEntity extends AbstractChestBlockEntity {
  /** NBT tag for colors of the chest */
  public static final String TAG_CHEST_COLOR = "color";
  /** Default color for a chest */
  public static final int DEFAULT_COLOR = 0x407686;
  public static final Component NAME = TConstruct.makeTranslation("gui", "tinkers_chest");

  /** Current display color for the chest */
  @Getter
  private int color = DEFAULT_COLOR;
  /** If true, a custom color was set */
  @Getter @Accessors(fluent = true)
  private boolean hasColor = false;

  public TinkersChestBlockEntity(BlockPos pos, BlockState state) {
    super(TinkerTables.tinkersChestTile.get(), pos, state, NAME, new TinkersChestItemHandler());
  }

  /** Sets the color of the chest */
  public void setColor(int color) {
    this.color = color;
    this.hasColor = true;
  }

  @Override
  public boolean canInsert(Player player, ItemStack heldItem) {
    return false;
  }

  @Override
  public void saveSynced(CompoundTag tags, HolderLookup.Provider registries) {
    super.saveSynced(tags, registries);
    if (hasColor) {
      tags.putInt(TAG_CHEST_COLOR, color);
    }
  }

  @Override
  public void loadAdditional(CompoundTag tags, HolderLookup.Provider registries) {
    super.loadAdditional(tags, registries);
    if (tags.contains(TAG_CHEST_COLOR, Tag.TAG_ANY_NUMERIC)) {
      setColor(tags.getInt(TAG_CHEST_COLOR));
    }
  }


  /* Item components, the item stores the color in DYED_COLOR, copied by the loot table and pick block */

  //? if >=1.20.5 {
  @Override
  protected void applyImplicitComponents(/*? if >=1.21.5 {*//*net.minecraft.core.component.DataComponentGetter*//*?} else {*/DataComponentInput/*?}*/ input) {
    super.applyImplicitComponents(input);
    DyedItemColor dyed = input.get(DataComponents.DYED_COLOR);
    if (dyed != null) {
      setColor(dyed.rgb());
    } else {
      // chests broken before the loot table copied the component hold the color in custom data where 1.20 stored it, restore it on placement
      //? if >=1.21.5 {
      /*CompoundTag display = input.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompoundOrEmpty("display");*/
      //?} else {
      CompoundTag display = input.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound("display");
      //?}
      if (display.contains(TAG_CHEST_COLOR, Tag.TAG_ANY_NUMERIC)) {
        setColor(display.getInt(TAG_CHEST_COLOR));
      }
    }
  }

  @Override
  protected void collectImplicitComponents(DataComponentMap.Builder builder) {
    super.collectImplicitComponents(builder);
    if (hasColor) {
      //? if >=1.21.5 {
      /*builder.set(DataComponents.DYED_COLOR, new DyedItemColor(color));
      *///?} else {
      builder.set(DataComponents.DYED_COLOR, new DyedItemColor(color, true));
      //?}
    }
  }

  @SuppressWarnings("deprecation")
  //? if >=1.21.6 {
  /*@Override
  public void removeComponentsFromTag(ValueOutput output) {
    super.removeComponentsFromTag(output);
    output.discard(TAG_CHEST_COLOR);
  }
  *///?} else {
  @Override
  public void removeComponentsFromTag(CompoundTag tag) {
    super.removeComponentsFromTag(tag);
    tag.remove(TAG_CHEST_COLOR);
  }
  //?}
  //?}

  /** Item handler for tinkers chests */
  public static class TinkersChestItemHandler extends AbstractChestItemHandler {
    public TinkersChestItemHandler() {
      super(64);
    }

    @Override
    public int getMaxStackSize() {
      return 16;
    }

    @Override
    public int getVisualSize() {
      return getContainerSize();
    }
  }
}
