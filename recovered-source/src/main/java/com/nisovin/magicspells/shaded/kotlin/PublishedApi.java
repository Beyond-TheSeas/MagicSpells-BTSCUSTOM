/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.SinceKotlin;
import com.nisovin.magicspells.shaded.kotlin.annotation.AnnotationRetention;
import com.nisovin.magicspells.shaded.kotlin.annotation.AnnotationTarget;
import com.nisovin.magicspells.shaded.kotlin.annotation.MustBeDocumented;
import com.nisovin.magicspells.shaded.kotlin.annotation.Retention;
import com.nisovin.magicspells.shaded.kotlin.annotation.Target;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.RetentionPolicy;

@Target(allowedTargets={AnnotationTarget.CLASS, AnnotationTarget.CONSTRUCTOR, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY})
@Retention(value=AnnotationRetention.BINARY)
@MustBeDocumented
@Documented
@java.lang.annotation.Retention(value=RetentionPolicy.CLASS)
@java.lang.annotation.Target(value={ElementType.TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR})
@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\n\n\u0002\u0018\u0002\n\u0002\u0010\u001b\n\u0000\b\u0087\u0002\u0018\u00002\u00020\u0001B\u0000\u00a8\u0006\u0002"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/PublishedApi;", "", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
@SinceKotlin(version="1.1")
public @interface PublishedApi {
}

