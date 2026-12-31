package slimeknights.tconstruct.library.client.model;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
//? if <1.21.5
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import slimeknights.mantle.client.model.util.ColoredBlockModel;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Bakes an item layer in the shape of a mask sprite with the texture of another sprite, such as a fluid. */
public final class MaskedItemQuads {
  private MaskedItemQuads() {}

  /**
   * Bakes the quads of an item layer with the shape of the mask and the texture of the sprite.
   * @param mask        Sprite whose opaque pixels define the shape
   * @param sprite      Sprite to use as the texture
   * @param tintIndex   Tint index for the quads
   * @param color       Vertex color tint in AARRGGBB format, {@code -1} for unchanged
   * @param luminosity  Extra light in 0..15, {@code <= 0} for unchanged
   * @param state       Model transform for the layer
   * @return  Baked quads
   */
  public static List<BakedQuad> bake(TextureAtlasSprite mask, TextureAtlasSprite sprite, int tintIndex, int color, int luminosity, ModelState state) {
    List<BakedQuad> quads = new ArrayList<>();
    SpriteContents contents = mask.contents();

    // front and back come from the mask shape, as the whole-sprite element of processFrames ignores it
    for (BlockElement part : createMaskFrontBack(contents, tintIndex)) {
      bakeFaces(quads, part, sprite, state, color, luminosity);
    }

    //? if >=26.1 {
    /*for (BlockElement part : createMaskSides(contents, tintIndex)) {
      bakeFaces(quads, part, sprite, state, color, luminosity);
    }
    *///?} else {
    // sides come from the mask edges, skipping the first element which covers the whole sprite
    List<BlockElement> elements = new ItemModelGenerator().processFrames(tintIndex, "layer0", contents);
    for (int i = 1; i < elements.size(); i++) {
      bakeFaces(quads, elements.get(i), sprite, state, color, luminosity);
    }
    //?}
    return List.copyOf(quads);
  }

  /** Bakes all faces of the given element into the quad list */
  private static void bakeFaces(List<BakedQuad> quads, BlockElement part, TextureAtlasSprite sprite, ModelState state, int color, int luminosity) {
    for (Map.Entry<Direction,BlockElementFace> entry : part.faces.entrySet()) {
      quads.add(ColoredBlockModel.bakeFace(part, entry.getValue(), sprite, entry.getKey(), state, color, luminosity));
    }
  }

  /**
   * Creates the front and back elements from the opaque pixels of the mask.
   * Each row is split into horizontal runs of opaque pixels; equal runs of consecutive rows are merged into taller elements.
   * @param contents   Mask sprite contents
   * @param tintIndex  Tint index for the faces
   * @return  Elements with south and north faces
   */
  private static List<BlockElement> createMaskFrontBack(SpriteContents contents, int tintIndex) {
    int width = contents.width();
    int height = contents.height();
    float scaleX = 16f / width;
    float scaleY = 16f / height;
    List<BlockElement> elements = new ArrayList<>();

    List<int[]> activeRuns = List.of();
    int activeStart = 0;
    for (int y = 0; y <= height; y++) {
      List<int[]> runs = y < height ? getRowRuns(contents, y, width) : List.of();
      if (!sameRuns(activeRuns, runs)) {
        // flush the runs of the rows before y, they end at this row
        for (int[] run : activeRuns) {
          elements.add(createElement(run[0], activeStart, run[1], y, scaleX, scaleY, tintIndex));
        }
        activeRuns = runs;
        activeStart = y;
      }
    }
    return elements;
  }

  //? if >=26.1 {
  /*/^*
   * Creates the elements of the edges between opaque and transparent pixels, which the item model generator no longer offers as elements.
   * Edges of consecutive pixels are merged.
   ^/
  private static List<BlockElement> createMaskSides(SpriteContents contents, int tintIndex) {
    List<BlockElement> elements = new ArrayList<>();
    // same directions as the item model generator, with the sides swapped
    for (Direction side : new Direction[]{Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST}) {
      boolean horizontal = side.getAxis() == Direction.Axis.Y;
      int offset = side == Direction.UP || side == Direction.EAST ? -1 : 1;
      int anchors = horizontal ? contents.height() : contents.width();
      int length = horizontal ? contents.width() : contents.height();
      for (int anchor = 0; anchor < anchors; anchor++) {
        int start = -1;
        for (int i = 0; i <= length; i++) {
          boolean edge = i < length && (horizontal
            ? isOpaque(contents, i, anchor) && !isOpaque(contents, i, anchor + offset)
            : isOpaque(contents, anchor, i) && !isOpaque(contents, anchor + offset, i));
          if (edge && start < 0) {
            start = i;
          } else if (!edge && start >= 0) {
            elements.add(createSide(side, anchor, start, i, contents.width(), contents.height(), tintIndex));
            start = -1;
          }
        }
      }
    }
    return elements;
  }

  /^* Checks if the pixel is inside the sprite and not transparent ^/
  private static boolean isOpaque(SpriteContents contents, int x, int y) {
    return x >= 0 && y >= 0 && x < contents.width() && y < contents.height() && !contents.isTransparent(0, x, y);
  }

  /^* Creates the element of an edge, the anchor is the row or column of its pixels ^/
  private static BlockElement createSide(Direction side, int anchor, int start, int end, int width, int height, int tintIndex) {
    float scaleX = 16f / width;
    float scaleY = 16f / height;
    boolean horizontal = side.getAxis() == Direction.Axis.Y;
    float edge = side == Direction.UP || side == Direction.EAST ? anchor : anchor + 1;
    Vector3f from, to;
    BlockElementFace.UVs uvs;
    if (horizontal) {
      from = new Vector3f(start * scaleX, 16f - edge * scaleY, 7.5f);
      to = new Vector3f(end * scaleX, 16f - edge * scaleY, 8.5f);
      uvs = new BlockElementFace.UVs(start * scaleX, anchor * scaleY, end * scaleX, (anchor + 1) * scaleY);
    } else {
      from = new Vector3f(edge * scaleX, 16f - end * scaleY, 7.5f);
      to = new Vector3f(edge * scaleX, 16f - start * scaleY, 8.5f);
      uvs = new BlockElementFace.UVs(anchor * scaleX, start * scaleY, (anchor + 1) * scaleX, end * scaleY);
    }
    return new BlockElement(from, to, Map.of(side, new BlockElementFace(null, tintIndex, "layer0", uvs, com.mojang.math.Quadrant.R0)), null, /^? if >=26.3 {^//^null^//^?} else {^/true/^?}^/, 0);
  }
  *///?}

  /** Gets the horizontal runs of opaque pixels in the given mask row, each as {@code [x0, x1)} */
  private static List<int[]> getRowRuns(SpriteContents contents, int y, int width) {
    List<int[]> runs = new ArrayList<>();
    int start = -1;
    for (int x = 0; x < width; x++) {
      boolean opaque = !contents.isTransparent(0, x, y);
      if (opaque && start < 0) {
        start = x;
      } else if (!opaque && start >= 0) {
        runs.add(new int[]{start, x});
        start = -1;
      }
    }
    if (start >= 0) {
      runs.add(new int[]{start, width});
    }
    return runs;
  }

  /** Checks if two run lists cover the same pixels */
  private static boolean sameRuns(List<int[]> first, List<int[]> second) {
    if (first.size() != second.size()) {
      return false;
    }
    for (int i = 0; i < first.size(); i++) {
      int[] a = first.get(i);
      int[] b = second.get(i);
      if (a[0] != b[0] || a[1] != b[1]) {
        return false;
      }
    }
    return true;
  }

  /**
   * Creates a front and back element for the given mask area.
   * @param x0         Start pixel on X
   * @param y0         Start pixel on Y, from the top
   * @param x1         End pixel on X, exclusive
   * @param y1         End pixel on Y, exclusive, from the top
   * @param scaleX     Pixels to block units on X
   * @param scaleY     Pixels to block units on Y
   * @param tintIndex  Tint index for the faces
   * @return  Element with south and north faces
   */
  private static BlockElement createElement(int x0, int y0, int x1, int y1, float scaleX, float scaleY, int tintIndex) {
    Vector3f from = new Vector3f(x0 * scaleX, 16f - y1 * scaleY, 7.5f);
    Vector3f to = new Vector3f(x1 * scaleX, 16f - y0 * scaleY, 8.5f);
    float u0 = x0 * scaleX;
    float u1 = x1 * scaleX;
    float v0 = y0 * scaleY;
    float v1 = y1 * scaleY;
    Map<Direction,BlockElementFace> faces = new EnumMap<>(Direction.class);
    faces.put(Direction.SOUTH, new BlockElementFace(null, tintIndex, "layer0", /*? if >=1.21.5 {*//*new BlockElementFace.UVs(u0, v0, u1, v1), com.mojang.math.Quadrant.R0*//*?} else {*/new BlockFaceUV(new float[]{u0, v0, u1, v1}, 0)/*?}*/));
    faces.put(Direction.NORTH, new BlockElementFace(null, tintIndex, "layer0", /*? if >=1.21.5 {*//*new BlockElementFace.UVs(u1, v0, u0, v1), com.mojang.math.Quadrant.R0*//*?} else {*/new BlockFaceUV(new float[]{u1, v0, u0, v1}, 0)/*?}*/));
    return new BlockElement(from, to, faces, null, /*? if >=26.3 {*//*null*//*?} else {*/true/*?}*//*? if >=1.21.2 {*//*, 0*//*?}*/);
  }

  //? if >=1.21.5 {
  /*/^* Model state with a fixed transformation ^/
  public record SimpleModelState(Transformation transformation) implements ModelState {}
  *///?} else {
  /** Model state with a fixed transformation and UV lock */
  public record SimpleModelState(Transformation rotation, boolean uvLocked) implements ModelState {
    @Override
    public Transformation getRotation() {
      return rotation;
    }

    @Override
    public boolean isUvLocked() {
      return uvLocked;
    }
  }
  //?}
}
