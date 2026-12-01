/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Function
 *  com.google.common.collect.ImmutableMap
 *  org.bukkit.entity.Entity
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.event.entity.EntityDamageEvent$DamageModifier
 */
package com.nisovin.magicspells.events;

import com.google.common.base.Function;
import com.google.common.collect.ImmutableMap;
import com.nisovin.magicspells.events.IMagicSpellsCompatEvent;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class MagicSpellsEntityDamageByEntityEvent
extends EntityDamageByEntityEvent
implements IMagicSpellsCompatEvent {
    public MagicSpellsEntityDamageByEntityEvent(Entity damager, Entity damagee, EntityDamageEvent.DamageCause cause, double damage) {
        super(damager, damagee, cause, MagicSpellsEntityDamageByEntityEvent.getModTemplate(damage), MagicSpellsEntityDamageByEntityEvent.getModifierFunctionTemplate(0.0));
    }

    private static Map<EntityDamageEvent.DamageModifier, Double> getModTemplate(double baseDamage) {
        return new HashMap<EntityDamageEvent.DamageModifier, Double>((Map<EntityDamageEvent.DamageModifier, Double>)ImmutableMap.of((Object)EntityDamageEvent.DamageModifier.BASE, (Object)baseDamage));
    }

    private static Map<EntityDamageEvent.DamageModifier, Function<Double, Double>> getModifierFunctionTemplate(double baseDamage) {
        return new HashMap<EntityDamageEvent.DamageModifier, Function<Double, Double>>((Map<EntityDamageEvent.DamageModifier, Function<Double, Double>>)ImmutableMap.of((Object)EntityDamageEvent.DamageModifier.BASE, MagicSpellsEntityDamageByEntityEvent.getConstantFunction(baseDamage)));
    }

    private static Function<Double, Double> getConstantFunction(final double value) {
        return new Function<Double, Double>(){

            public Double apply(Double arg0) {
                return value;
            }
        };
    }
}

