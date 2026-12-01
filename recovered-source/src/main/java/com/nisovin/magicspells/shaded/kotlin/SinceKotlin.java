/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.annotation.AnnotationRetention;
import com.nisovin.magicspells.shaded.kotlin.annotation.AnnotationTarget;
import com.nisovin.magicspells.shaded.kotlin.annotation.MustBeDocumented;
import com.nisovin.magicspells.shaded.kotlin.annotation.Retention;
import com.nisovin.magicspells.shaded.kotlin.annotation.Target;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.RetentionPolicy;

@Target(allowedTargets={AnnotationTarget.CLASS, AnnotationTarget.PROPERTY, AnnotationTarget.FIELD, AnnotationTarget.CONSTRUCTOR, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY_GETTER, AnnotationTarget.PROPERTY_SETTER, AnnotationTarget.TYPEALIAS})
@Retention(value=AnnotationRetention.BINARY)
@MustBeDocumented
@Documented
@java.lang.annotation.Retention(value=RetentionPolicy.CLASS)
@java.lang.annotation.Target(value={ElementType.TYPE, ElementType.FIELD, ElementType.METHOD, ElementType.CONSTRUCTOR})
@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u001b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0087\u0002\u0018\u00002\u00020\u0001B\b\u0012\u0006\u0010\u0002\u001a\u00020\u0003R\u000f\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0006\u001a\u0004\b\u0002\u0010\u0004\u00a8\u0006\u0005"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/SinceKotlin;", "", "version", "", "()Ljava/lang/String;", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
public @interface SinceKotlin {
    public String version();
}

