package slimeknights.tconstruct.compat.old.client;

//? if <1.17 {
/*import net.minecraft.client.model.HumanoidHeadModel;
import net.minecraft.client.model.SkullModel;
import net.minecraft.resources.ResourceLocation;

// Names of the models of the game that we use
public final class ModelLayers {
  private ModelLayers() {}

  public static final ModelLayerLocation CREEPER_HEAD = head("creeper_head", () -> new SkullModel(0, 0, 64, 32));
  public static final ModelLayerLocation SKELETON_SKULL = head("skeleton_skull", () -> new SkullModel(0, 0, 64, 32));
  public static final ModelLayerLocation WITHER_SKELETON_SKULL = head("wither_skeleton_skull", () -> new SkullModel(0, 0, 64, 32));
  public static final ModelLayerLocation ZOMBIE_HEAD = head("zombie_head", HumanoidHeadModel::new);
  public static final ModelLayerLocation PLAYER_INNER_ARMOR = new ModelLayerLocation(new ResourceLocation("player"), "inner_armor");
  public static final ModelLayerLocation PLAYER_OUTER_ARMOR = new ModelLayerLocation(new ResourceLocation("player"), "outer_armor");

  private static ModelLayerLocation head(String name, LayerDefinition definition) {
    ModelLayerLocation location = new ModelLayerLocation(new ResourceLocation(name), "main");
    EntityModelLayerRegistry.registerModelLayer(location, () -> definition);
    return location;
  }
}
*///?}
