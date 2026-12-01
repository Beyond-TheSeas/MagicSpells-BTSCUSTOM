/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.internal.jdk8;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.internal.jdk7.JDK7PlatformImplementations;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.Intrinsics;
import com.nisovin.magicspells.shaded.kotlin.random.Random;
import com.nisovin.magicspells.shaded.kotlin.random.jdk8.PlatformThreadLocalRandom;
import com.nisovin.magicspells.shaded.kotlin.ranges.IntRange;
import com.nisovin.magicspells.shaded.kotlin.text.MatchGroup;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0010\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0016J\u001a\u0010\u0005\u001a\u0004\u0018\u00010\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0016\u00a8\u0006\u000b"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/internal/jdk8/JDK8PlatformImplementations;", "Lcom/nisovin/magicspells/shaded/kotlin/internal/jdk7/JDK7PlatformImplementations;", "()V", "defaultPlatformRandom", "Lcom/nisovin/magicspells/shaded/kotlin/random/Random;", "getMatchResultNamedGroup", "Lcom/nisovin/magicspells/shaded/kotlin/text/MatchGroup;", "matchResult", "Ljava/util/regex/MatchResult;", "name", "", "com.nisovin.magicspells.shaded.kotlin-stdlib-jdk8"})
public class JDK8PlatformImplementations
extends JDK7PlatformImplementations {
    @Override
    @Nullable
    public MatchGroup getMatchResultNamedGroup(@NotNull MatchResult matchResult, @NotNull String name) {
        MatchGroup matchGroup;
        Intrinsics.checkNotNullParameter(matchResult, "matchResult");
        Intrinsics.checkNotNullParameter(name, "name");
        MatchResult matchResult2 = matchResult;
        if (!(matchResult2 instanceof Matcher)) {
            matchResult2 = null;
        }
        Matcher matcher = (Matcher)matchResult2;
        if (matcher == null) {
            throw (Throwable)new UnsupportedOperationException("Retrieving groups by name is not supported on this platform.");
        }
        Matcher matcher2 = matcher;
        int n = matcher2.start(name);
        IntRange range = new IntRange(n, matcher2.end(name) - 1);
        if (range.getStart() >= 0) {
            String string = matcher2.group(name);
            Intrinsics.checkNotNullExpressionValue(string, "matcher.group(name)");
            matchGroup = new MatchGroup(string, range);
        } else {
            matchGroup = null;
        }
        return matchGroup;
    }

    @Override
    @NotNull
    public Random defaultPlatformRandom() {
        return new PlatformThreadLocalRandom();
    }
}

