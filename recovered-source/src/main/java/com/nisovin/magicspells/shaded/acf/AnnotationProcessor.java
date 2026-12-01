/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.BaseCommand;
import com.nisovin.magicspells.shaded.acf.CommandExecutionContext;
import com.nisovin.magicspells.shaded.acf.CommandOperationContext;
import com.nisovin.magicspells.shaded.acf.RegisteredCommand;
import java.lang.annotation.Annotation;
import java.lang.reflect.Parameter;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

@Deprecated
public interface AnnotationProcessor<T extends Annotation> {
    @Nullable
    default public Set<Class<?>> getApplicableParameters() {
        return null;
    }

    default public void onBaseCommandRegister(BaseCommand command, T annotation) {
    }

    default public void onCommandRegistered(RegisteredCommand command, T annotation) {
    }

    default public void onParameterRegistered(RegisteredCommand command, int parameterIndex, Parameter p, T annotation) {
    }

    default public void onPreComand(CommandOperationContext context) {
    }

    default public void onPostComand(CommandOperationContext context) {
    }

    default public void onPreContextResolution(CommandExecutionContext context) {
    }

    default public void onPostContextResolution(CommandExecutionContext context, Object resolvedValue) {
    }
}

