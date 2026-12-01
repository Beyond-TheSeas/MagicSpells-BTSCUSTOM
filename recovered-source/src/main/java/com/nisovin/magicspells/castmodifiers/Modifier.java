/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.castmodifiers;

import catt.snoop.magicspell112.mana.ManaChangeEvent;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.castmodifiers.IModifier;
import com.nisovin.magicspells.castmodifiers.ModifierType;
import com.nisovin.magicspells.events.MagicSpellsGenericPlayerEvent;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.util.RegexUtil;
import java.util.regex.Pattern;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class Modifier
implements IModifier {
    private static final Pattern MODIFIER_STR_FAILED_PATTERN = Pattern.compile("\\$\\$");
    private boolean negated = false;
    private Condition condition;
    private ModifierType type;
    private String modifierVar;
    private float modifierVarFloat;
    private int modifierVarInt;
    private Object customActionData = null;
    String strModifierFailed = null;
    private boolean alertCondition = false;

    public static Modifier factory(String s) {
        Modifier m = new Modifier();
        String[] s1 = RegexUtil.split(MODIFIER_STR_FAILED_PATTERN, s, 0);
        String[] data = s1[0].trim().split(" ", 4);
        if (data.length < 2) {
            return null;
        }
        if (data[0].startsWith("!")) {
            m.negated = true;
            data[0] = data[0].substring(1);
        }
        m.condition = MagicSpells.getConditionManager().getConditionByName(data[0].replace("_", ""));
        if (m.condition == null) {
            return null;
        }
        m.type = Modifier.getTypeByName(data[1]);
        if (m.type == null && data.length > 2) {
            boolean init = m.condition.initialize(data[1]);
            if (!init) {
                return null;
            }
            m.type = Modifier.getTypeByName(data[2]);
            if (data.length > 3) {
                m.modifierVar = data[3];
            }
        } else if (data.length > 2) {
            m.modifierVar = data[2];
        }
        if (m.type == null) {
            return null;
        }
        try {
            if (m.type.usesModifierFloat()) {
                m.modifierVarFloat = Float.parseFloat(m.modifierVar);
            } else if (m.type.usesModifierInt()) {
                m.modifierVarInt = Integer.parseInt(m.modifierVar);
            } else if (m.type.usesCustomData()) {
                m.customActionData = m.type.buildCustomActionData(m.modifierVar);
                if (m.customActionData == null) {
                    return null;
                }
            }
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return null;
        }
        if (s1.length > 1) {
            m.strModifierFailed = s1[1].trim();
        }
        if (m.condition instanceof IModifier) {
            m.alertCondition = true;
        }
        return m;
    }

    @Override
    public boolean apply(SpellCastEvent event) {
        LivingEntity caster = event.getCaster();
        boolean check = this.alertCondition ? ((IModifier)((Object)this.condition)).apply(event) : this.condition.check(caster);
        if (this.negated) {
            check = !check;
        }
        return this.type.apply(event, check, this.modifierVar, this.modifierVarFloat, this.modifierVarInt, this.customActionData);
    }

    @Override
    public boolean apply(ManaChangeEvent event) {
        Player player = event.getPlayer();
        boolean check = this.alertCondition ? ((IModifier)((Object)this.condition)).apply(event) : this.condition.check((LivingEntity)player);
        if (this.negated) {
            check = !check;
        }
        return this.type.apply(event, check, this.modifierVar, this.modifierVarFloat, this.modifierVarInt, this.customActionData);
    }

    @Override
    public boolean apply(SpellTargetEvent event) {
        LivingEntity caster = event.getCaster();
        boolean check = this.alertCondition ? ((IModifier)((Object)this.condition)).apply(event) : this.condition.check(caster, event.getTarget());
        if (this.negated) {
            check = !check;
        }
        return this.type.apply(event, check, this.modifierVar, this.modifierVarFloat, this.modifierVarInt, this.customActionData);
    }

    @Override
    public boolean apply(SpellTargetLocationEvent event) {
        LivingEntity caster = event.getCaster();
        boolean check = this.alertCondition ? ((IModifier)((Object)this.condition)).apply(event) : this.condition.check(caster, event.getTargetLocation());
        if (this.negated) {
            check = !check;
        }
        return this.type.apply(event, check, this.modifierVar, this.modifierVarFloat, this.modifierVarInt, this.customActionData);
    }

    @Override
    public boolean apply(MagicSpellsGenericPlayerEvent event) {
        boolean check = this.condition.check((LivingEntity)event.getPlayer());
        if (this.negated) {
            check = !check;
        }
        return this.type.apply(event, check, this.modifierVar, this.modifierVarFloat, this.modifierVarInt, this.customActionData);
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        boolean check = this.condition.check(livingEntity);
        if (this.negated) {
            boolean bl = check = !check;
        }
        if (!check && this.type == ModifierType.REQUIRED) {
            return false;
        }
        return !check || this.type != ModifierType.DENIED;
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity entity) {
        boolean check = this.condition.check(livingEntity, entity);
        if (this.negated) {
            boolean bl = check = !check;
        }
        if (!check && this.type == ModifierType.REQUIRED) {
            return false;
        }
        return !check || this.type != ModifierType.DENIED;
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        boolean check = this.condition.check(livingEntity, location);
        if (this.negated) {
            boolean bl = check = !check;
        }
        if (!check && this.type == ModifierType.REQUIRED) {
            return false;
        }
        return !check || this.type != ModifierType.DENIED;
    }

    private static ModifierType getTypeByName(String name) {
        return ModifierType.getModifierTypeByName(name);
    }
}

