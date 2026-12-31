package slimeknights.tconstruct.compat.old.client;

//? if <1.17 {
/*import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.entity.Entity;

// Makes the renderer of an entity, as the class that the game has since 1.17
@FunctionalInterface
public interface EntityRendererProvider<T extends Entity> {
  EntityRenderer<T> create(Context context);

  record Context(EntityRenderDispatcher dispatcher, ItemRenderer itemRenderer) {
    public ItemRenderer getItemRenderer() {
      return itemRenderer;
    }

    public EntityModelSet getModelSet() {
      return EntityModelSet.INSTANCE;
    }
  }
}
*///?}
