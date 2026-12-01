/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 */
package catt.snoop.magicspell112.events;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellEvent;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageEvent;

public class SpellApplyDamageEvent
extends SpellEvent {
    private final LivingEntity target;
    private final double damage;
    private final EntityDamageEvent.DamageCause cause;
    public String spellDamageType;
    private final long timestamp;
    public float modifier;

    public SpellApplyDamageEvent(Spell spell, LivingEntity caster, LivingEntity target, double damage, EntityDamageEvent.DamageCause cause, String spellDamageType) {
        super(spell, caster);
        this.target = target;
        this.damage = damage;
        this.cause = cause;
        this.spellDamageType = spellDamageType;
        this.timestamp = System.currentTimeMillis();
        this.modifier = 1.0f;
    }

    public void applyDamageModifier(float modifier) {
        this.modifier *= modifier;
    }

    public LivingEntity getTarget() {
        return this.target;
    }

    public double getDamage() {
        return this.damage;
    }

    public EntityDamageEvent.DamageCause getCause() {
        return this.cause;
    }

    public long getTimestamp() {
        return this.timestamp;
    }

    public float getDamageModifier() {
        return this.modifier;
    }

    public double getFinalDamage() {
        return this.damage * (double)this.modifier;
    }
}

