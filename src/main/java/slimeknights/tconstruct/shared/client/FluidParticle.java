package slimeknights.tconstruct.shared.client;

import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
//? if >=1.21.9 {
/*import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.util.RandomSource;
*///?} else {
import net.minecraft.client.particle.TextureSheetParticle;
//?}
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.material.Fluids;
import slimeknights.mantle.client.render.FluidRenderer;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.shared.particle.FluidParticleData;

/** Particle type that renders a fluid still texture */
public class FluidParticle extends /*? if >=1.21.9 {*//*SingleQuadParticle*//*?} else {*/TextureSheetParticle/*?}*/ {
  private final FluidStack fluid;
  private final float uCoord;
  private final float vCoord;

  private static TextureAtlasSprite getSprite(FluidVariant variant) {
    TextureAtlasSprite[] sprites = FluidVariantRendering.getSprites(variant);
    // fluids without a render handler use the water texture, matching the default fluid client properties
    if (sprites == null) {
      sprites = FluidVariantRendering.getSprites(FluidVariant.of(Fluids.WATER));
    }
    assert sprites != null;
    return sprites[0];
  }

  protected FluidParticle(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ, FluidStack fluid) {
    super(world, x, y, z, motionX, motionY, motionZ/*? if >=1.21.9 {*//*, getSprite(fluid.toVariant())*//*?}*/);
    this.fluid = fluid;
    FluidVariant variant = fluid.toVariant();
    //? if <1.21.9
    this.setSprite(getSprite(variant));
    this.gravity = 1.0F;
    int color = FluidVariantRendering.getColor(variant);
    // the returned color has no alpha channel
    if ((color & 0xFF000000) == 0) {
      color |= 0xFF000000;
    }
    this.alpha = ((color >> 24) & 0xFF) / 255f;
    this.rCol   = ((color >> 16) & 0xFF) / 255f;
    this.gCol = ((color >>  8) & 0xFF) / 255f;
    this.bCol  = ( color        & 0xFF) / 255f;
    this.quadSize /= 2.0F;
    this.uCoord = this.random.nextFloat() * 3.0F;
    this.vCoord = this.random.nextFloat() * 3.0F;
  }

  //? if >=1.21.9 {
  /*@Override
  public SingleQuadParticle.Layer getLayer() {
    return SingleQuadParticle.Layer.TERRAIN;
  }
  *///?} else {
  @Override
  public ParticleRenderType getRenderType() {
    return ParticleRenderType.TERRAIN_SHEET;
  }
  //?}

  @Override
  protected float getU0() {
    return this.sprite.getU((this.uCoord + 1.0F) / 4.0F);
  }

  @Override
  protected float getU1() {
    return this.sprite.getU(this.uCoord / 4.0F);
  }

  @Override
  protected float getV0() {
    return this.sprite.getV(this.vCoord / 4.0F);
  }

  @Override
  protected float getV1() {
    return this.sprite.getV((this.vCoord + 1.0F) / 4.0F);
  }

  @Override
  public int getLightColor(float partialTick) {
    return FluidRenderer.withBlockLight(super.getLightColor(partialTick), FluidVariantAttributes.getLuminance(fluid.toVariant()));
  }

  /** Factory to create a fluid particle */
  public static class Factory implements ParticleProvider<FluidParticleData> {
    @Override
    public Particle createParticle(FluidParticleData data, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed/*? if >=1.21.9 {*//*, RandomSource random*//*?}*/) {
      FluidStack fluid = data.getFluid();
      return !fluid.isEmpty() ? new FluidParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, fluid) : null;
    }
  }
}
