package slimeknights.tconstruct.fluids.item;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.FullItemFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.InsertionOnlyStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.fluids.TinkerFluids;

/** Fills an empty bucket with a potion, keeping the potion in the bucket */
public record PotionBucketStorage(ContainerItemContext context) implements InsertionOnlyStorage<FluidVariant> {
  /** Runs before the default storage of the bucket, which fills it with any fluid but forgets its components */
  private static final ResourceLocation PHASE = TConstruct.getResource("potion_bucket");

  /** Registers the storages of the empty and the potion bucket */
  public static void register() {
    var emptyBucket = FluidStorage.combinedItemApiProvider(Items.BUCKET);
    emptyBucket.addPhaseOrdering(PHASE, Event.DEFAULT_PHASE);
    emptyBucket.register(PHASE, PotionBucketStorage::new);

    FluidStorage.combinedItemApiProvider(TinkerFluids.potion.asItem()).register(context -> new FullItemFluidStorage(
      context, full -> ItemVariant.of(Items.BUCKET), getFluid(context.getItemVariant()), FluidConstants.BUCKET));
  }

  /** Gets the fluid in a potion bucket, ignoring other components such as a custom name */
  private static FluidVariant getFluid(ItemVariant bucket) {
    //? if >=1.21 {
    PotionContents contents = bucket.getComponentMap().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
    //?} else {
    /*java.util.Optional<? extends PotionContents> component = bucket.getComponents().get(DataComponents.POTION_CONTENTS);
    PotionContents contents = component != null && component.isPresent() ? component.get() : PotionContents.EMPTY;
    *///?}
    return FluidVariant.of(TinkerFluids.potion.get(), DataComponentPatch.builder().set(DataComponents.POTION_CONTENTS, contents).build());
  }

  @Override
  public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
    if (maxAmount < FluidConstants.BUCKET || !resource.isOf(TinkerFluids.potion.get()) || !context.getItemVariant().isOf(Items.BUCKET)) {
      return 0;
    }
    Item potionBucket = TinkerFluids.potion.asItem();
    return context.exchange(ItemVariant.of(potionBucket, resource.getComponents()), 1, transaction) == 1 ? FluidConstants.BUCKET : 0;
  }
}
