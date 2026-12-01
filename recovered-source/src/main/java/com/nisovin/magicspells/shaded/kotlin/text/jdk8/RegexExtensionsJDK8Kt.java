/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.text.jdk8;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.SinceKotlin;
import com.nisovin.magicspells.shaded.kotlin.jvm.JvmName;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.Intrinsics;
import com.nisovin.magicspells.shaded.kotlin.text.MatchGroup;
import com.nisovin.magicspells.shaded.kotlin.text.MatchGroupCollection;
import com.nisovin.magicspells.shaded.kotlin.text.MatchNamedGroupCollection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=2, d1={"\u0000\u0012\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\u001a\u0017\u0010\u0000\u001a\u0004\u0018\u00010\u0001*\u00020\u00022\u0006\u0010\u0003\u001a\u00020\u0004H\u0087\u0002\u00a8\u0006\u0005"}, d2={"get", "Lcom/nisovin/magicspells/shaded/kotlin/text/MatchGroup;", "Lcom/nisovin/magicspells/shaded/kotlin/text/MatchGroupCollection;", "name", "", "com.nisovin.magicspells.shaded.kotlin-stdlib-jdk8"}, pn="com.nisovin.magicspells.shaded.kotlin.text")
@JvmName(name="RegexExtensionsJDK8Kt")
public final class RegexExtensionsJDK8Kt {
    @SinceKotlin(version="1.2")
    @Nullable
    public static final MatchGroup get(@NotNull MatchGroupCollection $this$get, @NotNull String name) {
        Intrinsics.checkNotNullParameter($this$get, "$this$get");
        Intrinsics.checkNotNullParameter(name, "name");
        MatchGroupCollection matchGroupCollection = $this$get;
        if (!(matchGroupCollection instanceof MatchNamedGroupCollection)) {
            matchGroupCollection = null;
        }
        MatchNamedGroupCollection matchNamedGroupCollection = (MatchNamedGroupCollection)matchGroupCollection;
        if (matchNamedGroupCollection == null) {
            throw (Throwable)new UnsupportedOperationException("Retrieving groups by name is not supported on this platform.");
        }
        MatchNamedGroupCollection namedGroups = matchNamedGroupCollection;
        return namedGroups.get(name);
    }
}

