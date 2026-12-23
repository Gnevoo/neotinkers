package slimeknights.tconstruct.fluids.client;

import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRenderHandler;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.BlockAndTintGetter;
import slimeknights.tconstruct.fluids.fluids.PotionFluidType;

import javax.annotation.Nullable;

/** Colors the potion fluid by its potion */
public class PotionFluidRenderHandler implements FluidVariantRenderHandler {
  @Override
  public int getColor(FluidVariant variant, @Nullable BlockAndTintGetter view, @Nullable BlockPos pos) {
    PotionContents contents = PotionFluidType.getContents(variant);
    if (contents.equals(PotionContents.EMPTY)) {
      return FluidVariantRenderHandler.super.getColor(variant, view, pos);
    }
    return contents.getColor() | 0xFF000000;
  }
}
