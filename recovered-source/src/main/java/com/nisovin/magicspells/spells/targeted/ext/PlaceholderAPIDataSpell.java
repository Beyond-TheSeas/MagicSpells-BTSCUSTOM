/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  me.clip.placeholderapi.PlaceholderAPI
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.targeted.ext;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class PlaceholderAPIDataSpell
extends TargetedSpell {
    private final String variableName = this.getConfigString("variable-name", null);
    private final String placeholderAPITemplate = this.getConfigString("placeholderapi-template", "An admin forgot to set placeholderapi-template");

    public PlaceholderAPIDataSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initializeVariables() {
        super.initializeVariables();
        if (this.variableName == null) {
            MagicSpells.error("variable-name is null for '" + this.internalName + "'");
            MagicSpells.error("In most cases, this should be set to the name of a string variable, but non string variables may work depending on values.");
            return;
        }
        if (MagicSpells.getVariableManager().getVariable(this.variableName) == null) {
            MagicSpells.error("Invalid variable-name on '" + this.internalName + "'");
            return;
        }
        if (this.placeholderAPITemplate == null) {
            MagicSpells.error("placeholderapi-template is null (you made it worse than the default) in '" + this.internalName + "'");
            MagicSpells.error("This was probably because you put something similar to \"placeholderapi-template\" and did not specify a value.");
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            TargetInfo<Player> targetInfo = this.getTargetedPlayer((LivingEntity)player, power);
            if (targetInfo == null) {
                return this.noTarget((LivingEntity)player);
            }
            Player target = targetInfo.getTarget();
            if (target == null) {
                return this.noTarget((LivingEntity)player);
            }
            String value = MagicSpells.doArgumentAndVariableSubstitution(this.placeholderAPITemplate, target, args2);
            value = PlaceholderAPI.setBracketPlaceholders((Player)target, (String)value);
            value = PlaceholderAPI.setPlaceholders((Player)target, (String)value);
            MagicSpells.getVariableManager().set(this.variableName, player, value);
            this.playSpellEffects((Entity)player, (Entity)target);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }
}

