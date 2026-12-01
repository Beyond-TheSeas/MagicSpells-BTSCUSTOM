/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.Cancellable
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import java.util.Arrays;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Cancellable;

public class SpellPreImpactEvent
extends SpellEvent
implements Cancellable {
    private final LivingEntity target;
    private float power;
    private final Spell deliverySpell;
    private boolean redirect;
    private boolean cancelled;

    public SpellPreImpactEvent(Spell spellPayload, Spell deliverySpell, LivingEntity caster, LivingEntity target, float power) {
        super(spellPayload, caster);
        this.target = target;
        this.power = power;
        this.deliverySpell = deliverySpell;
        this.redirect = false;
        this.cancelled = false;
        if (DebugHandler.isSpellPreImpactEventCheckEnabled()) {
            MagicSpells.plugin.getLogger().info(this.toString());
        }
    }

    public LivingEntity getTarget() {
        return this.target;
    }

    public boolean getRedirected() {
        return this.redirect;
    }

    public void setRedirected(boolean redirect) {
        this.redirect = redirect;
    }

    public float getPower() {
        return this.power;
    }

    public void setPower(float power) {
        this.power = power;
    }

    public Spell getDeliverySpell() {
        return this.deliverySpell;
    }

    public boolean isCancelled() {
        return this.cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public String toString() {
        String casterLabel = "Caster: " + (this.caster == null ? "null" : this.caster.toString());
        String targetLabel = "Target: " + (this.target == null ? "null" : this.target.toString());
        String spellLabel = "SpellPayload: " + (this.spell == null ? "null" : this.spell.toString());
        String payloadSpellLabel = "Delivery Spell: " + (this.deliverySpell == null ? "null" : this.deliverySpell.toString());
        return Arrays.deepToString(new String[]{casterLabel, targetLabel, spellLabel, payloadSpellLabel});
    }
}

