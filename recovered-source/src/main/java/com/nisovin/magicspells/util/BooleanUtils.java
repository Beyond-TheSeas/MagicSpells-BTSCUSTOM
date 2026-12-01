/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.util;

import java.util.HashSet;
import java.util.Set;

public class BooleanUtils {
    private static final Set<String> yesStrings = new HashSet<String>();
    private static final Set<String> noStrings = new HashSet<String>();

    public static boolean isYes(String toCheck) {
        return yesStrings.contains(toCheck.trim().toLowerCase());
    }

    static {
        yesStrings.add("yes");
        yesStrings.add("true");
        noStrings.add("no");
        noStrings.add("false");
    }
}

