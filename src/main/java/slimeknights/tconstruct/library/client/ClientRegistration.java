//? if >=26.4 {
/*package slimeknights.tconstruct.library.client;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Objects;

/^* Registers screens and renderers, which are registries since Minecraft 26.4. An object can only be registered once, so each gets its own. ^/
public final class ClientRegistration {
  private ClientRegistration() {}

  public static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(MenuType<? extends M> type, MenuScreens.ScreenConstructor<M,U> screen) {
    MenuScreens.ScreenConstructor<M,U> unique = screen::create;
    Registry.register(BuiltInClientRegistries.MENU_SCREEN, Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type)), unique);
  }

  public static <T extends BlockEntity, S extends BlockEntityRenderState> void register(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T,S> renderer) {
    BlockEntityRendererProvider<T,S> unique = renderer::create;
    Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)), unique);
  }

  public static <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> renderer) {
    EntityRendererProvider<T> unique = renderer::create;
    Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), unique);
  }
}
*///?}
