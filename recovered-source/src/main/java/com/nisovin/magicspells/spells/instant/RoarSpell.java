/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.List;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class RoarSpell
extends InstantSpell {
    private float radius = this.getConfigFloat("radius", 8.0f);
    private final String strNoTarget = this.getConfigString("str-no-target", "No targets found.");
    private final boolean cancelIfNoTargets = this.getConfigBoolean("cancel-if-no-targets", true);

    public RoarSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.radius > (float)MagicSpells.getGlobalRadius()) {
            this.radius = MagicSpells.getGlobalRadius();
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            int count = 0;
            List entities = livingEntity.getNearbyEntities((double)this.radius, (double)this.radius, (double)this.radius);
            for (Entity entity : entities) {
                if (!(entity instanceof LivingEntity) || entity instanceof Player || !this.validTargetList.canTarget(livingEntity, entity)) continue;
                MagicSpells.getVolatileCodeHandler().setTarget((LivingEntity)entity, livingEntity);
                this.playSpellEffectsTrail(livingEntity.getLocation(), entity.getLocation());
                this.playSpellEffects(EffectPosition.TARGET, entity);
                ++count;
            }
            if (this.cancelIfNoTargets && count == 0) {
                this.sendMessage(this.strNoTarget, livingEntity, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }
}

