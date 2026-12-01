/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.util;

import java.util.HashMap;
import java.util.Map;

public class CastUtil {

    public static enum CastMode {
        HARD("hard", "h"),
        FULL("full", "f"),
        PARTIAL("partial", "p"),
        DIRECT("direct", "d");

        private static final Map<String, CastMode> nameMap;
        private final String[] names;

        private CastMode(String ... names) {
            this.names = names;
        }

        public static CastMode getFromString(String label) {
            return nameMap.get(label.toLowerCase());
        }

        static {
            nameMap = new HashMap<String, CastMode>();
            for (CastMode mode : CastMode.values()) {
                nameMap.put(mode.name().toLowerCase(), mode);
                for (String s : mode.names) {
                    nameMap.put(s.toLowerCase(), mode);
                }
            }
        }
    }
}

