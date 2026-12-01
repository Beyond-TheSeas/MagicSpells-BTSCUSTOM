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

public class EmpowerSpell
extends BuffSpell {
    private final Map<UUID, Float> empowered;
    private final float maxPower = this.getConfigFloat("max-power-multiplier", 1.5f);
    private final float extraPower = this.getConfigFloat("power-multiplier", 1.5f);
    private final SpellFilter filter;

    public EmpowerSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> spells = this.getConfigStringList("spells", null);
        List<String> deniedSpells = this.getConfigStringList("denied-spells", null);
        List<String> tagList = this.getConfigStringList("spell-tags", null);
        List<String> deniedTagList = this.getConfigStringList("denied-spell-tags", null);
        this.filter = new SpellFilter(spells, deniedSpells, tagList, deniedTagList);
        this.empowered = new HashMap<UUID, Float>();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        float p = power * this.extraPower;
        if (p > this.maxPower) {
            p = this.maxPower;
        }
        this.empowered.put(entity.getUniqueId(), Float.valueOf(p));
        return true;
    }

    @Override
    public boolean recastBuff(LivingEntity entity, float power, String[] args2) {
        return this.castBuff(entity, power, args2);
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.empowered.containsKey(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.empowered.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        this.empowered.clear();
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onSpellCast(SpellCastEvent event) {
        LivingEntity player = event.getCaster();
        if (player == null) {
            return;
        }
        if (!this.isActive(player)) {
            return;
        }
        if (!this.filter.check(event.getSpell())) {
            return;
        }
        this.addUseAndChargeCost(player);
        event.increasePower(this.empowered.get(player.getUniqueId()).floatValue());
    }
}

