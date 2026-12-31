package slimeknights.tconstruct.smeltery.client.util;

import com.mojang.blaze3d.vertex.VertexConsumer;
import lombok.RequiredArgsConstructor;

/**
 * Vertex builder wrapper that tints all quads passed in
 */
@RequiredArgsConstructor
public class TintedVertexBuilder implements VertexConsumer {
  /** Base vertex builder */
  private final VertexConsumer inner;
  /** Tint color from 0-255 */
  private final int tintRed, tintGreen, tintBlue, tintAlpha;

  //? if >=1.21.11 {
  /*@Override
  public VertexConsumer setColor(int color) {
    return setColor(net.minecraft.util.ARGB.red(color), net.minecraft.util.ARGB.green(color), net.minecraft.util.ARGB.blue(color), net.minecraft.util.ARGB.alpha(color));
  }

  @Override
  public VertexConsumer setLineWidth(float width) {
    return inner.setLineWidth(width);
  }
  *///?}

  //? if >=26.3 {
  /*@Override
  public VertexConsumer setUv3(float u, float v) {
    return inner.setUv3(u, v);
  }
  *///?}

  //? if >=1.21 {
  @Override
  public VertexConsumer addVertex(float x, float y, float z) {
    return inner.addVertex(x, y, z);
  }

  @Override
  public VertexConsumer setColor(int red, int green, int blue, int alpha) {
    return inner.setColor((red * tintRed) / 0xFF, (green * tintGreen) / 0xFF, (blue * tintBlue) / 0xFF, (alpha * tintAlpha) / 0xFF);
  }

  @Override
  public VertexConsumer setUv(float u, float v) {
    return inner.setUv(u, v);
  }

  @Override
  public VertexConsumer setUv1(int u, int v) {
    return inner.setUv1(u, v);
  }

  @Override
  public VertexConsumer setUv2(int u, int v) {
    return inner.setUv2(u, v);
  }

  @Override
  public VertexConsumer setNormal(float x, float y, float z) {
    return inner.setNormal(x, y, z);
  }
  //?} else {
  /*@Override
  public VertexConsumer vertex(double x, double y, double z) {
    inner.vertex(x, y, z);
    return this;
  }

  @Override
  public VertexConsumer color(int red, int green, int blue, int alpha) {
    inner.color((red * tintRed) / 0xFF, (green * tintGreen) / 0xFF, (blue * tintBlue) / 0xFF, (alpha * tintAlpha) / 0xFF);
    return this;
  }

  @Override
  public VertexConsumer uv(float u, float v) {
    inner.uv(u, v);
    return this;
  }

  @Override
  public VertexConsumer overlayCoords(int u, int v) {
    inner.overlayCoords(u, v);
    return this;
  }

  @Override
  public VertexConsumer uv2(int u, int v) {
    inner.uv2(u, v);
    return this;
  }

  @Override
  public VertexConsumer normal(float x, float y, float z) {
    inner.normal(x, y, z);
    return this;
  }

  @Override
  public void endVertex() {
    inner.endVertex();
  }

  /^? if >=1.17 {^/
  @Override
  public void defaultColor(int red, int green, int blue, int alpha) {
    inner.defaultColor((red * tintRed) / 0xFF, (green * tintGreen) / 0xFF, (blue * tintBlue) / 0xFF, (alpha * tintAlpha) / 0xFF);
  }

  @Override
  public void unsetDefaultColor() {
    inner.unsetDefaultColor();
  }
  /^?}^/
  *///?}
}
