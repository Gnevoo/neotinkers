package slimeknights.tconstruct.fluids.fluids;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import slimeknights.mantle.fluid.FluidAttributes;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.recipe.helper.FluidOutput;
import slimeknights.tconstruct.fluids.TinkerFluids;

import javax.annotation.Nullable;
import java.util.Objects;

public class PotionFluidType extends FluidAttributes {
  public PotionFluidType(Properties properties) {
    super(properties);
  }

  /** Gets the potion contents of the fluid, or empty if none */
  public static PotionContents getContents(FluidVariant variant) {
    //? if >=1.21 {
    return variant.getComponentMap().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
    //?} else if >=1.20.5 {
    /*java.util.Optional<? extends PotionContents> contents = variant.getComponents().get(DataComponents.POTION_CONTENTS);
    return contents != null && contents.isPresent() ? contents.get() : PotionContents.EMPTY;
    *///?} else {
    /*PotionContents contents = FluidStack.of(variant, 1).get(DataComponents.POTION_CONTENTS);
    return contents != null ? contents : PotionContents.EMPTY;
    *///?}
  }

  @Override
  public String getDescriptionId(FluidVariant variant) {
    //? if >=1.20.5 {
    return Potion.getName(getContents(variant).potion(), "item.minecraft.potion.effect.");
    //?} else {
    /*return getContents(variant).potion().map(Holder::value).orElse(net.minecraft.world.item.alchemy.Potions.EMPTY).getName("item.minecraft.potion.effect.");
    *///?}
  }

  /** Creates the legacy potion tag, used for datagen serialization of potion fluid outputs */
  private static CompoundTag potionTag(ResourceLocation location) {
    CompoundTag tag = new CompoundTag();
    tag.putString("Potion", location.toString());
    return tag;
  }

  /** Creates a component patch holding the given potion contents */
  private static DataComponentPatch potionPatch(Holder<Potion> potion) {
    return DataComponentPatch.builder().set(DataComponents.POTION_CONTENTS, new PotionContents(potion)).build();
  }

  /** Creates a fluid stack for the given potion */
  public static FluidStack potionFluid(ResourceKey<Potion> potion, int size) {
    return potionFluid(BuiltInRegistries.POTION.getHolderOrThrow(potion), size);
  }

  /** Creates a fluid stack for the given potion */
  public static FluidStack potionFluid(Holder<Potion> potion, int size) {
    return new FluidStack(BuiltInRegistries.FLUID.wrapAsHolder(TinkerFluids.potion.get()), size, potionPatch(potion));
  }

  /** Creates a fluid output for the given potion */
  public static FluidOutput potionResult(Holder<Potion> potion, int size) {
    CompoundTag tag = potionTag(potion.unwrapKey().map(ResourceKey::location).orElseThrow());
    return FluidOutput.fromTag(Objects.requireNonNull(TinkerFluids.potion.getCommonTag()), size, tag);
  }

  /** Creates a potion bucket for the given potion */
  public static ItemStack potionBucket(ResourceKey<Potion> potion) {
    return potionBucket(BuiltInRegistries.POTION.getHolderOrThrow(potion));
  }

  /** Creates a potion bucket for the given potion */
  public static ItemStack potionBucket(Holder<Potion> potion) {
    ItemStack stack = new ItemStack(TinkerFluids.potion);
    stack.set(DataComponents.POTION_CONTENTS, new PotionContents(potion));
    return stack;
  }

  /** Reads the potion contents stored on the fluid stack, or null if none. Used by potion casting recipes. */
  @Nullable
  public static Holder<Potion> getPotion(FluidStack stack) {
    PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
    return contents != null ? contents.potion().orElse(null) : null;
  }
}
