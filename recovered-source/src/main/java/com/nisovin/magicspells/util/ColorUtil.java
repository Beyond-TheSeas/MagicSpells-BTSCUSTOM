/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Color
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.handlers.DebugHandler;
import java.util.regex.Pattern;
import org.bukkit.Color;

public class ColorUtil {
    public static final Pattern HEX_PATTERN = Pattern.compile("&(#\\w{6})");

    public static Color getColorFromHexString(String hex) {
        if (hex == null) {
            return null;
        }
        String working = hex.replace("#", "");
        try {
            int value = Integer.parseInt(working, 16);
            return Color.fromRGB((int)value);
        }
        catch (IllegalArgumentException e) {
            DebugHandler.debugIllegalArgumentException(e);
            return null;
        }
    }

    public static Color getColorFromRGBString(String value) {
        if (value == null) {
            return null;
        }
        String[] splits = value.split(",");
        if (splits.length < 3) {
            return null;
        }
        try {
            int red = Integer.parseInt(splits[0]);
            int green = Integer.parseInt(splits[1]);
            int blue = Integer.parseInt(splits[2]);
            return Color.fromRGB((int)red, (int)green, (int)blue);
        }
        catch (IllegalArgumentException e) {
            DebugHandler.debugIllegalArgumentException(e);
            return null;
        }
    }
}

