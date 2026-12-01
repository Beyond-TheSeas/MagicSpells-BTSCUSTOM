/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.List;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public class ForcepushSpell
extends InstantSpell {
    private final float force = this.getConfigFloat("pushback-force", 30.0f) / 10.0f;
    private float radius = this.getConfigFloat("radius", 3.0f);
    private final float yForce = this.getConfigFloat("additional-vertical-force", 15.0f) / 10.0f;
    private final float maxYForce = this.getConfigFloat("max-vertical-force", 20.0f) / 10.0f;
    private final boolean addVelocityInstead = this.getConfigBoolean("add-velocity-instead", false);

    public ForcepushSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.radius > (float)MagicSpells.getGlobalRadius()) {
            this.radius = MagicSpells.getGlobalRadius();
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            this.knockback(livingEntity, power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private void knockback(LivingEntity livingEntity, float basePower) {
        List entities = livingEntity.getNearbyEntities((double)this.radius, (double)this.radius, (double)this.radius);
        Vector p = livingEntity.getLocation().toVector();
        for (Entity entity : entities) {
            if (!(entity instanceof LivingEntity) || !this.validTargetList.canTarget(livingEntity, entity)) continue;
            LivingEntity target = (LivingEntity)entity;
            float power = basePower;
            SpellTargetEvent event = new SpellTargetEvent(this, livingEntity, target, power);
            EventUtil.call(event);
            if (event.isCancelled()) continue;
            target = event.getTarget();
            power = event.getPower();
            Vector e = target.getLocation().toVector();
            Vector v = e.subtract(p).normalize().multiply(this.force * power);
            if (this.force != 0.0f) {
                v.setY(v.getY() + (double)(this.yForce * power));
            } else {
                v.setY(this.yForce * power);
            }
            if (v.getY() > (double)this.maxYForce) {
                v.setY(this.maxYForce);
            }
            v = Util.makeFinite(v);
            if (this.addVelocityInstead) {
                target.setVelocity(target.getVelocity().add(v));
            } else {
                target.setVelocity(v);
            }
            this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
            this.playSpellEffectsTrail(livingEntity.getLocation(), target.getLocation());
        }
        this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
    }
}

