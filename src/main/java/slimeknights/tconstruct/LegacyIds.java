package slimeknights.tconstruct;

import net.minecraft.world.entity.EntityType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.tools.TinkerToolParts;
import slimeknights.tconstruct.tools.TinkerTools;

/** Redirects the ids of objects that no longer exist, so worlds saved with older versions keep their blocks and items */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class LegacyIds {
  /** Adds the aliases, must run after registering our objects */
  static void registerAliases() {
    registerBlocks();
    registerItems();
    // indestructible items are the vanilla entity
    alias(BuiltInRegistries.ENTITY_TYPE, "indestructible_item", EntityType.ITEM);
  }

  private static void registerBlocks() {
    // silky jewel removal
    alias(BuiltInRegistries.BLOCK, "silky_jewel_block", Blocks.EMERALD_BLOCK);
    // piglin heads are vanilla
    //? if >=1.19.3 {
    alias(BuiltInRegistries.BLOCK, "piglin_head", Blocks.PIGLIN_HEAD);
    alias(BuiltInRegistries.BLOCK, "piglin_wall_head", Blocks.PIGLIN_WALL_HEAD);
    //?}
    // composite slimeskull heads were removed upstream without a remap, fall back to the vanilla skull of the same mob
    // the placed heads used the vanilla skull block entity, so it carries over to the vanilla block
    alias(BuiltInRegistries.BLOCK, "venombone_head", Blocks.SKELETON_SKULL);
    alias(BuiltInRegistries.BLOCK, "venombone_wall_head", Blocks.SKELETON_WALL_SKULL);
    alias(BuiltInRegistries.BLOCK, "blazing_bone_head", Blocks.WITHER_SKELETON_SKULL);
    alias(BuiltInRegistries.BLOCK, "blazing_bone_wall_head", Blocks.WITHER_SKELETON_WALL_SKULL);
    alias(BuiltInRegistries.BLOCK, "necronium_head", Blocks.WITHER_SKELETON_SKULL);
    alias(BuiltInRegistries.BLOCK, "necronium_wall_head", Blocks.WITHER_SKELETON_WALL_SKULL);
  }

  private static void registerItems() {
    // silky jewel removal
    alias(BuiltInRegistries.ITEM, "silky_jewel", Items.EMERALD);
    alias(BuiltInRegistries.ITEM, "silky_jewel_block", Items.EMERALD_BLOCK);
    // piglin heads are vanilla
    //? if >=1.19.3
    alias(BuiltInRegistries.ITEM, "piglin_head", Items.PIGLIN_HEAD);
    // composite slimeskull heads are vanilla skulls
    alias(BuiltInRegistries.ITEM, "venombone_head", Items.SKELETON_SKULL);
    alias(BuiltInRegistries.ITEM, "blazing_bone_head", Items.WITHER_SKELETON_SKULL);
    alias(BuiltInRegistries.ITEM, "necronium_head", Items.WITHER_SKELETON_SKULL);
    // round plate rename -> adze head
    alias(BuiltInRegistries.ITEM, "round_plate", TinkerToolParts.adzeHead.get());
    alias(BuiltInRegistries.ITEM, "round_plate_cast", TinkerSmeltery.adzeHeadCast.get());
    alias(BuiltInRegistries.ITEM, "round_plate_sand_cast", TinkerSmeltery.adzeHeadCast.getSand());
    alias(BuiltInRegistries.ITEM, "round_plate_red_sand_cast", TinkerSmeltery.adzeHeadCast.getRedSand());
    // slimesuit rework
    alias(BuiltInRegistries.ITEM, "slime_chestplate", TinkerTools.slimeWings.get());
  }

  private static <T> void alias(Registry<T> registry, String oldName, T target) {
    //? if >=1.21.2 <1.21.5 {
    /*try {
      registry.addAlias(TConstruct.getResource(oldName), registry.getKey(target));
    } catch (NoSuchMethodError e) {
      // some versions of Fabric API have no aliases, items with an old name are lost
      TConstruct.LOG.debug("No alias for {}", oldName);
    }
    *///?} elif >=1.21 {
    registry.addAlias(TConstruct.getResource(oldName), registry.getKey(target));
    //?} else {
    /*// this version of Fabric API has no aliases, items with an old name are lost
    *///?}
  }
}
