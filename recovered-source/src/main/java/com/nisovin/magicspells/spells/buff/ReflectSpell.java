/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.events.SpellPreImpactEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;

public class ReflectSpell
extends BuffSpell {
    private final Map<UUID, Float> reflectors = new HashMap<UUID, Float>();
    private final Set<String> shieldBreakerNames = new HashSet<String>();
    private final Set<String> delayedReflectionSpells = new HashSet<String>();
    private final float reflectedSpellPowerMultiplier;
    private final boolean spellPowerAffectsReflectedPower;
    private final boolean delayedReflectionSpellsUsePayloadShieldBreaker;

    public ReflectSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.shieldBreakerNames.addAll(this.getConfigStringList("shield-breakers", new ArrayList<String>()));
        this.delayedReflectionSpells.addAll(this.getConfigStringList("delayed-reflection-spells", new ArrayList<String>()));
        this.reflectedSpellPowerMultiplier = (float)this.getConfigDouble("reflected-spell-power-multiplier", 1.0);
        this.spellPowerAffectsReflectedPower = this.getConfigBoolean("spell-power-affects-reflected-power", false);
        this.delayedReflectionSpellsUsePayloadShieldBreaker = this.getConfigBoolean("delayed-reflection-spells-use-payload-shield-breaker", true);
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.reflectors.put(entity.getUniqueId(), Float.valueOf(power));
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.reflectors.containsKey(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.reflectors.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        this.reflectors.clear();
    }

    @EventHandler(ignoreCancelled=true)
    public void onSpellTarget(SpellTargetEvent event) {
        LivingEntity target = event.getTarget();
        if (target == null) {
            return;
        }
        if (!target.isValid()) {
            return;
        }
        if (!this.isActive(target)) {
            return;
        }
        float power = this.reflectors.get(target.getUniqueId()).floatValue();
        if (this.shieldBreakerNames != null && this.shieldBreakerNames.contains(event.getSpell().getInternalName())) {
            this.turnOff(target);
            return;
        }
        if (this.delayedReflectionSpells != null && this.delayedReflectionSpells.contains(event.getSpell().getInternalName())) {
            return;
        }
        if (!this.chargeUseCost(target)) {
            return;
        }
        this.addUse(target);
        event.setTarget(event.getCaster());
        event.setPower(event.getPower() * this.reflectedSpellPowerMultiplier * (this.spellPowerAffectsReflectedPower ? power : 1.0f));
    }

    @EventHandler
    public void onSpellPreImpact(SpellPreImpactEvent event) {
        LivingEntity target = event.getTarget();
        if (event == null) {
            if (DebugHandler.isNullCheckEnabled()) {
                NullPointerException e = new NullPointerException("SpellPreImpactEvent was null!");
                e.fillInStackTrace();
                DebugHandler.nullCheck(e);
            }
            return;
        }
        if (target == null) {
            MagicSpells.plugin.getLogger().warning("Spell preimpact event had a null target, the spell cannot be reflected.");
            if (DebugHandler.isNullCheckEnabled()) {
                NullPointerException e = new NullPointerException("Spell preimpact event had a null target");
                e.fillInStackTrace();
                DebugHandler.nullCheck(e);
            }
            return;
        }
        if (event.getCaster() == null) {
            if (DebugHandler.isNullCheckEnabled()) {
                NullPointerException e = new NullPointerException("SpellPreImpactEvent had a null caster!");
                e.fillInStackTrace();
                DebugHandler.nullCheck(e);
            }
            return;
        }
        if (!this.isActive(target)) {
            return;
        }
        if (this.delayedReflectionSpellsUsePayloadShieldBreaker && event.getSpell() != null && this.shieldBreakerNames.contains(event.getSpell().getInternalName())) {
            this.turnOff(target);
            return;
        }
        this.addUse(target);
        event.setRedirected(true);
        float powerMultiplier = 1.0f;
        powerMultiplier = (float)((double)powerMultiplier * ((double)this.reflectedSpellPowerMultiplier * (this.spellPowerAffectsReflectedPower ? (this.reflectors.get(target.getUniqueId()) == null ? 1.0 : (double)this.reflectors.get(target.getUniqueId()).floatValue()) : 1.0)));
        event.setPower(event.getPower() * powerMultiplier);
    }
}

