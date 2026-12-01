/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception.util;

import java.util.ArrayList;

public class ArgUtils {
    private ArgUtils() {
    }

    public static Object[] flatten(Object[] array) {
        ArrayList<Object> list = new ArrayList<Object>();
        if (array != null) {
            for (Object o : array) {
                if (o instanceof Object[]) {
                    for (Object oR : ArgUtils.flatten((Object[])o)) {
                        list.add(oR);
                    }
                    continue;
                }
                list.add(o);
            }
        }
        return list.toArray();
    }
}

