/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class CrippleSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final int strength = this.getConfigInt("effect-strength", 5);
    private final int duration = this.getConfigInt("effect-duration", 100);
    private final int portalCooldown = this.getConfigInt("portal-cooldown-ticks", 100);
    private final boolean useSlownessEffect = this.getConfigBoolean("use-slowness-effect", true);
    private final boolean applyPortalCooldown = this.getConfigBoolean("apply-portal-cooldown", false);

    public CrippleSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.cripple(livingEntity, target.getTarget(), power);
            this.sendMessages(livingEntity, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        this.cripple(caster, target, power);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.cripple(null, target, power);
        return true;
    }

    private void cripple(LivingEntity caster, LivingEntity target, float power) {
        if (target == null) {
            return;
        }
        if (caster != null) {
            this.playSpellEffects((Entity)caster, (Entity)target);
        } else {
            this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        }
        if (this.useSlownessEffect) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, Math.round((float)this.duration * power), this.strength), true);
        }
        if (this.applyPortalCooldown && target.getPortalCooldown() < (int)((float)this.portalCooldown * power)) {
            target.setPortalCooldown((int)((float)this.portalCooldown * power));
        }
    }
}

