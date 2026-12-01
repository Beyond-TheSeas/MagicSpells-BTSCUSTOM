/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.castmodifiers;

import catt.snoop.magicspell112.mana.ManaChangeEvent;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsGenericPlayerEvent;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.VariableMod;
import com.nisovin.magicspells.util.managers.VariableManager;
import com.nisovin.magicspells.variables.Variable;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public enum ModifierType {
    REQUIRED(false, false, false, false, new String[]{"required", "require"}){

        @Override
        public boolean apply(SpellCastEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (!check) {
                event.setCancelled(true);
            }
            return check;
        }

        @Override
        public boolean apply(ManaChangeEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (!check) {
                event.setNewAmount(event.getOldAmount());
            }
            return check;
        }

        @Override
        public boolean apply(SpellTargetEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (!check) {
                event.setCancelled(true);
            }
            return check;
        }

        @Override
        public boolean apply(SpellTargetLocationEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (!check) {
                event.setCancelled(true);
            }
            return check;
        }

        @Override
        public boolean apply(MagicSpellsGenericPlayerEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (!check) {
                event.setCancelled(true);
            }
            return check;
        }
    }
    ,
    DENIED(false, false, false, false, new String[]{"denied", "deny"}){

        @Override
        public boolean apply(SpellCastEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                event.setCancelled(true);
            }
            return !check;
        }

        @Override
        public boolean apply(ManaChangeEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                event.setNewAmount(event.getOldAmount());
            }
            return !check;
        }

        @Override
        public boolean apply(SpellTargetEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                event.setCancelled(true);
            }
            return !check;
        }

        @Override
        public boolean apply(SpellTargetLocationEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                event.setCancelled(true);
            }
            return !check;
        }

        @Override
        public boolean apply(MagicSpellsGenericPlayerEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                event.setCancelled(true);
            }
            return !check;
        }
    }
    ,
    POWER(false, true, false, false, new String[]{"power", "empower", "multiply"}){

        @Override
        public boolean apply(SpellCastEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                event.increasePower(modifierVarFloat);
            }
            return true;
        }

        @Override
        public boolean apply(ManaChangeEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                int gain = event.getNewAmount() - event.getOldAmount();
                gain = Math.round((float)gain * modifierVarFloat);
                int newAmt = event.getOldAmount() + gain;
                if (newAmt > event.getMaxMana()) {
                    newAmt = event.getMaxMana();
                }
                event.setNewAmount(newAmt);
            }
            return true;
        }

        @Override
        public boolean apply(SpellTargetEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                event.increasePower(modifierVarFloat);
            }
            return true;
        }

        @Override
        public boolean apply(SpellTargetLocationEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }

        @Override
        public boolean apply(MagicSpellsGenericPlayerEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }
    }
    ,
    ADD_POWER(false, true, false, false, new String[]{"addpower", "add"}){

        @Override
        public boolean apply(SpellCastEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                event.setPower(event.getPower() + modifierVarFloat);
            }
            return true;
        }

        @Override
        public boolean apply(ManaChangeEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                int newAmt = event.getNewAmount() + (int)modifierVarFloat;
                if (newAmt > event.getMaxMana()) {
                    newAmt = event.getMaxMana();
                }
                if (newAmt < 0) {
                    newAmt = 0;
                }
                event.setNewAmount(newAmt);
            }
            return true;
        }

        @Override
        public boolean apply(SpellTargetEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                event.setPower(event.getPower() + modifierVarFloat);
            }
            return true;
        }

        @Override
        public boolean apply(SpellTargetLocationEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }

        @Override
        public boolean apply(MagicSpellsGenericPlayerEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }
    }
    ,
    COOLDOWN(false, true, false, false, new String[]{"cooldown"}){

        @Override
        public boolean apply(SpellCastEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                event.setCooldown(modifierVarFloat);
            }
            return true;
        }

        @Override
        public boolean apply(ManaChangeEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }

        @Override
        public boolean apply(SpellTargetEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }

        @Override
        public boolean apply(SpellTargetLocationEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }

        @Override
        public boolean apply(MagicSpellsGenericPlayerEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }
    }
    ,
    REAGENTS(false, true, false, false, new String[]{"reagents"}){

        @Override
        public boolean apply(SpellCastEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                event.setReagents(event.getReagents().multiply(modifierVarFloat));
            }
            return true;
        }

        @Override
        public boolean apply(ManaChangeEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }

        @Override
        public boolean apply(SpellTargetEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }

        @Override
        public boolean apply(SpellTargetLocationEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }

        @Override
        public boolean apply(MagicSpellsGenericPlayerEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }
    }
    ,
    CAST_TIME(false, false, true, false, new String[]{"casttime"}){

        @Override
        public boolean apply(SpellCastEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                event.setCastTime(modifierVarInt);
            }
            return true;
        }

        @Override
        public boolean apply(ManaChangeEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }

        @Override
        public boolean apply(SpellTargetEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }

        @Override
        public boolean apply(SpellTargetLocationEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }

        @Override
        public boolean apply(MagicSpellsGenericPlayerEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return true;
        }
    }
    ,
    STOP(false, false, false, false, new String[]{"stop"}){

        @Override
        public boolean apply(SpellCastEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return !check;
        }

        @Override
        public boolean apply(ManaChangeEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return !check;
        }

        @Override
        public boolean apply(SpellTargetEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return !check;
        }

        @Override
        public boolean apply(SpellTargetLocationEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return !check;
        }

        @Override
        public boolean apply(MagicSpellsGenericPlayerEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return !check;
        }
    }
    ,
    CONTINUE(false, false, false, false, new String[]{"continue"}){

        @Override
        public boolean apply(SpellCastEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return check;
        }

        @Override
        public boolean apply(ManaChangeEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return check;
        }

        @Override
        public boolean apply(SpellTargetEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return check;
        }

        @Override
        public boolean apply(SpellTargetLocationEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return check;
        }

        @Override
        public boolean apply(MagicSpellsGenericPlayerEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            return check;
        }
    }
    ,
    CAST(true, false, false, false, new String[]{"cast"}){

        @Override
        public boolean apply(SpellCastEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            Spell spell;
            if (check && (spell = MagicSpells.getSpellByInternalName(modifierVar)) != null) {
                spell.cast(event.getCaster(), event.getPower(), event.getSpellArgs());
            }
            return true;
        }

        @Override
        public boolean apply(ManaChangeEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            Spell spell;
            if (check && (spell = MagicSpells.getSpellByInternalName(modifierVar)) != null) {
                spell.cast((LivingEntity)event.getPlayer(), 1.0f, null);
            }
            return true;
        }

        @Override
        public boolean apply(SpellTargetEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            Spell spell;
            if (check && (spell = MagicSpells.getSpellByInternalName(modifierVar)) != null) {
                spell.cast(event.getCaster(), 1.0f, null);
            }
            return true;
        }

        @Override
        public boolean apply(SpellTargetLocationEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            Spell spell;
            if (check && (spell = MagicSpells.getSpellByInternalName(modifierVar)) instanceof TargetedLocationSpell) {
                ((TargetedLocationSpell)((Object)spell)).castAtLocation(event.getCaster(), event.getTargetLocation(), 1.0f);
            }
            return true;
        }

        @Override
        public boolean apply(MagicSpellsGenericPlayerEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            Spell spell;
            if (check && (spell = MagicSpells.getSpellByInternalName(modifierVar)) != null) {
                spell.cast((LivingEntity)event.getPlayer(), 1.0f, null);
            }
            return true;
        }
    }
    ,
    CAST_INSTEAD(true, false, false, false, new String[]{"castinstead"}){

        @Override
        public boolean apply(SpellCastEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                Spell spell = MagicSpells.getSpellByInternalName(modifierVar);
                if (spell != null) {
                    spell.cast(event.getCaster(), event.getPower(), event.getSpellArgs());
                }
                event.setCancelled(true);
            }
            return true;
        }

        @Override
        public boolean apply(ManaChangeEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            Spell spell;
            if (check && (spell = MagicSpells.getSpellByInternalName(modifierVar)) != null) {
                spell.cast((LivingEntity)event.getPlayer(), 1.0f, null);
            }
            return true;
        }

        @Override
        public boolean apply(SpellTargetEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            Spell spell;
            if (check && (spell = MagicSpells.getSpellByInternalName(modifierVar)) != null) {
                if (spell instanceof TargetedEntitySpell) {
                    ((TargetedEntitySpell)((Object)spell)).castAtEntity(event.getCaster(), event.getTarget(), 1.0f);
                } else {
                    spell.castSpell(event.getCaster(), Spell.SpellCastState.NORMAL, 1.0f, null);
                }
            }
            return true;
        }

        @Override
        public boolean apply(SpellTargetLocationEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            Spell spell;
            if (check && (spell = MagicSpells.getSpellByInternalName(modifierVar)) instanceof TargetedLocationSpell) {
                ((TargetedLocationSpell)((Object)spell)).castAtLocation(event.getCaster(), event.getTargetLocation(), 1.0f);
                event.setCancelled(true);
            }
            return true;
        }

        @Override
        public boolean apply(MagicSpellsGenericPlayerEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            Spell spell;
            if (check && (spell = MagicSpells.getSpellByInternalName(modifierVar)) != null) {
                spell.cast((LivingEntity)event.getPlayer(), 1.0f, null);
            }
            return true;
        }
    }
    ,
    VARIABLE_MODIFY(false, false, false, true, new String[]{"variable"}){

        private void modifyVariable(String variableName, VariableMod.VariableOwner modifiedVariableOwner, Player caster, Player targetPlayer, VariableMod.Operation op, double amount) {
            Player owner = modifiedVariableOwner == VariableMod.VariableOwner.CASTER ? caster : targetPlayer;
            VariableManager variableManager = MagicSpells.getVariableManager();
            variableManager.set(variableName, owner, op.applyTo(variableManager.getValue(variableName, owner), amount));
        }

        boolean isDataOk(CustomData data, Player caster, Player target) {
            boolean needsTarget = data.modifiedVariableOwner == VariableMod.VariableOwner.TARGET || data.mod.getVariableOwner() == VariableMod.VariableOwner.TARGET && !data.mod.isConstantValue();
            return !needsTarget || target != null;
        }

        @Override
        public boolean apply(SpellCastEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            CustomData data;
            if (!(event.getCaster() instanceof Player)) {
                return false;
            }
            if (check && this.isDataOk(data = (CustomData)customData, (Player)event.getCaster(), null)) {
                double amount = data.mod.getValue((Player)event.getCaster(), null);
                this.modifyVariable(data.modifiedVariableName, data.modifiedVariableOwner, (Player)event.getCaster(), null, data.mod.getOperation(), amount);
            }
            return true;
        }

        @Override
        public boolean apply(ManaChangeEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            CustomData data;
            if (check && this.isDataOk(data = (CustomData)customData, event.getPlayer(), null)) {
                double amount = data.mod.getValue(event.getPlayer(), null);
                this.modifyVariable(data.modifiedVariableName, data.modifiedVariableOwner, event.getPlayer(), null, data.mod.getOperation(), amount);
            }
            return true;
        }

        @Override
        public boolean apply(SpellTargetEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (!(event.getCaster() instanceof Player)) {
                return false;
            }
            if (check) {
                Player targetPlayer;
                CustomData data = (CustomData)customData;
                Player player = targetPlayer = event.getTarget() instanceof Player ? (Player)event.getTarget() : null;
                if (this.isDataOk(data, (Player)event.getCaster(), targetPlayer)) {
                    double amount = data.mod.getValue((Player)event.getCaster(), targetPlayer);
                    this.modifyVariable(data.modifiedVariableName, data.modifiedVariableOwner, (Player)event.getCaster(), targetPlayer, data.mod.getOperation(), amount);
                }
            }
            return true;
        }

        @Override
        public boolean apply(SpellTargetLocationEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            CustomData data;
            if (!(event.getCaster() instanceof Player)) {
                return false;
            }
            if (check && this.isDataOk(data = (CustomData)customData, (Player)event.getCaster(), null)) {
                double amount = data.mod.getValue((Player)event.getCaster(), null);
                this.modifyVariable(data.modifiedVariableName, data.modifiedVariableOwner, (Player)event.getCaster(), null, data.mod.getOperation(), amount);
            }
            return true;
        }

        @Override
        public boolean apply(MagicSpellsGenericPlayerEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            CustomData data;
            if (check && this.isDataOk(data = (CustomData)customData, event.getPlayer(), null)) {
                double amount = data.mod.getValue(event.getPlayer(), null);
                this.modifyVariable(data.modifiedVariableName, data.modifiedVariableOwner, event.getPlayer(), null, data.mod.getOperation(), amount);
            }
            return true;
        }

        @Override
        public Object buildCustomActionData(String text) {
            String modifiedVariableName;
            VariableMod.VariableOwner modifiedVariableOwner;
            String[] splits = text.split(";");
            String modifiedVariableData = splits[0];
            if (modifiedVariableData.contains(":")) {
                String[] modifiedVariableSplits = modifiedVariableData.split(":");
                modifiedVariableOwner = modifiedVariableSplits[0].equalsIgnoreCase("target") ? VariableMod.VariableOwner.TARGET : VariableMod.VariableOwner.CASTER;
                modifiedVariableName = modifiedVariableSplits[1];
            } else {
                modifiedVariableOwner = VariableMod.VariableOwner.CASTER;
                modifiedVariableName = modifiedVariableData;
            }
            VariableMod variableModifier = new VariableMod(splits[1]);
            CustomData ret = new CustomData();
            ret.mod = variableModifier;
            ret.modifiedVariableName = modifiedVariableName;
            ret.modifiedVariableOwner = modifiedVariableOwner;
            return ret;
        }

        class CustomData {
            public VariableMod.VariableOwner modifiedVariableOwner;
            public String modifiedVariableName;
            public VariableMod mod;

            CustomData() {
            }
        }
    }
    ,
    STRING(false, false, false, true, new String[]{"string"}){

        private void setVariable(Player player, CustomData customData) {
            customData.variable.parseAndSet(player, customData.value);
        }

        @Override
        public boolean apply(SpellCastEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (!(event.getCaster() instanceof Player)) {
                return false;
            }
            if (check) {
                this.setVariable((Player)event.getCaster(), (CustomData)customData);
            }
            return true;
        }

        @Override
        public boolean apply(ManaChangeEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                this.setVariable(event.getPlayer(), (CustomData)customData);
            }
            return true;
        }

        @Override
        public boolean apply(SpellTargetEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (!(event.getCaster() instanceof Player)) {
                return false;
            }
            if (check) {
                this.setVariable((Player)event.getCaster(), (CustomData)customData);
            }
            return true;
        }

        @Override
        public boolean apply(SpellTargetLocationEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (!(event.getCaster() instanceof Player)) {
                return false;
            }
            if (check) {
                this.setVariable((Player)event.getCaster(), (CustomData)customData);
            }
            return true;
        }

        @Override
        public boolean apply(MagicSpellsGenericPlayerEvent event, boolean check, String modifierVar, float modifierVarFloat, int modifierVarInt, Object customData) {
            if (check) {
                this.setVariable(event.getPlayer(), (CustomData)customData);
            }
            return true;
        }

        @Override
        public Object buildCustomActionData(String text) {
            if (text == null || text.trim().isEmpty() || !text.contains(" ")) {
                throw new IllegalArgumentException("action \"string\" requires arguments.");
            }
            String[] splits = text.split(" ", 2);
            Variable variable = MagicSpells.getVariableManager().getVariable(splits[0]);
            if (variable == null) {
                throw new IllegalArgumentException(splits[0] + " is not a defined variable!");
            }
            CustomData ret = new CustomData();
            ret.variable = variable;
            ret.value = splits[1];
            return ret;
        }

        class CustomData {
            public Variable variable;
            public String value;

            CustomData() {
            }
        }
    };

    private final String[] keys;
    private static boolean initialized;
    private final boolean usesCustomData;
    private final boolean usesModifierVar;
    private final boolean usesModifierVarFloat;
    private final boolean usesModifierVarInt;
    static Map<String, ModifierType> nameMap;

    private ModifierType(boolean usesModVarString, boolean usesModVarFloat, boolean usesModVarInt, boolean usesCustomData, String ... keys2) {
        this.keys = keys2;
        this.usesCustomData = usesCustomData;
        this.usesModifierVar = usesModVarString;
        this.usesModifierVarFloat = usesModVarFloat;
        this.usesModifierVarInt = usesModVarInt;
    }

    public boolean usesCustomData() {
        return this.usesCustomData;
    }

    public boolean usesModifierString() {
        return this.usesModifierVar;
    }

    public boolean usesModifierFloat() {
        return this.usesModifierVarFloat;
    }

    public boolean usesModifierInt() {
        return this.usesModifierVarInt;
    }

    public abstract boolean apply(SpellCastEvent var1, boolean var2, String var3, float var4, int var5, Object var6);

    public abstract boolean apply(ManaChangeEvent var1, boolean var2, String var3, float var4, int var5, Object var6);

    public abstract boolean apply(SpellTargetEvent var1, boolean var2, String var3, float var4, int var5, Object var6);

    public abstract boolean apply(SpellTargetLocationEvent var1, boolean var2, String var3, float var4, int var5, Object var6);

    public abstract boolean apply(MagicSpellsGenericPlayerEvent var1, boolean var2, String var3, float var4, int var5, Object var6);

    public Object buildCustomActionData(String text) {
        return null;
    }

    static void initialize() {
        nameMap = new HashMap<String, ModifierType>();
        for (ModifierType type : ModifierType.values()) {
            for (String key : type.keys) {
                nameMap.put(key.toLowerCase(), type);
            }
        }
        initialized = true;
    }

    public static ModifierType getModifierTypeByName(String name) {
        if (!initialized) {
            ModifierType.initialize();
        }
        return nameMap.get(name.toLowerCase());
    }

    static {
        initialized = false;
    }
}

