package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.TinkerItemDisplayType;

import java.util.Arrays;

/** Adds our displays to the enum before its codec and network ids are built from the list of values */
@Mixin(ItemDisplayContext.class)
public abstract class ItemDisplayContextMixin {
  //? if <1.19.4 {
  /*@Invoker("<init>")
  private static ItemDisplayContext tconstruct$create(String constantName, int ordinal) {
    throw new AssertionError();
  }

  @ModifyReturnValue(method = "$values", at = @At("RETURN"))
  private static ItemDisplayContext[] tconstruct$addDisplays(ItemDisplayContext[] original) {
    TinkerItemDisplayType[] types = TinkerItemDisplayType.values();
    ItemDisplayContext[] values = Arrays.copyOf(original, original.length + types.length);
    for (int i = 0; i < types.length; i++) {
      int index = original.length + i;
      values[index] = tconstruct$create(types[i].getConstantName(), index);
    }
    return values;
  }
  *///?} else {
  @Invoker("<init>")
  private static ItemDisplayContext tconstruct$create(String constantName, int ordinal, int id, String serializedName) {
    throw new AssertionError();
  }

  @ModifyReturnValue(method = "$values", at = @At("RETURN"))
  private static ItemDisplayContext[] tconstruct$addDisplays(ItemDisplayContext[] original) {
    TinkerItemDisplayType[] types = TinkerItemDisplayType.values();
    ItemDisplayContext[] values = Arrays.copyOf(original, original.length + types.length);
    for (int i = 0; i < types.length; i++) {
      int index = original.length + i;
      values[index] = tconstruct$create(types[i].getConstantName(), index, index, types[i].getSerializedName());
    }
    return values;
  }
  //?}
}
