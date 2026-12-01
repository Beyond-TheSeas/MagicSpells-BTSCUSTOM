/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 */
package com.nisovin.magicspells.spells.buff;

import catt.snoop.magicspell112.events.SpellApplyDamageEvent;
import catt.snoop.magicspell112.spells.SpellDamageSpell;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;

public class ResistSpell
extends BuffSpell {
    private final Map<UUID, Float> buffed;
    private final float multiplier = this.getConfigFloat("multiplier", 0.5f);
    private final Set<String> spellDamageTypes;
    private final Set<EntityDamageEvent.DamageCause> normalDamageTypes = new HashSet<EntityDamageEvent.DamageCause>();

    public ResistSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> causes = this.getConfigStringList("normal-damage-types", null);
        if (causes != null) {
            for (String cause : causes) {
                try {
                    EntityDamageEvent.DamageCause damageCause = EntityDamageEvent.DamageCause.valueOf((String)cause.replace(" ", "_").replace("-", "_").toUpperCase());
                    this.normalDamageTypes.add(damageCause);
                }
                catch (IllegalArgumentException e) {
                    MagicSpells.error("ResistSpell '" + this.internalName + "' has an invalid damage cause defined '" + cause + "'!");
                }
            }
        }
        this.spellDamageTypes = new HashSet<String>();
        causes = this.getConfigStringList("spell-damage-types", null);
        if (causes != null) {
            this.spellDamageTypes.addAll(causes);
        }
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

    @EventHandler
    public void onSpellDamage(SpellApplyDamageEvent event) {
        if (this.spellDamageTypes.isEmpty()) {
            return;
        }
        if (!(event.getSpell() instanceof SpellDamageSpell)) {
            return;
        }
        if (!this.isActive(event.getTarget())) {
            return;
        }
        SpellDamageSpell spell = (SpellDamageSpell)((Object)event.getSpell());
        String spellDamageType = spell.getSpellDamageType();
        if (spellDamageType == null) {
            return;
        }
        if (!this.spellDamageTypes.contains(spellDamageType)) {
            return;
        }
        LivingEntity entity = event.getTarget();
        float power = this.multiplier;
        if (this.multiplier < 1.0f) {
            power *= 1.0f / this.buffed.get(entity.getUniqueId()).floatValue();
        } else if (this.multiplier > 1.0f) {
            power *= this.buffed.get(entity.getUniqueId()).floatValue();
        }
        this.addUseAndChargeCost(entity);
        event.applyDamageModifier(power);
    }

    @EventHandler(ignoreCancelled=true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (this.normalDamageTypes.isEmpty()) {
            return;
        }
        if (!this.normalDamageTypes.contains(event.getCause())) {
            return;
        }
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        if (!this.isActive((LivingEntity)entity)) {
            return;
        }
        float mult = this.multiplier;
        if (this.multiplier < 1.0f) {
            mult *= 1.0f / this.buffed.get(entity.getUniqueId()).floatValue();
        } else if (this.multiplier > 1.0f) {
            mult *= this.buffed.get(entity.getUniqueId()).floatValue();
        }
        this.addUseAndChargeCost((LivingEntity)entity);
        event.setDamage(event.getDamage() * (double)mult);
    }
}

