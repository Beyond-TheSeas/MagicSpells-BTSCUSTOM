/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(value=RetentionPolicy.RUNTIME)
@Target(value={ElementType.METHOD, ElementType.ANNOTATION_TYPE})
public @interface HelpCommand {
    public String value() default "help|?|-help|-h|-?";
}

