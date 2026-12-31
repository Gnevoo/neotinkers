package slimeknights.tconstruct.shared.particle;

import slimeknights.mantle.fluid.FluidStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Particle data for a fluid particle */
@RequiredArgsConstructor
public class FluidParticleData implements ParticleOptions {
  @Getter
  private final ParticleType<FluidParticleData> type;
  @Getter
  private final FluidStack fluid;

  @Override
  public ParticleType<FluidParticleData> getType() {
    return type;
  }

  //? if <1.20.5 {
  /*@Override
  public void writeToNetwork(net.minecraft.network.FriendlyByteBuf buf) {
    streamCodec().encode(buf instanceof RegistryFriendlyByteBuf r ? r : new RegistryFriendlyByteBuf(buf, /^? if <1.19.3 {^//^net.minecraft.core.RegistryAccess.BUILTIN.get()^//^?} else {^/net.minecraft.core.RegistryAccess.EMPTY/^?}^/), this);
  }

  @Override
  public String writeToString() {
    return net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.getKey(type) + " " + net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(fluid.getFluid());
  }

  private StreamCodec<RegistryFriendlyByteBuf, FluidParticleData> streamCodec() {
    return ((Type) type).streamCodec;
  }
  *///?}

  /** Particle type for a fluid particle */
  public static class Type extends ParticleType<FluidParticleData> {
    private final MapCodec<FluidParticleData> codec = RecordCodecBuilder.mapCodec(inst -> inst.group(
      FluidStack.OPTIONAL_CODEC.fieldOf("fluid").forGetter(data -> data.fluid)
    ).apply(inst, fluid -> new FluidParticleData(this, fluid)));
    private final StreamCodec<RegistryFriendlyByteBuf, FluidParticleData> streamCodec = FluidStack.OPTIONAL_STREAM_CODEC.map(
      fluid -> new FluidParticleData(this, fluid), data -> data.fluid);

    //? if >=1.20.5 {
    public Type() {
      super(false);
    }

    @Override
    public MapCodec<FluidParticleData> codec() {
      return codec;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, FluidParticleData> streamCodec() {
      return streamCodec;
    }
    //?} else {
    /*public Type() {
      super(false, new Deserializer<>() {
        @Override
        public FluidParticleData fromCommand(ParticleType<FluidParticleData> particleType, com.mojang.brigadier.StringReader reader) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
          reader.expect(' ');
          net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.read(reader);
          java.util.Optional<net.minecraft.world.level.material.Fluid> fluid = net.minecraft.core.registries.BuiltInRegistries.FLUID.getOptional(id);
          if (fluid.isEmpty()) {
            throw new com.mojang.brigadier.exceptions.SimpleCommandExceptionType(/^? if <1.19 {^//^slimeknights.mantle.compat.text.Components^//^?} else {^/net.minecraft.network.chat.Component/^?}^/.literal("Unknown fluid: " + id)).create();
          }
          return new FluidParticleData(particleType, new FluidStack(fluid.get(), 1000));
        }

        @Override
        public FluidParticleData fromNetwork(ParticleType<FluidParticleData> particleType, net.minecraft.network.FriendlyByteBuf buf) {
          RegistryFriendlyByteBuf rbuf = buf instanceof RegistryFriendlyByteBuf r ? r : new RegistryFriendlyByteBuf(buf, /^? if <1.19.3 {^//^net.minecraft.core.RegistryAccess.BUILTIN.get()^//^?} else {^/net.minecraft.core.RegistryAccess.EMPTY/^?}^/);
          return ((Type) particleType).streamCodec.decode(rbuf);
        }
      });
    }

    @Override
    public com.mojang.serialization.Codec<FluidParticleData> codec() {
      return codec.codec();
    }
    *///?}
  }
}
