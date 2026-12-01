/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.sk89q.worldguard.LocalPlayer
 *  com.sk89q.worldguard.protection.flags.DefaultFlag
 *  com.sk89q.worldguard.protection.flags.Flag
 *  com.sk89q.worldguard.protection.flags.StateFlag
 *  com.sk89q.worldguard.protection.flags.StateFlag$State
 *  com.sk89q.worldguard.protection.regions.ProtectedRegion
 */
package catt.snoop.magicspell112.conditions;

import catt.snoop.magicspell112.conditions.util.AbstractWorldGuardFlagCondition;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.protection.flags.DefaultFlag;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import java.util.HashMap;
import java.util.Map;

public class WorldGuardStateFlagCondition
extends AbstractWorldGuardFlagCondition {
    private StateFlag flag = null;
    private static final Map<String, StateFlag> nameMap = new HashMap<String, StateFlag>();

    @Override
    protected boolean parseVar(String var) {
        this.flag = nameMap.get(var.toLowerCase());
        return this.flag != null;
    }

    @Override
    protected boolean check(ProtectedRegion region, LocalPlayer player) {
        return region.getFlag((Flag)this.flag) == StateFlag.State.ALLOW;
    }

    static {
        for (Flag f : DefaultFlag.getFlags()) {
            if (!(f instanceof StateFlag)) continue;
            nameMap.put(f.getName(), (StateFlag)f);
        }
    }
}

