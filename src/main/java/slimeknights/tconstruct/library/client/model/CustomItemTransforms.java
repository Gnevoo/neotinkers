package slimeknights.tconstruct.library.client.model;

import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.world.item.ItemDisplayContext;

import java.util.Map;

/** Transforms that a model defines for {@link slimeknights.tconstruct.library.TinkerItemDisplays}, implemented by {@link net.minecraft.client.renderer.block.model.ItemTransforms} */
public interface CustomItemTransforms {
  Map<ItemDisplayContext, ItemTransform> tconstruct$getCustomTransforms();

  void tconstruct$setCustomTransforms(Map<ItemDisplayContext, ItemTransform> transforms);
}
