package slimeknights.tconstruct.mixin;

//? if <1.18.2 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.compat.OldWorldgen;
import slimeknights.tconstruct.world.worldgen.islands.IslandPiece;
import slimeknights.tconstruct.world.worldgen.islands.IslandStructure;

// The islands have their own monsters, the structures only had them in the code of the game
@Mixin(NoiseBasedChunkGenerator.class)
public class IslandSpawnsMixin {
  @Inject(method = "getMobsAt", at = @At("HEAD"), cancellable = true)
  private void tconstruct$islandMonsters(Biome biome, StructureFeatureManager manager, MobCategory category, BlockPos pos, CallbackInfoReturnable<WeightedRandomList<MobSpawnSettings.SpawnerData>> cir) {
    if (category == MobCategory.MONSTER) {
      for (IslandStructure structure : OldWorldgen.getStructures()) {
        StructureStart<?> start = manager.getStructureAt(pos, /^? if <1.18 {^/false, /^?}^/structure);
        if (start.isValid() && start.getPieces().get(0) instanceof IslandPiece piece && piece.getIsland() != null) {
          cir.setReturnValue(piece.getIsland().monsters());
          return;
        }
      }
    }
  }
}
*///?}
