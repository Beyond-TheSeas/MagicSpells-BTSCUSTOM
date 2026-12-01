/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.spells.targeted.DotSpell;
import com.nisovin.magicspells.spells.targeted.LevitateSpell;
import com.nisovin.magicspells.spells.targeted.OrbitSpell;
import com.nisovin.magicspells.spells.targeted.SilenceSpell;
import com.nisovin.magicspells.spells.targeted.StunSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.ValidTargetChecker;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class CleanseSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private ValidTargetChecker checker;
    private final List<String> toCleanse = this.getConfigStringList("remove", Arrays.asList("fire", "hunger", "poison", "wither"));
    private final List<DotSpell> dotSpells = new ArrayList<DotSpell>();
    private final List<StunSpell> stunSpells = new ArrayList<StunSpell>();
    private final List<BuffSpell> buffSpells = new ArrayList<BuffSpell>();
    private final List<OrbitSpell> orbitSpells = new ArrayList<OrbitSpell>();
    private final List<SilenceSpell> silenceSpells = new ArrayList<SilenceSpell>();
    private final List<LevitateSpell> levitateSpells = new ArrayList<LevitateSpell>();
    private final List<PotionEffectType> potionEffectTypes = new ArrayList<PotionEffectType>();
    private boolean fire = false;

    public CleanseSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        for (String s : this.toCleanse) {
            Object spell;
            if (s.equalsIgnoreCase("fire")) {
                this.fire = true;
                continue;
            }
            if (s.startsWith("buff:")) {
                if (s.replace("buff:", "").equalsIgnoreCase("*")) {
                    for (Spell spell2 : MagicSpells.getSpellsOrdered()) {
                        if (!(spell2 instanceof BuffSpell)) continue;
                        this.buffSpells.add((BuffSpell)spell2);
                    }
                    continue;
                }
                spell = MagicSpells.getSpellByInternalName(s.replace("buff:", ""));
                if (!(spell instanceof BuffSpell)) continue;
                this.buffSpells.add((BuffSpell)spell);
                continue;
            }
            if (s.startsWith("dot:")) {
                if (s.replace("dot:", "").equalsIgnoreCase("*")) {
                    for (Spell spell2 : MagicSpells.getSpellsOrdered()) {
                        if (!(spell2 instanceof DotSpell)) continue;
                        this.dotSpells.add((DotSpell)spell2);
                    }
                    continue;
                }
                spell = MagicSpells.getSpellByInternalName(s.replace("dot:", ""));
                if (!(spell instanceof DotSpell)) continue;
                this.dotSpells.add((DotSpell)spell);
                continue;
            }
            if (s.startsWith("stun:")) {
                if (s.replace("stun:", "").equalsIgnoreCase("*")) {
                    for (Spell spell2 : MagicSpells.getSpellsOrdered()) {
                        if (!(spell2 instanceof StunSpell)) continue;
                        this.stunSpells.add((StunSpell)spell2);
                    }
                    continue;
                }
                spell = MagicSpells.getSpellByInternalName(s.replace("stun:", ""));
                if (!(spell instanceof StunSpell)) continue;
                this.stunSpells.add((StunSpell)spell);
                continue;
            }
            if (s.startsWith("orbit:")) {
                if (s.replace("orbit:", "").equalsIgnoreCase("*")) {
                    for (Spell spell2 : MagicSpells.getSpellsOrdered()) {
                        if (!(spell2 instanceof OrbitSpell)) continue;
                        this.orbitSpells.add((OrbitSpell)spell2);
                    }
                    continue;
                }
                spell = MagicSpells.getSpellByInternalName(s.replace("orbit:", ""));
                if (!(spell instanceof OrbitSpell)) continue;
                this.orbitSpells.add((OrbitSpell)spell);
                continue;
            }
            if (s.startsWith("silence:")) {
                if (s.replace("silence:", "").equalsIgnoreCase("*")) {
                    for (Spell spell2 : MagicSpells.getSpellsOrdered()) {
                        if (!(spell2 instanceof SilenceSpell)) continue;
                        this.silenceSpells.add((SilenceSpell)spell2);
                    }
                    continue;
                }
                spell = MagicSpells.getSpellByInternalName(s.replace("silence:", ""));
                if (!(spell instanceof SilenceSpell)) continue;
                this.silenceSpells.add((SilenceSpell)spell);
                continue;
            }
            if (s.startsWith("levitate:")) {
                if (s.replace("levitate:", "").equalsIgnoreCase("*")) {
                    for (Spell spell2 : MagicSpells.getSpellsOrdered()) {
                        if (!(spell2 instanceof LevitateSpell)) continue;
                        this.levitateSpells.add((LevitateSpell)spell2);
                    }
                    continue;
                }
                spell = MagicSpells.getSpellByInternalName(s.replace("levitate:", ""));
                if (!(spell instanceof LevitateSpell)) continue;
                this.levitateSpells.add((LevitateSpell)spell);
                continue;
            }
            PotionEffectType type = Util.getPotionEffectType(s);
            if (type == null) continue;
            this.potionEffectTypes.add(type);
        }
        this.checker = entity -> {
            if (this.fire && entity.getFireTicks() > 0) {
                return true;
            }
            for (PotionEffectType potionEffectType : this.potionEffectTypes) {
                if (!entity.hasPotionEffect(potionEffectType)) continue;
                return true;
            }
            for (BuffSpell buffSpell : this.buffSpells) {
                if (!buffSpell.isActive(entity)) continue;
                return true;
            }
            for (DotSpell dotSpell : this.dotSpells) {
                if (!dotSpell.isActive(entity)) continue;
                return true;
            }
            for (StunSpell stunSpell : this.stunSpells) {
                if (!stunSpell.isStunned(entity)) continue;
                return true;
            }
            for (OrbitSpell orbitSpell : this.orbitSpells) {
                if (!orbitSpell.hasOrbit(entity)) continue;
                return true;
            }
            for (SilenceSpell silenceSpell : this.silenceSpells) {
                if (!silenceSpell.isSilenced(entity)) continue;
                return true;
            }
            for (LevitateSpell levitateSpell : this.levitateSpells) {
                if (!levitateSpell.isBeingLevitated(entity)) continue;
                return true;
            }
            return false;
        };
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power, this.checker);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.cleanse(livingEntity, target.getTarget());
            this.sendMessages(livingEntity, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        this.cleanse(caster, target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.cleanse(null, target);
        return true;
    }

    @Override
    public ValidTargetChecker getValidTargetChecker() {
        return this.checker;
    }

    private void cleanse(LivingEntity caster, LivingEntity target) {
        if (this.fire) {
            target.setFireTicks(0);
        }
        for (PotionEffectType type : this.potionEffectTypes) {
            target.addPotionEffect(new PotionEffect(type, 0, 0, true));
            target.removePotionEffect(type);
        }
        this.buffSpells.forEach(spell -> spell.turnOff(target));
        this.dotSpells.forEach(spell -> spell.cancelDot(target));
        this.stunSpells.forEach(spell -> spell.removeStun(target));
        this.orbitSpells.forEach(spell -> spell.removeOrbits(target));
        this.silenceSpells.forEach(spell -> spell.removeSilence(target));
        this.levitateSpells.forEach(spell -> spell.removeLevitate(target));
        if (caster != null) {
            this.playSpellEffects((Entity)caster, (Entity)target);
        } else {
            this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        }
    }
}

