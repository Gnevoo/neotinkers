package slimeknights.tconstruct.tables.client.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag.Default;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import slimeknights.mantle.client.SafeClientAccess;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.client.GuiUtil;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.util.ModifierTooltip;
import slimeknights.tconstruct.library.tools.item.ITinkerStationDisplay;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.utils.TinkerTooltipFlags;
import slimeknights.tconstruct.tables.client.inventory.module.InfoPanelScreen;
import slimeknights.tconstruct.tables.menu.TabbedContainerMenu;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Shared logic for the tinker station and the modifier worktable */
public abstract class ToolTableScreen<T extends BlockEntity, C extends TabbedContainerMenu<T>> extends BaseTabbedScreen<T,C> {
  private static final Component MODIFIERS_TEXT = TConstruct.makeTranslation("gui", "tinker_station.modifiers");
  private static final Component UPGRADES_TEXT = TConstruct.makeTranslation("gui", "tinker_station.upgrades");
  private static final Component TRAITS_TEXT = TConstruct.makeTranslation("gui", "tinker_station.traits");

  private static final ResourceLocation ICON_TEXTURE = TConstruct.getResource("textures/gui/icons.png");

  /** Side panels, for tools and modifiers */
  protected final InfoPanelScreen<ToolTableScreen<T,C>,C> tinkerInfo;
  protected final InfoPanelScreen<ToolTableScreen<T,C>,C> modifierInfo;

  protected final Player player;
  @Nullable
  protected ArmorStand armorStandPreview;
  protected boolean enableArmorStandPreview = true;
  protected boolean clickedOnArmorStand = false;

  protected int armorStandX = 0;
  protected int armorStandY = 0;
  protected int armorStandScale = 10;
  protected float armorStandAngle = 0;
  protected double armorStandLastMouseX = -1;

  public ToolTableScreen(C c, Inventory playerInventory, Component title) {
    super(c, playerInventory, title);
    this.player = playerInventory.player;

    this.tinkerInfo = new InfoPanelScreen<>(this, c, playerInventory, title);
    this.tinkerInfo.setTextScale(8/9f);
    this.addModule(this.tinkerInfo);

    this.modifierInfo = new InfoPanelScreen<>(this, c, playerInventory, title);
    this.modifierInfo.setTextScale(7/9f);
    this.addModule(this.modifierInfo);
  }

  /** Shows a message in place of the tool information */
  protected void showMessage(Component caption, Component message) {
    this.tinkerInfo.setCaption(caption);
    this.tinkerInfo.setText(message);
    this.modifierInfo.setCaption(Component.empty());
    this.modifierInfo.setText(Component.empty());
  }

  @Override
  public void error(Component message) {
    showMessage(COMPONENT_ERROR, message);
  }

  @Override
  public void warning(Component message) {
    showMessage(COMPONENT_WARNING, message);
  }

  @Override
  protected void init() {
    super.init();
    if (enableArmorStandPreview) {
      assert this.minecraft != null;
      assert this.minecraft.level != null;
      this.armorStandPreview = new ArmorStand(this.minecraft.level, 0.0D, 0.0D, 0.0D);
      // entities without an ID cannot be drawn since 26.2, the preview is never part of the world
      this.armorStandPreview.setId(-1);
      this.armorStandPreview.setNoBasePlate(true);
      this.armorStandPreview.setShowArms(true);
      this.armorStandPreview.yBodyRot = 210.0F;
      this.armorStandPreview.setXRot(25.0F);
      this.armorStandPreview.yHeadRot = this.armorStandPreview.getYRot();
      this.armorStandPreview.yHeadRotO = this.armorStandPreview.getYRot();
    }
  }

  /**
   * Renders the armor stand
   * @param graphics  Graphics instance
   */
  /** Base armor stand orientation, matching vanilla {@code SmithingScreen.ARMOR_STAND_ANGLE} (private in 1.21) */
  private static final Quaternionf ARMOR_STAND_ANGLE = /*? if <1.19.3 {*//*slimeknights.tconstruct.compat.OldMath.rotationXYZ(0.43633232f, 0.0f, 3.1415927f)*//*?} else {*/new Quaternionf().rotationXYZ(0.43633232f, 0.0f, 3.1415927f)/*?}*/;
  /** Base armor stand translation, matching vanilla {@code SmithingScreen.ARMOR_STAND_TRANSLATION} (private in 1.21) */
  private static final Vector3f ARMOR_STAND_TRANSLATION = /*? if >=1.21.6 {*//*new Vector3f(0.0f, 1.0f, 0.0f)*//*?} else {*/new Vector3f()/*?}*/;

  //? if <1.19.4 {
  /*// renderEntityInInventory takes no pose on this version, so we run its logic with our own pose
  private static void renderEntityInInventory(int x, int y, int scale, Quaternionf pose, net.minecraft.world.entity.LivingEntity entity) {
    /^? if <1.17 {^//^
    com.mojang.blaze3d.systems.RenderSystem.pushMatrix();
    com.mojang.blaze3d.systems.RenderSystem.translatef(x, y, 1050.0F);
    com.mojang.blaze3d.systems.RenderSystem.scalef(1.0F, 1.0F, -1.0F);
    ^//^?} else {^/
    com.mojang.blaze3d.vertex.PoseStack modelView = com.mojang.blaze3d.systems.RenderSystem.getModelViewStack();
    modelView.pushPose();
    modelView.translate(x, y, 1050.0F);
    modelView.scale(1.0F, 1.0F, -1.0F);
    com.mojang.blaze3d.systems.RenderSystem.applyModelViewMatrix();
    /^?}^/
    com.mojang.blaze3d.vertex.PoseStack poseStack = new com.mojang.blaze3d.vertex.PoseStack();
    poseStack.translate(0.0F, 0.0F, 1000.0F);
    poseStack.scale(scale, scale, scale);
    poseStack.mulPose(pose);
    float yBodyRot = entity.yBodyRot;
    float yRot = entity.getYRot();
    float xRot = entity.getXRot();
    float yHeadRotO = entity.yHeadRotO;
    float yHeadRot = entity.yHeadRot;
    entity.yBodyRot = 180.0F;
    entity.setYRot(180.0F);
    entity.setXRot(0.0F);
    entity.yHeadRot = entity.getYRot();
    entity.yHeadRotO = entity.getYRot();
    /^? if >=1.17 {^/com.mojang.blaze3d.platform.Lighting.setupForEntityInInventory();/^?}^/
    net.minecraft.client.renderer.entity.EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
    dispatcher.overrideCameraOrientation(/^? if <1.19.3 {^//^slimeknights.tconstruct.compat.OldMath.conjugate(pose)^//^?} else {^/pose.conjugate(new Quaternionf())/^?}^/);
    dispatcher.setRenderShadow(false);
    net.minecraft.client.renderer.MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
    com.mojang.blaze3d.systems.RenderSystem.runAsFancy(() -> dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0F, 1.0F, poseStack, bufferSource, 15728880));
    bufferSource.endBatch();
    dispatcher.setRenderShadow(true);
    entity.yBodyRot = yBodyRot;
    entity.setYRot(yRot);
    entity.setXRot(xRot);
    entity.yHeadRotO = yHeadRotO;
    entity.yHeadRot = yHeadRot;
    /^? if <1.17 {^//^com.mojang.blaze3d.systems.RenderSystem.popMatrix();^//^?} else {^/
    modelView.popPose();
    com.mojang.blaze3d.systems.RenderSystem.applyModelViewMatrix();
    com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
    /^?}^/
  }
  *///?}

  protected void renderArmorStand(GuiGraphics graphics) {
    if (this.armorStandPreview != null) {
      Quaternionf pose = /*? if <1.19.3 {*//*slimeknights.tconstruct.compat.OldMath.rotateY(ARMOR_STAND_ANGLE, this.armorStandAngle)*//*?} else {*/new Quaternionf(ARMOR_STAND_ANGLE).rotateY(this.armorStandAngle)/*?}*/;
      //? if >=1.21.6 {
      /*// drawing happens in call order: the icon goes below the stand, which was drawn at depth 50 before
      graphics.blit(ICON_TEXTURE, armorStandX - 16, armorStandY - 16, 0, 184, 32, 32);
      // the preview takes the screen rectangle it occupies: 1.6 blocks wide and 2.4 blocks tall, the feet are 0.2 blocks above the bottom
      int scale = this.armorStandScale;
      /^? if >=1.21.11 {^/
      /^net.minecraft.client.renderer.entity.state.EntityRenderState state = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(this.armorStandPreview).createRenderState(this.armorStandPreview, 1);
      state.lightCoords = net.minecraft.client.renderer.LightTexture.FULL_BRIGHT;
      state.shadowPieces.clear();
      state.outlineColor = 0;
      graphics.submitEntityRenderState(state, scale, ARMOR_STAND_TRANSLATION, pose, null,
        this.armorStandX - scale * 4 / 5, this.armorStandY - scale * 11 / 5,
        this.armorStandX + scale * 4 / 5, this.armorStandY + scale / 5);
      ^//^?} else {^/
      InventoryScreen.renderEntityInInventory(graphics,
        this.armorStandX - scale * 4 / 5, this.armorStandY - scale * 11 / 5,
        this.armorStandX + scale * 4 / 5, this.armorStandY + scale / 5,
        scale, ARMOR_STAND_TRANSLATION, pose, null, this.armorStandPreview);
      /^?}^/
      *///?} elif <1.19.4 {
      /*renderEntityInInventory(this.armorStandX, this.armorStandY, this.armorStandScale, pose, this.armorStandPreview);
      *///?} elif <1.20 {
      /*InventoryScreen.renderEntityInInventory(graphics.pose(), this.armorStandX, this.armorStandY, this.armorStandScale, pose, null, this.armorStandPreview);
      *///?} else {
      InventoryScreen.renderEntityInInventory(graphics, this.armorStandX, this.armorStandY, this.armorStandScale, /*? if >=1.20.2 {*/ARMOR_STAND_TRANSLATION, /*?}*/pose, null, this.armorStandPreview);

      graphics.blit(ICON_TEXTURE, armorStandX - 16, armorStandY - 16, 0, 184, 32, 32);
      //?}
    }
  }

 /**
  * Setup clickable areas and position for the armor stand
  * @param x         Stand X position
  * @param y         Stand Y position
  * @param scale     Stand size
  */
  protected void setupArmorStandPreview(int x, int y, int scale) {
    this.armorStandX = this.cornerX + x;
    this.armorStandY = this.cornerY + y;
    this.armorStandScale = scale;
  }

  /** Updates the item displayed on the armor stand */
  protected void updateArmorStandPreview(ItemStack stack) {
    if (this.armorStandPreview != null) {
      for(EquipmentSlot equipmentslot : EquipmentSlot.values()) {
        this.armorStandPreview.setItemSlot(equipmentslot, ItemStack.EMPTY);
      }

      if (!stack.isEmpty()) {
        ItemStack copy = stack.copy();
        Item item = stack.getItem();
        //? if >=1.21.2 {
        /*net.minecraft.world.item.equipment.Equippable armor = copy.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
        if (armor != null && armor.slot().isArmor()) {
        *///?} else {
        if (item instanceof ArmorItem armor) {
        //?}
          this.armorStandPreview.setItemSlot(/*? if >=1.21.2 {*//*armor.slot()*//*?} else {*/armor.getEquipmentSlot()/*?}*/, copy);
        } else {
          this.armorStandPreview.setItemSlot(EquipmentSlot.OFFHAND, copy);
        }
      }

    }
  }

  /** Updates the tool panel area */
  protected void updateToolPanel(LazyToolStack lazyToolStack) {
    ToolStack tool = lazyToolStack.getTool();
    if (tool.getItem() instanceof ITinkerStationDisplay display) {
      tinkerInfo.setCaption(display.getLocalizedName());
      tinkerInfo.setText(display.getStatInformation(tool, Minecraft.getInstance().player, new ArrayList<>(), SafeClientAccess.getTooltipKey(), TinkerTooltipFlags.TINKER_STATION));
    }
    else {
      ItemStack result = lazyToolStack.getStack();
      tinkerInfo.setCaption(result.getHoverName());
      List<Component> list = new ArrayList<>();
      //? if >=1.21.5 {
      /*result.getItem().appendHoverText(result, Item.TooltipContext.of(Minecraft.getInstance().level), net.minecraft.world.item.component.TooltipDisplay.DEFAULT, list::add, Default.NORMAL);
      *///?} else {
      result.getItem().appendHoverText(result, Item.TooltipContext.of(Minecraft.getInstance().level), list, Default.NORMAL);
      //?}
      tinkerInfo.setText(list);
    }
  }

  /** Updates the modifier panel with relevant info */
  protected void updateModifierPanel(ToolStack tool) {
    RegistryAccess access = player.level().registryAccess();
    List<Component> modifierNames = new ArrayList<>();
    List<Component> modifierTooltip = new ArrayList<>();
    Component title;
    // control displays just traits, bit trickier to do
    if (/*? if >=1.21.9 {*//*Minecraft.getInstance().hasControlDown()*//*?} else {*/hasControlDown()/*?}*/) {
      title = TRAITS_TEXT;
      Map<Modifier,Integer> upgrades = tool.getUpgrades().getModifiers().stream()
                                           .collect(Collectors.toMap(ModifierEntry::getModifier, ModifierEntry::getLevel, Integer::sum));
      for (ModifierEntry entry : tool.getModifierList()) {
        Modifier mod = entry.getModifier();
        if (mod.shouldDisplay(ModifierTooltip.TINKER_STATION)) {
          int level = entry.getLevel() - upgrades.getOrDefault(mod, 0);
          if (level > 0) {
            ModifierEntry trait = new ModifierEntry(entry.getModifier(), level);
            modifierNames.add(mod.getDisplayName(tool, trait, access));
            modifierTooltip.add(mod.getDescription(tool, trait));
          }
        }
      }
    } else {
      // shift is just upgrades/abilities, otherwise all
      List<ModifierEntry> modifiers;
      if (/*? if >=1.21.9 {*//*Minecraft.getInstance().hasShiftDown()*//*?} else {*/hasShiftDown()/*?}*/) {
        modifiers = tool.getUpgrades().getModifiers();
        title = UPGRADES_TEXT;
      } else {
        modifiers = tool.getModifierList();
        title = MODIFIERS_TEXT;
      }
      for (ModifierEntry entry : modifiers) {
        Modifier mod = entry.getModifier();
        if (mod.shouldDisplay(ModifierTooltip.TINKER_STATION)) {
          modifierNames.add(mod.getDisplayName(tool, entry, access));
          modifierTooltip.add(mod.getDescription(tool, entry));
        }
      }
    }

    modifierInfo.setCaption(title);
    modifierInfo.setText(modifierNames, modifierTooltip);
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
    int armorStandBoxW = this.armorStandScale + 30;
    int armorStandBoxH = this.armorStandScale * 2;
    int armorStandBoxX = this.armorStandX - armorStandBoxW / 2;
    int armorStandBoxY = this.armorStandY - armorStandBoxH + 5;
    this.clickedOnArmorStand = this.enableArmorStandPreview && GuiUtil.isHovered((int) mouseX, (int) mouseY, armorStandBoxX, armorStandBoxY, armorStandBoxW, armorStandBoxH);

    return super.mouseClicked(mouseX, mouseY, mouseButton);
  }

  @Override
  public boolean mouseReleased(double mouseX, double mouseY, int state) {
    this.clickedOnArmorStand = false;
    this.armorStandLastMouseX = -1;

    return super.mouseReleased(mouseX, mouseY, state);
  }

  @Override
  public boolean mouseDragged(double mouseX, double mouseY, int clickedMouseButton, double timeSinceLastClick, double unkowwn) {
    if (this.enableArmorStandPreview && this.clickedOnArmorStand && this.armorStandLastMouseX != -1) {
      this.armorStandAngle += (float) (mouseX - this.armorStandLastMouseX) / 10f;
    }
    this.armorStandLastMouseX = mouseX;

    return super.mouseDragged(mouseX, mouseY, clickedMouseButton, timeSinceLastClick, unkowwn);
  }
}
