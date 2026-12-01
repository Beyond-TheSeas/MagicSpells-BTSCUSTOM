/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;

public class SpellCastListener
extends PassiveListener {
    private final Set<String> spellNames = new HashSet<String>();

    @Override
    public void initialize(String var) {
        String[] split;
        if (var == null || var.isEmpty()) {
            return;
        }
        for (String s : split = var.split(",")) {
            Spell sp = MagicSpells.getSpellByInternalName(s.trim());
            if (sp == null) continue;
            this.spellNames.add(sp.getInternalName());
        }
    }

    @EventHandler
    @OverridePriority
    public void onSpellCast(SpellCastEvent event) {
        LivingEntity caster = event.getCaster();
        if (event.getSpellCastState() != Spell.SpellCastState.NORMAL) {
            return;
        }
        if (!this.hasSpell(caster)) {
            return;
        }
        if (!this.canTrigger(caster)) {
            return;
        }
        Spell spell = event.getSpell();
        if (!this.spellNames.isEmpty() && !this.spellNames.contains(spell.getInternalName())) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        if (spell.equals(this.passiveSpell)) {
            return;
        }
        boolean casted = this.passiveSpell.activate(caster);
        if (this.cancelDefaultAction(casted)) {
            event.setCancelled(true);
        }
    }
}

