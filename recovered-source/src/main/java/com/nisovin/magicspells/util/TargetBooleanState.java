/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.util;

import java.util.HashMap;
import java.util.Map;

public enum TargetBooleanState {
    ON(new String[]{"on", "yes", "true", "enable", "enabled"}){

        @Override
        public boolean getBooleanState(boolean current) {
            return true;
        }
    }
    ,
    OFF(new String[]{"off", "no", "false", "disable", "disabled"}){

        @Override
        public boolean getBooleanState(boolean current) {
            return false;
        }
    }
    ,
    TOGGLE(new String[]{"toggle", "switch"}){

        @Override
        public boolean getBooleanState(boolean current) {
            return !current;
        }
    };

    private final String[] names;
    private static final Map<String, TargetBooleanState> nameToState;

    private TargetBooleanState(String ... names) {
        this.names = names;
    }

    public abstract boolean getBooleanState(boolean var1);

    public static TargetBooleanState getFromName(String name) {
        TargetBooleanState ret = nameToState.get(name.toLowerCase());
        if (ret == null) {
            ret = TOGGLE;
        }
        return ret;
    }

    static {
        nameToState = new HashMap<String, TargetBooleanState>();
        for (TargetBooleanState value : TargetBooleanState.values()) {
            for (String name : value.names) {
                nameToState.put(name, value);
            }
        }
    }
}

