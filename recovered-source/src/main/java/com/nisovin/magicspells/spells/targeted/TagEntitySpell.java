/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import java.util.HashSet;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class TagEntitySpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final String operation;
    private final String tag = this.getConfigString("tag", null);
    private String varTag;

    public TagEntitySpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.operation = this.getConfigString("operation", "add");
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            LivingEntity target = targetInfo.getTarget();
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.tag(livingEntity, target);
            this.playSpellEffects((Entity)livingEntity, (Entity)target);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.tag(caster, target);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        this.tag(target, target);
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        return true;
    }

    private void tag(LivingEntity caster, LivingEntity target) {
        switch (this.operation) {
            case "add": 
            case "insert": {
                if (this.tag.contains("%") && caster instanceof Player) {
                    this.varTag = MagicSpells.doVariableReplacements((Player)caster, this.tag);
                    target.addScoreboardTag(this.varTag);
                    break;
                }
                target.addScoreboardTag(this.tag);
                break;
            }
            case "remove": 
            case "take": {
                if (this.tag.contains("%") && caster instanceof Player) {
                    this.varTag = MagicSpells.doVariableReplacements((Player)caster, this.tag);
                    target.removeScoreboardTag(this.varTag);
                    break;
                }
                target.removeScoreboardTag(this.tag);
                break;
            }
            case "clear": {
                HashSet tags = new HashSet(target.getScoreboardTags());
                tags.forEach(arg_0 -> ((LivingEntity)target).removeScoreboardTag(arg_0));
                break;
            }
            default: {
                MagicSpells.error("TagEntitySpell '" + this.internalName + "' has an invalid operation defined!");
            }
        }
    }
}

