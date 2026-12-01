/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  fr.neatmonster.nocheatplus.checks.CheckType
 *  fr.neatmonster.nocheatplus.hooks.NCPExemptionManager
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.util.compat.nocheatplus;

import com.nisovin.magicspells.util.compat.ExemptionAssistant;
import fr.neatmonster.nocheatplus.checks.CheckType;
import fr.neatmonster.nocheatplus.hooks.NCPExemptionManager;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.bukkit.entity.Player;

public class NoCheatPlusExemptionAid
implements ExemptionAssistant {
    private Map<String, CheckType> checkNodes = null;

    public NoCheatPlusExemptionAid() {
        this.setupCheckNodes();
    }

    @Override
    public <T> T exemptRunnable(Supplier<T> runnable, Player player, Collection<?> nodes) {
        Collection toExempt = nodes.stream().filter(node -> this.doesntHaveYet(player, (CheckType)node)).collect(Collectors.toCollection(HashSet::new));
        toExempt.forEach(check -> NCPExemptionManager.exemptPermanently((Player)player, (CheckType)check));
        T ret = runnable.get();
        toExempt.forEach(check -> NCPExemptionManager.unexempt((Player)player, (CheckType)check));
        return ret;
    }

    @Override
    public Collection<Object> optimizeNodes(Object[] nodes) {
        if (!(nodes instanceof String[])) {
            return null;
        }
        HashSet<Object> ret = new HashSet<Object>();
        Arrays.stream((String[])nodes).forEachOrdered(node -> ret.add(this.checkNodes.get(node)));
        return ret;
    }

    private void setupCheckNodes() {
        this.checkNodes = new HashMap<String, CheckType>();
        Arrays.stream(CheckType.values()).forEachOrdered(check -> this.checkNodes.put(check.getPermission().toString(), (CheckType)check));
    }

    private boolean doesntHaveYet(Player player, CheckType checkType) {
        return !NCPExemptionManager.isExempted((Player)player, (CheckType)checkType);
    }

    @Override
    public Collection<?> getPainExemptions() {
        return EnumSet.of(CheckType.FIGHT_DIRECTION, CheckType.FIGHT_NOSWING, CheckType.FIGHT_REACH);
    }
}

