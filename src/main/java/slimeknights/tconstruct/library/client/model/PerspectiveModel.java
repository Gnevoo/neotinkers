package slimeknights.tconstruct.library.client.model;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;

/** Item model that is drawn as a different model in some displays, such as a flat one in menus */
public interface PerspectiveModel/*? if >=1.21.4 {*//* extends slimeknights.mantle.client.model.item.OverridesItemModel.DisplayModel*//*?} else {*//*?}*/ {
  /**
   * Gets the model to draw, which also gives the transforms
   * @param display  Where the item is drawn
   * @return  Model for the display, this same model for the default
   */
  BakedModel forDisplay(ItemDisplayContext display);

  /** Gets the model of any item model for the given display */
  static BakedModel resolve(BakedModel model, ItemDisplayContext display) {
    // the model of a display may be made of other models with displays
    while (model instanceof PerspectiveModel perspective) {
      BakedModel next = perspective.forDisplay(display);
      if (next == model) {
        break;
      }
      model = next;
    }
    return model;
  }
}
