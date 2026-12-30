//? if >=1.21.2 {
/*package slimeknights.tconstruct.library.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/^* Renderer that draws from the entity instead of from a render state, as before Minecraft 1.21.2 ^/
public abstract class EntityRendererCompat<T extends Entity> extends EntityRenderer<T,EntityRendererCompat.State<T>> {
  /^* State being rendered, used for the name tag ^/
  private State<T> current;
  /^? if >=1.21.9 {^/
  /^private net.minecraft.client.renderer.SubmitNodeCollector currentCollector;
  private net.minecraft.client.renderer.state.CameraRenderState currentCamera;
  ^//^?}^/

  protected EntityRendererCompat(EntityRendererProvider.Context context) {
    super(context);
  }

  /^* Render state that keeps the entity ^/
  public static class State<T extends Entity> extends EntityRenderState {
    private T entity;
    private float partialTicks;
  }

  @Override
  public State<T> createRenderState() {
    return new State<>();
  }

  @Override
  public void extractRenderState(T entity, State<T> state, float partialTicks) {
    super.extractRenderState(entity, state, partialTicks);
    state.entity = entity;
    state.partialTicks = partialTicks;
  }

  /^? if >=1.21.9 {^/
  /^@Override
  public void submit(State<T> state, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState camera) {
    current = state;
    currentCollector = collector;
    currentCamera = camera;
    slimeknights.mantle.client.render.SubmitBufferSource buffer = new slimeknights.mantle.client.render.SubmitBufferSource(collector);
    render(state.entity, Mth.rotLerp(state.partialTicks, state.entity.yRotO, state.entity.getYRot()), state.partialTicks, matrices, buffer, state.lightCoords);
    buffer.submit();
    current = null;
    currentCollector = null;
    currentCamera = null;
  }

  /^^ Camera state of the frame being rendered ^^/
  protected net.minecraft.client.renderer.state.CameraRenderState cameraState() {
    return currentCamera;
  }
  ^//^?} else {^/
  @Override
  public void render(State<T> state, PoseStack matrices, MultiBufferSource buffer, int light) {
    current = state;
    render(state.entity, Mth.rotLerp(state.partialTicks, state.entity.yRotO, state.entity.getYRot()), state.partialTicks, matrices, buffer, light);
    current = null;
  }
  /^?}^/

  /^* Renders the entity. The super method draws the name tag ^/
  public void render(T entity, float yaw, float partialTicks, PoseStack matrices, MultiBufferSource buffer, int light) {
    /^? if >=1.21.9 {^/
    /^super.submit(current, matrices, currentCollector, currentCamera);
    ^//^?} else {^/
    super.render(current, matrices, buffer, light);
    /^?}^/
  }

  /^* Gets the texture of the entity ^/
  public abstract ResourceLocation getTextureLocation(T entity);
}
*///?}
