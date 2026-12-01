/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.Command
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.BoolArgumentType
 *  com.mojang.brigadier.arguments.DoubleArgumentType
 *  com.mojang.brigadier.arguments.FloatArgumentType
 *  com.mojang.brigadier.arguments.IntegerArgumentType
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.builder.RequiredArgumentBuilder
 *  com.mojang.brigadier.suggestion.SuggestionProvider
 *  com.mojang.brigadier.tree.ArgumentCommandNode
 *  com.mojang.brigadier.tree.CommandNode
 *  com.mojang.brigadier.tree.LiteralCommandNode
 */
package com.nisovin.magicspells.shaded.acf;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.nisovin.magicspells.shaded.acf.ACFPatterns;
import com.nisovin.magicspells.shaded.acf.BaseCommand;
import com.nisovin.magicspells.shaded.acf.CommandManager;
import com.nisovin.magicspells.shaded.acf.CommandParameter;
import com.nisovin.magicspells.shaded.acf.ForwardingCommand;
import com.nisovin.magicspells.shaded.acf.RegisteredCommand;
import com.nisovin.magicspells.shaded.acf.RootCommand;
import com.nisovin.magicspells.shaded.acf.UnstableAPI;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

@Deprecated
@UnstableAPI
public class ACFBrigadierManager<S> {
    protected final CommandManager<?, ?, ?, ?, ?, ?> manager;
    private final Map<Class<?>, ArgumentType<?>> arguments = new HashMap();

    ACFBrigadierManager(CommandManager<?, ?, ?, ?, ?, ?> manager) {
        manager.verifyUnstableAPI("brigadier");
        this.manager = manager;
        this.registerArgument((Class)String.class, (ArgumentType<?>)StringArgumentType.word());
        this.registerArgument(Float.TYPE, (ArgumentType<?>)FloatArgumentType.floatArg());
        this.registerArgument((Class)Float.class, (ArgumentType<?>)FloatArgumentType.floatArg());
        this.registerArgument(Double.TYPE, (ArgumentType<?>)DoubleArgumentType.doubleArg());
        this.registerArgument((Class)Double.class, (ArgumentType<?>)DoubleArgumentType.doubleArg());
        this.registerArgument(Boolean.TYPE, (ArgumentType<?>)BoolArgumentType.bool());
        this.registerArgument((Class)Boolean.class, (ArgumentType<?>)BoolArgumentType.bool());
        this.registerArgument(Integer.TYPE, (ArgumentType<?>)IntegerArgumentType.integer());
        this.registerArgument((Class)Integer.class, (ArgumentType<?>)IntegerArgumentType.integer());
        this.registerArgument(Long.TYPE, (ArgumentType<?>)IntegerArgumentType.integer());
        this.registerArgument((Class)Long.class, (ArgumentType<?>)IntegerArgumentType.integer());
    }

    <T> void registerArgument(Class<T> clazz, ArgumentType<?> type) {
        this.arguments.put(clazz, type);
    }

    ArgumentType<Object> getArgumentTypeByClazz(CommandParameter param) {
        if (param.consumesRest) {
            return StringArgumentType.greedyString();
        }
        return (ArgumentType)this.arguments.getOrDefault(param.getType(), (ArgumentType<?>)StringArgumentType.string());
    }

    LiteralCommandNode<S> register(RootCommand rootCommand, LiteralCommandNode<S> root, SuggestionProvider<S> suggestionProvider, Command<S> executor, BiPredicate<RootCommand, S> permCheckerRoot, BiPredicate<RegisteredCommand, S> permCheckerSub) {
        LiteralArgumentBuilder rootBuilder = (LiteralArgumentBuilder)LiteralArgumentBuilder.literal((String)root.getLiteral()).requires(sender -> permCheckerRoot.test(rootCommand, sender));
        root = rootBuilder.build();
        boolean isForwardingCommand = rootCommand.getDefCommand() instanceof ForwardingCommand;
        for (Map.Entry subCommand : rootCommand.getSubCommands().entries()) {
            LiteralCommandNode subCommandNode;
            if (BaseCommand.isSpecialSubcommand((String)subCommand.getKey()) && !isForwardingCommand || !((String)subCommand.getKey()).equals("help") && ((RegisteredCommand)subCommand.getValue()).prefSubCommand.equals("help")) continue;
            String commandName = (String)subCommand.getKey();
            LiteralCommandNode currentParent = root;
            Predicate<Object> subPermChecker = sender -> permCheckerSub.test((RegisteredCommand)subCommand.getValue(), sender);
            if (!isForwardingCommand) {
                if (commandName.contains(" ")) {
                    String[] split = ACFPatterns.SPACE.split(commandName);
                    for (int i = 0; i < split.length - 1; ++i) {
                        if (currentParent.getChild(split[i]) == null) {
                            LiteralCommandNode sub = ((LiteralArgumentBuilder)LiteralArgumentBuilder.literal((String)split[i]).requires(subPermChecker)).build();
                            currentParent.addChild((CommandNode)sub);
                            currentParent = sub;
                            continue;
                        }
                        currentParent = currentParent.getChild(split[i]);
                    }
                    commandName = split[split.length - 1];
                }
                if ((subCommandNode = currentParent.getChild(commandName)) == null) {
                    LiteralArgumentBuilder argumentBuilder = (LiteralArgumentBuilder)LiteralArgumentBuilder.literal((String)commandName).requires(subPermChecker);
                    if (((RegisteredCommand)subCommand.getValue()).consumeInputResolvers == 0) {
                        argumentBuilder.executes(executor);
                    }
                    subCommandNode = argumentBuilder.build();
                }
            } else {
                subCommandNode = root;
            }
            LiteralCommandNode paramNode = subCommandNode;
            CommandParameter<CEC>[] parameters = ((RegisteredCommand)subCommand.getValue()).parameters;
            for (int i = 0; i < parameters.length; ++i) {
                CommandParameter param = parameters[i];
                CommandParameter nextParam = param.getNextParam();
                if (param.isCommandIssuer() || param.canExecuteWithoutInput() && nextParam != null && !nextParam.canExecuteWithoutInput()) continue;
                RequiredArgumentBuilder builder = (RequiredArgumentBuilder)RequiredArgumentBuilder.argument((String)param.getName(), this.getArgumentTypeByClazz(param)).suggests(suggestionProvider).requires(sender -> permCheckerSub.test((RegisteredCommand)subCommand.getValue(), sender));
                if (nextParam != null && nextParam.canExecuteWithoutInput()) {
                    builder.executes(executor);
                }
                ArgumentCommandNode subSubCommand = builder.build();
                paramNode.addChild((CommandNode)subSubCommand);
                paramNode = subSubCommand;
            }
            if (isForwardingCommand) continue;
            currentParent.addChild((CommandNode)subCommandNode);
        }
        return root;
    }
}

