package slimeknights.tconstruct.compat.old.client;

//? if <1.18 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

// Draws the armor of an item, as the class that the Fabric API has since 1.17.1. HumanoidArmorLayerMixin uses them
@FunctionalInterface
public interface ArmorRenderer {
  Map<Item,ArmorRenderer> RENDERERS = new HashMap<>();

  void render(PoseStack matrices, MultiBufferSource buffers, ItemStack stack, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<LivingEntity> contextModel);

  static void register(ArmorRenderer renderer, Item item) {
    RENDERERS.put(item, renderer);
  }

  @Nullable
  static ArmorRenderer get(Item item) {
    return RENDERERS.get(item);
  }
}
*///?}
