package slimeknights.tconstruct.compat;

//? if <1.19.3 {
/*import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import net.minecraft.world.phys.Vec3;

// Math that the library of the game has since 1.19.3
public final class OldMath {
  private OldMath() {}

  // Rotates around X, then around Y and then around Z
  public static Quaternion rotationZYX(float z, float y, float x) {
    Quaternion rotation = Vector3f.ZP.rotation(z);
    rotation.mul(Vector3f.YP.rotation(y));
    rotation.mul(Vector3f.XP.rotation(x));
    return rotation;
  }

  // Rotates around Z, then around Y and then around X
  public static Quaternion rotationXYZ(float x, float y, float z) {
    Quaternion rotation = Vector3f.XP.rotation(x);
    rotation.mul(Vector3f.YP.rotation(y));
    rotation.mul(Vector3f.ZP.rotation(z));
    return rotation;
  }

  // Turns the rotation around its own Y
  public static Quaternion rotateY(Quaternion rotation, float angle) {
    Quaternion result = rotation.copy();
    result.mul(Vector3f.YP.rotation(angle));
    return result;
  }

  public static Quaternion conjugate(Quaternion rotation) {
    Quaternion result = rotation.copy();
    result.conj();
    return result;
  }

  // Turns the vector around the axis, the angle is in degrees
  public static Vector3f rotate(Vec3 vector, Vec3 axis, float angle) {
    Vector3f result = new Vector3f(vector);
    result.transform(new Quaternion(new Vector3f(axis), angle, true));
    return result;
  }

  // Matrix for the normals
  public static Matrix3f normalMatrix(Matrix4f matrix) {
    Matrix3f result = new Matrix3f(matrix);
    result.invert();
    result.transpose();
    return result;
  }

  public static void transform(Matrix4f matrix, Vector4f vector) {
    vector.transform(matrix);
  }
}
*///?}
