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
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;

public class SpellTargetedListener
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
    public void onSpellTarget(SpellTargetEvent event) {
        LivingEntity target = event.getTarget();
        if (!this.hasSpell(target)) {
            return;
        }
        if (!this.canTrigger(target)) {
            return;
        }
        if (!this.spellNames.isEmpty() && !this.spellNames.contains(event.getSpell().getInternalName())) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        boolean casted = this.passiveSpell.activate(target, event.getCaster());
        if (this.cancelDefaultAction(casted)) {
            event.setCancelled(true);
        }
    }
}

