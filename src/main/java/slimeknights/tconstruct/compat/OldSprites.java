package slimeknights.tconstruct.compat;

//? if <1.19.3 {
/*import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.fabric.api.event.client.ClientSpriteRegistryCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.inventory.InventoryMenu;
import slimeknights.mantle.compat.resource.FileToIdConverter;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfo;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;

// Textures that the atlas of blocks has thanks to its data since 1.19.3. The banners of the shields do not have a file, so this makes them from those of the game
public final class OldSprites implements ResourceManager {
  private static final FileToIdConverter TEXTURES = new FileToIdConverter("textures", ".png");
  private static final String BANNER_FOLDER = "item/tool/armor/plate/shield/banner_large/";
  // part of the texture of the shield, where it goes and size of the result
  private static final int CROP_X = 2, CROP_Y = 2, CROP_WIDTH = 10, CROP_HEIGHT = 20, OFFSET_X = 11, OFFSET_Y = 8, SIZE = 32;

  private final ResourceManager manager;

  private OldSprites(ResourceManager manager) {
    this.manager = manager;
  }

  public static ResourceManager wrap(ResourceManager manager) {
    return new OldSprites(manager);
  }

  public static void register() {
    ClientSpriteRegistryCallback.event(InventoryMenu.BLOCK_ATLAS).register((atlas, registry) -> {
      ResourceManager manager = Minecraft.getInstance().getResourceManager();
      for (String folder : new String[] {"textures/gui/modifiers", "textures/gui/tinker_pattern"}) {
        manager.listResources(folder, file -> file.getPath().endsWith(".png")).keySet().forEach(file -> registry.register(TEXTURES.fileToId(file)));
      }
      Sheets.SHIELD_MATERIALS.keySet().forEach(pattern -> registry.register(TConstruct.getResource(BANNER_FOLDER + MaterialRenderInfo.getSuffix(name(pattern)))));
    });
  }

  @Override
  //? if <1.19 {
  /^public net.minecraft.server.packs.resources.Resource getResource(ResourceLocation file) throws IOException {
    ResourceManager files = manager;
    if (files.hasResource(file)) {
      return files.getResource(file);
    }
    Optional<InputStream> banner = getBanner(file);
    return banner.isPresent() ? new net.minecraft.server.packs.resources.SimpleResource("tconstruct", file, banner.get(), null) : files.getResource(file);
  }
  ^///?} else {
  public Optional<Resource> getResource(ResourceLocation file) {
    Optional<Resource> resource = manager.getResource(file);
    return resource.isPresent() ? resource : getShield(file).map(shield -> new Resource(shield.sourcePackId(), () -> crop(shield)));
  }
  //?}

  // Finds the texture of the game that has the banner of one of our files
  private Optional<Resource> getShield(ResourceLocation file) {
    if (file.getNamespace().equals(TConstruct.MOD_ID) && file.getPath().startsWith("textures/" + BANNER_FOLDER)) {
      String suffix = TEXTURES.fileToId(file).getPath().substring(BANNER_FOLDER.length());
      return Sheets.SHIELD_MATERIALS.entrySet().stream()
        .filter(entry -> MaterialRenderInfo.getSuffix(name(entry.getKey())).equals(suffix)).findFirst()
        .flatMap(entry -> manager.getResource(TEXTURES.idToFile(entry.getValue().texture())));
    }
    return Optional.empty();
  }

  //? if <1.19 {
  /^private Optional<InputStream> getBanner(ResourceLocation file) throws IOException {
    Optional<Resource> shield = getShield(file);
    return shield.isPresent() ? Optional.of(crop(shield.get())) : Optional.empty();
  }

  private static ResourceLocation name(net.minecraft.world.level.block.entity.BannerPattern pattern) {
    return new ResourceLocation(pattern.getFilename());
  }
  ^///?} else {
  private static ResourceLocation name(net.minecraft.resources.ResourceKey<?> pattern) {
    return pattern.location();
  }
  //?}

  // Takes the banner out of the texture of a shield
  private static InputStream crop(Resource shield) throws IOException {
    try (InputStream stream = shield.open(); NativeImage original = NativeImage.read(stream)) {
      // resource packs can have bigger textures
      int scale = original.getWidth() / 64;
      if (scale == 0) {
        throw new IOException("The texture of the shield is smaller than 64");
      }
      try (NativeImage result = new NativeImage(SIZE * scale, SIZE * scale, true)) {
        for (int x = 0; x < CROP_WIDTH * scale; x++) {
          for (int y = 0; y < CROP_HEIGHT * scale; y++) {
            result.setPixelRGBA(OFFSET_X * scale + x, OFFSET_Y * scale + y, original.getPixelRGBA(CROP_X * scale + x, CROP_Y * scale + y));
          }
        }
        return new ByteArrayInputStream(result.asByteArray());
      }
    }
  }

  @Override
  public Set<String> getNamespaces() {
    return manager.getNamespaces();
  }

  //? if <1.19 {
  /^@Override
  public boolean hasResource(ResourceLocation file) {
    return manager.hasResource(file) || getShield(file).isPresent();
  }

  @Override
  public List<net.minecraft.server.packs.resources.Resource> getResources(ResourceLocation file) throws IOException {
    ResourceManager files = manager;
    return files.getResources(file);
  }

  @Override
  public java.util.Collection<ResourceLocation> listResources(String folder, Predicate<String> filter) {
    ResourceManager files = manager;
    return files.listResources(folder, filter);
  }
  ^///?} else {
  @Override
  public List<Resource> getResourceStack(ResourceLocation file) {
    return manager.getResourceStack(file);
  }

  @Override
  public Map<ResourceLocation, Resource> listResources(String folder, Predicate<ResourceLocation> filter) {
    return manager.listResources(folder, filter);
  }

  @Override
  public Map<ResourceLocation, List<Resource>> listResourceStacks(String folder, Predicate<ResourceLocation> filter) {
    return manager.listResourceStacks(folder, filter);
  }
  //?}

  @Override
  public Stream<PackResources> listPacks() {
    return manager.listPacks();
  }
}
*///?}
