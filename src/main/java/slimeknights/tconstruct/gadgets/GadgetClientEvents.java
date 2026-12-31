package slimeknights.tconstruct.gadgets;

//? if <1.19.4 {
/*import net.fabricmc.fabric.api.client.model.ModelLoadingRegistry;
*///?} else {
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
//?}
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import slimeknights.tconstruct.gadgets.client.FancyArmorStandRenderer;
import slimeknights.tconstruct.gadgets.client.FancyItemFrameRenderer;
import slimeknights.tconstruct.gadgets.entity.shuriken.ShurikenEntityBase;
import slimeknights.tconstruct.tools.client.material.ThrownShurikenRenderer;

//? if >=1.21.5 {
/*import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.resources.ResourceLocation;
import java.util.HashMap;
import java.util.Map;
*///?}

/**
 * Client setup of Tinkers' gadgets
 */
public class GadgetClientEvents {
  //? if >=1.21.5 {
  /*// keys for the extra frame models; FancyItemFrameRenderer fetches the baked models with these
  public static final Map<ResourceLocation, ExtraModelKey<BlockStateModel>> FRAME_MODEL_KEYS = new HashMap<>();

  static {
    for (ResourceLocation id : FancyItemFrameRenderer.getModels()) {
      FRAME_MODEL_KEYS.put(id, ExtraModelKey.create(id::toString));
    }
  }
  *///?}

  /** Registers the entity renderers and item frame models */
  public static void init() {
    //? if <1.17 {
    /*// the game only knew its own entities
    net.fabricmc.fabric.api.event.client.player.ClientPickBlockGatherCallback.EVENT.register((player, hit) ->
      hit instanceof net.minecraft.world.phys.EntityHitResult entity ? ((slimeknights.tconstruct.compat.old.OldEntity)entity.getEntity()).getPickResult() : net.minecraft.world.item.ItemStack.EMPTY);
    *///?}
    //? if >=1.21.5 {
    /*ModelLoadingPlugin.register(context -> {
      for (Map.Entry<ResourceLocation, ExtraModelKey<BlockStateModel>> entry : FRAME_MODEL_KEYS.entrySet()) {
        context.addModel(entry.getValue(), SimpleUnbakedExtraModel.blockStateModel(entry.getKey()));
      }
    });*///?} elif <1.19.4 {
    /*// 1.19.3 Fabric API loads models through ModelLoadingRegistry instead
    ModelLoadingRegistry.INSTANCE.registerModelProvider((manager, out) -> FancyItemFrameRenderer.getModels().forEach(out));
    *///?} else {
    ModelLoadingPlugin.register(context -> context.addModels(FancyItemFrameRenderer.getModels()));
    //?}

    EntityRendererRegistry.register(TinkerGadgets.itemFrameEntity.get(), FancyItemFrameRenderer::new);
    EntityRendererRegistry.register(TinkerGadgets.armorStandEntity.get(), FancyArmorStandRenderer::new);
    EntityRendererProvider<ThrowableItemProjectile> throwable = ThrownItemRenderer::new;
    EntityRendererRegistry.register(TinkerGadgets.glowBallEntity.get(), throwable);
    EntityRendererRegistry.register(TinkerGadgets.eflnEntity.get(), throwable);
    EntityRendererProvider<ShurikenEntityBase> shuriken = ThrownShurikenRenderer::new;
    EntityRendererRegistry.register(TinkerGadgets.quartzShurikenEntity.get(), shuriken);
    EntityRendererRegistry.register(TinkerGadgets.flintShurikenEntity.get(), shuriken);
  }
}
