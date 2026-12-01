/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellCastedEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.CastUtil;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class Subspell {
    private static final Random random = new Random();
    private Spell spell;
    private final String spellName;
    private CastUtil.CastMode mode = CastUtil.CastMode.PARTIAL;
    private int delay = 0;
    private float subPower = 1.0f;
    private double chance = -1.0;
    private boolean isTargetedEntity = false;
    private boolean isTargetedLocation = false;
    private boolean isTargetedEntityFromLocation = false;

    public Subspell(String data) {
        String[] split = data.split("\\(", 2);
        this.spellName = split[0].trim();
        if (split.length > 1) {
            String[] args2;
            split[1] = split[1].trim();
            if (split[1].endsWith(")")) {
                split[1] = split[1].substring(0, split[1].length() - 1);
            }
            for (String arg : args2 = Util.splitParams(split[1])) {
                String[] castArguments;
                if (!arg.contains("=")) continue;
                block19: for (String castArgument : castArguments = arg.split(";")) {
                    String[] keyValue = castArgument.split("=");
                    switch (keyValue[0].toLowerCase()) {
                        case "mode": {
                            this.mode = Util.getCastMode(keyValue[1]);
                            continue block19;
                        }
                        case "power": {
                            try {
                                this.subPower = Float.parseFloat(keyValue[1]);
                            }
                            catch (NumberFormatException e) {
                                DebugHandler.debugNumberFormat(e);
                            }
                            continue block19;
                        }
                        case "delay": {
                            try {
                                this.delay = Integer.parseInt(keyValue[1]);
                            }
                            catch (NumberFormatException e) {
                                DebugHandler.debugNumberFormat(e);
                            }
                            continue block19;
                        }
                        case "chance": {
                            try {
                                this.chance = Double.parseDouble(keyValue[1]) / 100.0;
                                continue block19;
                            }
                            catch (NumberFormatException e) {
                                DebugHandler.debugNumberFormat(e);
                            }
                        }
                    }
                }
            }
        }
    }

    public boolean process() {
        this.spell = MagicSpells.getSpellByInternalName(this.spellName);
        if (this.spell != null) {
            this.isTargetedEntity = this.spell instanceof TargetedEntitySpell;
            this.isTargetedLocation = this.spell instanceof TargetedLocationSpell;
            this.isTargetedEntityFromLocation = this.spell instanceof TargetedEntityFromLocationSpell;
        }
        return this.spell != null;
    }

    public Spell getSpell() {
        return this.spell;
    }

    public boolean isTargetedEntitySpell() {
        return this.isTargetedEntity;
    }

    public boolean isTargetedLocationSpell() {
        return this.isTargetedLocation;
    }

    public boolean isTargetedEntityFromLocationSpell() {
        return this.isTargetedEntityFromLocation;
    }

    public Spell.PostCastAction cast(LivingEntity livingEntity, float power) {
        if (this.chance > 0.0 && this.chance < 1.0 && random.nextDouble() > this.chance) {
            return Spell.PostCastAction.ALREADY_HANDLED;
        }
        if (this.delay <= 0) {
            return this.castReal(livingEntity, power);
        }
        MagicSpells.scheduleDelayedTask(() -> this.castReal(livingEntity, power), this.delay);
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private Spell.PostCastAction castReal(LivingEntity livingEntity, float power) {
        if ((this.mode == CastUtil.CastMode.HARD || this.mode == CastUtil.CastMode.FULL) && livingEntity != null) {
            return this.spell.cast((LivingEntity)livingEntity, (float)(power * this.subPower), null).action;
        }
        if (this.mode == CastUtil.CastMode.PARTIAL) {
            SpellCastEvent event = new SpellCastEvent(this.spell, livingEntity, Spell.SpellCastState.NORMAL, power * this.subPower, null, 0.0f, null, 0);
            EventUtil.call(event);
            if (!event.isCancelled() && event.getSpellCastState() == Spell.SpellCastState.NORMAL) {
                Spell.PostCastAction act = this.spell.castSpell(livingEntity, Spell.SpellCastState.NORMAL, event.getPower(), null);
                EventUtil.call(new SpellCastedEvent(this.spell, livingEntity, Spell.SpellCastState.NORMAL, event.getPower(), null, 0.0f, null, act));
                return act;
            }
            return Spell.PostCastAction.ALREADY_HANDLED;
        }
        return this.spell.castSpell(livingEntity, Spell.SpellCastState.NORMAL, power * this.subPower, null);
    }

    public boolean castAtEntity(LivingEntity livingEntity, LivingEntity target, float power) {
        if (this.delay <= 0) {
            return this.castAtEntityReal(livingEntity, target, power);
        }
        MagicSpells.scheduleDelayedTask(() -> this.castAtEntityReal(livingEntity, target, power), this.delay);
        return true;
    }

    private boolean castAtEntityReal(LivingEntity livingEntity, LivingEntity target, float power) {
        boolean ret = false;
        if (!this.isTargetedEntity) {
            if (this.isTargetedLocation) {
                this.castAtLocationReal(livingEntity, target.getLocation(), power);
            }
            return false;
        }
        if (this.mode == CastUtil.CastMode.HARD && livingEntity != null) {
            Spell.SpellCastResult result = this.spell.cast(livingEntity, power, null);
            return result.state == Spell.SpellCastState.NORMAL && result.action == Spell.PostCastAction.HANDLE_NORMALLY;
        }
        if (this.mode == CastUtil.CastMode.FULL && livingEntity != null) {
            boolean success = false;
            SpellCastEvent spellCast = this.spell.preCast(livingEntity, power * this.subPower, null);
            SpellTargetEvent spellTarget = new SpellTargetEvent(this.spell, livingEntity, target, power);
            EventUtil.call(spellTarget);
            if (!spellTarget.isCancelled() && spellCast != null && spellCast.getSpellCastState() == Spell.SpellCastState.NORMAL) {
                success = ((TargetedEntitySpell)((Object)this.spell)).castAtEntity(livingEntity, target, spellCast.getPower());
                this.spell.postCast(spellCast, success ? Spell.PostCastAction.HANDLE_NORMALLY : Spell.PostCastAction.ALREADY_HANDLED);
            }
            return success;
        }
        if (this.mode == CastUtil.CastMode.PARTIAL) {
            SpellCastEvent event = new SpellCastEvent(this.spell, livingEntity, Spell.SpellCastState.NORMAL, power * this.subPower, null, 0.0f, null, 0);
            SpellTargetEvent spellTarget = new SpellTargetEvent(this.spell, livingEntity, target, power);
            EventUtil.call(spellTarget);
            EventUtil.call(event);
            if (!spellTarget.isCancelled() && !event.isCancelled() && event.getSpellCastState() == Spell.SpellCastState.NORMAL && (ret = livingEntity != null ? ((TargetedEntitySpell)((Object)this.spell)).castAtEntity(livingEntity, target, event.getPower()) : ((TargetedEntitySpell)((Object)this.spell)).castAtEntity(target, event.getPower()))) {
                EventUtil.call(new SpellCastedEvent(this.spell, livingEntity, Spell.SpellCastState.NORMAL, event.getPower(), null, 0.0f, null, Spell.PostCastAction.HANDLE_NORMALLY));
            }
        } else {
            ret = livingEntity != null ? ((TargetedEntitySpell)((Object)this.spell)).castAtEntity(livingEntity, target, power * this.subPower) : ((TargetedEntitySpell)((Object)this.spell)).castAtEntity(target, power * this.subPower);
        }
        return ret;
    }

    public boolean castAtLocation(LivingEntity livingEntity, Location target, float power) {
        if (this.delay <= 0) {
            return this.castAtLocationReal(livingEntity, target, power);
        }
        MagicSpells.scheduleDelayedTask(() -> this.castAtLocationReal(livingEntity, target, power), this.delay);
        return true;
    }

    private boolean castAtLocationReal(LivingEntity livingEntity, Location target, float power) {
        boolean ret = false;
        if (!this.isTargetedLocation) {
            return false;
        }
        if (this.mode == CastUtil.CastMode.HARD && livingEntity != null) {
            Spell.SpellCastResult result = this.spell.cast(livingEntity, power, null);
            return result.state == Spell.SpellCastState.NORMAL && result.action == Spell.PostCastAction.HANDLE_NORMALLY;
        }
        if (this.mode == CastUtil.CastMode.FULL && livingEntity != null) {
            boolean success = false;
            SpellCastEvent spellCast = this.spell.preCast(livingEntity, power * this.subPower, null);
            SpellTargetLocationEvent spellLocation = new SpellTargetLocationEvent(this.spell, livingEntity, target, power);
            EventUtil.call(spellLocation);
            if (!spellLocation.isCancelled() && spellCast != null && spellCast.getSpellCastState() == Spell.SpellCastState.NORMAL) {
                success = ((TargetedLocationSpell)((Object)this.spell)).castAtLocation(livingEntity, target, spellCast.getPower());
                this.spell.postCast(spellCast, success ? Spell.PostCastAction.HANDLE_NORMALLY : Spell.PostCastAction.ALREADY_HANDLED);
            }
            return success;
        }
        if (this.mode == CastUtil.CastMode.PARTIAL) {
            SpellCastEvent event = new SpellCastEvent(this.spell, livingEntity, Spell.SpellCastState.NORMAL, power * this.subPower, null, 0.0f, null, 0);
            SpellTargetLocationEvent spellLocation = new SpellTargetLocationEvent(this.spell, livingEntity, target, power);
            EventUtil.call(spellLocation);
            EventUtil.call(event);
            if (!spellLocation.isCancelled() && !event.isCancelled() && event.getSpellCastState() == Spell.SpellCastState.NORMAL && (ret = livingEntity != null ? ((TargetedLocationSpell)((Object)this.spell)).castAtLocation(livingEntity, target, event.getPower()) : ((TargetedLocationSpell)((Object)this.spell)).castAtLocation(target, event.getPower()))) {
                EventUtil.call(new SpellCastedEvent(this.spell, livingEntity, Spell.SpellCastState.NORMAL, event.getPower(), null, 0.0f, null, Spell.PostCastAction.HANDLE_NORMALLY));
            }
        } else {
            ret = livingEntity != null ? ((TargetedLocationSpell)((Object)this.spell)).castAtLocation(livingEntity, target, power * this.subPower) : ((TargetedLocationSpell)((Object)this.spell)).castAtLocation(target, power * this.subPower);
        }
        return ret;
    }

    public boolean castAtEntityFromLocation(LivingEntity livingEntity, Location from, LivingEntity target, float power) {
        if (this.delay <= 0) {
            return this.castAtEntityFromLocationReal(livingEntity, from, target, power);
        }
        MagicSpells.scheduleDelayedTask(() -> this.castAtEntityFromLocationReal(livingEntity, from, target, power), this.delay);
        return true;
    }

    private boolean castAtEntityFromLocationReal(LivingEntity livingEntity, Location from, LivingEntity target, float power) {
        boolean ret = false;
        if (!this.isTargetedEntityFromLocation) {
            return false;
        }
        if (this.mode == CastUtil.CastMode.HARD && livingEntity != null) {
            Spell.SpellCastResult result = this.spell.cast(livingEntity, power, MagicSpells.NULL_ARGS);
            return result.state == Spell.SpellCastState.NORMAL && result.action == Spell.PostCastAction.HANDLE_NORMALLY;
        }
        if (this.mode == CastUtil.CastMode.FULL && livingEntity != null) {
            boolean success = false;
            SpellCastEvent spellCast = this.spell.preCast(livingEntity, power * this.subPower, MagicSpells.NULL_ARGS);
            SpellTargetEvent spellTarget = new SpellTargetEvent(this.spell, livingEntity, target, power);
            SpellTargetLocationEvent spellLocation = new SpellTargetLocationEvent(this.spell, livingEntity, from, power);
            EventUtil.call(spellLocation);
            EventUtil.call(spellTarget);
            if (!spellLocation.isCancelled() && !spellTarget.isCancelled() && spellCast != null && spellCast.getSpellCastState() == Spell.SpellCastState.NORMAL) {
                success = ((TargetedEntityFromLocationSpell)((Object)this.spell)).castAtEntityFromLocation(livingEntity, from, target, spellCast.getPower());
                this.spell.postCast(spellCast, success ? Spell.PostCastAction.HANDLE_NORMALLY : Spell.PostCastAction.ALREADY_HANDLED);
            }
            return success;
        }
        if (this.mode == CastUtil.CastMode.PARTIAL) {
            SpellCastEvent event = new SpellCastEvent(this.spell, livingEntity, Spell.SpellCastState.NORMAL, power * this.subPower, null, 0.0f, null, 0);
            SpellTargetEvent spellTarget = new SpellTargetEvent(this.spell, livingEntity, target, power);
            SpellTargetLocationEvent spellLocation = new SpellTargetLocationEvent(this.spell, livingEntity, from, power);
            EventUtil.call(spellLocation);
            EventUtil.call(spellTarget);
            EventUtil.call(event);
            if (!spellLocation.isCancelled() && !spellTarget.isCancelled() && !event.isCancelled() && event.getSpellCastState() == Spell.SpellCastState.NORMAL && (ret = livingEntity != null ? ((TargetedEntityFromLocationSpell)((Object)this.spell)).castAtEntityFromLocation(livingEntity, from, target, event.getPower()) : ((TargetedEntityFromLocationSpell)((Object)this.spell)).castAtEntityFromLocation(from, target, event.getPower()))) {
                EventUtil.call(new SpellCastedEvent(this.spell, livingEntity, Spell.SpellCastState.NORMAL, event.getPower(), null, 0.0f, null, Spell.PostCastAction.HANDLE_NORMALLY));
            }
        } else {
            ret = livingEntity != null ? ((TargetedEntityFromLocationSpell)((Object)this.spell)).castAtEntityFromLocation(livingEntity, from, target, power * this.subPower) : ((TargetedEntityFromLocationSpell)((Object)this.spell)).castAtEntityFromLocation(from, target, power * this.subPower);
        }
        return ret;
    }
}

