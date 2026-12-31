package slimeknights.tconstruct.library.client.particle;

import lombok.RequiredArgsConstructor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import slimeknights.tconstruct.shared.TinkerCommons;
import slimeknights.tconstruct.shared.block.SlimeType;

import javax.annotation.Nullable;

// not part of the tic particle system since it uses vanilla particles
public class SlimeParticle extends BreakingItemParticle {

  public SlimeParticle(ClientLevel worldIn, double posXIn, double posYIn, double posZIn, ItemStack stack) {
    super(worldIn, posXIn, posYIn, posZIn, /*? if >=1.21.9 {*//*sprite(worldIn, stack, worldIn.random)*//*?} elif >=1.21.4 {*//*state(stack)*//*?} else {*/stack/*?}*/);
  }

  public SlimeParticle(ClientLevel worldIn, double posXIn, double posYIn, double posZIn, double xSpeedIn, double ySpeedIn, double zSpeedIn, ItemStack stack) {
    super(worldIn, posXIn, posYIn, posZIn, xSpeedIn, ySpeedIn, zSpeedIn, /*? if >=1.21.9 {*//*sprite(worldIn, stack, worldIn.random)*//*?} elif >=1.21.4 {*//*state(stack)*//*?} else {*/stack/*?}*/);
  }

  //? if >=1.21.9 {
  /*/^* Gets the particle sprite of the stack ^/
  private static net.minecraft.client.renderer.texture.TextureAtlasSprite sprite(ClientLevel level, ItemStack stack, net.minecraft.util.RandomSource random) {
    var state = new net.minecraft.client.renderer.item.ItemStackRenderState();
    net.minecraft.client.Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, net.minecraft.world.item.ItemDisplayContext.GROUND, level, null, 0);
    /^? if >=26.1 {^/
    /^var material = state.pickParticleMaterial(random);
    net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = material == null ? null : material.sprite();
    ^//^?} else {^/
    net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = state.pickParticleIcon(random);
    /^?}^/
    return sprite != null ? sprite : slimeknights.mantle.client.AtlasCompat.manager().getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS).missingSprite();
  }
  *///?} elif >=1.21.4 {
  /*/^* Gets the model of the stack ^/
  private static net.minecraft.client.renderer.item.ItemStackRenderState state(ItemStack stack) {
    var state = new net.minecraft.client.renderer.item.ItemStackRenderState();
    net.minecraft.client.Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, net.minecraft.world.item.ItemDisplayContext.GROUND, /^? if <1.21.5 {^/false, /^?}^/null, null, 0);
    return state;
  }
  *///?}

  @RequiredArgsConstructor
  public static class Factory implements ParticleProvider<SimpleParticleType> {
    private final ItemLike slime;

    public Factory(SlimeType type) {
      this.slime = TinkerCommons.slimeball.get(type);
    }

    @Nullable
    @Override
    public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed/*? if >=1.21.9 {*//*, net.minecraft.util.RandomSource random*//*?}*/) {
      return new SlimeParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, new ItemStack(slime));
    }
  }
}
