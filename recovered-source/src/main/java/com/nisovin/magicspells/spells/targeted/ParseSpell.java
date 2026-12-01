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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class ParseSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final String operation;
    private Pattern regexPattern;
    private final String operationName = this.getConfigString("operation", "normal");
    private final String parseTo;
    private final String firstVariable;
    private final String expectedValue;
    private final String secondVariable;
    private final String parseToVariable;
    private final String variableToParse;

    public ParseSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.operation = this.operationName.toLowerCase();
        this.parseTo = this.getConfigString("parse-to", "");
        this.expectedValue = this.getConfigString("expected-value", "");
        this.parseToVariable = this.getConfigString("parse-to-variable", "");
        this.variableToParse = this.getConfigString("variable-to-parse", "");
        this.firstVariable = this.getConfigString("first-variable", "");
        this.secondVariable = this.getConfigString("second-variable", "");
    }

    @Override
    public void initializeVariables() {
        super.initializeVariables();
        switch (this.operation) {
            case "translate": 
            case "normal": 
            case "append": {
                if (this.expectedValue.isEmpty()) {
                    MagicSpells.error("ParseSpell '" + this.internalName + "' has an invalid expected-value defined!");
                    break;
                }
                if (this.parseToVariable.isEmpty()) {
                    MagicSpells.error("ParseSpell '" + this.internalName + "' has an invalid parse-to-variable defined!");
                    break;
                }
                if (!this.variableToParse.isEmpty() && MagicSpells.getVariableManager().getVariable(this.variableToParse) != null) break;
                MagicSpells.error("ParseSpell '" + this.internalName + "' has an invalid variable-to-parse defined!");
                break;
            }
            case "difference": {
                if (this.firstVariable.isEmpty() || MagicSpells.getVariableManager().getVariable(this.firstVariable) == null) {
                    MagicSpells.error("ParseSpell '" + this.internalName + "' has an invalid first-variable defined!");
                    break;
                }
                if (!this.secondVariable.isEmpty() && MagicSpells.getVariableManager().getVariable(this.secondVariable) != null) break;
                MagicSpells.error("ParseSpell '" + this.internalName + "' has an invalid second-variable defined!");
                break;
            }
            case "regex": 
            case "regexp": {
                if (this.parseTo.isEmpty()) {
                    MagicSpells.error("ParseSpell '" + this.internalName + "' has an invalid parse-to defined!");
                    break;
                }
                this.regexPattern = Pattern.compile(this.expectedValue);
                if (this.parseToVariable.isEmpty()) {
                    MagicSpells.error("ParseSpell '" + this.internalName + "' has an invalid parse-to-variable defined!");
                    break;
                }
                if (!this.variableToParse.isEmpty() && MagicSpells.getVariableManager().getVariable(this.variableToParse) != null) break;
                MagicSpells.error("ParseSpell '" + this.internalName + "' has an invalid variable-to-parse defined!");
                break;
            }
            default: {
                MagicSpells.error("ParseSpell '" + this.internalName + "' has invalid operation defined: " + this.operationName);
            }
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<Player> targetInfo = this.getTargetedPlayer(livingEntity, power);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            Player target = targetInfo.getTarget();
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.parse((LivingEntity)target);
            this.playSpellEffects((Entity)livingEntity, (Entity)target);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.playSpellEffects((Entity)caster, (Entity)target);
        this.parse(target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        this.parse(target);
        return true;
    }

    private void parse(LivingEntity target) {
        if (!(target instanceof Player)) {
            return;
        }
        switch (this.operation) {
            case "translate": 
            case "normal": {
                String receivedValue = MagicSpells.getVariableManager().getStringValue(this.variableToParse, (Player)target);
                if (!receivedValue.equalsIgnoreCase(this.expectedValue) && !this.expectedValue.contains("any")) {
                    return;
                }
                MagicSpells.getVariableManager().set(this.parseToVariable, (Player)target, this.parseTo);
                break;
            }
            case "difference": {
                double primary = MagicSpells.getVariableManager().getValue(this.firstVariable, (Player)target);
                double secondary = MagicSpells.getVariableManager().getValue(this.secondVariable, (Player)target);
                double diff = Math.abs(primary - secondary);
                MagicSpells.getVariableManager().set(this.parseToVariable, (Player)target, diff);
                break;
            }
            case "append": {
                String receivedValue = MagicSpells.getVariableManager().getStringValue(this.variableToParse, (Player)target);
                if (!receivedValue.equalsIgnoreCase(this.expectedValue) && !this.expectedValue.contains("any")) {
                    return;
                }
                receivedValue = receivedValue + this.parseTo;
                MagicSpells.getVariableManager().set(this.parseToVariable, (Player)target, receivedValue);
                break;
            }
            case "regex": 
            case "regexp": {
                String receivedValue = MagicSpells.getVariableManager().getStringValue(this.variableToParse, (Player)target);
                Matcher matcher = this.regexPattern.matcher(receivedValue);
                StringBuilder found = new StringBuilder();
                while (matcher.find()) {
                    if (!this.parseTo.isEmpty()) {
                        found = new StringBuilder(receivedValue.replaceAll(this.regexPattern.pattern(), this.parseTo));
                        break;
                    }
                    found.append(matcher.group());
                }
                MagicSpells.getVariableManager().set(this.parseToVariable, (Player)target, found.toString());
            }
        }
    }
}

