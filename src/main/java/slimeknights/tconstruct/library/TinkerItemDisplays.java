package slimeknights.tconstruct.library;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.world.item.ItemDisplayContext;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

/**
 * Custom transform types used for tinkers item rendering.
 * The constants are created by {@link slimeknights.tconstruct.mixin.ItemDisplayContextMixin} from {@link TinkerItemDisplayType}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TinkerItemDisplays {
  private static final Map<ItemDisplayContext, TinkerItemDisplayType> TYPES = new EnumMap<>(ItemDisplayContext.class);

  /** Used by the melter and smeltery for display of items its melting */
  public static final ItemDisplayContext MELTER = get(TinkerItemDisplayType.MELTER);
  /** Used by the part builder, crafting station, tinkers station, and tinker anvil */
  public static final ItemDisplayContext TABLE = get(TinkerItemDisplayType.TABLE);
  /** Used by the casting table for item rendering */
  public static final ItemDisplayContext CASTING_TABLE = get(TinkerItemDisplayType.CASTING_TABLE);
  /** Used by the casting basin for item rendering */
  public static final ItemDisplayContext CASTING_BASIN = get(TinkerItemDisplayType.CASTING_BASIN);
  /** Used by the fluid cannon for display of the item in front */
  public static final ItemDisplayContext FLUID_CANNON = get(TinkerItemDisplayType.FLUID_CANNON);
  /** Used by throwing to allow adjusting the tool position */
  public static final ItemDisplayContext THROWN = get(TinkerItemDisplayType.THROWN);

  private static ItemDisplayContext get(TinkerItemDisplayType type) {
    ItemDisplayContext context = ItemDisplayContext.valueOf(type.getConstantName());
    TYPES.put(context, type);
    return context;
  }

  /** Gets our type for the given context, or null if it is not ours */
  @Nullable
  public static TinkerItemDisplayType getType(ItemDisplayContext context) {
    return TYPES.get(context);
  }
}
