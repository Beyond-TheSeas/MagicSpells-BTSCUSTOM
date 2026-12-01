/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellFilter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

public class SpellHasteSpell
extends BuffSpell {
    private final Map<UUID, Float> spellTimers;
    private final float castTimeModAmt = (float)this.getConfigInt("cast-time-mod-amt", -25) / 100.0f;
    private final float cooldownModAmt = (float)this.getConfigInt("cooldown-mod-amt", -25) / 100.0f;
    private final SpellFilter filter;

    public SpellHasteSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.spellTimers = new HashMap<UUID, Float>();
        List<String> spells = this.getConfigStringList("spells", null);
        List<String> deniedSpells = this.getConfigStringList("denied-spells", null);
        List<String> tagList = this.getConfigStringList("spell-tags", null);
        List<String> deniedTagList = this.getConfigStringList("denied-spell-tags", null);
        this.filter = new SpellFilter(spells, deniedSpells, tagList, deniedTagList);
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.spellTimers.put(entity.getUniqueId(), Float.valueOf(power));
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.spellTimers.containsKey(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.spellTimers.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        this.spellTimers.clear();
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onSpellSpeedCast(SpellCastEvent event) {
        if (!this.filter.check(event.getSpell())) {
            return;
        }
        if (!this.isActive(event.getCaster())) {
            return;
        }
        Float power = this.spellTimers.get(event.getCaster().getUniqueId());
        if (power == null) {
            return;
        }
        if (this.castTimeModAmt != 0.0f) {
            int ct = event.getCastTime();
            float newCT = (float)ct + this.castTimeModAmt * power.floatValue() * (float)ct;
            if (newCT < 0.0f) {
                newCT = 0.0f;
            }
            event.setCastTime(Math.round(newCT));
        }
        if (this.cooldownModAmt != 0.0f) {
            float cd = event.getCooldown();
            float newCD = cd + this.cooldownModAmt * power.floatValue() * cd;
            if (newCD < 0.0f) {
                newCD = 0.0f;
            }
            event.setCooldown(newCD);
        }
    }
}

