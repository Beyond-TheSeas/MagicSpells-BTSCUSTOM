/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf.processors;

import com.nisovin.magicspells.shaded.acf.AnnotationProcessor;
import com.nisovin.magicspells.shaded.acf.CommandExecutionContext;
import com.nisovin.magicspells.shaded.acf.CommandOperationContext;
import com.nisovin.magicspells.shaded.acf.annotation.Conditions;

@Deprecated
public class ConditionsProcessor
implements AnnotationProcessor<Conditions> {
    @Override
    public void onPreComand(CommandOperationContext context) {
    }

    @Override
    public void onPostContextResolution(CommandExecutionContext context, Object resolvedValue) {
    }
}

