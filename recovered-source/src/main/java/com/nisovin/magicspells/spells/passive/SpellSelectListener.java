/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellSelectionChangedEvent;
import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;

public class SpellSelectListener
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
    public void onSpellSelect(SpellSelectionChangedEvent event) {
        if (!(event.getCaster() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getCaster();
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        Spell spell = event.getSpell();
        if (!this.spellNames.isEmpty() && !this.spellNames.contains(spell.getInternalName())) {
            return;
        }
        this.passiveSpell.activate((LivingEntity)player);
    }
}

