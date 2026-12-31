package slimeknights.tconstruct.tools.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.tools.modifiers.effect.HelmetChargingEffect;

/** Draws how charged the helmet is over the icon of its effect */
public final class HelmetChargingOverlay {
  private static final ResourceLocation BAR = TConstruct.getResource("helmet_charging_bar");
  /** Size of the icon of an effect */
  private static final int SIZE = 18;

  private HelmetChargingOverlay() {}

  /**
   * Draws the bar
   * @param graphics  Graphics instance
   * @param duration  Remaining ticks of the effect
   * @param x         Left of the icon
   * @param y         Top of the icon
   */
  public static void render(GuiGraphics graphics, int duration, int x, int y) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.player == null) {
      return;
    }
    ItemStack helmet = minecraft.player.getItemBySlot(EquipmentSlot.HEAD);
    if (helmet.isEmpty()) {
      return;
    }
    int drawtime = ModifierUtil.getPersistentInt(helmet, GeneralInteractionModifierHook.KEY_DRAWTIME, 0);
    int maxDuration = drawtime + HelmetChargingEffect.EXTRA_TIME;
    if (drawtime <= 0 || duration >= maxDuration) {
      return;
    }
    int height = duration < HelmetChargingEffect.EXTRA_TIME ? SIZE : (maxDuration - duration) * SIZE / drawtime;
    int top = SIZE - height;
    //? if >=26.3 {
    /*graphics
      .blitSprite(/^? if >=26.4 {^//^net.minecraft.client.gui.GuiPipeline.TEXTURED^//^?} else {^/net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED/^?}^/, BAR.withPrefix("mob_effect/"), SIZE, SIZE, 0, top, x, y + top, SIZE, height);
    *///?} elif >=1.21.9 {
    /*TextureAtlasSprite sprite = slimeknights.mantle.client.AtlasCompat.manager().getAtlasOrThrow(net.minecraft.data.AtlasIds.GUI).getSprite(BAR.withPrefix("mob_effect/"));
    graphics.innerBlit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, sprite.atlasLocation(), x, x + SIZE, y + top, y + SIZE, sprite.getU0(), sprite.getU1(), sprite.getV(top / (float) SIZE), sprite.getV1(), -1);
    *///?} elif >=1.21.6 {
    /*TextureAtlasSprite sprite = minecraft.getGuiSprites().getSprite(BAR.withPrefix("mob_effect/"));
    graphics.innerBlit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, sprite.atlasLocation(), x, x + SIZE, y + top, y + SIZE, sprite.getU0(), sprite.getU1(), sprite.getV(top / (float) SIZE), sprite.getV1(), -1);
    *///?} else {
    TextureAtlasSprite sprite = minecraft.getMobEffectTextures().getSprite(BAR);
    //? if >=1.21.2 {
    /*graphics.innerBlit(net.minecraft.client.renderer.RenderType::guiTextured, sprite.atlasLocation(), x, x + SIZE, y + top, y + SIZE, sprite.getU0(), sprite.getU1(), sprite.getV(top / (float) SIZE), sprite.getV1(), -1);
    *///?} elif <1.20 {
    /*com.mojang.blaze3d.systems.RenderSystem.setShaderTexture(0, sprite.atlasLocation());
    com.mojang.blaze3d.systems.RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexShader);
    org.joml.Matrix4f matrix = graphics.pose().last().pose();
    com.mojang.blaze3d.vertex.BufferBuilder bufferBuilder = com.mojang.blaze3d.vertex.Tesselator.getInstance().getBuilder();
    bufferBuilder.begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX);
    bufferBuilder.vertex(matrix, x, y + top, 0).uv(sprite.getU0(), sprite.getV(top / (float) SIZE)).endVertex();
    bufferBuilder.vertex(matrix, x, y + SIZE, 0).uv(sprite.getU0(), sprite.getV1()).endVertex();
    bufferBuilder.vertex(matrix, x + SIZE, y + SIZE, 0).uv(sprite.getU1(), sprite.getV1()).endVertex();
    bufferBuilder.vertex(matrix, x + SIZE, y + top, 0).uv(sprite.getU1(), sprite.getV(top / (float) SIZE)).endVertex();
    com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(bufferBuilder.end());
    *///?} else {
    graphics.innerBlit(sprite.atlasLocation(), x, x + SIZE, y + top, y + SIZE, 0, sprite.getU0(), sprite.getU1(), sprite.getV(top / (float) SIZE), sprite.getV1());
    //?}
    //?}
  }
}
