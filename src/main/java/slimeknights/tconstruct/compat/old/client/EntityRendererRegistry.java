package slimeknights.tconstruct.compat.old.client;

//? if <1.17 {
/*import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

// Registers renderers of entities, as the class that the Fabric API has since 1.17
public final class EntityRendererRegistry {
  private EntityRendererRegistry() {}

  @SuppressWarnings("unchecked")
  public static <E extends Entity> void register(EntityType<? extends E> type, EntityRendererProvider<E> provider) {
    net.fabricmc.fabric.api.client.rendereregistry.v1.EntityRendererRegistry.INSTANCE.register((EntityType<E>) type,
      (dispatcher, context) -> (EntityRenderer<E>) provider.create(new EntityRendererProvider.Context(dispatcher, context.getItemRenderer())));
  }
}
*///?}
