/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf.contexts;

import com.nisovin.magicspells.shaded.acf.CommandExecutionContext;
import com.nisovin.magicspells.shaded.acf.CommandIssuer;
import com.nisovin.magicspells.shaded.acf.contexts.IssuerAwareContextResolver;

@Deprecated
public interface SenderAwareContextResolver<T, C extends CommandExecutionContext<?, ? extends CommandIssuer>>
extends IssuerAwareContextResolver<T, C> {
}

