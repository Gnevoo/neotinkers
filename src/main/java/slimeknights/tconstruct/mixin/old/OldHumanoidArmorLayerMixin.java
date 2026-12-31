package slimeknights.tconstruct.mixin.old;

//? if <1.18 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.compat.old.client.ArmorRenderer;

// Draws the armor that has a renderer
@Mixin(HumanoidArmorLayer.class)
public abstract class OldHumanoidArmorLayerMixin<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> extends RenderLayer<T,M> {
  private OldHumanoidArmorLayerMixin(RenderLayerParent<T,M> parent) {
    super(parent);
  }

  @SuppressWarnings("unchecked")
  @Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
  private void tconstruct$renderArmor(PoseStack matrices, MultiBufferSource buffers, T entity, EquipmentSlot slot, int light, A model, CallbackInfo ci) {
    ItemStack stack = entity.getItemBySlot(slot);
    ArmorRenderer renderer = ArmorRenderer.get(stack.getItem());
    if (renderer != null) {
      renderer.render(matrices, buffers, stack, entity, slot, light, (HumanoidModel<LivingEntity>) getParentModel());
      ci.cancel();
    }
  }
}
*///?}
