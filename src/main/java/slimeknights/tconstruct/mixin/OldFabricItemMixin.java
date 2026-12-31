package slimeknights.tconstruct.mixin;

//? if <1.18.2 {
/*import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.compat.OldFabricItem;

// Gives the stack to the items that need it
@Mixin(ItemStack.class)
public class OldFabricItemMixin {
  @WrapOperation(method = "getAttributeModifiers", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;getDefaultAttributeModifiers(Lnet/minecraft/world/entity/EquipmentSlot;)Lcom/google/common/collect/Multimap;"))
  private Multimap<Attribute,AttributeModifier> tconstruct$attributes(Item item, EquipmentSlot slot, Operation<Multimap<Attribute,AttributeModifier>> original) {
    return item instanceof OldFabricItem fabric ? fabric.getAttributeModifiers((ItemStack) (Object) this, slot) : original.call(item, slot);
  }

  @WrapOperation(method = "isCorrectToolForDrops", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;isCorrectToolForDrops(Lnet/minecraft/world/level/block/state/BlockState;)Z"))
  private boolean tconstruct$isSuitable(Item item, BlockState state, Operation<Boolean> original) {
    return item instanceof OldFabricItem fabric ? fabric.isSuitableFor((ItemStack) (Object) this, state) : original.call(item, state);
  }
}
*///?}
