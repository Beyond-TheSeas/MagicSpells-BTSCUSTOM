/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.HandlerList
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerQuitEvent
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellFilter;
import com.nisovin.magicspells.util.TargetInfo;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class MagicBondSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final Map<LivingEntity, LivingEntity> bondTarget;
    private final int duration = this.getConfigInt("duration", 200);
    private final String strDurationEnd = this.getConfigString("str-duration", "");
    private final SpellFilter filter;

    public MagicBondSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> spells = this.getConfigStringList("spells", null);
        List<String> deniedSpells = this.getConfigStringList("denied-spells", null);
        List<String> tagList = this.getConfigStringList("spell-tags", null);
        List<String> deniedTagList = this.getConfigStringList("denied-spell-tags", null);
        this.filter = new SpellFilter(spells, deniedSpells, tagList, deniedTagList);
        this.bondTarget = new HashMap<LivingEntity, LivingEntity>();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.bond(livingEntity, target.getTarget(), power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.bond(caster, target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        return true;
    }

    private void bond(LivingEntity caster, LivingEntity target, float power) {
        this.bondTarget.put(caster, target);
        this.playSpellEffects((Entity)caster, (Entity)target);
        SpellMonitor monitorBond = new SpellMonitor(caster, target, power);
        MagicSpells.registerEvents(monitorBond);
        MagicSpells.scheduleDelayedTask(() -> {
            if (!this.strDurationEnd.isEmpty()) {
                if (caster instanceof Player) {
                    MagicSpells.sendMessage((Player)caster, this.strDurationEnd);
                }
                if (target instanceof Player) {
                    MagicSpells.sendMessage((Player)target, this.strDurationEnd);
                }
            }
            this.bondTarget.remove(caster);
            HandlerList.unregisterAll((Listener)monitorBond);
        }, this.duration);
    }

    private class SpellMonitor
    implements Listener {
        private final LivingEntity caster;
        private final LivingEntity target;
        private final float power;

        private SpellMonitor(LivingEntity caster, LivingEntity target, float power) {
            this.caster = caster;
            this.target = target;
            this.power = power;
        }

        @EventHandler
        public void onPlayerLeave(PlayerQuitEvent e) {
            if (MagicBondSpell.this.bondTarget.containsKey(e.getPlayer()) || MagicBondSpell.this.bondTarget.containsValue(e.getPlayer())) {
                MagicBondSpell.this.bondTarget.remove(this.caster);
            }
        }

        @EventHandler
        public void onPlayerSpellCast(SpellCastEvent e) {
            Spell spell = e.getSpell();
            if (e.getCaster() != this.caster || spell instanceof MagicBondSpell) {
                return;
            }
            if (spell.onCooldown(this.caster)) {
                return;
            }
            if (!MagicBondSpell.this.bondTarget.containsKey(this.caster) && !MagicBondSpell.this.bondTarget.containsValue(this.target)) {
                return;
            }
            if (this.target.isDead()) {
                return;
            }
            if (!MagicBondSpell.this.filter.check(spell)) {
                return;
            }
            spell.cast(this.target);
        }

        public boolean equals(Object other) {
            if (other == null) {
                return false;
            }
            if (!this.getClass().getName().equals(other.getClass().getName())) {
                return false;
            }
            SpellMonitor otherMonitor = (SpellMonitor)other;
            if (otherMonitor.caster != this.caster) {
                return false;
            }
            if (otherMonitor.target != this.target) {
                return false;
            }
            return otherMonitor.power == this.power;
        }
    }
}

