package slimeknights.tconstruct.common.data.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalFluidTags;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import slimeknights.mantle.datagen.MantleTags;
import slimeknights.mantle.registration.object.FlowingFluidObject;
import slimeknights.mantle.registration.object.FluidObject;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.fluids.TinkerFluids;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings("unchecked")
public class FluidTagProvider extends FabricTagProvider.FluidTagProvider {

  public FluidTagProvider(FabricDataOutput packOutput, CompletableFuture<Provider> lookupProvider) {
    super(packOutput, lookupProvider);
  }

  @Override
  protected void addTags(Provider pProvider) {
    // first, register common tags
    // slime
    fluidTag(TinkerFluids.earthSlime);
    fluidTag(TinkerFluids.skySlime);
    fluidTag(TinkerFluids.ichor);
    fluidTag(TinkerFluids.enderSlime);
    fluidTag(TinkerFluids.magma);
    fluidTag(TinkerFluids.venom);
    // basic molten
    fluidTag(TinkerFluids.searedStone);
    fluidTag(TinkerFluids.scorchedStone);
    fluidTag(TinkerFluids.moltenClay);
    fluidTag(TinkerFluids.moltenGlass);
    fluidTag(TinkerFluids.liquidSoul);
    fluidTag(TinkerFluids.moltenPorcelain);
    // fancy molten
    fluidTag(TinkerFluids.moltenObsidian);
    fluidTag(TinkerFluids.moltenEmerald);
    fluidTag(TinkerFluids.moltenQuartz);
    fluidTag(TinkerFluids.moltenDiamond);
    fluidTag(TinkerFluids.moltenAmethyst);
    fluidTag(TinkerFluids.moltenEnder);
    fluidTag(TinkerFluids.blazingBlood);
    // ores
    fluidTag(TinkerFluids.moltenIron);
    fluidTag(TinkerFluids.moltenGold);
    fluidTag(TinkerFluids.moltenCopper);
    fluidTag(TinkerFluids.moltenCobalt);
    fluidTag(TinkerFluids.moltenSteel);
    fluidTag(TinkerFluids.moltenDebris);
    // alloys
    fluidTag(TinkerFluids.moltenSlimesteel);
    fluidTag(TinkerFluids.moltenAmethystBronze);
    fluidTag(TinkerFluids.moltenRoseGold);
    fluidTag(TinkerFluids.moltenPigIron);
    // nether alloys
    fluidTag(TinkerFluids.moltenManyullyn);
    fluidTag(TinkerFluids.moltenHepatizon);
    fluidTag(TinkerFluids.moltenQueensSlime);
    fluidTag(TinkerFluids.moltenCinderslime);
    fluidTag(TinkerFluids.moltenSoulsteel);
    fluidTag(TinkerFluids.moltenNetherite);
    // end alloys
    fluidTag(TinkerFluids.moltenKnightmetal);
    fluidTag(TinkerFluids.moltenKnightslime);
    // compat ores
    fluidTag(TinkerFluids.moltenTin);
    fluidTag(TinkerFluids.moltenAluminum);
    fluidTag(TinkerFluids.moltenLead);
    fluidTag(TinkerFluids.moltenSilver);
    fluidTag(TinkerFluids.moltenNickel);
    fluidTag(TinkerFluids.moltenZinc);
    fluidTag(TinkerFluids.moltenPlatinum);
    fluidTag(TinkerFluids.moltenTungsten);
    fluidTag(TinkerFluids.moltenOsmium);
    fluidTag(TinkerFluids.moltenUranium);
    fluidTag(TinkerFluids.moltenChromium);
    fluidTag(TinkerFluids.moltenCadmium);
    // compat alloys
    fluidTag(TinkerFluids.moltenBronze);
    fluidTag(TinkerFluids.moltenBrass);
    fluidTag(TinkerFluids.moltenElectrum);
    fluidTag(TinkerFluids.moltenInvar);
    fluidTag(TinkerFluids.moltenConstantan);
    fluidTag(TinkerFluids.moltenPewter);
    // thermal compat alloys
    fluidTag(TinkerFluids.moltenEnderium);
    fluidTag(TinkerFluids.moltenLumium);
    fluidTag(TinkerFluids.moltenSignalum);
    // mekanism compat alloys
    fluidTag(TinkerFluids.moltenRefinedGlowstone);
    fluidTag(TinkerFluids.moltenRefinedObsidian);
    // cosmere compat alloys
    fluidTag(TinkerFluids.moltenNicrosil);
    fluidTag(TinkerFluids.moltenDuralumin);
    fluidTag(TinkerFluids.moltenBendalloy);
    // twilight compat fluids
    fluidTag(TinkerFluids.moltenSteeleaf);
    fluidTag(TinkerFluids.fieryLiquid);
    // unplacable fluids
    fluidTag(TinkerFluids.honey);
    fluidTag(TinkerFluids.beetrootSoup);
    fluidTag(TinkerFluids.mushroomStew);
    fluidTag(TinkerFluids.rabbitStew);
    fluidTag(TinkerFluids.meatSoup);

    /* Normal tags */
    this.getOrCreateTagBuilder(TinkerTags.Fluids.SLIME)
        .forceAddTag(TinkerFluids.earthSlime.getTag())
        .forceAddTag(TinkerFluids.skySlime.getTag())
        .forceAddTag(TinkerFluids.ichor.getTag())
        .forceAddTag(TinkerFluids.enderSlime.getTag());

    fluidTag(TinkerFluids.potion);
    fluidTag(TinkerFluids.powderedSnow);
    fluidTag(TinkerFluids.milk);

    // drowned want fluids that work nice in water, while wither skeletons want to complement the withering
    // both need to act as a swasher tutorial though
    getOrCreateTagBuilder(TinkerTags.Fluids.DROWNED_SWASHER).add(Fluids.LAVA, TinkerFluids.powderedSnow.get(), TinkerFluids.moltenGlass.get(), TinkerFluids.moltenObsidian.get());
    getOrCreateTagBuilder(TinkerTags.Fluids.WITHER_SKELETON_SWASHER).add(Fluids.LAVA, TinkerFluids.blazingBlood.get(), TinkerFluids.liquidSoul.get(), TinkerFluids.magma.get());

    // tag local tags with the chemthrower, do not include forge tags as its on other mods to choose how they want to support IE
    // block effects - mostly mining
    this.getOrCreateTagBuilder(TinkerTags.Fluids.CHEMTHROWER_BLOCK_EFFECTS)
      .forceAddTag(// small gem
        TinkerFluids.moltenAmethyst.getLocalTag())
      .forceAddTag(TinkerFluids.moltenQuartz.getLocalTag())
      .forceAddTag(// large gem
        TinkerFluids.moltenEmerald.getLocalTag())
      .forceAddTag(TinkerFluids.moltenDiamond.getLocalTag())
      .forceAddTag(TinkerFluids.moltenDebris.getLocalTag())
      .forceAddTag(// twilight forest
        TinkerFluids.fieryLiquid.getLocalTag());
    // entity effects - most of these have block effects, but we don't want the clouds triggering mostly
    this.getOrCreateTagBuilder(TinkerTags.Fluids.CHEMTHROWER_ENTITY_EFFECTS)
      .add(TinkerFluids.powderedSnow.get())
      .forceAddTag(// common
        ConventionalFluidTags.MILK)
      .forceAddTag(TinkerFluids.blazingBlood.getLocalTag())
      .forceAddTag(// slime
        TinkerFluids.venom.getLocalTag())
      .forceAddTag(// glass
        TinkerFluids.moltenGlass.getLocalTag())
      .forceAddTag(TinkerFluids.liquidSoul.getLocalTag())
      .forceAddTag(TinkerFluids.moltenObsidian.getLocalTag())
      .forceAddTag(// clay
        TinkerFluids.moltenClay.getLocalTag())
      .forceAddTag(TinkerFluids.searedStone.getLocalTag())
      .forceAddTag(TinkerFluids.scorchedStone.getLocalTag())
      .forceAddTag(// food
        TinkerFluids.honey.getLocalTag())
      .forceAddTag(TinkerFluids.beetrootSoup.getLocalTag())
      .forceAddTag(TinkerFluids.mushroomStew.getLocalTag())
      .forceAddTag(TinkerFluids.rabbitStew.getLocalTag())
      .forceAddTag(TinkerFluids.meatSoup.getLocalTag())
      .forceAddTag(// tier 2
        TinkerFluids.moltenCopper.getLocalTag())
      .forceAddTag(TinkerFluids.moltenIron.getLocalTag())
      .forceAddTag(TinkerFluids.moltenGold.getLocalTag())
      .forceAddTag(// tier 2 compat
        TinkerFluids.moltenZinc.getLocalTag())
      .forceAddTag(TinkerFluids.moltenTin.getLocalTag())
      .forceAddTag(TinkerFluids.moltenAluminum.getLocalTag())
      .forceAddTag(TinkerFluids.moltenSilver.getLocalTag())
      .forceAddTag(TinkerFluids.moltenLead.getLocalTag())
      .forceAddTag(TinkerFluids.moltenNickel.getLocalTag())
      .forceAddTag(TinkerFluids.moltenPlatinum.getLocalTag())
      .forceAddTag(TinkerFluids.moltenTungsten.getLocalTag())
      .forceAddTag(TinkerFluids.moltenOsmium.getLocalTag())
      .forceAddTag(TinkerFluids.moltenUranium.getLocalTag())
      .forceAddTag(TinkerFluids.moltenChromium.getLocalTag())
      .forceAddTag(TinkerFluids.moltenCadmium.getLocalTag())
      .forceAddTag(// tier 3
        TinkerFluids.moltenAmethystBronze.getLocalTag())
      .forceAddTag(TinkerFluids.moltenPigIron.getLocalTag())
      .forceAddTag(TinkerFluids.moltenRoseGold.getLocalTag())
      .forceAddTag(TinkerFluids.moltenCobalt.getLocalTag())
      .forceAddTag(TinkerFluids.moltenSteel.getLocalTag())
      .forceAddTag(// tier 3 compat
        TinkerFluids.moltenBronze.getLocalTag())
      .forceAddTag(TinkerFluids.moltenBrass.getLocalTag())
      .forceAddTag(TinkerFluids.moltenPewter.getLocalTag())
      .forceAddTag(TinkerFluids.moltenInvar.getLocalTag())
      .forceAddTag(TinkerFluids.moltenConstantan.getLocalTag())
      .forceAddTag(// tier 4
        TinkerFluids.moltenManyullyn.getLocalTag())
      .forceAddTag(TinkerFluids.moltenHepatizon.getLocalTag())
      .forceAddTag(TinkerFluids.moltenNetherite.getLocalTag())
      .forceAddTag(TinkerFluids.moltenKnightmetal.getLocalTag())
      .forceAddTag(// thermal alloys
        TinkerFluids.moltenLumium.getLocalTag())
      .forceAddTag(TinkerFluids.moltenEnderium.getLocalTag())
      .forceAddTag(// mekanism alloys
        TinkerFluids.moltenRefinedGlowstone.getLocalTag())
      .forceAddTag(TinkerFluids.moltenRefinedObsidian.getLocalTag())
      .forceAddTag(// cosmere alloys
        TinkerFluids.moltenNicrosil.getLocalTag())
      .forceAddTag(TinkerFluids.moltenDuralumin.getLocalTag())
      .forceAddTag(TinkerFluids.moltenBendalloy.getLocalTag())
      .forceAddTag(// twilight forest
        TinkerFluids.moltenSteeleaf.getLocalTag());
    // both effects - all the neat slimes
    this.getOrCreateTagBuilder(TinkerTags.Fluids.CHEMTHROWER_BOTH_EFFECTS)
      // slime
      .forceAddTag(// slime
        TinkerFluids.earthSlime.getLocalTag())
      .forceAddTag(TinkerFluids.skySlime.getLocalTag())
      .forceAddTag(TinkerFluids.ichor.getTag())
      .forceAddTag(TinkerFluids.enderSlime.getTag())
      .forceAddTag(TinkerFluids.magma.getLocalTag())
      .forceAddTag(TinkerFluids.moltenEnder.getLocalTag())
      .forceAddTag(// slime metal
        TinkerFluids.moltenSlimesteel.getLocalTag())
      .forceAddTag(TinkerFluids.moltenQueensSlime.getLocalTag())
      .forceAddTag(TinkerFluids.moltenCinderslime.getLocalTag())
      .forceAddTag(TinkerFluids.moltenKnightslime.getLocalTag())
      .forceAddTag(// thermal alloys
        TinkerFluids.moltenSignalum.getLocalTag());

    // tooltips //
    this.getOrCreateTagBuilder(TinkerTags.Fluids.GLASS_TOOLTIPS).forceAddTag(TinkerFluids.moltenGlass.getTag())
      .forceAddTag(TinkerFluids.liquidSoul.getTag())
      .forceAddTag(TinkerFluids.moltenObsidian.getTag());
    this.getOrCreateTagBuilder(TinkerTags.Fluids.SLIME_TOOLTIPS).forceAddTag(TinkerFluids.magma.getTag())
      .forceAddTag(TinkerFluids.moltenEnder.getTag())
      .forceAddTag(TinkerTags.Fluids.SLIME);
    this.getOrCreateTagBuilder(TinkerTags.Fluids.BOTTLE_TOOLTIPS).forceAddTag(TinkerFluids.venom.getTag()).forceAddTag(TinkerFluids.fieryLiquid.getTag());
    this.getOrCreateTagBuilder(TinkerTags.Fluids.CLAY_TOOLTIPS).forceAddTag(TinkerFluids.moltenClay.getTag())
      .forceAddTag(TinkerFluids.moltenPorcelain.getTag())
      .forceAddTag(TinkerFluids.searedStone.getTag())
      .forceAddTag(TinkerFluids.scorchedStone.getTag());
    this.getOrCreateTagBuilder(TinkerTags.Fluids.METAL_TOOLTIPS).forceAddTag(// vanilla ores
        TinkerFluids.moltenIron.getTag())
      .forceAddTag(TinkerFluids.moltenGold.getTag())
      .forceAddTag(TinkerFluids.moltenCopper.getTag())
      .forceAddTag(TinkerFluids.moltenCobalt.getTag())
      .forceAddTag(TinkerFluids.moltenSteel.getTag())
      .forceAddTag(TinkerFluids.moltenDebris.getTag())
      .forceAddTag(// base alloys
        TinkerFluids.moltenSlimesteel.getTag())
      .forceAddTag(TinkerFluids.moltenAmethystBronze.getTag())
      .forceAddTag(TinkerFluids.moltenRoseGold.getTag())
      .forceAddTag(TinkerFluids.moltenPigIron.getTag())
      .forceAddTag(TinkerFluids.moltenManyullyn.getTag())
      .forceAddTag(TinkerFluids.moltenHepatizon.getTag())
      .forceAddTag(TinkerFluids.moltenQueensSlime.getTag())
      .forceAddTag(TinkerFluids.moltenCinderslime.getTag())
      .forceAddTag(TinkerFluids.moltenNetherite.getTag())
      .forceAddTag(TinkerFluids.moltenSoulsteel.getTag())
      .forceAddTag(TinkerFluids.moltenKnightmetal.getTag())
      .forceAddTag(TinkerFluids.moltenKnightslime.getTag())
      .forceAddTag(// compat ores
        TinkerFluids.moltenTin.getTag())
      .forceAddTag(TinkerFluids.moltenAluminum.getTag())
      .forceAddTag(TinkerFluids.moltenLead.getTag())
      .forceAddTag(TinkerFluids.moltenSilver.getTag())
      .forceAddTag(TinkerFluids.moltenNickel.getTag())
      .forceAddTag(TinkerFluids.moltenZinc.getTag())
      .forceAddTag(TinkerFluids.moltenPlatinum.getTag())
      .forceAddTag(TinkerFluids.moltenTungsten.getTag())
      .forceAddTag(TinkerFluids.moltenOsmium.getTag())
      .forceAddTag(TinkerFluids.moltenUranium.getTag())
      .forceAddTag(TinkerFluids.moltenChromium.getTag())
      .forceAddTag(TinkerFluids.moltenCadmium.getTag())
      .forceAddTag(// compat alloys
        TinkerFluids.moltenBronze.getTag())
      .forceAddTag(TinkerFluids.moltenBrass.getTag())
      .forceAddTag(TinkerFluids.moltenElectrum.getTag())
      .forceAddTag(TinkerFluids.moltenInvar.getTag())
      .forceAddTag(TinkerFluids.moltenConstantan.getTag())
      .forceAddTag(TinkerFluids.moltenPewter.getTag())
      .forceAddTag(// thermal alloys
        TinkerFluids.moltenEnderium.getTag())
      .forceAddTag(TinkerFluids.moltenLumium.getTag())
      .forceAddTag(TinkerFluids.moltenSignalum.getTag())
      .forceAddTag(// mekanism alloys
        TinkerFluids.moltenRefinedGlowstone.getTag())
      .forceAddTag(TinkerFluids.moltenRefinedObsidian.getTag())
      .forceAddTag(// cosmere alloys
        TinkerFluids.moltenNicrosil.getTag())
      .forceAddTag(TinkerFluids.moltenDuralumin.getTag())
      .forceAddTag(TinkerFluids.moltenBendalloy.getTag())
      .forceAddTag(// Twilight alloys
        TinkerFluids.moltenSteeleaf.getTag());

    this.getOrCreateTagBuilder(TinkerTags.Fluids.LARGE_GEM_TOOLTIPS).forceAddTag(TinkerFluids.moltenEmerald.getTag()).forceAddTag(TinkerFluids.moltenDiamond.getTag());
    this.getOrCreateTagBuilder(TinkerTags.Fluids.SMALL_GEM_TOOLTIPS).forceAddTag(TinkerFluids.moltenQuartz.getTag()).forceAddTag(TinkerFluids.moltenAmethyst.getTag());
    this.getOrCreateTagBuilder(MantleTags.Fluids.SOUP).forceAddTag(TinkerFluids.meatSoup.getTag()).addOptionalTag(TinkerTags.Fluids.SOUP_TOOLTIPS.location());

    // hide upcoming fluids
    getOrCreateTagBuilder(TinkerTags.Fluids.HIDDEN_IN_RECIPE_VIEWERS).add(TinkerFluids.moltenSoulsteel.get());
    // hide upcoming fluids that require NBT. Can expand this list if other mods report problems
    getOrCreateTagBuilder(TinkerTags.Fluids.HIDE_IN_CREATIVE_TANKS).add(TinkerFluids.potion.get()).forceAddTag(TinkerTags.Fluids.HIDDEN_IN_RECIPE_VIEWERS);
  }

  @Override
  public String getName() {
    return "Neo Tinkers' Fluid TinkerTags";
  }

  /** Adds tags for an unplacable fluid */
  private void fluidTag(FluidObject<?> fluid) {
    getOrCreateTagBuilder(Objects.requireNonNull(fluid.getCommonTag())).add(fluid.get());
  }

  /** Adds tags for a placable fluid */
  private void fluidTag(FlowingFluidObject<?> fluid) {
    getOrCreateTagBuilder(fluid.getLocalTag()).add(fluid.getStill(), fluid.getFlowing());
    TagKey<Fluid> tag = fluid.getCommonTag();
    if (tag != null) {
      getOrCreateTagBuilder(tag).forceAddTag(fluid.getLocalTag());
    }
  }
}
