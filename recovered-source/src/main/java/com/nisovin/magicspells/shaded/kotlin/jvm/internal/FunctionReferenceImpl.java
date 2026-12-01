/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.jvm.internal;

import com.nisovin.magicspells.shaded.kotlin.SinceKotlin;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.ClassBasedDeclarationContainer;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.FunctionReference;
import com.nisovin.magicspells.shaded.kotlin.reflect.KClass;
import com.nisovin.magicspells.shaded.kotlin.reflect.KDeclarationContainer;

public class FunctionReferenceImpl
extends FunctionReference {
    public FunctionReferenceImpl(int arity, KDeclarationContainer owner, String name, String signature) {
        super(arity, NO_RECEIVER, ((ClassBasedDeclarationContainer)owner).getJClass(), name, signature, owner instanceof KClass ? 0 : 1);
    }

    @SinceKotlin(version="1.4")
    public FunctionReferenceImpl(int arity, Class owner, String name, String signature, int flags) {
        super(arity, NO_RECEIVER, owner, name, signature, flags);
    }

    @SinceKotlin(version="1.4")
    public FunctionReferenceImpl(int arity, Object receiver, Class owner, String name, String signature, int flags) {
        super(arity, receiver, owner, name, signature, flags);
    }
}

