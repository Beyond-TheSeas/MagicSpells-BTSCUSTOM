/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf.contexts;

import com.nisovin.magicspells.shaded.acf.CommandExecutionContext;
import com.nisovin.magicspells.shaded.acf.CommandIssuer;
import com.nisovin.magicspells.shaded.acf.InvalidCommandArgument;

@FunctionalInterface
public interface ContextResolver<T, C extends CommandExecutionContext<?, ? extends CommandIssuer>> {
    public T getContext(C var1) throws InvalidCommandArgument;
}

