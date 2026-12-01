/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellFilter;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

public class ImpactRecordSpell
extends BuffSpell {
    private final Set<UUID> recorders;
    private String variableName = this.getConfigString("variable-name", null);
    private final SpellFilter recordFilter;
    private final boolean recordCancelled;

    public ImpactRecordSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.recordFilter = SpellFilter.fromConfig(config, "spells." + this.internalName + ".filter");
        this.recordCancelled = this.getConfigBoolean("record-cancelled", false);
        this.recorders = new HashSet<UUID>();
    }

    @Override
    public void initializeVariables() {
        super.initializeVariables();
        if (this.variableName == null || MagicSpells.getVariableManager().getVariable(this.variableName) == null) {
            MagicSpells.error("ImpactRecordSpell '" + this.internalName + "' has an invalid variable-name defined!");
            this.variableName = null;
        }
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.recorders.add(entity.getUniqueId());
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.recorders.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.recorders.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        this.recorders.clear();
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onSpellTarget(SpellTargetEvent event) {
        if (event.isCancelled() && !this.recordCancelled) {
            return;
        }
        LivingEntity target = event.getTarget();
        if (!(target instanceof Player)) {
            return;
        }
        Player playerTarget = (Player)target;
        if (!this.isActive((LivingEntity)playerTarget)) {
            return;
        }
        Spell spell = event.getSpell();
        if (!this.recordFilter.check(spell)) {
            return;
        }
        this.addUseAndChargeCost((LivingEntity)playerTarget);
        MagicSpells.getVariableManager().set(this.variableName, playerTarget, spell.getInternalName());
    }
}

