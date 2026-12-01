/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.BaseCommand;
import com.nisovin.magicspells.shaded.acf.CommandIssuer;
import com.nisovin.magicspells.shaded.acf.RegisteredCommand;
import java.util.List;

@FunctionalInterface
public interface ExceptionHandler {
    public boolean execute(BaseCommand var1, RegisteredCommand var2, CommandIssuer var3, List<String> var4, Throwable var5);
}

