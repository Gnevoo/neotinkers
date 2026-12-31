package slimeknights.tconstruct.shared.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
//? if >=1.19 <26.4 {
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
//?}
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import slimeknights.mantle.command.argument.TagSourceArgument;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.utils.TagUtil;
import slimeknights.tconstruct.shared.command.argument.MaterialArgument;
import slimeknights.tconstruct.shared.command.argument.MaterialStatsArgument;
import slimeknights.tconstruct.shared.command.argument.MaterialVariantArgument;
import slimeknights.tconstruct.shared.command.argument.ModifierArgument;
import slimeknights.tconstruct.shared.command.argument.ModifierHookArgument;
import slimeknights.tconstruct.shared.command.argument.ModifierTagSource;
import slimeknights.tconstruct.shared.command.argument.SlotTypeArgument;
import slimeknights.tconstruct.shared.command.argument.ToolStatArgument;
import slimeknights.tconstruct.shared.command.subcommand.DurabilityCommand;
import slimeknights.tconstruct.shared.command.subcommand.GenerateHiddenFluidsCommand;
import slimeknights.tconstruct.shared.command.subcommand.GenerateMeltingRecipesCommand;
import slimeknights.tconstruct.shared.command.subcommand.GeneratePartTexturesCommand;
import slimeknights.tconstruct.shared.command.subcommand.MaterialsCommand;
import slimeknights.tconstruct.shared.command.subcommand.ModifierPriorityCommand;
import slimeknights.tconstruct.shared.command.subcommand.ModifierUsageCommand;
import slimeknights.tconstruct.shared.command.subcommand.ModifiersCommand;
import slimeknights.tconstruct.shared.command.subcommand.SlotsCommand;
import slimeknights.tconstruct.shared.command.subcommand.StatsCommand;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class TConstructCommand {
  public static final DynamicCommandExceptionType COMPONENT_ERROR = new DynamicCommandExceptionType(error -> (Component)error);
  /** Registers all TConstruct command related content. Call before the registries freeze */
  public static void init() {
    registerArgument("slot_type", SlotTypeArgument.class, SlotTypeArgument::slotType);
    registerArgument("tool_stat", ToolStatArgument.class, ToolStatArgument::stat);
    registerArgument("modifier", ModifierArgument.class, ModifierArgument::modifier);
    registerArgument("material", MaterialArgument.class, MaterialArgument::material);
    registerArgument("material_variant", MaterialVariantArgument.class, MaterialVariantArgument::material);
    registerArgument("material_stat", MaterialStatsArgument.class, MaterialStatsArgument::stats);
    registerArgument("modifier_hook", ModifierHookArgument.class, ModifierHookArgument::modifierHook);

    TagSourceArgument.registerCustom(ModifierTagSource.INSTANCE);
    TagSourceArgument.registerCustom(MaterialRegistry.getTagSource());

    // track the current server, used by registry lookups without a level
    TagUtil.init();
    // add command listener
    CommandRegistrationCallback.EVENT.register(/*? if <1.19 {*//*(dispatcher, dedicated) -> registerCommand(dispatcher, CommandBuildContext.INSTANCE)*//*?} else {*/(dispatcher, context, environment) -> registerCommand(dispatcher, context)/*?}*/);
  }

  /**
   * Registers an argument type that takes no context
   * @param name           Argument name
   * @param argumentClass  Class of the argument type
   * @param argument       Argument instance
   * @param <A>  Argument type
   */
  //? if >=26.4 {
  /*private static <A extends slimeknights.tconstruct.shared.command.argument.TinkerArgument<?>> void registerArgument(String name, Class<A> argumentClass, Supplier<A> argument) {
    slimeknights.tconstruct.shared.command.argument.TinkerArgument.register(TConstruct.getResource(name), argument.get());
  }
  *///?} else {
  private static <A extends ArgumentType<?>> void registerArgument(String name, Class<A> argumentClass, Supplier<A> argument) {
    //? if <1.19 {
    /*net.minecraft.commands.synchronization.ArgumentTypes.register(TConstruct.getResource(name).toString(), argumentClass, new net.minecraft.commands.synchronization.EmptyArgumentSerializer<>(argument));
    *///?} else {
    SingletonArgumentInfo<A> info = SingletonArgumentInfo.contextFree(argument);
    ArgumentTypeInfo<?,?> entry = info;
    Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, TConstruct.getResource(name), entry);
    ArgumentTypeInfos.BY_CLASS.put(argumentClass, entry);
    //?}
  }
  //?}

  /** Registers a sub command for the root Mantle command */
  private static void register(LiteralArgumentBuilder<CommandSourceStack> root, String name, Consumer<LiteralArgumentBuilder<CommandSourceStack>> consumer) {
    LiteralArgumentBuilder<CommandSourceStack> subCommand = Commands.literal(name);
    consumer.accept(subCommand);
    root.then(subCommand);
  }

  /** Registers the root command with all its sub commands */
  private static void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
    LiteralArgumentBuilder<CommandSourceStack> builder = Commands.literal(TConstruct.MOD_ID);

    // sub commands
    register(builder, "modifiers", ModifiersCommand::register);
    register(builder, "materials", MaterialsCommand::register);
    register(builder, "tool_stats", StatsCommand::register);
    register(builder, "slots", SlotsCommand::register);
    register(builder, "durability", DurabilityCommand::register);
    register(builder, "report", b -> {
      register(b, "modifier_usage", ModifierUsageCommand::register);
      register(b, "modifier_priority", ModifierPriorityCommand::register);
    });
    register(builder, "generate", b -> {
      register(b, "part_textures", GeneratePartTexturesCommand::register);
      register(b, "melting_recipes", bb -> GenerateMeltingRecipesCommand.register(bb, context));
      register(b, "hidden_fluids_tag", GenerateHiddenFluidsCommand::register);
    });

    // register final command
    dispatcher.register(builder);
  }
}
