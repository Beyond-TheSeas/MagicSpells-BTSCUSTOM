/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

public class VelocitySpell
extends InstantSpell {
    private final Set<UUID> jumping = new HashSet<UUID>();
    private final double speed = this.getConfigFloat("speed", 40.0f) / 10.0f;
    private final boolean cancelDamage = this.getConfigBoolean("cancel-damage", true);
    private final boolean addVelocityInstead = this.getConfigBoolean("add-velocity-instead", false);

    public VelocitySpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Vector v = livingEntity.getEyeLocation().getDirection().normalize().multiply(this.speed * (double)power);
            if (this.addVelocityInstead) {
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
        this.playSpellEffects(EffectPosition.TARGET, livingEntity.getLocation());
        if (this.cancelDamage) {
            event.setCancelled(true);
        }
    }
}

