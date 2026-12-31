package slimeknights.tconstruct.mixin.old;

//? if <1.17 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;

// The client only asked to fly with the elytra of the game. This is the only time that it looks at the armor there
@Mixin(LocalPlayer.class)
public abstract class OldLocalPlayerMixin {
  @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"))
  private ItemStack tconstruct$fly(LocalPlayer self, EquipmentSlot slot, Operation<ItemStack> original) {
    ItemStack stack = original.call(self, slot);
    if (slot == EquipmentSlot.CHEST && stack.getItem() instanceof ModifiableArmorItem && self.tryToStartFallFlying()) {
      self.connection.send(new ServerboundPlayerCommandPacket(self, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
    }
    return stack;
  }
}
*///?}
