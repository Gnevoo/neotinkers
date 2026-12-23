package slimeknights.tconstruct.common.data.loot;

import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/** Generates all loot tables, except for those in {@link BlockLootTableProvider} */
public class TConstructLootTableProvider extends LootTableProvider {
  private static final Set<ResourceKey<LootTable>> REQUIRED_TABLES = Set.of();

  public TConstructLootTableProvider(PackOutput packOutput) {
    super(packOutput, REQUIRED_TABLES, List.of(
      new LootTableProvider.SubProviderEntry(AdvancementLootTableProvider::new, LootContextParamSets.ADVANCEMENT_REWARD),
      new LootTableProvider.SubProviderEntry(EntityLootTableProvider::new, LootContextParamSets.ENTITY)),
      CompletableFuture.completedFuture(VanillaRegistries.createLookup()));
  }
}
