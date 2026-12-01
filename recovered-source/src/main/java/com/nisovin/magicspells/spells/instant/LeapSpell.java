/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

public class LeapSpell
extends InstantSpell {
    private final Set<UUID> jumping = new HashSet<UUID>();
    private final float rotation = this.getConfigFloat("rotation", 0.0f);
    private final float upwardVelocity = this.getConfigFloat("upward-velocity", 15.0f) / 10.0f;
    private final float forwardVelocity = this.getConfigFloat("forward-velocity", 40.0f) / 10.0f;
    private final boolean clientOnly = this.getConfigBoolean("client-only", false);
    private final boolean cancelDamage = this.getConfigBoolean("cancel-damage", true);
    private final boolean addVelocityInstead = this.getConfigBoolean("add-velocity-instead", false);
    private final String landSpellName = this.getConfigString("land-spell", "");
    private Subspell landSpell;

    public LeapSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.landSpell = new Subspell(this.landSpellName);
        if (!this.landSpell.process()) {
            if (!this.landSpellName.isEmpty()) {
                MagicSpells.error("LeapSpell '" + this.internalName + "' has an invalid land-spell defined!");
            }
            this.landSpell = null;
        }
    }

    public boolean isJumping(LivingEntity livingEntity) {
        return this.jumping.contains(livingEntity.getUniqueId());
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Vector v = livingEntity.getLocation().getDirection();
            v.setY(0).normalize().multiply(this.forwardVelocity * power).setY(this.upwardVelocity * power);
            if (this.rotation != 0.0f) {
                Util.rotateVector(v, this.rotation);
            }
            if (this.clientOnly && livingEntity instanceof Player) {
                MagicSpells.getVolatileCodeHandler().setClientVelocity((Player)livingEntity, v);
            } else if (this.addVelocityInstead) {
                livingEntity.setVelocity(livingEntity.getVelocity().add(v));
            } else {
                livingEntity.setVelocity(v);
            }
            this.jumping.add(livingEntity.getUniqueId());
            this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) {
            return;
        }
        LivingEntity livingEntity = (LivingEntity)event.getEntity();
        if (!this.jumping.remove(livingEntity.getUniqueId())) {
            return;
        }
        if (this.landSpell != null) {
            this.landSpell.cast(livingEntity, 1.0f);
        }
        this.playSpellEffects(EffectPosition.TARGET, livingEntity.getLocation());
        if (this.cancelDamage) {
            event.setCancelled(true);
        }
    }
}

