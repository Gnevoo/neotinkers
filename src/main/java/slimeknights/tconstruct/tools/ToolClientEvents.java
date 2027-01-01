package slimeknights.tconstruct.tools;

import slimeknights.tconstruct.tools.client.ToolRenderEvents;
import slimeknights.tconstruct.tools.item.SlimeskullItem;
import slimeknights.tconstruct.library.tools.item.armor.MultilayerArmorItem;
import slimeknights.tconstruct.library.client.armor.MultilayerArmorRenderer;
import slimeknights.mantle.data.listener.ReloadListeners;
import slimeknights.mantle.client.model.geometry.GeometryLoaders;
import net.minecraft.world.level.ItemLike;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.core.registries.BuiltInRegistries;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
/*? if >=1.21.2 {*//*import net.minecraft.client.player.ClientInput;*//*?} else {*/import net.minecraft.client.player.Input;/*?}*/
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.client.ResourceColorManager;
import slimeknights.mantle.client.SafeClientAccess;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.client.armor.ArmorModelManager;
import slimeknights.tconstruct.library.client.armor.texture.TrimArmorTextureSupplier;
import slimeknights.tconstruct.library.client.book.content.AbstractMaterialContent;
import slimeknights.tconstruct.library.client.materials.MaterialTooltipCache;
import slimeknights.tconstruct.library.client.model.DynamicTextureLoader;
import slimeknights.tconstruct.library.client.model.TinkerItemProperties;
import slimeknights.tconstruct.library.client.model.tools.MaterialBlockModel;
import slimeknights.tconstruct.library.client.model.tools.MaterialModel;
import slimeknights.tconstruct.library.client.model.tools.ToolModel;
import slimeknights.tconstruct.library.client.modifiers.DyedModifierModel;
import slimeknights.tconstruct.library.client.modifiers.FluidModifierModel;
import slimeknights.tconstruct.library.client.modifiers.MaterialModifierModel;
import slimeknights.tconstruct.library.client.modifiers.ModifierModelManager;
import slimeknights.tconstruct.library.client.modifiers.ModifierModelManager.ModifierModelRegistrationEvent;
import slimeknights.tconstruct.library.client.modifiers.ModifierModelMapManager;
import slimeknights.tconstruct.library.client.modifiers.NormalModifierModel;
import slimeknights.tconstruct.library.client.modifiers.PotionModifierModel;
import slimeknights.tconstruct.library.client.modifiers.TankModifierModel;
import slimeknights.tconstruct.library.client.modifiers.TrimModifierModel;
import slimeknights.tconstruct.library.client.particle.AttackParticle;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.ModifierManager;
import slimeknights.tconstruct.library.modifiers.modules.technical.ArmorStatModule;
import slimeknights.tconstruct.library.tools.capability.TinkerDataKeys;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.utils.HarvestTiers;
import slimeknights.tconstruct.library.utils.Util;
import slimeknights.tconstruct.shared.TinkerAttributes;
import slimeknights.tconstruct.shared.TinkerEffects;
import slimeknights.tconstruct.tools.client.CrystalshotRenderer;
import slimeknights.tconstruct.tools.client.FluidEffectProjectileRenderer;
import slimeknights.tconstruct.tools.client.OverslimeModifierModel;
//? if >=1.19.3
import slimeknights.tconstruct.tools.client.ShieldBannerModifierSpriteSource;
import slimeknights.tconstruct.tools.client.SlimeskullArmorRenderer;
import slimeknights.tconstruct.tools.client.ToolContainerScreen;
import slimeknights.tconstruct.tools.client.material.CombatFishingHookRenderer;
import slimeknights.tconstruct.tools.client.material.ThrownShurikenRenderer;
import slimeknights.tconstruct.tools.client.material.ThrownToolRenderer;
import slimeknights.tconstruct.tools.item.ModifierCrystalItem;
import slimeknights.tconstruct.tools.logic.DoubleJumpHandler;
import slimeknights.tconstruct.tools.logic.EquipmentChangeWatcher;
import slimeknights.tconstruct.tools.logic.InteractionHandler;
import slimeknights.tconstruct.tools.modules.ranged.ammo.SmashingModule;
import slimeknights.tconstruct.tools.network.TinkerControlPacket;

import java.util.function.Consumer;

import static slimeknights.tconstruct.TConstruct.getResource;

@SuppressWarnings("unused")
public class ToolClientEvents {
  //? if >=1.21.9 {
  /*/^* Category for Tinkers' keybindings ^/
  private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(TConstruct.getResource("tconstruct"));
  *///?}
  /** Keybinding for interacting using a helmet */
  private static final KeyMapping HELMET_INTERACT = new KeyMapping(TConstruct.makeTranslationKey("key", "helmet_interact"), InputConstants.KEY_Z, /*? if >=1.21.9 {*//*KEY_CATEGORY*//*?} else {*/"key.categories.tconstruct"/*?}*/);
  /** Keybinding for interacting using leggings */
  private static final KeyMapping LEGGINGS_INTERACT = new KeyMapping(TConstruct.makeTranslationKey("key", "leggings_interact"), InputConstants.KEY_I, /*? if >=1.21.9 {*//*KEY_CATEGORY*//*?} else {*/"key.categories.tconstruct"/*?}*/);
  /** Listener to clear modifier cache */
  private static final ResourceManagerReloadListener MODIFIER_RELOAD_LISTENER = manager -> ModifierManager.INSTANCE.getAllValues().forEach(modifier -> modifier.clearCache(PackType.CLIENT_RESOURCES));

  /** Registers everything tools need on the client */
  public static void init() {
    registerResourceListeners();
    registerModels();
    registerRenderers();
    registerItems();

    KeyBindingHelper.registerKeyBinding(HELMET_INTERACT);
    KeyBindingHelper.registerKeyBinding(LEGGINGS_INTERACT);
    ClientTickEvents.START_CLIENT_TICK.register(ToolClientEvents::handleKeyBindings);
    ClientTickEvents.END_CLIENT_TICK.register(ToolClientEvents::updateEquipment);
    ToolRenderEvents.init();
  }

  /** Runs the equipment change hooks for the players the client knows, as the game only reports the changes on the server */
  private static void updateEquipment(Minecraft mc) {
    if (mc.level != null && !mc.isPaused()) {
      for (Player player : mc.level.players()) {
        EquipmentChangeWatcher.updateClient(player);
      }
    }
  }

  /** Registers listeners of client resources */
  private static void registerResourceListeners() {
    ModifierModelManager.init();
    ModifierModelMapManager.init();
    MaterialTooltipCache.init();
    DynamicTextureLoader.init();
    ArmorModelManager.init();
    ReloadListeners.resources(TConstruct.getResource("modifier_cache"), MODIFIER_RELOAD_LISTENER);
    ReloadListeners.resources(TConstruct.getResource("slimeskull_cache"), SlimeskullArmorRenderer.RELOAD_LISTENER);
    ReloadListeners.resources(TConstruct.getResource("harvest_tier_cache"), HarvestTiers.RELOAD_LISTENER);
    ReloadListeners.resources(TConstruct.getResource("armor_trim_cache"), TrimArmorTextureSupplier.CACHE_INVALIDATOR);
    /*? if <1.19.3 {*//*slimeknights.tconstruct.compat.OldSprites.register()*//*?} else {*/ShieldBannerModifierSpriteSource.register()/*?}*/;
  }

  /** Registers the model loaders */
  private static void registerModels() {
    GeometryLoaders.register(getResource("material"), MaterialModel.LOADER);
    GeometryLoaders.register(getResource("tool"), ToolModel.LOADER);
    GeometryLoaders.register(getResource("material_block"), MaterialBlockModel.LOADER);
    ModifierModelManager.REGISTRATION.register(ToolClientEvents::registerModifierModels);
  }

  /** Registers the models of the legacy modifier model system */
  private static void registerModifierModels(ModifierModelRegistrationEvent event) {
    event.registerModel(getResource("normal"), NormalModifierModel.UNBAKED_INSTANCE);
    event.registerModel(getResource("overslime"), OverslimeModifierModel.UNBAKED_INSTANCE);
    event.registerModel(getResource("fluid"), FluidModifierModel.UNBAKED_INSTANCE);
    event.registerModel(getResource("tank"), TankModifierModel.UNBAKED_INSTANCE);
    event.registerModel(getResource("material"), MaterialModifierModel.UNBAKED_INSTANCE);
    event.registerModel(getResource("dyed"), DyedModifierModel.UNBAKED_INSTANCE);
    // trim shows up as valid on every tool, skip to reduce memory overhead on tools using the new system - add it using the new system if you want it
    event.registerModel(getResource("trim"), TrimModifierModel.UNBAKED_INSTANCE);
    ModifierModelMapManager.legacyBlacklist(TrimModifierModel.UNBAKED_INSTANCE);
    event.registerModel(getResource("potion"), PotionModifierModel.UNBAKED_INSTANCE);
    event.registerModel(getResource("smashing_fluid"), new FluidModifierModel.Unbaked(SmashingModule.TANK_HELPER));
  }

  /** Registers the renderers of entities, armor, particles and menus */
  private static void registerRenderers() {
    EntityRendererRegistry.register(TinkerTools.crystalshotEntity.get(), CrystalshotRenderer::new);
    EntityRendererRegistry.register(TinkerTools.fishingHook.get(), CombatFishingHookRenderer::new);
    // TODO: config option for vanilla style renderer?
    EntityRendererRegistry.register(TinkerTools.materialArrow.get(), ThrownToolRenderer::new);
    EntityRendererRegistry.register(TinkerTools.thrownShuriken.get(), ThrownShurikenRenderer::new);
    EntityRendererRegistry.register(TinkerTools.thrownTool.get(), ThrownToolRenderer::new);
    EntityRendererRegistry.register(TinkerModifiers.fluidSpitEntity.get(), FluidEffectProjectileRenderer::new);
    EntityRendererRegistry.register(TinkerModifiers.fireball.get(), context -> new ThrownItemRenderer<>(context, 0.75f, true));

    // armor, including the one from addons using our item classes
    RegistryEntryAddedCallback.allEntries(BuiltInRegistries.ITEM, holder -> {
      if (holder.value() instanceof MultilayerArmorItem armor) {
        MultilayerArmorRenderer.register(new MultilayerArmorRenderer(armor.getModelName()), armor);
      } else if (holder.value() instanceof SlimeskullItem armor) {
        MultilayerArmorRenderer.register(new SlimeskullArmorRenderer(armor.getModelName()), armor);
      }
    });

    ParticleFactoryRegistry particles = ParticleFactoryRegistry.getInstance();
    particles.register(TinkerTools.hammerAttackParticle.get(), AttackParticle.Factory::new);
    particles.register(TinkerTools.axeAttackParticle.get(), AttackParticle.Factory::new);
    particles.register(TinkerTools.bonkAttackParticle.get(), AttackParticle.Factory::new);

    MenuScreens.register(TinkerTools.toolContainer.get(), ToolContainerScreen::new);
  }

  /** Registers the colors and properties of item models */
  private static void registerItems() {
    // fake ingot showing in the book is a little nicer than the repair kits
    AbstractMaterialContent.registerFallbackPart(TinkerToolParts.fakeIngot);
    AbstractMaterialContent.registerFallbackPart(TinkerToolParts.fakeStorageBlockItem);

    // tools
    registerTools(
      // stone
      TinkerTools.pickaxe, TinkerTools.sledgeHammer, TinkerTools.veinHammer,
      // dirt
      TinkerTools.mattock, TinkerTools.pickadze, TinkerTools.excavator,
      // wood
      TinkerTools.handAxe, TinkerTools.broadAxe,
      // leaves
      TinkerTools.kama, TinkerTools.scythe,
      // sword
      TinkerTools.dagger, TinkerTools.sword, TinkerTools.cleaver,
      // bow
      TinkerTools.longbow, TinkerTools.fishingRod, TinkerTools.javelin,
      // ancient
      TinkerTools.meltingPan, TinkerTools.battlesign, TinkerTools.swasher,
      // armor
      TinkerTools.travelersShield, TinkerTools.plateShield, TinkerTools.slimeWings);
    if (FabricLoader.getInstance().isModLoaded("twilightforest")) {
      registerTools(TinkerTools.minotaurAxe);
    }
    // crossbows
    for (ItemLike crossbow : new ItemLike[] { TinkerTools.crossbow, TinkerTools.warPick }) {
      TinkerItemProperties.registerCrossbowProperties(crossbow);
      ColorProviderRegistry.ITEM.register(ToolModel.COLOR_HANDLER, crossbow);
    }
    // ammo has no properties
    ColorProviderRegistry.ITEM.register(ToolModel.COLOR_HANDLER, TinkerTools.arrow, TinkerTools.shuriken, TinkerTools.throwingAxe);
    // staffs have no materials
    TinkerItemProperties.registerToolProperties(TinkerTools.flintAndBrick);
    TinkerItemProperties.registerToolProperties(TinkerTools.skyStaff);
    TinkerItemProperties.registerToolProperties(TinkerTools.earthStaff);
    TinkerItemProperties.registerToolProperties(TinkerTools.ichorStaff);
    TinkerItemProperties.registerToolProperties(TinkerTools.enderStaff);
    // armor
    Consumer<Item> armor = item -> {
      TinkerItemProperties.registerBrokenProperty(item);
      ColorProviderRegistry.ITEM.register(ToolModel.COLOR_HANDLER, item);
    };
    TinkerTools.travelersGear.forEach(armor);
    TinkerTools.plateArmor.forEach(armor);
    TinkerTools.slimesuit.forEach(armor);

    // modifier crystal
    ColorProviderRegistry.ITEM.register((stack, index) -> {
      ModifierId modifier = ModifierCrystalItem.getModifier(stack);
      if (modifier != null) {
        // item colors honor the alpha byte while the color manager returns 0xRRGGBB
        return 0xFF000000 | ResourceColorManager.getColor(Util.makeTranslationKey("modifier", modifier));
      }
      return -1;
    }, TinkerModifiers.modifierCrystal);
  }

  /** Registers the colors and model properties of standard tools */
  private static void registerTools(ItemLike... tools) {
    for (ItemLike tool : tools) {
      TinkerItemProperties.registerToolProperties(tool);
    }
    ColorProviderRegistry.ITEM.register(ToolModel.COLOR_HANDLER, tools);
  }


  /* Keys */

  // values to check if a key was being pressed last tick, safe as a static value as we only care about a single player client side
  /** If true, we were jumping last tick */
  private static boolean wasJumping = false;
  /** If true, we were interacting with helmet last tick */
  private static boolean wasHelmetInteracting = false;
  /** If true, we were interacting with leggings last tick */
  private static boolean wasLeggingsInteracting = false;

  /** Called on client tick to handle keybinding presses */
  private static void handleKeyBindings(Minecraft minecraft) {
    Player player = minecraft.player;
    if (player != null && !minecraft.isPaused() && !player.isSpectator()) {

      // jumping in mid air for double jump
      // ensure we pressed the key since the last tick, holding should not use all your jumps at once
      boolean isJumping = minecraft.options.keyJump.isDown();
      if (!wasJumping && isJumping) {
        if (TinkerEffects.antigravity.get().antigravityJump(player)) {
          TinkerNetwork.getInstance().sendToServer(TinkerControlPacket.ANTIGRAVITY_JUMP);
        }
        else if (DoubleJumpHandler.extraJump(player)) {
          TinkerNetwork.getInstance().sendToServer(TinkerControlPacket.DOUBLE_JUMP);
        }
      }
      wasJumping = isJumping;

      // helmet interaction
      boolean isHelmetInteracting = HELMET_INTERACT.isDown();
      if (!wasHelmetInteracting && isHelmetInteracting) {
        TooltipKey key = SafeClientAccess.getTooltipKey();
        if (InteractionHandler.startArmorInteract(player, EquipmentSlot.HEAD, key)) {
          TinkerNetwork.getInstance().sendToServer(TinkerControlPacket.getStartHelmetInteract(key));
        }
      }
      if (wasHelmetInteracting && !isHelmetInteracting) {
        if (InteractionHandler.stopArmorInteract(player, EquipmentSlot.HEAD)) {
          TinkerNetwork.getInstance().sendToServer(TinkerControlPacket.STOP_HELMET_INTERACT);
        }
      }

      // leggings interaction
      boolean isLeggingsInteract = LEGGINGS_INTERACT.isDown();
      if (!wasLeggingsInteracting && isLeggingsInteract) {
        TooltipKey key = SafeClientAccess.getTooltipKey();
        if (InteractionHandler.startArmorInteract(player, EquipmentSlot.LEGS, key)) {
          TinkerNetwork.getInstance().sendToServer(TinkerControlPacket.getStartLeggingsInteract(key));
        }
      }
      if (wasLeggingsInteracting && !isLeggingsInteract) {
        if (InteractionHandler.stopArmorInteract(player, EquipmentSlot.LEGS)) {
          TinkerNetwork.getInstance().sendToServer(TinkerControlPacket.STOP_LEGGINGS_INTERACT);
        }
      }

      wasHelmetInteracting = isHelmetInteracting;
      wasLeggingsInteracting = isLeggingsInteract;
    }
  }

  /**
   * Cancels part of the slowdown from using an item, called before it is applied
   * @param player  Local player
   * @param input   Movement of the player
   */
  @SuppressWarnings("removal")
  public static void handleInput(Player player, /*? if >=1.21.2 {*//*ClientInput*//*?} else {*/Input/*?}*/ input) {
    if (player.isUsingItem() && !player.isPassenger()) {
      ItemStack using = player.getUseItem();
      // start with the attribute
      double speed = player.getAttributeValue(TinkerAttributes.USE_ITEM_SPEED.holder());
      // start by calculating tool stat, not an attribute to ensure both hands get their say
      if (using.is(TinkerTags.Items.HELD)) {
        ToolStack tool = ToolStack.from(using);
        speed += tool.getStats().get(ToolStats.USE_ITEM_SPEED) - ToolStats.USE_ITEM_SPEED.getDefaultValue();
      }
      // next, add in deprecated key bonus
      speed = Mth.clamp(speed + ArmorStatModule.getStat(player, TinkerDataKeys.USE_ITEM_SPEED), 0, 1);
      // update speed, note if the armor stat is 0 and the held tool is not tinkers this is a no-op effectively
      // multiply by 5 to cancel out the vanilla 20%
      //? if >=1.21.5 {
      /*input.moveVector = input.moveVector.scale((float) (speed * 5));
      *///?} else {
      input.leftImpulse *= (float) (speed * 5);
      input.forwardImpulse *= (float) (speed * 5);
      //?}
    }
  }
}
