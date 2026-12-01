/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.ACFPatterns;
import com.nisovin.magicspells.shaded.acf.ACFUtil;
import com.nisovin.magicspells.shaded.acf.CommandCompletionContext;
import com.nisovin.magicspells.shaded.acf.CommandCompletionTextLookupException;
import com.nisovin.magicspells.shaded.acf.CommandIssuer;
import com.nisovin.magicspells.shaded.acf.CommandManager;
import com.nisovin.magicspells.shaded.acf.CommandOperationContext;
import com.nisovin.magicspells.shaded.acf.CommandParameter;
import com.nisovin.magicspells.shaded.acf.InvalidCommandArgument;
import com.nisovin.magicspells.shaded.acf.RegisteredCommand;
import com.nisovin.magicspells.shaded.acf.apachecommonslang.ApacheCommonsLangUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.jetbrains.annotations.NotNull;

public class CommandCompletions<C extends CommandCompletionContext> {
    private static final String DEFAULT_ENUM_ID = "@__defaultenum__";
    private final CommandManager manager;
    private Map<String, CommandCompletionHandler> completionMap = new HashMap<String, CommandCompletionHandler>();
    private Map<Class, String> defaultCompletions = new HashMap<Class, String>();

    public CommandCompletions(CommandManager manager) {
        this.manager = manager;
        this.registerStaticCompletion("empty", Collections.emptyList());
        this.registerStaticCompletion("nothing", Collections.emptyList());
        this.registerStaticCompletion("timeunits", Arrays.asList("minutes", "hours", "days", "weeks", "months", "years"));
        this.registerAsyncCompletion("range", c -> {
            int end;
            int start;
            String config = c.getConfig();
            if (config == null) {
                return Collections.emptyList();
            }
            String[] ranges = ACFPatterns.DASH.split(config);
            if (ranges.length != 2) {
                start = 0;
                end = ACFUtil.parseInt(ranges[0], 0);
            } else {
                start = ACFUtil.parseInt(ranges[0], 0);
                end = ACFUtil.parseInt(ranges[1], 0);
            }
            return IntStream.rangeClosed(start, end).mapToObj(Integer::toString).collect(Collectors.toList());
        });
    }

    public CommandCompletionHandler registerCompletion(String id, CommandCompletionHandler<C> handler) {
        return this.completionMap.put(CommandCompletions.prepareCompletionId(id), handler);
    }

    public CommandCompletionHandler registerAsyncCompletion(String id, AsyncCommandCompletionHandler<C> handler) {
        return this.completionMap.put(CommandCompletions.prepareCompletionId(id), handler);
    }

    public CommandCompletionHandler registerStaticCompletion(String id, String list) {
        return this.registerStaticCompletion(id, ACFPatterns.PIPE.split(list));
    }

    public CommandCompletionHandler registerStaticCompletion(String id, String[] completions) {
        return this.registerStaticCompletion(id, Arrays.asList(completions));
    }

    public CommandCompletionHandler registerStaticCompletion(String id, Supplier<Collection<String>> supplier) {
        return this.registerStaticCompletion(id, supplier.get());
    }

    public CommandCompletionHandler registerStaticCompletion(String id, Collection<String> completions) {
        return this.registerAsyncCompletion(id, x -> completions);
    }

    public void setDefaultCompletion(String id, Class ... classes) {
        CommandCompletionHandler completion = this.completionMap.get(id = CommandCompletions.prepareCompletionId(id));
        if (completion == null) {
            throw new IllegalStateException("Completion not registered for " + id);
        }
        for (Class clazz : classes) {
            this.defaultCompletions.put(clazz, id);
        }
    }

    @NotNull
    private static String prepareCompletionId(String id) {
        return (id.startsWith("@") ? "" : "@") + id.toLowerCase(Locale.ENGLISH);
    }

    @NotNull
    List<String> of(RegisteredCommand cmd, CommandIssuer sender, String[] args2, boolean isAsync) {
        String completion;
        String[] completions = ACFPatterns.SPACE.split(cmd.complete);
        int argIndex = args2.length - 1;
        String input = args2[argIndex];
        String string = completion = argIndex < completions.length ? completions[argIndex] : null;
        if (completion == null || completion.isEmpty() || "*".equals(completion)) {
            completion = this.findDefaultCompletion(cmd, args2);
        }
        if (completion == null && completions.length > 0) {
            String last = completions[completions.length - 1];
            if (last.startsWith("repeat@")) {
                completion = last;
            } else if (argIndex >= completions.length && cmd.parameters[cmd.parameters.length - 1].consumesRest) {
                completion = last;
            }
        }
        if (completion == null) {
            return Collections.singletonList(input);
        }
        return this.getCompletionValues(cmd, sender, completion, args2, isAsync);
    }

    String findDefaultCompletion(RegisteredCommand cmd, String[] args2) {
        int i = 0;
        for (CommandParameter param : cmd.parameters) {
            if (!param.canConsumeInput() || ++i != args2.length) continue;
            for (Class<?> type = param.getType(); type != null; type = type.getSuperclass()) {
                String completion = this.defaultCompletions.get(type);
                if (completion == null) continue;
                return completion;
            }
            if (!param.getType().isEnum()) break;
            CommandOperationContext ctx = CommandManager.getCurrentCommandOperationContext();
            ctx.enumCompletionValues = ACFUtil.enumNames(param.getType());
            return DEFAULT_ENUM_ID;
        }
        return null;
    }

    List<String> getCompletionValues(RegisteredCommand command, CommandIssuer sender, String completion, String[] args2, boolean isAsync) {
        if (DEFAULT_ENUM_ID.equals(completion)) {
            CommandOperationContext ctx = CommandManager.getCurrentCommandOperationContext();
            return ctx.enumCompletionValues;
        }
        boolean repeat = completion.startsWith("repeat@");
        if (repeat) {
            completion = completion.substring(6);
        }
        completion = this.manager.getCommandReplacements().replace(completion);
        ArrayList<String> allCompletions = new ArrayList<String>();
        String input = args2.length > 0 ? args2[args2.length - 1] : "";
        for (String value : ACFPatterns.PIPE.split(completion)) {
            String[] complete = ACFPatterns.COLONEQUALS.split(value, 2);
            CommandCompletionHandler handler = this.completionMap.get(complete[0].toLowerCase(Locale.ENGLISH));
            if (handler != null) {
                if (isAsync && !(handler instanceof AsyncCommandCompletionHandler)) {
                    ACFUtil.sneaky(new SyncCompletionRequired());
                    return null;
                }
                String config = complete.length == 1 ? null : complete[1];
                CommandCompletionContext context = this.manager.createCompletionContext(command, sender, input, config, args2);
                try {
                    Collection completions = handler.getCompletions(context);
                    if (!repeat && completions != null && command.parameters[command.parameters.length - 1].consumesRest && args2.length > ACFPatterns.SPACE.split(command.complete).length) {
                        String start = String.join((CharSequence)" ", args2);
                        completions = completions.stream().map(s -> {
                            if (s != null && s.split(" ").length >= args2.length && ApacheCommonsLangUtil.startsWithIgnoreCase(s, start)) {
                                String[] completionArgs = s.split(" ");
                                return String.join((CharSequence)" ", Arrays.copyOfRange(completionArgs, args2.length - 1, completionArgs.length));
                            }
                            return s;
                        }).collect(Collectors.toList());
                    }
                    if (completions != null) {
                        allCompletions.addAll(completions);
                        continue;
                    }
                }
                catch (CommandCompletionTextLookupException completions) {
                }
                catch (Exception e) {
                    command.handleException(sender, Arrays.asList(args2), e);
                }
                return Collections.singletonList(input);
            }
            allCompletions.add(value);
        }
        return allCompletions;
    }

    public static interface CommandCompletionHandler<C extends CommandCompletionContext> {
        public Collection<String> getCompletions(C var1) throws InvalidCommandArgument;
    }

    public static interface AsyncCommandCompletionHandler<C extends CommandCompletionContext>
    extends CommandCompletionHandler<C> {
    }

    public static class SyncCompletionRequired
    extends RuntimeException {
    }
}

