/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;

public class DummySpell
extends BuffSpell {
    private final Set<UUID> entities = new HashSet<UUID>();

    public DummySpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.entities.add(entity.getUniqueId());
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.entities.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.entities.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        for (EffectPosition pos : EffectPosition.values()) {
            this.cancelEffectForAllPlayers(pos);
        }
        this.entities.clear();
    }
}

