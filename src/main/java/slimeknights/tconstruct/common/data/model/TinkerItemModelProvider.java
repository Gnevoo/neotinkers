package slimeknights.tconstruct.common.data.model;

import com.google.gson.JsonElement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.level.ItemLike;
import slimeknights.mantle.registration.object.ItemObject;
import slimeknights.tconstruct.common.registration.CastItemObject;
import slimeknights.tconstruct.gadgets.TinkerGadgets;
import slimeknights.tconstruct.library.tools.part.MaterialItem;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.tools.TinkerToolParts;
import slimeknights.tconstruct.world.TinkerWorld;

import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import static slimeknights.tconstruct.TConstruct.getResource;

/** Generates the Tinkers item models outside of tools. */
public class TinkerItemModelProvider {
  /** Consumes generated item models, given the model ID and a JSON supplier */
  private final BiConsumer<ResourceLocation,Supplier<JsonElement>> modelOutput;

  public TinkerItemModelProvider(BiConsumer<ResourceLocation,Supplier<JsonElement>> modelOutput) {
    this.modelOutput = modelOutput;
  }

  public void registerModels() {
    // tool parts //
    // rock
    part(TinkerToolParts.pickHead, "pickaxe/head", -2, 1);
    part(TinkerToolParts.hammerHead, "sledge_hammer/head", -3, 3);
    // axe
    part(TinkerToolParts.smallAxeHead, "hand_axe/head", -2, 3);
    part(TinkerToolParts.broadAxeHead, "broad_axe/blade", 0, 3);
    // blades
    part(TinkerToolParts.smallBlade);
    part(TinkerToolParts.broadBlade, "cleaver/head", -1, 1);
    // plates
    part(TinkerToolParts.adzeHead, "pickadze/adze", -5, 1);
    part(TinkerToolParts.largePlate);
    // bows
    part(TinkerToolParts.bowLimb, "longbow/limb_bottom", 5, -2);
    part(TinkerToolParts.bowGrip, "crossbow/body", -2, -2);
    part(TinkerToolParts.bowstring);
    part(TinkerToolParts.arrowHead, "ammo/arrow_head", -4, 3);
    part(TinkerToolParts.arrowShaft, "ammo/arrow_shaft", 1, -1);
    part(TinkerToolParts.fletching, "ammo/arrow_feather", 4, -5);
    // other
    part(TinkerToolParts.toolBinding);
    part(TinkerToolParts.toolHandle);
    part(TinkerToolParts.toughHandle);
    part(TinkerToolParts.toughBinding);
    part(TinkerToolParts.repairKit);
    part(TinkerToolParts.fakeIngot, "parts/ingot");
    // armor
    TinkerToolParts.plating.forEach((slot, item) -> {
      String texture = "armor/plate/" + slot.getName() + "/plating";
      if (slot == ArmorItem.Type.HELMET) {
        part(item, texture, 0, 2);
      } else if (slot == ArmorItem.Type.LEGGINGS) {
        part(item, texture, 0, 1);
      } else {
        part(item, texture);
      }
    });
    part(TinkerToolParts.maille);
    part(TinkerToolParts.shieldCore, "armor/plate/shield/core");
    // slimesuit
    part(TinkerToolParts.ribcage, "armor/slime/chestplate/ribcage");
    part(TinkerToolParts.shell, "armor/slime/leggings/shell", 0, -1);
    part(TinkerToolParts.laces, "armor/slime/boots/laces", 0, -1);

    // gauges
    generated(TinkerSmeltery.copperGauge, "block/smeltery/io/gauge");
    generated(TinkerSmeltery.obsidianGauge, "block/foundry/io/gauge");

    // casts //
    // basic
    basicItem(TinkerSmeltery.blankSandCast, "sand_cast/blank");
    basicItem(TinkerSmeltery.blankRedSandCast, "red_sand_cast/blank");
    cast(TinkerSmeltery.ingotCast);
    cast(TinkerSmeltery.nuggetCast);
    cast(TinkerSmeltery.gemCast);
    cast(TinkerSmeltery.rodCast);
    cast(TinkerSmeltery.repairKitCast);
    // compat
    cast(TinkerSmeltery.plateCast);
    cast(TinkerSmeltery.gearCast);
    cast(TinkerSmeltery.coinCast);
    cast(TinkerSmeltery.wireCast);
    // small heads
    cast(TinkerSmeltery.pickHeadCast);
    cast(TinkerSmeltery.smallAxeHeadCast);
    cast(TinkerSmeltery.smallBladeCast);
    cast(TinkerSmeltery.adzeHeadCast);
    // large heads
    cast(TinkerSmeltery.hammerHeadCast);
    cast(TinkerSmeltery.broadBladeCast);
    cast(TinkerSmeltery.broadAxeHeadCast);
    cast(TinkerSmeltery.largePlateCast);
    // bindings
    cast(TinkerSmeltery.toolBindingCast);
    cast(TinkerSmeltery.toughBindingCast);
    // tool rods
    cast(TinkerSmeltery.toolHandleCast);
    cast(TinkerSmeltery.toughHandleCast);
    // bow
    cast(TinkerSmeltery.bowLimbCast);
    cast(TinkerSmeltery.bowGripCast);
    basicItem(TinkerSmeltery.arrowCast.getId(), "cast/arrow");
    // armor
    cast(TinkerSmeltery.helmetPlatingCast);
    cast(TinkerSmeltery.chestplatePlatingCast);
    cast(TinkerSmeltery.leggingsPlatingCast);
    cast(TinkerSmeltery.bootsPlatingCast);
    cast(TinkerSmeltery.mailleCast);
    // dummy parts
    TinkerSmeltery.dummyPlating.forEach((type, item) -> basicItem(item, "tool/parts/plating_" + type.getName()));

    // world //
    // shards
    basicItem(TinkerWorld.steelShard, "materials/steel_shard");
    basicItem(TinkerWorld.cobaltShard, "materials/cobalt_shard");
    basicItem(TinkerWorld.knightmetalShard, "materials/knightmetal_shard");
    generated(TinkerWorld.steelCluster, "block/geode/steel_cluster");
    generated(TinkerWorld.cobaltCluster, "block/geode/cobalt_cluster");
    generated(TinkerWorld.knightmetalCluster, "block/geode/knightmetal_cluster");
    // heads
    TinkerWorld.headItems.forEach(this::skullItem);
    // armor stands
    TinkerGadgets.armorStand.forEach((type, item) -> basicItem(item, "gadgets/" + type.name().toLowerCase(Locale.ROOT) + "_armor_stand"));
  }


  /* Helpers */

  /** Gets the resource location key for an item */
  private static ResourceLocation id(ItemLike item) {
    return BuiltInRegistries.ITEM.getKey(item.asItem());
  }

  /** Generated item with a texture */
  private void generated(ResourceLocation item, ResourceLocation texture) {
    ModelTemplates.FLAT_ITEM.create(item.withPrefix("item/"), TextureMapping.layer0(texture), this.modelOutput);
  }

  /** Generated item with a texture in the item folder of the item's namespace */
  private void generated(ResourceLocation item, String texture) {
    generated(item, ResourceLocation.fromNamespaceAndPath(item.getNamespace(), texture));
  }

  /** Generated item with a texture */
  private void generated(ItemLike item, String texture) {
    generated(id(item), texture);
  }

  /** Generated item with a texture in the item folder */
  private void basicItem(ResourceLocation item, String texture) {
    generated(item, "item/" + texture);
  }

  /** Generated item with a texture in the item folder */
  private void basicItem(ItemLike item, String texture) {
    basicItem(id(item), texture);
  }

  /** Item model with the vanilla skull template */
  private void skullItem(ItemLike head) {
    this.modelOutput.accept(id(head).withPrefix("item/"), () -> new ModelJson()
      .parent(ResourceLocation.withDefaultNamespace("item/template_skull"))
      .build());
  }


  /* Parts */

  /** Creates a part model with the given texture */
  private void part(ResourceLocation part, String texture) {
    this.modelOutput.accept(getResource("item/" + part.getPath()), () -> new ModelJson()
      .parent(getResource("item/base/generated"))
      .texture("texture", getResource("item/tool/" + texture))
      .loader(new MaterialModelBuilder())
      .build());
  }

  /** Creates a part model with the given texture and offset */
  private void part(ResourceLocation part, String texture, int offsetX, int offsetY) {
    this.modelOutput.accept(getResource("item/" + part.getPath()), () -> new ModelJson()
      .parent(getResource("item/base/generated"))
      .texture("texture", getResource("item/tool/" + texture))
      .loader(new MaterialModelBuilder().offset(offsetX, offsetY))
      .build());
  }

  /** Creates a part model with the given texture */
  private void part(ItemLike part, String texture) {
    part(id(part), texture);
  }

  /** Creates a part model with the given texture and offset */
  private void part(ItemLike part, String texture, int offsetX, int offsetY) {
    part(id(part), texture, offsetX, offsetY);
  }

  /** Creates a part model with the given texture */
  private void part(ItemObject<? extends MaterialItem> part, String texture) {
    part(part.getId(), texture);
  }

  /** Creates a part model with the given texture and offset */
  private void part(ItemObject<? extends MaterialItem> part, String texture, int offsetX, int offsetY) {
    part(part.getId(), texture, offsetX, offsetY);
  }

  /** Creates a part model in the parts folder */
  private void part(ItemObject<? extends MaterialItem> part) {
    part(part, "parts/" + part.getId().getPath());
  }


  /** Creates models for the given cast object */
  private void cast(CastItemObject cast) {
    String name = cast.getName().getPath();
    basicItem(cast.getId(), "cast/" + name);
    basicItem(cast.getSand(), "sand_cast/" + name);
    basicItem(cast.getRedSand(), "red_sand_cast/" + name);
  }
}
