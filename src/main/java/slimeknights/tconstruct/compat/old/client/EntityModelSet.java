package slimeknights.tconstruct.compat.old.client;

//? if <1.17 {
/*import net.minecraft.client.model.SkullModel;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

// Models of the heads by name
public final class EntityModelSet {
  static final Map<ModelLayerLocation,Supplier<LayerDefinition>> LAYERS = new HashMap<>();
  public static final EntityModelSet INSTANCE = new EntityModelSet();

  private EntityModelSet() {}

  public SkullModel head(ModelLayerLocation location) {
    Supplier<LayerDefinition> definition = LAYERS.get(location);
    if (definition == null) {
      throw new IllegalArgumentException("No model for " + location);
    }
    return definition.get().create();
  }
}
*///?}
