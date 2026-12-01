/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import catt.snoop.magicspell112.mana.ManaChangeEvent;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.castmodifiers.IModifier;
import com.nisovin.magicspells.castmodifiers.Modifier;
import com.nisovin.magicspells.events.MagicSpellsGenericPlayerEvent;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class MultiCondition
extends Condition
implements IModifier {
    private String configPrefix = "general.modifiers.";
    private List<Modifier> modifiers;
    private PassCondition passCondition = PassCondition.ALL;

    @Override
    public boolean initialize(String var) {
        this.configPrefix = this.configPrefix + var;
        MagicConfig config = MagicSpells.plugin.getMagicConfig();
        if (!config.contains(this.configPrefix) || !config.isSection(this.configPrefix)) {
            return false;
        }
        List<String> modifierStrings = config.getStringList(this.configPrefix + ".checks", null);
        if (modifierStrings == null) {
            return false;
        }
        String passConditionString = config.getString(this.configPrefix + ".pass-condition", "ALL").toUpperCase();
        try {
            this.passCondition = PassCondition.valueOf(passConditionString);
        }
        catch (IllegalArgumentException badPassCondition) {
            MagicSpells.error("Invalid value for \"pass-condition\" of \"" + passConditionString + "\".");
            MagicSpells.error("Defaulting pass-condition to \"ALL\"");
            this.passCondition = PassCondition.ALL;
        }
        this.modifiers = new ArrayList<Modifier>();
        for (String modString : modifierStrings) {
            Modifier m = Modifier.factory(modString);
            if (m != null) {
                this.modifiers.add(m);
                continue;
            }
            MagicSpells.error("Problem in reading predefined modifier: \"" + modString + "\" from \"" + var + '\"');
        }
        if (this.modifiers == null || this.modifiers.isEmpty()) {
            MagicSpells.error("Could not load any modifier checks for predefined modifier \"" + var + '\"');
            return false;
        }
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        int pass = 0;
        int fail = 0;
        for (Modifier m : this.modifiers) {
            boolean check = m.check(target);
            if (check) {
                ++pass;
            } else {
                ++fail;
            }
            if (this.passCondition.shouldContinue(pass, fail)) continue;
            return this.passCondition.hasPassed(pass, fail);
        }
        return this.passCondition.hasPassed(pass, fail);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    @Override
    public boolean apply(SpellCastEvent event) {
        int pass = 0;
        int fail = 0;
        for (Modifier m : this.modifiers) {
            boolean check = m.apply(event);
            if (check) {
                ++pass;
            } else {
                ++fail;
            }
            if (this.passCondition.shouldContinue(pass, fail)) continue;
            return this.passCondition.hasPassed(pass, fail);
        }
        return this.passCondition.hasPassed(pass, fail);
    }

    @Override
    public boolean apply(ManaChangeEvent event) {
        int pass = 0;
        int fail = 0;
        for (Modifier m : this.modifiers) {
            boolean check = m.apply(event);
            if (check) {
                ++pass;
            } else {
                ++fail;
            }
            if (this.passCondition.shouldContinue(pass, fail)) continue;
            return this.passCondition.hasPassed(pass, fail);
        }
        return this.passCondition.hasPassed(pass, fail);
    }

    @Override
    public boolean apply(SpellTargetEvent event) {
        int pass = 0;
        int fail = 0;
        for (Modifier m : this.modifiers) {
            boolean check = m.apply(event);
            if (check) {
                ++pass;
            } else {
                ++fail;
            }
            if (this.passCondition.shouldContinue(pass, fail)) continue;
            return this.passCondition.hasPassed(pass, fail);
        }
        return this.passCondition.hasPassed(pass, fail);
    }

    @Override
    public boolean apply(SpellTargetLocationEvent event) {
        int pass = 0;
        int fail = 0;
        for (Modifier m : this.modifiers) {
            boolean check = m.apply(event);
            if (check) {
                ++pass;
            } else {
                ++fail;
            }
            if (this.passCondition.shouldContinue(pass, fail)) continue;
            return this.passCondition.hasPassed(pass, fail);
        }
        return this.passCondition.hasPassed(pass, fail);
    }

    @Override
    public boolean apply(MagicSpellsGenericPlayerEvent event) {
        int pass = 0;
        int fail = 0;
        for (Modifier m : this.modifiers) {
            boolean check = m.apply(event);
            if (check) {
                ++pass;
            } else {
                ++fail;
            }
            if (this.passCondition.shouldContinue(pass, fail)) continue;
            return this.passCondition.hasPassed(pass, fail);
        }
        return this.passCondition.hasPassed(pass, fail);
    }

    public static enum PassCondition {
        ALL{

            @Override
            public boolean hasPassed(int passes, int fails) {
                return fails == 0;
            }

            @Override
            public boolean shouldContinue(int passes, int fails) {
                return fails == 0;
            }
        }
        ,
        ANY{

            @Override
            public boolean hasPassed(int passes, int fails) {
                return passes > 0;
            }

            @Override
            public boolean shouldContinue(int passes, int fails) {
                return passes == 0;
            }
        }
        ,
        XOR{

            @Override
            public boolean hasPassed(int passes, int fails) {
                return passes == 1;
            }

            @Override
            public boolean shouldContinue(int passes, int fails) {
                return passes <= 1;
            }
        };


        public abstract boolean hasPassed(int var1, int var2);

        public abstract boolean shouldContinue(int var1, int var2);
    }
}

