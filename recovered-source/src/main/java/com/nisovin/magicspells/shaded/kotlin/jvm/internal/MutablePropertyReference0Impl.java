/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.jvm.internal;

import com.nisovin.magicspells.shaded.kotlin.SinceKotlin;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.ClassBasedDeclarationContainer;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.MutablePropertyReference0;
import com.nisovin.magicspells.shaded.kotlin.reflect.KClass;
import com.nisovin.magicspells.shaded.kotlin.reflect.KDeclarationContainer;

public class MutablePropertyReference0Impl
extends MutablePropertyReference0 {
    public MutablePropertyReference0Impl(KDeclarationContainer owner, String name, String signature) {
        super(NO_RECEIVER, ((ClassBasedDeclarationContainer)owner).getJClass(), name, signature, owner instanceof KClass ? 0 : 1);
    }

    @SinceKotlin(version="1.4")
    public MutablePropertyReference0Impl(Class owner, String name, String signature, int flags) {
        super(NO_RECEIVER, owner, name, signature, flags);
    }

    @SinceKotlin(version="1.4")
    public MutablePropertyReference0Impl(Object receiver, Class owner, String name, String signature, int flags) {
        super(receiver, owner, name, signature, flags);
    }

    @Override
    public Object get() {
        return this.getGetter().call(new Object[0]);
    }

    public void set(Object value) {
        this.getSetter().call(value);
    }
}

