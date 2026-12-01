/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.SetMultimap
 */
package com.nisovin.magicspells.shaded.acf;

import com.google.common.collect.SetMultimap;
import com.nisovin.magicspells.shaded.acf.ACFUtil;
import com.nisovin.magicspells.shaded.acf.BaseCommand;
import com.nisovin.magicspells.shaded.acf.CommandIssuer;
import com.nisovin.magicspells.shaded.acf.CommandManager;
import com.nisovin.magicspells.shaded.acf.CommandRouter;
import com.nisovin.magicspells.shaded.acf.RegisteredCommand;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public interface RootCommand {
    public void addChild(BaseCommand var1);

    public CommandManager getManager();

    public SetMultimap<String, RegisteredCommand> getSubCommands();

    public List<BaseCommand> getChildren();

    public String getCommandName();

    default public void addChildShared(List<BaseCommand> children, SetMultimap<String, RegisteredCommand> subCommands, BaseCommand command) {
        command.subCommands.entries().forEach(e -> subCommands.put((Object)((String)e.getKey()), (Object)((RegisteredCommand)e.getValue())));
        children.add(command);
    }

    default public String getUniquePermission() {
        HashSet<String> permissions = new HashSet<String>();
        for (BaseCommand child : this.getChildren()) {
            for (RegisteredCommand value : child.subCommands.values()) {
                Set<String> requiredPermissions = value.getRequiredPermissions();
                if (requiredPermissions.isEmpty()) {
                    return null;
                }
                permissions.addAll(requiredPermissions);
            }
        }
        return permissions.size() == 1 ? (String)permissions.iterator().next() : null;
    }

    default public boolean hasAnyPermission(CommandIssuer issuer) {
        List<BaseCommand> children = this.getChildren();
        if (children.isEmpty()) {
            return true;
        }
        for (BaseCommand child : children) {
            if (!child.hasPermission(issuer)) continue;
            for (RegisteredCommand value : child.getRegisteredCommands()) {
                if (!value.hasPermission(issuer)) continue;
                return true;
            }
        }
        return false;
    }

    default public BaseCommand execute(CommandIssuer sender, String commandLabel, String[] args2) {
        CommandRouter router = this.getManager().getRouter();
        CommandRouter.RouteSearch search = router.routeCommand(this, commandLabel, args2, false);
        BaseCommand defCommand = this.getDefCommand();
        if (search != null) {
            CommandRouter.CommandRouteResult result = router.matchCommand(search, false);
            if (result != null) {
                BaseCommand scope = result.cmd.scope;
                scope.execute(sender, result);
                return scope;
            }
            RegisteredCommand firstElement = ACFUtil.getFirstElement(search.commands);
            if (firstElement != null) {
                defCommand = firstElement.scope;
            }
        }
        defCommand.help(sender, args2);
        return defCommand;
    }

    default public List<String> getTabCompletions(CommandIssuer sender, String alias, String[] args2) {
        return this.getTabCompletions(sender, alias, args2, false);
    }

    default public List<String> getTabCompletions(CommandIssuer sender, String alias, String[] args2, boolean commandsOnly) {
        return this.getTabCompletions(sender, alias, args2, commandsOnly, false);
    }

    default public List<String> getTabCompletions(CommandIssuer sender, String alias, String[] args2, boolean commandsOnly, boolean isAsync) {
        HashSet completions = new HashSet();
        this.getChildren().forEach(child -> {
            if (!commandsOnly) {
                completions.addAll(child.tabComplete(sender, this, args2, isAsync));
            }
            completions.addAll(child.getCommandsForCompletion(sender, args2));
        });
        return new ArrayList<String>(completions);
    }

    default public RegisteredCommand getDefaultRegisteredCommand() {
        BaseCommand defCommand = this.getDefCommand();
        if (defCommand != null) {
            return defCommand.getDefaultRegisteredCommand();
        }
        return null;
    }

    default public BaseCommand getDefCommand() {
        return null;
    }

    default public String getDescription() {
        RegisteredCommand cmd = this.getDefaultRegisteredCommand();
        if (cmd != null) {
            return cmd.getHelpText();
        }
        BaseCommand defCommand = this.getDefCommand();
        if (defCommand != null && defCommand.description != null) {
            return defCommand.description;
        }
        return "";
    }

    default public String getUsage() {
        RegisteredCommand cmd = this.getDefaultRegisteredCommand();
        if (cmd != null) {
            return cmd.syntaxText != null ? cmd.syntaxText : "";
        }
        return "";
    }
}

