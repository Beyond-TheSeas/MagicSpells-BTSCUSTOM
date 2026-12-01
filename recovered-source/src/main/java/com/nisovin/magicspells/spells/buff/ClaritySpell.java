/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellFilter;
import com.nisovin.magicspells.util.SpellReagents;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;

public class ClaritySpell
extends BuffSpell {
    private final Map<UUID, Float> buffed;
    private final float multiplier = this.getConfigFloat("multiplier", 0.5f);
    private final SpellFilter filter;

    public ClaritySpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> spells = this.getConfigStringList("spells", null);
        List<String> deniedSpells = this.getConfigStringList("denied-spells", null);
        List<String> tagList = this.getConfigStringList("spell-tags", null);
        List<String> deniedTagList = this.getConfigStringList("denied-spell-tags", null);
        this.filter = new SpellFilter(spells, deniedSpells, tagList, deniedTagList);
        this.buffed = new HashMap<UUID, Float>();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.buffed.put(entity.getUniqueId(), Float.valueOf(power));
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.buffed.containsKey(entity.getUniqueId());
    }

    @Override
    protected void turnOffBuff(LivingEntity entity) {
        this.buffed.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        this.buffed.clear();
    }

    @EventHandler(ignoreCancelled=true)
    public void onSpellCast(SpellCastEvent event) {
        LivingEntity caster = event.getCaster();
        if (!this.isActive(caster)) {
            return;
        }
        if (!this.filter.check(event.getSpell())) {
            return;
        }
        float mod = this.multiplier;
        float power = this.buffed.get(caster.getUniqueId()).floatValue();
        if (this.multiplier < 1.0f) {
            mod *= 1.0f / power;
        } else if (this.multiplier > 1.0f) {
            mod *= power;
        }
        SpellReagents reagents = event.getReagents();
        if (reagents != null) {
            event.setReagents(reagents.multiply(mod));
        }
        this.addUseAndChargeCost(caster);
    }
}

