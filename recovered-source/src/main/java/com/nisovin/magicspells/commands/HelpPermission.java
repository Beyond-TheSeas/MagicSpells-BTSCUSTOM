/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.commands;

import com.nisovin.magicspells.Perm;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(value=RetentionPolicy.RUNTIME)
@Target(value={ElementType.METHOD})
public @interface HelpPermission {
    public Perm permission();
}

