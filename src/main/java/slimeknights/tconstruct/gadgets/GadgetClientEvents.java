package slimeknights.tconstruct.gadgets;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import slimeknights.tconstruct.gadgets.client.FancyArmorStandRenderer;
import slimeknights.tconstruct.gadgets.client.FancyItemFrameRenderer;
import slimeknights.tconstruct.gadgets.entity.shuriken.ShurikenEntityBase;
import slimeknights.tconstruct.tools.client.material.ThrownShurikenRenderer;

/**
 * Client setup of Tinkers' gadgets
 */
public class GadgetClientEvents {
  /** Registers the entity renderers and item frame models */
  public static void init() {
    ModelLoadingPlugin.register(context -> context.addModels(FancyItemFrameRenderer.getModels()));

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
