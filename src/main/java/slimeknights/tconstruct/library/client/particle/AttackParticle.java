package slimeknights.tconstruct.library.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
//? if >=1.21.9 {
/*import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.util.RandomSource;
*///?} else {
import net.minecraft.client.particle.TextureSheetParticle;
//?}
import net.minecraft.core.particles.SimpleParticleType;

/** Simple particle used on attack */
public class AttackParticle extends /*? if >=1.21.9 {*//*SingleQuadParticle*//*?} else {*/TextureSheetParticle/*?}*/ {

  private final SpriteSet spriteList;

  public AttackParticle(ClientLevel world, double x, double y, double z, double pQuadSizeMultiplier, SpriteSet spriteList) {
    super(world, x, y, z, 0, 0, 0/*? if >=1.21.9 {*//*, spriteList.first()*//*?}*/);
    this.spriteList = spriteList;
    float f = this.random.nextFloat() * 0.6F + 0.4F;
    this.rCol = f;
    this.gCol = f;
    this.bCol = f;
    this.lifetime = 4;
    this.quadSize = 1.0F - (float)pQuadSizeMultiplier * 0.5F;
    this.setSpriteFromAge(spriteList);
  }

  //? if >=1.21.9 {
  /*@Override
  public SingleQuadParticle.Layer getLayer() {
    return SingleQuadParticle.Layer.OPAQUE;
  }
  *///?} else {
  @Override
  public ParticleRenderType getRenderType() {
    return ParticleRenderType./*? if >=1.21.2 {*//*PARTICLE_SHEET_OPAQUE*//*?} else {*/PARTICLE_SHEET_LIT/*?}*/;
  }
  //?}

  @Override
  public int getLightColor(float partialTicks) {
    return 0xF000F0;
  }

  @Override
  public void tick() {
    this.xo = this.x;
    this.yo = this.y;
    this.zo = this.z;

    if (this.age++ >= this.lifetime) {
      this.remove();
    }
    else {
      this.setSpriteFromAge(this.spriteList);
    }
  }

  /** Render factory instance */
  public static class Factory implements ParticleProvider<SimpleParticleType> {
    private final SpriteSet spriteSet;

    public Factory(SpriteSet spriteSet) {
      this.spriteSet = spriteSet;
    }

    @Override
    public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed/*? if >=1.21.9 {*//*, RandomSource random*//*?}*/) {
      return new AttackParticle(worldIn, x, y, z, xSpeed, this.spriteSet);
    }
  }
}
