/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.SetMultimap
 */
package com.nisovin.magicspells.shaded.acf;

import com.google.common.collect.SetMultimap;
import com.nisovin.magicspells.shaded.acf.ACFUtil;
import com.nisovin.magicspells.shaded.acf.CommandManager;
import com.nisovin.magicspells.shaded.acf.CommandParameter;
import com.nisovin.magicspells.shaded.acf.RegisteredCommand;
import com.nisovin.magicspells.shaded.acf.RootCommand;
import com.nisovin.magicspells.shaded.acf.apachecommonslang.ApacheCommonsLangUtil;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

class CommandRouter {
    private final CommandManager manager;

    CommandRouter(CommandManager manager) {
        this.manager = manager;
    }

    CommandRouteResult matchCommand(RouteSearch search, boolean completion) {
        Set<RegisteredCommand> cmds = search.commands;
        String[] args2 = search.args;
        if (!cmds.isEmpty()) {
            if (cmds.size() == 1) {
                return new CommandRouteResult(ACFUtil.getFirstElement(cmds), search);
            }
            Optional<RegisteredCommand> optCmd = cmds.stream().filter(c -> this.isProbableMatch((RegisteredCommand)c, args2, completion)).min((c1, c2) -> {
                int a = c1.consumeInputResolvers;
                int b = c2.consumeInputResolvers;
                if (a == b) {
                    return 0;
                }
                return a < b ? 1 : -1;
            });
            if (optCmd.isPresent()) {
                return new CommandRouteResult(optCmd.get(), search);
            }
        }
        return null;
    }

    private boolean isProbableMatch(RegisteredCommand c, String[] args2, boolean completion) {
        int required = c.requiredResolvers;
        int optional = c.optionalResolvers;
        return args2.length <= required + optional && (completion || args2.length >= required);
    }

    RouteSearch routeCommand(RootCommand command, String commandLabel, String[] args2, boolean completion) {
        int argLength;
        SetMultimap<String, RegisteredCommand> subCommands = command.getSubCommands();
        for (int i = argLength = args2.length; i >= 0; --i) {
            String subcommand = ApacheCommonsLangUtil.join((Object[])args2, " ", 0, i).toLowerCase(Locale.ENGLISH);
            Set cmds = subCommands.get((Object)subcommand);
            if (cmds.isEmpty()) continue;
            return new RouteSearch(cmds, Arrays.copyOfRange(args2, i, argLength), commandLabel, subcommand, completion);
        }
        Set defaultCommands = subCommands.get((Object)"__default");
        Set unknownCommands = subCommands.get((Object)"__catchunknown");
        if (!defaultCommands.isEmpty()) {
            HashSet<RegisteredCommand> matchedDefault = new HashSet<RegisteredCommand>();
            for (RegisteredCommand c : defaultCommands) {
                CommandParameter lastParam;
                int required = c.requiredResolvers;
                int optional = c.optionalResolvers;
                CommandParameter commandParameter = lastParam = c.parameters.length > 0 ? c.parameters[c.parameters.length - 1] : null;
                if (argLength > required + optional && (lastParam == null || lastParam.getType() != String[].class && (argLength < required || !lastParam.consumesRest))) continue;
                matchedDefault.add(c);
            }
            if (!matchedDefault.isEmpty()) {
                return new RouteSearch(matchedDefault, args2, commandLabel, null, completion);
            }
        }
        if (!unknownCommands.isEmpty()) {
            return new RouteSearch(unknownCommands, args2, commandLabel, null, completion);
        }
        return null;
    }

    static class RouteSearch {
        final String[] args;
        final Set<RegisteredCommand> commands;
        final String commandLabel;
        final String subcommand;

        RouteSearch(Set<RegisteredCommand> commands, String[] args2, String commandLabel, String subcommand, boolean completion) {
            this.commands = commands;
            this.args = args2;
            this.commandLabel = commandLabel.toLowerCase(Locale.ENGLISH);
            this.subcommand = subcommand;
        }
    }

    static class CommandRouteResult {
        final RegisteredCommand cmd;
        final String[] args;
        final String commandLabel;
        final String subcommand;

        CommandRouteResult(RegisteredCommand cmd, RouteSearch search) {
            this(cmd, search.args, search.subcommand, search.commandLabel);
        }

        CommandRouteResult(RegisteredCommand cmd, String[] args2, String subcommand, String commandLabel) {
            this.cmd = cmd;
            this.args = args2;
            this.commandLabel = commandLabel;
            this.subcommand = subcommand;
        }
    }
}

