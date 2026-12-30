package slimeknights.tconstruct.mixin;

import javax.annotation.Nullable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.tools.item.DurableToolItem;

/** Our tools may be renamed in an anvil, but they are repaired and upgraded in the tinker station */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
  @Shadow
  @Final
  private DataSlot cost;

  private AnvilMenuMixin(@Nullable MenuType<?> type, int containerId, Inventory inventory, ContainerLevelAccess access) {
    super(type, containerId, inventory, access/*? if >=1.21.2 {*//*, null*//*?}*/);
  }

  @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
  private void tconstruct$createResult(CallbackInfo ci) {
    if (inputSlots.getItem(0).getItem() instanceof DurableToolItem && !inputSlots.getItem(1).isEmpty()) {
      resultSlots.setItem(0, ItemStack.EMPTY);
      cost.set(0);
      ci.cancel();
    }
  }
}
