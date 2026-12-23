package slimeknights.tconstruct.mixin;

import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.json.loot.equipment.MobEquipmentManager;

/** Marks the mobs that just spawned, to replace their equipment */
@Mixin(Mob.class)
public abstract class MobMixin implements MobEquipmentManager.FreshMob {
  @Unique
  private boolean tconstruct$fresh = false;

  @Inject(method = "finalizeSpawn", at = @At("HEAD"))
  private void tconstruct$markFresh(CallbackInfoReturnable<?> cir) {
    tconstruct$fresh = true;
  }

  @Override
  public boolean tconstruct$takeFresh() {
    boolean fresh = tconstruct$fresh;
    tconstruct$fresh = false;
    return fresh;
  }
}
