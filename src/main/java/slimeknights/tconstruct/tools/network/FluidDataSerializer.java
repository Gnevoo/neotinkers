package slimeknights.tconstruct.tools.network;

import slimeknights.mantle.fluid.FluidStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;

/** Serializer for fluid stack data in entities */
public class FluidDataSerializer implements EntityDataSerializer<FluidStack> {
  //? if >=1.20.5 {
  @Override
  public StreamCodec<? super RegistryFriendlyByteBuf,FluidStack> codec() {
    return FluidStack.OPTIONAL_STREAM_CODEC;
  }
  //?} else {
  /*@Override
  public void write(net.minecraft.network.FriendlyByteBuf buf, FluidStack value) {
    FluidStack.OPTIONAL_STREAM_CODEC.encode(RegistryFriendlyByteBuf.wrap(buf), value);
  }

  @Override
  public FluidStack read(net.minecraft.network.FriendlyByteBuf buf) {
    return FluidStack.OPTIONAL_STREAM_CODEC.decode(RegistryFriendlyByteBuf.wrap(buf));
  }
  *///?}

  @Override
  public FluidStack copy(FluidStack stack) {
    return stack.copy();
  }
}
