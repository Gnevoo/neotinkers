package slimeknights.tconstruct.gametest;

import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
//? if >=1.20.5
import net.fabricmc.fabric.impl.networking.RegistrationPayload;
//? if >=1.21.2 {
/*import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.fabricmc.fabric.impl.recipe.ingredient.CustomIngredientSync;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
//? if >=1.20.2 {
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
//?} else {
/*import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
*///?}
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.materials.definition.UpdateMaterialsPacket;
import slimeknights.tconstruct.library.materials.stats.UpdateMaterialStatsPacket;
import slimeknights.tconstruct.library.materials.traits.UpdateMaterialTraitsPacket;
import slimeknights.tconstruct.library.modifiers.UpdateModifiersPacket;
import slimeknights.tconstruct.library.modifiers.fluid.UpdateFluidEffectsPacket;
import slimeknights.tconstruct.library.tools.definition.UpdateToolDefinitionDataPacket;
import slimeknights.tconstruct.library.tools.layout.UpdateTinkerSlotLayoutsPacket;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/** Single player shares its objects with the server, so only these tests notice when something cannot be sent to a player on another PC */
public class NetworkGameTests implements FabricGameTest {
  /** Packets over this size are rejected by the client */
  private static final int MAX_SIZE = 1048576;

  //? if <1.20.5 {
  /*/^* The way Minecraft sends each recipe ^/
  private static final StreamCodec<RegistryFriendlyByteBuf,RecipeHolder<?>> RECIPE_CODEC = StreamCodec.of((buffer, recipe) -> net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket.toNetwork(/^? if <1.17 {^//^recipe.value(), buffer^//^?} elif <1.20.2 {^//^buffer, recipe.value()^//^?} else {^/buffer, recipe/^?}^/), buffer -> {
    // the packet only reads a list, so give it a list of one recipe
    net.minecraft.network.FriendlyByteBuf list = new net.minecraft.network.FriendlyByteBuf(Unpooled.wrappedBuffer(Unpooled.wrappedBuffer(new byte[] {1}), buffer.slice()));
    RecipeHolder<?> recipe = /^? if <1.20.2 {^//^RecipeHolder.of(^//^?}^//^? if <1.17 {^//^readRecipe(list)^//^?} else {^/new net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket(list).getRecipes().get(0)/^?}^//^? if <1.20.2 {^//^)^//^?}^/;
    buffer.skipBytes(list.readerIndex() - 1);
    return recipe;
  });

  /^? if <1.17 {^//^private static net.minecraft.world.item.crafting.Recipe<?> readRecipe(net.minecraft.network.FriendlyByteBuf buffer) {
    buffer.readVarInt();
    return net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket.fromNetwork(buffer);
  }
  ^//^?}^/

  private static net.minecraft.network.FriendlyByteBuf channelList(List<ResourceLocation> channels) {
    return new net.minecraft.network.FriendlyByteBuf(Unpooled.wrappedBuffer(String.join("\0", channels.stream().map(ResourceLocation::toString).toList()).getBytes(StandardCharsets.US_ASCII)));
  }

  /^* Encodes and decodes a packet that the player received ^/
  private static <T extends slimeknights.mantle.network.packet.ISimplePacket> void roundTrip(GameTestHelper helper, List<String> errors, CustomPacketPayload payload, java.util.function.Function<net.minecraft.network.FriendlyByteBuf,T> decoder) {
    RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
    try {
      payload.write(buffer);
      T packet = decoder.apply(buffer);
      if (buffer.isReadable()) {
        errors.add(payload.id() + " leaves " + buffer.readableBytes() + " bytes");
      }
      roundTrip(helper, errors, payload.id().toString(), slimeknights.mantle.network.packet.ISimplePacket.codec(decoder), packet);
    } catch (RuntimeException e) {
      TConstruct.LOG.error("Failed to read {}", payload.id(), e);
      errors.add(payload.id() + ": " + e);
    } finally {
      buffer.release();
    }
  }
  *///?}

  /** Encodes and decodes the object, adding an error if something is lost */
  private static <T> void roundTrip(GameTestHelper helper, List<String> errors, String name, StreamCodec<? super RegistryFriendlyByteBuf,T> codec, T object) {
    RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
    try {
      codec.encode(buffer, object);
      byte[] first = ByteBufUtil.getBytes(buffer);
      T decoded = codec.decode(buffer);
      if (buffer.isReadable()) {
        errors.add(name + " leaves " + buffer.readableBytes() + " bytes");
        return;
      }
      buffer.clear();
      codec.encode(buffer, decoded);
      // sets and maps may be sent in another order, but nothing may be added or lost
      byte[] second = ByteBufUtil.getBytes(buffer);
      if (!Arrays.equals(sorted(first), sorted(second))) {
        int index = Arrays.mismatch(first, second);
        errors.add(name + " has " + first.length + " bytes and then " + second.length + ", changes from " + around(first, index) + " to " + around(second, index));
      }
      if (first.length >= MAX_SIZE) {
        errors.add(name + " has " + first.length + " bytes");
      }
    } catch (RuntimeException e) {
      TConstruct.LOG.error("Failed to send {}", name, e);
      errors.add(name + ": " + e);
    } finally {
      buffer.release();
    }
  }

  /** Shows the bytes around the first change as text, as most of the data is resource locations */
  private static String around(byte[] bytes, int index) {
    int start = Math.max(0, index - 150);
    String text = new String(bytes, start, Math.min(bytes.length, index + 100) - start, StandardCharsets.ISO_8859_1);
    return '"' + text.replaceAll("[^ -~]", ".") + '"';
  }

  private static byte[] sorted(byte[] bytes) {
    byte[] sorted = bytes.clone();
    Arrays.sort(sorted);
    return sorted;
  }

  private static void assertEmpty(GameTestHelper helper, List<String> errors) {
    errors.forEach(error -> TConstruct.LOG.error("Network test: {}", error));
    helper.assertTrue(errors.isEmpty(), "" + errors.size() + " errors, first: " + (errors.isEmpty() ? "" : errors.get(0)));
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void recipesAreSent(GameTestHelper helper) {
    List<String> errors = new ArrayList<>();
    int count = 0;
    for (RecipeHolder<?> recipe : TestRecipes.all(helper)) {
      if (recipe.id()/*? if >=1.21.11 {*//*.identifier()*//*?} elif >=1.21.2 {*//*.location()*//*?}*/.getNamespace().equals(TConstruct.MOD_ID)) {
        roundTrip(helper, errors, recipe.id().toString(), /*? if >=1.20.5 {*/RecipeHolder.STREAM_CODEC/*?} else {*//*RECIPE_CODEC*//*?}*/, recipe);
        count++;
      }
    }
    helper.assertTrue(count > 1000, "Only " + count + " recipes");
    assertEmpty(helper, errors);
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void dataPackContentsAreSent(GameTestHelper helper) {
    List<ResourceLocation> expected = Stream.of(UpdateMaterialsPacket.TYPE, UpdateMaterialStatsPacket.TYPE, UpdateMaterialTraitsPacket.TYPE, UpdateModifiersPacket.TYPE,
      UpdateFluidEffectsPacket.TYPE, UpdateToolDefinitionDataPacket.TYPE, UpdateTinkerSlotLayoutsPacket.TYPE).map(/*? if >=1.20.5 {*/CustomPacketPayload.Type::id/*?} else {*//*slimeknights.mantle.network.packet.ISimplePacket.Type::id*//*?}*/).toList();
    EmbeddedChannel channel = new EmbeddedChannel();
    ServerPlayer player = TestPlayers.create(helper, BlockPos.ZERO, ItemStack.EMPTY, channel);
    // tell the server which packets the client knows, as a client with the mod does
    //? if >=1.20.5 {
    player.connection.handleCustomPayload(new ServerboundCustomPayloadPacket(new RegistrationPayload(RegistrationPayload.REGISTER, expected)));
    //?} elif >=1.20.2 {
    /*player.connection.handleCustomPayload(new ServerboundCustomPayloadPacket(new net.fabricmc.fabric.impl.networking.payload.UntypedPayload(
      net.fabricmc.fabric.impl.networking.NetworkingImpl.REGISTER_CHANNEL, channelList(expected))));
    *///?} elif >=1.19.4 {
    /*player.connection.handleCustomPayload(new ServerboundCustomPayloadPacket(net.fabricmc.fabric.impl.networking.NetworkingImpl.REGISTER_CHANNEL, channelList(expected)));
    *///?} else {
    /*// Fabric API ignores the packet on the thread of the server
    java.util.concurrent.CompletableFuture.runAsync(() -> player.connection.handleCustomPayload(new ServerboundCustomPayloadPacket(net.fabricmc.fabric.impl.networking.NetworkingImpl.REGISTER_CHANNEL, channelList(expected)))).join();
    // and leaves the registration in the queue of the server
    long limit = System.nanoTime() + 5_000_000_000L;
    helper.getLevel().getServer().managedBlock(() -> System.nanoTime() > limit || net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player, expected.get(0)));
    *///?}
    channel.runPendingTasks();
    channel.releaseOutbound();
    ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.invoker().onSyncDataPackContents(player, true);
    channel.runPendingTasks();

    List<String> errors = new ArrayList<>();
    List<ResourceLocation> missing = new ArrayList<>(expected);
    for (Object message = channel.readOutbound(); message != null; message = channel.readOutbound()) {
      //? if >=1.20.5 {
      if (message instanceof ClientboundCustomPayloadPacket packet && missing.remove(packet.payload().type().id())) {
        roundTrip(helper, errors, packet.payload().type().id().toString(), ClientboundCustomPayloadPacket.GAMEPLAY_STREAM_CODEC, packet);
      }
      //?} elif >=1.20.2 {
      /*if (message instanceof ClientboundCustomPayloadPacket packet && missing.remove(packet.payload().id())) {
        roundTrip(helper, errors, packet.payload(), slimeknights.tconstruct.common.network.TinkerNetwork.getInstance().getClientboundDecoders().get(packet.payload().id()));
      }
      *///?} else {
      /*if (message instanceof ClientboundCustomPayloadPacket packet && missing.remove(packet.getIdentifier())) {
        roundTrip(helper, errors, new CustomPacketPayload() {
          @Override
          public void write(net.minecraft.network.FriendlyByteBuf buffer) {
            buffer.writeBytes(packet.getData());
          }

          @Override
          public ResourceLocation id() {
            return packet.getIdentifier();
          }
        }, slimeknights.tconstruct.common.network.TinkerNetwork.getInstance().getClientboundDecoders().get(packet.getIdentifier()));
      }
      *///?}
    }
    TestPlayers.remove(player);
    helper.assertTrue(missing.isEmpty(), "Not sent: " + missing);
    assertEmpty(helper, errors);
    helper.succeed();
  }

  /** Mods adding a block without an item to an item tag leave air in the tag */
  //? if >=1.21.2 {
  /*/^* Clients of some versions never tell the server which custom ingredients they know, and Fabric API would send stone ^/
  @GameTest(template = EMPTY_STRUCTURE)
  public void customIngredientsAreAlwaysSent(GameTestHelper helper) {
    Ingredient ingredient = DefaultCustomIngredients.any(Ingredient.of(Items.DIRT), Ingredient.of(Items.SAND));
    RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
    /^? if <26.1 {^/CustomIngredientSync.CURRENT_SUPPORTED_INGREDIENTS.set(Set.of());/^?}^/
    try {
      Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient);
    } finally {
      /^? if <26.1 {^/CustomIngredientSync.CURRENT_SUPPORTED_INGREDIENTS.remove();/^?}^/
    }
    Ingredient decoded = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
    helper.assertTrue(decoded.test(new ItemStack(Items.DIRT)) && decoded.test(new ItemStack(Items.SAND)), "The ingredient was read as " + decoded.items());
    helper.succeed();
  }
  *///?}

  @GameTest(template = EMPTY_STRUCTURE)
  public void ingredientsSkipAirInTags(GameTestHelper helper) {
    Ingredient ingredient = Ingredient.of(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("tconstruct-gametest", "with_air")));
    ItemStack[] items = ingredient.getItems();
    helper.assertTrue(items.length == 1 && ingredient.test(new ItemStack(Items.STONE)), "The ingredient has " + Arrays.toString(items));
    List<String> errors = new ArrayList<>();
    roundTrip(helper, errors, "ingredient", Ingredient.CONTENTS_STREAM_CODEC, ingredient);
    helper.assertTrue(errors.isEmpty(), "" + String.join("\n", errors));
    helper.succeed();
  }
}
