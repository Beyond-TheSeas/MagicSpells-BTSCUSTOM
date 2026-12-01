/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.managers.AttributeManager;
import java.util.List;
import java.util.Set;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class EntityEditSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private Set<AttributeManager.AttributeInfo> attributes;
    private final boolean toggle;

    public EntityEditSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> attributeList = this.getConfigStringList("attributes", null);
        if (attributeList != null && !attributeList.isEmpty()) {
            this.attributes = MagicSpells.getAttributeManager().getAttributes(attributeList);
        }
        this.toggle = this.getConfigBoolean("toggle", false);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.applyAttributes(target.getTarget());
            this.playSpellEffects((Entity)livingEntity, (Entity)target.getTarget());
            this.sendMessages(livingEntity, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.playSpellEffects((Entity)caster, (Entity)target);
        this.applyAttributes(target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        this.applyAttributes(target);
        return true;
    }

    private void applyAttributes(LivingEntity entity) {
        if (this.attributes == null) {
            return;
        }
        if (this.toggle) {
            boolean apply2 = false;
            for (AttributeManager.AttributeInfo info : this.attributes) {
                apply2 = MagicSpells.getAttributeManager().hasEntityAttribute(entity, info);
            }
            if (!apply2) {
                MagicSpells.getAttributeManager().addEntityAttributes(entity, this.attributes);
            } else {
                MagicSpells.getAttributeManager().clearEntityAttributeModifiers(entity, this.attributes);
            }
            return;
        }
        for (AttributeManager.AttributeInfo info : this.attributes) {
            if (MagicSpells.getAttributeManager().hasEntityAttribute(entity, info)) continue;
            MagicSpells.getAttributeManager().addEntityAttribute(entity, info);
        }
    }
}

