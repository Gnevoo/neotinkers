package slimeknights.tconstruct.common.data.model;

import com.google.gson.JsonElement;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.blockstates.BlockStateGenerator;
import net.minecraft.data.models.blockstates.Condition;
import net.minecraft.data.models.blockstates.MultiPartGenerator;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import slimeknights.mantle.client.model.builder.ColoredModelBuilder;
import slimeknights.mantle.client.model.builder.ConnectedModelBuilder;
import slimeknights.mantle.client.model.builder.MantleItemLayerBuilder;
import slimeknights.mantle.registration.object.BuildingBlockObject;
import slimeknights.mantle.registration.object.FenceBuildingBlockObject;
import slimeknights.mantle.registration.object.WoodBlockObject;
import slimeknights.tconstruct.common.registration.GeodeItemObject;
import slimeknights.tconstruct.common.registration.GeodeItemObject.BudSize;
import slimeknights.tconstruct.shared.TinkerCommons;
import slimeknights.tconstruct.shared.TinkerMaterials;
import slimeknights.tconstruct.shared.block.ClearStainedGlassBlock.GlassColor;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.world.TinkerWorld;

import javax.annotation.Nullable;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import static slimeknights.tconstruct.TConstruct.getResource;

/** Generates the Tinkers block states and block models outside of tools. */
public class TinkerBlockStateProvider {
  /** Render type names used in generated models, vanilla has no name getter */
  private static final String CUTOUT = "minecraft:cutout";
  private static final String TRANSLUCENT = "minecraft:translucent";

  /** Consumes generated block states, one per block */
  private final Consumer<BlockStateGenerator> blockStateOutput;
  /** Consumes generated models, given the model ID and a JSON supplier */
  private final BiConsumer<ResourceLocation,Supplier<JsonElement>> modelOutput;

  public TinkerBlockStateProvider(Consumer<BlockStateGenerator> blockStateOutput, BiConsumer<ResourceLocation,Supplier<JsonElement>> modelOutput) {
    this.blockStateOutput = blockStateOutput;
    this.modelOutput = modelOutput;
  }

  public void registerStatesAndModels() {
    addFenceBuildingBlock(TinkerMaterials.blazewood, "block/wood/blazewood/", "planks", blockTexture("wood/blazewood"));
    addFenceBuildingBlock(TinkerMaterials.nahuatl, "block/wood/nahuatl/", "planks", blockTexture("wood/nahuatl"));
    addWood(TinkerWorld.greenheart, false, CUTOUT);
    addWood(TinkerWorld.skyroot, true, CUTOUT);
    addWood(TinkerWorld.bloodshroom, true, CUTOUT);
    addWood(TinkerWorld.enderbark, true, "minecraft:solid");
    basicBlock(TinkerWorld.enderbarkRoots.get(), mangroveRootsModel("block/wood/enderbark/roots/empty", "wood/enderbark/roots"));
    TinkerWorld.slimyEnderbarkRoots.forEach((type, block) -> {
      String name = type.getSerializedName();
      cubeColumn(block, "block/wood/enderbark/roots/" + name, blockTexture("wood/enderbark/roots/" + name), blockTexture("wood/enderbark/roots/" + name + "_top"));
    });

    // clear glass
    glassBlock(TinkerCommons.clearGlass.get(), TinkerCommons.clearGlassPane.get(), "clear_glass/", getResource("block/clear_glass"), -1, true, null);
    ResourceLocation clearStainedGlass = getResource("block/clear_stained_glass");
    for (GlassColor color : GlassColor.values()) {
      glassBlock(TinkerCommons.clearStainedGlass.get(color), TinkerCommons.clearStainedGlassPane.get(color), "clear_glass/" + color.getSerializedName() + "/", clearStainedGlass, 0xFF000000 | color.getColor(), false, TRANSLUCENT);
    }
    glassBlock(TinkerCommons.soulGlass.get(), TinkerCommons.soulGlassPane.get(), "soul_glass/", getResource("block/soul_glass"), -1, false, TRANSLUCENT);
    // smeltery glass - share a common top texture
    glassBlock(TinkerSmeltery.searedGlass.get(),     TinkerSmeltery.searedGlassPane.get(),     "smeltery/glass/", getResource("block/smeltery/seared_glass"), -1, true, null);
    glassBlock(TinkerSmeltery.searedSoulGlass.get(), TinkerSmeltery.searedSoulGlassPane.get(), "smeltery/soul_glass/",
               getResource("block/smeltery/soul_glass"), getResource("block/smeltery/seared_glass_top"), -1, true, TRANSLUCENT);
    glassBlock(TinkerSmeltery.scorchedGlass.get(),     TinkerSmeltery.scorchedGlassPane.get(),     "foundry/glass/", getResource("block/foundry/glass"), -1, true, null);
    glassBlock(TinkerSmeltery.scorchedSoulGlass.get(), TinkerSmeltery.scorchedSoulGlassPane.get(), "foundry/soul_glass/",
               getResource("block/foundry/soul_glass"), getResource("block/foundry/glass_top"), -1, true, TRANSLUCENT);
    // obsidian pane
    ResourceLocation obsidian = ResourceLocation.withDefaultNamespace("block/obsidian");
    paneBlock(TinkerCommons.obsidianPane.get(), "obsidian_pane/", obsidian, obsidian, false, -1, false, "minecraft:solid");

    // shards
    bud(TinkerWorld.steelCluster.get(), "block/geode/steel_cluster", blockTexture("geode/steel_cluster"));
    bud(TinkerWorld.cobaltCluster.get(), "block/geode/cobalt_cluster", blockTexture("geode/cobalt_cluster"));
    bud(TinkerWorld.knightmetalCluster.get(), "block/geode/knightmetal_cluster", blockTexture("geode/knightmetal_cluster"));

    // geodes
    geode(TinkerWorld.earthGeode, "earth");
    geode(TinkerWorld.skyGeode,   "sky");
    geode(TinkerWorld.ichorGeode, "ichor");
    geode(TinkerWorld.enderGeode, "ender");

    // smeltery
    basicBlock(TinkerSmeltery.searedLamp.get(), "block/smeltery/seared/lamp", blockTexture("smeltery/seared/lamp"));
    basicBlock(TinkerSmeltery.scorchedLamp.get(), "block/foundry/scorched/lamp", blockTexture("foundry/scorched/lamp"));

    // heads
    ResourceLocation skull = ResourceLocation.withDefaultNamespace("block/skull");
    TinkerWorld.heads.forEach(head -> simpleBlock(head, skull));
    TinkerWorld.wallHeads.forEach(head -> simpleBlock(head, skull));
  }


  /* Helpers */

  /** Creates a texture in the block folder */
  private static ResourceLocation blockTexture(String path) {
    return getResource("block/" + path);
  }

  /** Creates a texture in the item folder */
  private static ResourceLocation itemTexture(String path) {
    return getResource("item/" + path);
  }

  /** Creates a texture mapping with a single texture */
  private static TextureMapping singleTexture(TextureSlot slot, ResourceLocation texture) {
    return new TextureMapping().put(slot, texture);
  }

  /** Creates a texture mapping with a bottom, side and top texture */
  private static TextureMapping threeTexture(ResourceLocation side, ResourceLocation bottom, ResourceLocation top) {
    return new TextureMapping().put(TextureSlot.SIDE, side).put(TextureSlot.BOTTOM, bottom).put(TextureSlot.TOP, top);
  }

  /** Creates a variant with the given model and rotations, skipping zero rotations */
  private static Variant variant(ResourceLocation model, @Nullable VariantProperties.Rotation xRotation, @Nullable VariantProperties.Rotation yRotation) {
    Variant variant = Variant.variant().with(VariantProperties.MODEL, model);
    if (xRotation != null && xRotation != VariantProperties.Rotation.R0) {
      variant.with(VariantProperties.X_ROT, xRotation);
    }
    if (yRotation != null && yRotation != VariantProperties.Rotation.R0) {
      variant.with(VariantProperties.Y_ROT, yRotation);
    }
    return variant;
  }

  /** Creates a variant with the given model and Y rotation */
  private static Variant variant(ResourceLocation model, VariantProperties.Rotation yRotation) {
    return variant(model, null, yRotation);
  }

  /** Creates a variant with just the given model */
  private static Variant variant(ResourceLocation model) {
    return variant(model, null, null);
  }

  /** Converts a degree count into a Y rotation */
  private static VariantProperties.Rotation yRotation(int degrees) {
    return switch (degrees % 360) {
      case 90 -> VariantProperties.Rotation.R90;
      case 180 -> VariantProperties.Rotation.R180;
      case 270 -> VariantProperties.Rotation.R270;
      default -> VariantProperties.Rotation.R0;
    };
  }

  /** Y rotation to make a model face the given direction */
  private static VariantProperties.Rotation yRotation(Direction direction) {
    return switch (direction) {
      case EAST -> VariantProperties.Rotation.R90;
      case SOUTH -> VariantProperties.Rotation.R180;
      case WEST -> VariantProperties.Rotation.R270;
      default -> VariantProperties.Rotation.R0;
    };
  }

  /** Gets the resource location key for a block's item */
  private static ResourceLocation itemKey(ItemLike item) {
    return BuiltInRegistries.ITEM.getKey(item.asItem());
  }

  /** Gets the location of the item model for an item */
  private static ResourceLocation itemModel(ItemLike item) {
    return itemKey(item).withPrefix("item/");
  }

  /** Creates a model for a generated item with 1 layer */
  private void basicItem(ItemLike item, String texturePrefix) {
    basicItem(itemKey(item), texturePrefix);
  }

  /** Creates a model for a generated item with 1 layer */
  private void basicItem(ResourceLocation item, String texturePrefix) {
    generated(item, itemTexture(texturePrefix + item.getPath()));
  }

  /** Creates a model for a generated item with 1 layer */
  private void generated(ResourceLocation item, ResourceLocation texture) {
    ModelTemplates.FLAT_ITEM.create(item.withPrefix("item/"), TextureMapping.layer0(texture), this.modelOutput);
  }

  /**
   * Creates a block state with a single variant and an item model with the given parent
   * @param block   Block
   * @param model   Model to use for the block and item
   */
  private void basicBlock(Block block, ResourceLocation model) {
    simpleBlock(block, model);
    simpleBlockItem(block, model);
  }

  /**
   * Creates a model for a cube with the same texture on all sides and an item form
   * @param block     Block
   * @param location  Location for the block model
   * @param texture   Texture for all sides
   * @return model ID for the basic block
   */
  private ResourceLocation basicBlock(Block block, String location, ResourceLocation texture) {
    ResourceLocation model = ModelTemplates.CUBE_ALL.create(getResource(location), singleTexture(TextureSlot.ALL, texture), this.modelOutput);
    basicBlock(block, model);
    return model;
  }

  /** Creates a block state with a single variant pointing to the model */
  private void simpleBlock(Block block, ResourceLocation model) {
    this.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, model));
  }

  /** Creates an item model with the given parent, typically a block model */
  private void simpleBlockItem(Block block, ResourceLocation model) {
    this.modelOutput.accept(itemModel(block), () -> new ModelJson().parent(model).build());
  }

  /**
   * Creates a model for a cube with the same texture on all sides and an item form
   * @param block     Block
   * @param location  Location for the block model
   * @param side      Texture for sides
   * @param top       Texture for top
   */
  private void cubeColumn(Block block, String location, ResourceLocation side, ResourceLocation top) {
    ResourceLocation model = ModelTemplates.CUBE_COLUMN.create(getResource(location), new TextureMapping().put(TextureSlot.SIDE, side).put(TextureSlot.END, top), this.modelOutput);
    basicBlock(block, model);
  }

  /**
   * Adds a block with axis textures
   * @param block        Block to add, expected to be instance of RotatedPillarBlock
   * @param location     Location for the model
   * @param texture      Side texture
   * @param horizontal   If true, makes a top texture by suffixing the side texture and includes a horizontal model.
   *                     If false, uses the side for the top
   */
  private void axisBlock(Block block, String location, ResourceLocation texture, boolean horizontal) {
    ResourceLocation endTexture = horizontal ? texture.withSuffix("_top") : texture;
    ResourceLocation model = ModelTemplates.CUBE_COLUMN.create(getResource(location), new TextureMapping().put(TextureSlot.SIDE, texture).put(TextureSlot.END, endTexture), this.modelOutput);
    ResourceLocation horizontalModel = horizontal
      ? ModelTemplates.CUBE_COLUMN_HORIZONTAL.create(getResource(location + "_horizontal"), new TextureMapping().put(TextureSlot.SIDE, texture).put(TextureSlot.END, endTexture), this.modelOutput)
      : model;
    this.blockStateOutput.accept(MultiVariantGenerator.multiVariant((RotatedPillarBlock)block)
      .with(PropertyDispatch.property(BlockStateProperties.AXIS)
        .select(Axis.Y, variant(model))
        .select(Axis.X, variant(horizontalModel, VariantProperties.Rotation.R90, VariantProperties.Rotation.R90))
        .select(Axis.Z, variant(horizontalModel, VariantProperties.Rotation.R90, null))));
    simpleBlockItem(block, model);
  }

  /**
   * Creates block and item model for a slab
   * @param block           Slab block
   * @param location        Location for slab models, top slab will suffix top
   * @param doubleModel     Model for the double slab
   * @param sideTexture     Side texture
   * @param bottomTexture   Bottom texture
   * @param topTexture      Top texture
   */
  private void slab(SlabBlock block, String location, ResourceLocation doubleModel, ResourceLocation sideTexture, ResourceLocation bottomTexture, ResourceLocation topTexture) {
    ResourceLocation slab = ModelTemplates.SLAB_BOTTOM.create(getResource(location), threeTexture(sideTexture, bottomTexture, topTexture), this.modelOutput);
    ResourceLocation slabTop = ModelTemplates.SLAB_TOP.create(getResource(location + "_top"), threeTexture(sideTexture, bottomTexture, topTexture), this.modelOutput);
    this.blockStateOutput.accept(BlockModelGenerators.createSlab(block, slab, slabTop, doubleModel));
    simpleBlockItem(block, slab);
  }

  /**
   * Creates block and item model for stairs
   * @param block           Stairs block
   * @param location        Location for stair models, inner and outer will suffix
   * @param sideTexture     Side texture
   * @param bottomTexture   Bottom texture
   * @param topTexture      Top texture
   */
  private void stairs(StairBlock block, String location, ResourceLocation sideTexture, ResourceLocation bottomTexture, ResourceLocation topTexture) {
    ResourceLocation straight = ModelTemplates.STAIRS_STRAIGHT.create(getResource(location), threeTexture(sideTexture, bottomTexture, topTexture), this.modelOutput);
    ResourceLocation inner = ModelTemplates.STAIRS_INNER.create(getResource(location + "_inner"), threeTexture(sideTexture, bottomTexture, topTexture), this.modelOutput);
    ResourceLocation outer = ModelTemplates.STAIRS_OUTER.create(getResource(location + "_outer"), threeTexture(sideTexture, bottomTexture, topTexture), this.modelOutput);
    this.blockStateOutput.accept(BlockModelGenerators.createStairs(block, inner, straight, outer));
    simpleBlockItem(block, straight);
  }

  /**
   * Adds a fence block with an item model
   * @param block    Fence block
   * @param prefix   Prefix for block files
   * @param texture  Fence texture
   */
  private void fence(FenceBlock block, String prefix, ResourceLocation texture) {
    ResourceLocation post = ModelTemplates.FENCE_POST.create(getResource(prefix + "post"), singleTexture(TextureSlot.TEXTURE, texture), this.modelOutput);
    ResourceLocation side = ModelTemplates.FENCE_SIDE.create(getResource(prefix + "side"), singleTexture(TextureSlot.TEXTURE, texture), this.modelOutput);
    this.blockStateOutput.accept(BlockModelGenerators.createFence(block, post, side));
    ModelTemplates.FENCE_INVENTORY.create(itemModel(block), singleTexture(TextureSlot.TEXTURE, texture), this.modelOutput);
  }

  private void fenceGate(FenceGateBlock block, String baseName, ResourceLocation texture) {
    ResourceLocation gate = ModelTemplates.FENCE_GATE_CLOSED.create(getResource(baseName), singleTexture(TextureSlot.TEXTURE, texture), this.modelOutput);
    ResourceLocation gateOpen = ModelTemplates.FENCE_GATE_OPEN.create(getResource(baseName + "_open"), singleTexture(TextureSlot.TEXTURE, texture), this.modelOutput);
    ResourceLocation gateWall = ModelTemplates.FENCE_GATE_WALL_CLOSED.create(getResource(baseName + "_wall"), singleTexture(TextureSlot.TEXTURE, texture), this.modelOutput);
    ResourceLocation gateWallOpen = ModelTemplates.FENCE_GATE_WALL_OPEN.create(getResource(baseName + "_wall_open"), singleTexture(TextureSlot.TEXTURE, texture), this.modelOutput);
    this.blockStateOutput.accept(BlockModelGenerators.createFenceGate(block, gateOpen, gate, gateWallOpen, gateWall, true));
    simpleBlockItem(block, gate);
  }

  /**
   * Adds a door block without an item model
   * @param block           Door block
   * @param prefix          Prefix for model files
   * @param doorRenderType  Render type to use for door models
   * @param bottomTexture   Bottom door texture
   * @param topTexture      Top door texture
   */
  private void door(DoorBlock block, String prefix, String doorRenderType, ResourceLocation bottomTexture, ResourceLocation topTexture) {
    ResourceLocation bottomLeft     = doorModel(prefix + "door/bottom_left",      "door_bottom_left",      doorRenderType, bottomTexture, topTexture);
    ResourceLocation bottomLeftOpen = doorModel(prefix + "door/bottom_left_open",  "door_bottom_left_open", doorRenderType, bottomTexture, topTexture);
    ResourceLocation bottomRight    = doorModel(prefix + "door/bottom_right",      "door_bottom_right",     doorRenderType, bottomTexture, topTexture);
    ResourceLocation bottomRightOpen= doorModel(prefix + "door/bottom_right_open", "door_bottom_right_open",doorRenderType, bottomTexture, topTexture);
    ResourceLocation topLeft        = doorModel(prefix + "door/top_left",          "door_top_left",         doorRenderType, bottomTexture, topTexture);
    ResourceLocation topLeftOpen    = doorModel(prefix + "door/top_left_open",     "door_top_left_open",    doorRenderType, bottomTexture, topTexture);
    ResourceLocation topRight       = doorModel(prefix + "door/top_right",         "door_top_right",        doorRenderType, bottomTexture, topTexture);
    ResourceLocation topRightOpen   = doorModel(prefix + "door/top_right_open",    "door_top_right_open",   doorRenderType, bottomTexture, topTexture);
    // the parameter names of the vanilla method are swapped, the lower half comes first
    this.blockStateOutput.accept(BlockModelGenerators.createDoor(block, bottomLeft, bottomLeftOpen, bottomRight, bottomRightOpen, topLeft, topLeftOpen, topRight, topRightOpen));
  }

  /** Creates a door model with the given vanilla template parent */
  private ResourceLocation doorModel(String location, String template, String renderType, ResourceLocation bottomTexture, ResourceLocation topTexture) {
    ResourceLocation id = getResource(location);
    this.modelOutput.accept(id, () -> new ModelJson()
      .parent(ResourceLocation.withDefaultNamespace("block/" + template))
      .renderType(renderType)
      .texture("bottom", bottomTexture)
      .texture("top", topTexture)
      .build());
    return id;
  }

  /**
   * Adds a trapdoor block with an item model
   * @param block    Trapdoor block
   * @param prefix   Model location prefix
   * @param texture  Trapdoor texture
   * @param orientable  If true, it's an oriented model.
   */
  private void trapdoor(TrapDoorBlock block, String prefix, ResourceLocation texture, boolean orientable) {
    ResourceLocation bottom = trapdoorModel(prefix + "bottom", orientable ? "block/template_orientable_trapdoor_bottom" : "block/template_trapdoor_bottom", texture);
    ResourceLocation top = trapdoorModel(prefix + "top", orientable ? "block/template_orientable_trapdoor_top" : "block/template_trapdoor_top", texture);
    ResourceLocation open = trapdoorModel(prefix + "open", orientable ? "block/template_orientable_trapdoor_open" : "block/template_trapdoor_open", texture);
    if (orientable) {
      PropertyDispatch.C3<Direction,Half,Boolean> dispatch = PropertyDispatch.properties(BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.HALF, BlockStateProperties.OPEN);
      for (Direction facing : BlockStateProperties.HORIZONTAL_FACING.getPossibleValues()) {
        dispatch.select(facing, Half.BOTTOM, false, variant(bottom, yRotation(facing)));
        dispatch.select(facing, Half.BOTTOM, true,  variant(open, yRotation(facing)));
        dispatch.select(facing, Half.TOP, false,    variant(top, yRotation(facing)));
        dispatch.select(facing, Half.TOP, true,     variant(open, VariantProperties.Rotation.R180, yRotation(facing.getOpposite())));
      }
      this.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(dispatch));
    } else {
      this.blockStateOutput.accept(BlockModelGenerators.createTrapdoor(block, top, bottom, open));
    }
    simpleBlockItem(block, bottom);
  }

  /** Creates a trapdoor model with the given vanilla template parent */
  private ResourceLocation trapdoorModel(String location, String template, ResourceLocation texture) {
    ResourceLocation id = getResource(location);
    this.modelOutput.accept(id, () -> new ModelJson()
      .parent(ResourceLocation.withDefaultNamespace(template))
      .renderType(CUTOUT)
      .texture("texture", texture)
      .build());
    return id;
  }

  /**
   * Adds a pressure plate with item model
   * @param block     Pressure plate block
   * @param location  Location for the model, pressed will be the location suffixed with down
   * @param texture   Texture for the plate
   */
  private void pressurePlate(PressurePlateBlock block, String location, ResourceLocation texture) {
    ResourceLocation plate = ModelTemplates.PRESSURE_PLATE_UP.create(getResource(location), singleTexture(TextureSlot.TEXTURE, texture), this.modelOutput);
    ResourceLocation down = ModelTemplates.PRESSURE_PLATE_DOWN.create(getResource(location + "_down"), singleTexture(TextureSlot.TEXTURE, texture), this.modelOutput);
    this.blockStateOutput.accept(BlockModelGenerators.createPressurePlate(block, plate, down));
    simpleBlockItem(block, plate);
  }

  /**
   * Adds a button with item model
   * @param block     Button block
   * @param location  Location for the model, pressed will be the location suffixed with pressed
   * @param texture   Texture for the button
   */
  private void button(ButtonBlock block, String location, ResourceLocation texture) {
    ResourceLocation button = ModelTemplates.BUTTON.create(getResource(location), singleTexture(TextureSlot.TEXTURE, texture), this.modelOutput);
    ResourceLocation pressed = ModelTemplates.BUTTON_PRESSED.create(getResource(location + "_pressed"), singleTexture(TextureSlot.TEXTURE, texture), this.modelOutput);
    PropertyDispatch.C3<Boolean,AttachFace,Direction> dispatch = PropertyDispatch.properties(BlockStateProperties.POWERED, BlockStateProperties.ATTACH_FACE, BlockStateProperties.HORIZONTAL_FACING);
    for (Boolean powered : BlockStateProperties.POWERED.getPossibleValues()) {
      ResourceLocation model = powered ? pressed : button;
      for (AttachFace face : BlockStateProperties.ATTACH_FACE.getPossibleValues()) {
        for (Direction facing : BlockStateProperties.HORIZONTAL_FACING.getPossibleValues()) {
          dispatch.select(powered, face, facing, switch (face) {
            case FLOOR -> variant(model, yRotation(facing));
            // the ceiling rotation flips the model, so it faces the opposite direction
            case CEILING -> variant(model, VariantProperties.Rotation.R180, yRotation(facing.getOpposite()));
            case WALL -> variant(model, VariantProperties.Rotation.R90, yRotation(facing)).with(VariantProperties.UV_LOCK, true);
          });
        }
      }
    }
    this.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block).with(dispatch));
    ModelTemplates.BUTTON_INVENTORY.create(itemModel(block), singleTexture(TextureSlot.TEXTURE, texture), this.modelOutput);
  }

  /** Creates a cross model for a bud block */
  private ResourceLocation crossModel(String location, ResourceLocation texture) {
    ResourceLocation id = getResource(location);
    this.modelOutput.accept(id, () -> new ModelJson()
      .parent(ResourceLocation.withDefaultNamespace("block/cross"))
      .renderType(CUTOUT)
      .texture("cross", texture)
      .build());
    return id;
  }

  /** Adds a model with rotations for a bud block */
  private void bud(Block block, String location, ResourceLocation texture) {
    ResourceLocation model = crossModel(location, texture);
    this.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block)
      .with(PropertyDispatch.property(BlockStateProperties.FACING)
        .select(Direction.UP,    variant(model))
        .select(Direction.DOWN,  variant(model, VariantProperties.Rotation.R180, null))
        .select(Direction.NORTH, variant(model, VariantProperties.Rotation.R90, null))
        .select(Direction.EAST,  variant(model, VariantProperties.Rotation.R90, VariantProperties.Rotation.R90))
        .select(Direction.SOUTH, variant(model, VariantProperties.Rotation.R90, VariantProperties.Rotation.R180))
        .select(Direction.WEST,  variant(model, VariantProperties.Rotation.R90, VariantProperties.Rotation.R270))));
  }

  /** Adds all models for a geode */
  private void geode(GeodeItemObject geode, String type) {
    basicItem(geode, "materials/");
    for (BudSize size : BudSize.values()) {
      String modelName = size == BudSize.CLUSTER ? size.getName() : size.getName() + "_bud";
      Block bud = geode.getBud(size);
      ResourceLocation texture = blockTexture("geode/" + type + '/' + modelName);
      bud(bud, "block/geode/" + type + '/' + modelName, texture);
      this.modelOutput.accept(itemModel(bud), () -> new ModelJson()
        .parent(getResource("item/base/geode/" + modelName))
        .texture("layer0", texture)
        .build());
    }
    basicBlock(geode.getBlock(), "block/geode/" + type + "/block", blockTexture("geode/" + type + "/block"));
    basicBlock(geode.getBudding(), "block/geode/" + type + "/budding", blockTexture("geode/" + type + "/budding"));
  }


  /* Panes and glass */

  /** Creates a model for a sign with just a particle texture */
  private ResourceLocation signModel(String location, ResourceLocation texture) {
    ResourceLocation id = getResource(location);
    this.modelOutput.accept(id, () -> new ModelJson().texture("particle", texture).build());
    return id;
  }

  /** Model of the slimy enderbark roots, which reuses the mangrove roots shape */
  private ResourceLocation mangroveRootsModel(String location, String texturePath) {
    ResourceLocation id = getResource(location);
    this.modelOutput.accept(id, () -> new ModelJson()
      .parent(ResourceLocation.withDefaultNamespace("block/mangrove_roots"))
      .renderType(CUTOUT)
      .texture("side", blockTexture(texturePath))
      .texture("top", blockTexture(texturePath + "_top"))
      .build());
    return id;
  }

  /** Creates all models for a building block object */
  private void addBuildingBlock(BuildingBlockObject block, String folder, String name, ResourceLocation texture) {
    ResourceLocation blockModel = basicBlock(block.get(), folder + name, texture);
    slab(block.getSlab(), folder + "slab", blockModel, texture, texture, texture);
    stairs(block.getStairs(), folder + "stairs", texture, texture, texture);
  }

  /** Creates all models for a building block object with a fence */
  private void addFenceBuildingBlock(FenceBuildingBlockObject block, String folder, String name, ResourceLocation texture) {
    addBuildingBlock(block, folder, name, texture);
    fence(block.getFence(), folder + "fence/", texture);
  }

  /** Creates all models for the given wood block object */
  private void addWood(WoodBlockObject wood, boolean trapdoorOrientable, String doorRenderType) {
    String plankPath = wood.getId().getPath();
    String name = plankPath.substring(0, plankPath.length() - "_planks".length());
    String folder = "block/wood/" + name + "/";
    // helper to get textures for wood, since we put them in a nice folder
    Function<String,ResourceLocation> texture = suffix -> blockTexture("wood/" + name + "/" + suffix);
    ResourceLocation planks = texture.apply("planks");
    ResourceLocation log = texture.apply("log");
    ResourceLocation stripped = texture.apply("stripped_log");

    // planks and fences
    addFenceBuildingBlock(wood, folder, "planks", planks);
    fenceGate(wood.getFenceGate(), folder + "fence/gate", planks);
    // logs
    axisBlock(wood.getLog(),          folder + "log/log",           log,      true);
    axisBlock(wood.getStrippedLog(),  folder + "log/stripped",      stripped, true);
    axisBlock(wood.getWood(),         folder + "log/wood",          log,      false);
    axisBlock(wood.getStrippedWood(), folder + "log/wood_stripped", stripped, false);
    // doors
    door(wood.getDoor(), folder, doorRenderType, texture.apply("door_bottom"), texture.apply("door_top"));
    basicItem(wood.getDoor(), "wood/");
    trapdoor(wood.getTrapdoor(), folder + "trapdoor_", texture.apply("trapdoor"), trapdoorOrientable);
    // redstone
    pressurePlate(wood.getPressurePlate(), folder + "pressure_plate", planks);
    button(wood.getButton(), folder + "button", planks);
    // sign
    ResourceLocation sign = signModel(folder + "sign", planks);
    simpleBlock(wood.getSign(), sign);
    simpleBlock(wood.getWallSign(), sign);
    basicItem(wood.getSign(), "wood/");
    ResourceLocation hangingSign = signModel(folder + "hanging_sign", stripped);
    simpleBlock(wood.getHangingSign(), hangingSign);
    simpleBlock(wood.getWallHangingSign(), hangingSign);
    basicItem(wood.getHangingSign(), "wood/");
  }

  /** Creates a pane model using the TConstruct templates */
  private ResourceLocation paneModel(String baseName, String variant, ResourceLocation pane, @Nullable ResourceLocation edge, @Nullable String renderType, boolean connected, int tint) {
    ResourceLocation id = getResource("block/" + baseName + variant);
    ModelJson json = new ModelJson().parent(getResource("block/template/pane/" + variant));
    json.texture("pane", pane);
    if (edge != null) {
      json.texture("edge", edge);
    }
    if (renderType != null) {
      json.renderType(renderType);
    }
    if (connected) {
      ConnectedModelBuilder loader = new ConnectedModelBuilder().connected("pane", "cornerless_full").setPredicate("pane");
      if (tint != -1) {
        loader.color(tint);
      }
      json.loader(loader);
    } else if (tint != -1) {
      json.loader(new ColoredModelBuilder().color(tint));
    }
    this.modelOutput.accept(id, json::build);
    return id;
  }

  /** Creates a pane block state multipart */
  private void paneBlockWithEdge(IronBarsBlock block, ResourceLocation post, ResourceLocation side, ResourceLocation sideAlt, ResourceLocation noSide, ResourceLocation noSideAlt, ResourceLocation noSideEdge) {
    MultiPartGenerator generator = MultiPartGenerator.multiPart(block)
      .with(variant(post));
    PipeBlock.PROPERTY_BY_DIRECTION.forEach((dir, value) -> {
      if (dir.getAxis().isHorizontal()) {
        generator.with(Condition.condition().term(value, true),
          variant(dir == Direction.SOUTH || dir == Direction.WEST ? sideAlt : side,
                  dir.getAxis() == Axis.X ? VariantProperties.Rotation.R90 : null));
        generator.with(Condition.condition().term(value, false),
          variant(dir == Direction.SOUTH || dir == Direction.EAST ? noSideAlt : noSide,
                  dir == Direction.SOUTH ? VariantProperties.Rotation.R90 : dir == Direction.WEST ? VariantProperties.Rotation.R270 : null));
        generator.with(Condition.condition().term(value, false)
            .term(PipeBlock.PROPERTY_BY_DIRECTION.get(dir.getClockWise()), false)
            .term(PipeBlock.PROPERTY_BY_DIRECTION.get(dir.getCounterClockWise()), false),
          variant(noSideEdge, yRotation((int)dir.getOpposite().toYRot())));
      }
    });
    this.blockStateOutput.accept(generator);
  }

  /** Creates a pane block state multipart without edge parts */
  private void paneBlockWithoutEdge(IronBarsBlock block, ResourceLocation post, ResourceLocation side, ResourceLocation sideAlt, ResourceLocation noSide, ResourceLocation noSideAlt) {
    MultiPartGenerator generator = MultiPartGenerator.multiPart(block)
      .with(variant(post));
    PipeBlock.PROPERTY_BY_DIRECTION.forEach((dir, value) -> {
      if (dir.getAxis().isHorizontal()) {
        generator.with(Condition.condition().term(value, true),
          variant(dir == Direction.SOUTH || dir == Direction.WEST ? sideAlt : side,
                  dir.getAxis() == Axis.X ? VariantProperties.Rotation.R90 : null));
        generator.with(Condition.condition().term(value, false),
          variant(dir == Direction.SOUTH || dir == Direction.EAST ? noSideAlt : noSide,
                  dir == Direction.SOUTH ? VariantProperties.Rotation.R90 : dir == Direction.WEST ? VariantProperties.Rotation.R270 : null));
      }
    });
    this.blockStateOutput.accept(generator);
  }

  /** Creates a new pane block with all relevant models */
  private void paneBlock(IronBarsBlock block, String baseName, ResourceLocation pane, ResourceLocation edge, boolean connected, int tint, boolean solidEdge, @Nullable String renderType) {
    // build block models
    ResourceLocation post      = paneModel(baseName, "post",       pane, edge, renderType, connected, tint);
    ResourceLocation side      = paneModel(baseName, "side",       pane, edge, renderType, connected, tint);
    ResourceLocation sideAlt   = paneModel(baseName, "side_alt",   pane, edge, renderType, connected, tint);
    ResourceLocation noSide    = paneModel(baseName, "noside",     pane, null, renderType, connected, tint);
    ResourceLocation noSideAlt = paneModel(baseName, "noside_alt", pane, null, renderType, connected, tint);
    if (solidEdge && !pane.equals(edge)) {
      ResourceLocation noSideEdge = paneModel(baseName, "noside_edge", pane, edge, renderType, false, tint);
      paneBlockWithEdge(block, post, side, sideAlt, noSide, noSideAlt, noSideEdge);
    } else {
      paneBlockWithoutEdge(block, post, side, sideAlt, noSide, noSideAlt);
    }
    // build item model
    ModelJson item = new ModelJson().parent(ResourceLocation.withDefaultNamespace("item/generated")).texture("layer0", pane);
    if (tint != -1) {
      item.loader(new MantleItemLayerBuilder().color(tint));
    }
    if (renderType != null) {
      item.renderType(renderType);
    }
    this.modelOutput.accept(itemModel(block), item::build);
  }

  /** Adds models for a glass block with a glass pane */
  private void glassBlock(Block glass, IronBarsBlock pane, String baseName, ResourceLocation front, int tint, boolean solidEdge, @Nullable String renderType) {
    glassBlock(glass, pane, baseName, front, front.withSuffix("_top"), tint, solidEdge, renderType);
  }

  /** Adds models for a glass block with a glass pane */
  private void glassBlock(Block glass, IronBarsBlock pane, String baseName, ResourceLocation front, ResourceLocation edge, int tint, boolean solidEdge, @Nullable String renderType) {
    // make block model
    ConnectedModelBuilder loader = new ConnectedModelBuilder().connected("all", "cornerless_full");
    if (tint != -1) {
      loader.color(tint);
    }
    ResourceLocation model = getResource("block/" + baseName + "block");
    this.modelOutput.accept(model, () -> new ModelJson()
      .parent(ResourceLocation.withDefaultNamespace("block/cube_all"))
      .texture("all", front)
      .renderType(renderType != null ? renderType : CUTOUT)
      .loader(loader)
      .build());
    basicBlock(glass, model);
    // make pane models
    paneBlock(pane, baseName + "pane_", front, edge, true, tint, solidEdge, renderType);
  }
}
