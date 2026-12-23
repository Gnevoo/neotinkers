package slimeknights.tconstruct.common.data.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

import java.util.concurrent.CompletableFuture;

import static net.minecraft.tags.DamageTypeTags.AVOIDS_GUARDIAN_THORNS;
import static net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR;
import static net.minecraft.tags.DamageTypeTags.BYPASSES_COOLDOWN;
import static net.minecraft.tags.DamageTypeTags.BYPASSES_EFFECTS;
import static net.minecraft.tags.DamageTypeTags.BYPASSES_ENCHANTMENTS;
import static net.minecraft.tags.DamageTypeTags.IS_EXPLOSION;
import static net.minecraft.tags.DamageTypeTags.IS_FALL;
import static net.minecraft.tags.DamageTypeTags.IS_FIRE;
import static net.minecraft.tags.DamageTypeTags.IS_FREEZING;
import static net.minecraft.tags.DamageTypeTags.IS_LIGHTNING;
import static net.minecraft.tags.DamageTypeTags.IS_PROJECTILE;
import static net.minecraft.tags.DamageTypeTags.WITCH_RESISTANT_TO;
import static net.minecraft.world.damagesource.DamageTypes.CACTUS;
import static net.minecraft.world.damagesource.DamageTypes.CRAMMING;
import static net.minecraft.world.damagesource.DamageTypes.DRAGON_BREATH;
import static net.minecraft.world.damagesource.DamageTypes.FALLING_ANVIL;
import static net.minecraft.world.damagesource.DamageTypes.FALLING_BLOCK;
import static net.minecraft.world.damagesource.DamageTypes.FALLING_STALACTITE;
import static net.minecraft.world.damagesource.DamageTypes.FLY_INTO_WALL;
import static net.minecraft.world.damagesource.DamageTypes.HOT_FLOOR;
import static net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK;
import static net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK_NO_AGGRO;
import static net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK;
import static net.minecraft.world.damagesource.DamageTypes.STALAGMITE;
import static net.minecraft.world.damagesource.DamageTypes.STING;
import static net.minecraft.world.damagesource.DamageTypes.SWEET_BERRY_BUSH;
import static net.minecraft.world.damagesource.DamageTypes.THORNS;
import static net.minecraft.world.damagesource.DamageTypes.WITHER;
import static net.minecraft.world.damagesource.DamageTypes.WITHER_SKULL;
import static slimeknights.tconstruct.common.TinkerDamageTypes.BLEEDING;
import static slimeknights.tconstruct.common.TinkerDamageTypes.ENTANGLED;
import static slimeknights.tconstruct.common.TinkerDamageTypes.EXPLOSION;
import static slimeknights.tconstruct.common.TinkerDamageTypes.FISHING_HOOK;
import static slimeknights.tconstruct.common.TinkerDamageTypes.FLUID_COLD;
import static slimeknights.tconstruct.common.TinkerDamageTypes.FLUID_FIRE;
import static slimeknights.tconstruct.common.TinkerDamageTypes.FLUID_IMPACT;
import static slimeknights.tconstruct.common.TinkerDamageTypes.FLUID_MAGIC;
import static slimeknights.tconstruct.common.TinkerDamageTypes.FLUID_SPIKE;
import static slimeknights.tconstruct.common.TinkerDamageTypes.KNIGHTMETAL;
import static slimeknights.tconstruct.common.TinkerDamageTypes.MOB_EXPLOSION;
import static slimeknights.tconstruct.common.TinkerDamageTypes.PIERCING;
import static slimeknights.tconstruct.common.TinkerDamageTypes.SELF_DESTRUCT;
import static slimeknights.tconstruct.common.TinkerDamageTypes.SHOCK;
import static slimeknights.tconstruct.common.TinkerDamageTypes.SMELTERY_HEAT;
import static slimeknights.tconstruct.common.TinkerDamageTypes.SMELTERY_MAGIC;
import static slimeknights.tconstruct.common.TinkerDamageTypes.SPINY;
import static slimeknights.tconstruct.common.TinkerDamageTypes.THROWN_TOOL;
import static slimeknights.tconstruct.common.TinkerDamageTypes.UPDATE_HEALTH;
import static slimeknights.tconstruct.common.TinkerDamageTypes.WATER;
import static slimeknights.tconstruct.common.TinkerTags.DamageTypes.BLAST_PROTECTION;
import static slimeknights.tconstruct.common.TinkerTags.DamageTypes.FALL_PROTECTION;
import static slimeknights.tconstruct.common.TinkerTags.DamageTypes.FIRE_PROTECTION;
import static slimeknights.tconstruct.common.TinkerTags.DamageTypes.IS_MELEE;
import static slimeknights.tconstruct.common.TinkerTags.DamageTypes.LOOT_MODIFIER_WHITELIST;
import static slimeknights.tconstruct.common.TinkerTags.DamageTypes.MAGIC_PROTECTION;
import static slimeknights.tconstruct.common.TinkerTags.DamageTypes.MELEE_PROTECTION;
import static slimeknights.tconstruct.common.TinkerTags.DamageTypes.MODIFIER_WHITELIST;
import static slimeknights.tconstruct.common.TinkerTags.DamageTypes.PROJECTILE_PROTECTION;
import static slimeknights.tconstruct.common.TinkerTags.DamageTypes.RUGGED_ATTACKS;
import static slimeknights.tconstruct.common.TinkerTags.DamageTypes.RUGGED_TERRAIN;

@SuppressWarnings("removal")
public class DamageTypeTagProvider extends FabricTagProvider<DamageType> {
  public DamageTypeTagProvider(FabricDataOutput packOutput, CompletableFuture<Provider> lookup) {
    super(packOutput, Registries.DAMAGE_TYPE, lookup);
  }

  @SuppressWarnings("unchecked")
  @Override
  protected void addTags(Provider pProvider) {
    getOrCreateTagBuilder(IS_FIRE).add(SMELTERY_HEAT).add(FLUID_FIRE.values());
    getOrCreateTagBuilder(IS_EXPLOSION).add(SELF_DESTRUCT).add(EXPLOSION.values()).add(MOB_EXPLOSION.values());
    getOrCreateTagBuilder(IS_FREEZING).add(FLUID_COLD.values());
    getOrCreateTagBuilder(WITCH_RESISTANT_TO).add(SMELTERY_MAGIC).add(FLUID_MAGIC.values());
    getOrCreateTagBuilder(BYPASSES_ARMOR).add(PIERCING, SELF_DESTRUCT, BLEEDING, ENTANGLED, SPINY, UPDATE_HEALTH).add(WATER.values()).add(FLUID_SPIKE.values());
    getOrCreateTagBuilder(BYPASSES_ENCHANTMENTS).add(BLEEDING);
    getOrCreateTagBuilder(BYPASSES_COOLDOWN).add(UPDATE_HEALTH);
    getOrCreateTagBuilder(BYPASSES_EFFECTS).add(ENTANGLED, SPINY, UPDATE_HEALTH);
    getOrCreateTagBuilder(AVOIDS_GUARDIAN_THORNS).add(BLEEDING, SHOCK);
    // whole reason these are a pair is so we can tag one as projectile
    getOrCreateTagBuilder(IS_PROJECTILE).add(THROWN_TOOL, FISHING_HOOK, FLUID_IMPACT.ranged(), FLUID_FIRE.ranged(), FLUID_COLD.ranged(), FLUID_MAGIC.ranged(), WATER.ranged(), FLUID_SPIKE.ranged(), EXPLOSION.ranged(), MOB_EXPLOSION.ranged());

    // damage caused by a melee attack, shared by the melee protection modifier and the loot modifier whitelist
    getOrCreateTagBuilder(IS_MELEE).add(PLAYER_ATTACK, MOB_ATTACK, MOB_ATTACK_NO_AGGRO, STING, FLUID_IMPACT.melee(), FLUID_SPIKE.melee());

    // damage blocked by comfy
    getOrCreateTagBuilder(RUGGED_TERRAIN).add(HOT_FLOOR, CACTUS, SWEET_BERRY_BUSH, STALAGMITE, KNIGHTMETAL);
    getOrCreateTagBuilder(RUGGED_ATTACKS).add(CRAMMING, STING, THORNS);

    // modifiers
    getOrCreateTagBuilder(MODIFIER_WHITELIST).add(MOB_ATTACK, MOB_ATTACK_NO_AGGRO);
    // loot modifiers come from the held tool, so limit them to melee damage the tool is responsible for
    // projectiles are not needed here, they use the modifiers stored on the projectile instead
    getOrCreateTagBuilder(LOOT_MODIFIER_WHITELIST).forceAddTag(IS_MELEE).add(PIERCING, FLUID_FIRE.melee(), FLUID_COLD.melee(), FLUID_MAGIC.melee(), WATER.melee(), EXPLOSION.melee(), MOB_EXPLOSION.melee());

    // protection modifier tags
    // cramming is not an attack, so it gets protection without making the held tool responsible for the kill
    getOrCreateTagBuilder(MELEE_PROTECTION).forceAddTag(IS_MELEE).add(CRAMMING);
    getOrCreateTagBuilder(PROJECTILE_PROTECTION).forceAddTag(IS_PROJECTILE).add(FALLING_ANVIL, FALLING_BLOCK, FALLING_STALACTITE);
    getOrCreateTagBuilder(FIRE_PROTECTION).forceAddTag(IS_FIRE).forceAddTag(IS_LIGHTNING).add(SHOCK);
    getOrCreateTagBuilder(BLAST_PROTECTION).forceAddTag(IS_EXPLOSION);
    getOrCreateTagBuilder(MAGIC_PROTECTION).forceAddTag(WITCH_RESISTANT_TO).add(WITHER, WITHER_SKULL, DRAGON_BREATH);
    getOrCreateTagBuilder(FALL_PROTECTION).forceAddTag(IS_FALL).add(FLY_INTO_WALL);

    // TF support
    String tf = "twilightforest";
    addOptional(MODIFIER_WHITELIST, tf, "axing", "slam", "ant");
    addOptional(RUGGED_TERRAIN, tf, "knightmetal", "fiery");
    addOptional(RUGGED_ATTACKS, tf, "thorns");
    // all of these are attacks made by a TF mob, and mobs can use looting, so they belong on the shared melee tag
    addOptional(IS_MELEE, tf, "ghast_tear", "hydra_bite", "squish", "axing", "slam", "yeeted", "ant", "clamped", "spiked");
    addOptional(MAGIC_PROTECTION, tf, "haunt", "ominous_fire", "twilight_scepter");
    addOptional(PROJECTILE_PROTECTION, tf, "falling_ice");
    // anything "magic" is good against lich shields, so tag our magic fluids
    getOrCreateTagBuilder(TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(tf, "breaks_lich_shields"))).add(FLUID_MAGIC.values());
  }

  /** Adds the given IDs from the given domain to the tag as optional entries. */
  private void addOptional(TagKey<DamageType> tag, String domain, String... names) {
    FabricTagBuilder appender = getOrCreateTagBuilder(tag);
    for (String name : names) {
      appender.addOptional(ResourceLocation.fromNamespaceAndPath(domain, name));
    }
  }
}
