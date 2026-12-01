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
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.data.DataLivingEntity;
import java.util.function.Function;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class DataSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final String variableName = this.getConfigString("variable-name", "");
    private final Function<? super LivingEntity, String> dataElement = DataLivingEntity.getDataFunction(this.getConfigString("data-element", "uuid"));

    public DataSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        if (this.dataElement == null) {
            MagicSpells.error("DataSpell '" + this.internalName + "' has an invalid option defined for data-element!");
        }
    }

    @Override
    public void initializeVariables() {
        super.initializeVariables();
        if (this.variableName.isEmpty() || MagicSpells.getVariableManager().getVariable(this.variableName) == null) {
            MagicSpells.error("DataSpell '" + this.internalName + "' has an invalid variable-name defined!");
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity((LivingEntity)player, power);
            if (targetInfo == null) {
                return this.noTarget((LivingEntity)player);
            }
            LivingEntity target = targetInfo.getTarget();
            if (target == null) {
                return this.noTarget((LivingEntity)player);
            }
            this.playSpellEffects((Entity)player, (Entity)target);
            String value = this.dataElement.apply((LivingEntity)target);
            MagicSpells.getVariableManager().set(this.variableName, player, value);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!(caster instanceof Player)) {
            return false;
        }
        this.playSpellEffects((Entity)caster, (Entity)target);
        String value = this.dataElement.apply((LivingEntity)target);
        MagicSpells.getVariableManager().set(this.variableName, (Player)caster, value);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }
}

