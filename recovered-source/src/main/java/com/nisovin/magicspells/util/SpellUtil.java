/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.bukkit.entity.Player;

public class SpellUtil {
    public static Collection<Spell> getSpellsByPermissionNames(Collection<Spell> allSpells, Set<String> names) {
        Predicate<Spell> predicate = spell -> names.contains(spell.getPermissionName());
        return SpellUtil.getSpellsByX(allSpells, predicate);
    }

    public static Collection<Spell> getSpellsByX(Collection<Spell> allSpells, Predicate<Spell> predicate) {
        return allSpells.parallelStream().filter(predicate).collect(Collectors.toCollection(ArrayList::new));
    }

    public static double calcDamage(Player caster, String eqDamage, double damage, float power) {
        if (eqDamage == null) {
            return damage * (double)power;
        }
        Expression exp = new Expression(MagicSpells.doSubjectVariableReplacements(caster, eqDamage));
        BigDecimal result = exp.eval().setScale(3, RoundingMode.HALF_UP);
        return result.doubleValue() * (double)power;
    }
}

