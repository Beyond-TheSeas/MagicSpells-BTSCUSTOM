/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.util;

import java.util.Arrays;
import org.bukkit.entity.Player;

public class ExperienceUtils {
    private static final int MAX_LEVEL_SUPPORTED = 500;
    private static final int[] xpRequiredForNextLevel;
    private static final int[] xpTotalToReachLevel;

    public static void changeExp(Player player, int amt) {
        int newLvl;
        int xp = ExperienceUtils.getCurrentExp(player) + amt;
        if (xp < 0) {
            xp = 0;
        }
        if ((newLvl = ExperienceUtils.getLevelFromExp(xp)) >= 500) {
            return;
        }
        if (player.getLevel() != newLvl) {
            player.setLevel(newLvl);
        }
        float pct = (float)(xp - xpTotalToReachLevel[newLvl]) / (float)xpRequiredForNextLevel[newLvl];
        player.setExp(pct);
    }

    public static int getCurrentExp(Player player) {
        int lvl = player.getLevel();
        return xpTotalToReachLevel[lvl] + (int)((float)xpRequiredForNextLevel[lvl] * player.getExp());
    }

    public static boolean hasExp(Player player, int amt) {
        if (player.getLevel() >= 500) {
            return false;
        }
        return ExperienceUtils.getCurrentExp(player) >= amt;
    }

    public static int getLevelFromExp(int exp) {
        if (exp <= 0) {
            return 0;
        }
        int pos = Arrays.binarySearch(xpTotalToReachLevel, exp);
        return pos < 0 ? -pos - 2 : pos;
    }

    static {
        int i;
        xpRequiredForNextLevel = new int[500];
        xpTotalToReachLevel = new int[500];
        ExperienceUtils.xpTotalToReachLevel[0] = 0;
        for (i = 1; i < 17; ++i) {
            ExperienceUtils.xpRequiredForNextLevel[i - 1] = 17;
            ExperienceUtils.xpTotalToReachLevel[i] = i * 17;
        }
        for (i = 17; i < 500; ++i) {
            ExperienceUtils.xpRequiredForNextLevel[i - 1] = 3 * i - 31;
            ExperienceUtils.xpTotalToReachLevel[i] = xpTotalToReachLevel[i - 1] + xpRequiredForNextLevel[i - 1];
        }
    }
}

