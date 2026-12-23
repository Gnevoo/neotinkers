package slimeknights.tconstruct.shared;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.gui.Font;
import slimeknights.mantle.client.model.geometry.GeometryLoaders;
import slimeknights.mantle.client.screen.book.BookScreen;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.client.book.TinkerBook;
import slimeknights.tconstruct.library.client.model.UniqueGuiModel;
import slimeknights.tconstruct.library.utils.DomainDisplayName;
import slimeknights.tconstruct.shared.client.FluidParticle;

/**
 * Client setup shared by all packages
 */
public class CommonsClientEvents {
  /** Registers the shared models, particles and book fonts */
  public static void init() {
    DomainDisplayName.init();

    GeometryLoaders.register(TConstruct.getResource("gui"), UniqueGuiModel.LOADER);

    // fonts do not exist yet
    ClientLifecycleEvents.CLIENT_STARTED.register(client -> setBookFonts());
    ParticleFactoryRegistry.getInstance().register(TinkerCommons.fluidParticle.get(), new FluidParticle.Factory());
  }

  /** Makes our books use the uniform font */
  private static void setBookFonts() {
    Font unicode = BookScreen.getUniformFont();
    TinkerBook.MATERIALS_AND_YOU.fontRenderer = unicode;
    TinkerBook.TINKERS_GADGETRY.fontRenderer = unicode;
    TinkerBook.PUNY_SMELTING.fontRenderer = unicode;
    TinkerBook.MIGHTY_SMELTING.fontRenderer = unicode;
    TinkerBook.FANTASTIC_FOUNDRY.fontRenderer = unicode;
    TinkerBook.ENCYCLOPEDIA.fontRenderer = unicode;

  }
}
