/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.apache.commons.lang.NullArgumentException
 */
package com.nisovin.magicspells.util;

import org.apache.commons.lang.NullArgumentException;

public class SafetyCheckUtils {
    public static boolean areAnyNull(Object ... objects) {
        if (objects == null) {
            throw new NullArgumentException("No, you do not get to pass a null collection of items to check for nullness -.-");
        }
        for (Object o : objects) {
            if (o != null) continue;
            return true;
        }
        return false;
    }
}

