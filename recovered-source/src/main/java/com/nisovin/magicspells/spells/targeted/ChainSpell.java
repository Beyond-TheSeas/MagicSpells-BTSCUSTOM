/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class ChainSpell
extends TargetedSpell
implements TargetedEntitySpell,
TargetedEntityFromLocationSpell {
    private final int bounces = this.getConfigInt("bounces", 3);
    private final int interval = this.getConfigInt("interval", 10);
    private double bounceRange = this.getConfigDouble("bounce-range", 8.0);
    private final String spellToCastName = this.getConfigString("spell", "");
    private Subspell spellToCast;

    public ChainSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.bounceRange > (double)MagicSpells.getGlobalRadius()) {
            this.bounceRange = MagicSpells.getGlobalRadius();
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellToCast = new Subspell(this.spellToCastName);
        if (!this.spellToCast.process()) {
            this.spellToCast = null;
            MagicSpells.error("ChainSpell '" + this.internalName + "' has an invalid spell defined!");
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.chain(livingEntity, livingEntity.getLocation(), target.getTarget(), target.getPower());
            this.sendMessages(livingEntity, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.chain(caster, caster.getLocation(), target, power);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        this.chain(null, null, target, power);
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        this.chain(caster, from, target, power);
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        this.chain(null, from, target, power);
        return true;
    }

    private void chain(LivingEntity livingEntity, Location start, LivingEntity target, float power) {
        ArrayList<LivingEntity> targets = new ArrayList<LivingEntity>();
        ArrayList<Float> targetPowers = new ArrayList<Float>();
        targets.add(target);
        targetPowers.add(Float.valueOf(power));
        LivingEntity current = target;
        int attempts = 0;
        block0: while (targets.size() < this.bounces && attempts++ < this.bounces << 1) {
            List entities = current.getNearbyEntities(this.bounceRange, this.bounceRange, this.bounceRange);
            for (Entity e : entities) {
                if (!(e instanceof LivingEntity) || targets.contains(e) || !this.validTargetList.canTarget(livingEntity, (Entity)target)) continue;
                float thisPower = power;
                if (livingEntity != null) {
                    SpellTargetEvent event = new SpellTargetEvent(this, livingEntity, (LivingEntity)e, thisPower);
                    EventUtil.call(event);
                    if (event.isCancelled()) continue;
                    thisPower = event.getPower();
                }
                targets.add((LivingEntity)e);
                targetPowers.add(Float.valueOf(thisPower));
                current = (LivingEntity)e;
                continue block0;
            }
        }
        if (livingEntity != null) {
            this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
        } else if (start != null) {
            this.playSpellEffects(EffectPosition.CASTER, start);
        }
        if (this.interval <= 0) {
            for (int i = 0; i < targets.size(); ++i) {
                Location from = i == 0 ? start : ((LivingEntity)targets.get(i - 1)).getLocation();
                this.castSpellAt(livingEntity, from, (LivingEntity)targets.get(i), ((Float)targetPowers.get(i)).floatValue());
                if (i > 0) {
                    this.playSpellEffectsTrail(((LivingEntity)targets.get(i - 1)).getLocation(), ((LivingEntity)targets.get(i)).getLocation());
                } else if (i == 0 && livingEntity != null) {
                    this.playSpellEffectsTrail(livingEntity.getLocation(), ((LivingEntity)targets.get(i)).getLocation());
                }
                this.playSpellEffects(EffectPosition.TARGET, (Entity)targets.get(i));
            }
        } else {
            new ChainBouncer(livingEntity, start, targets, power);
        }
    }

    private boolean castSpellAt(LivingEntity caster, Location from, LivingEntity target, float power) {
        if (this.spellToCast.isTargetedEntityFromLocationSpell() && from != null) {
            return this.spellToCast.castAtEntityFromLocation(caster, from, target, power);
        }
        if (this.spellToCast.isTargetedEntitySpell()) {
            return this.spellToCast.castAtEntity(caster, target, power);
        }
        if (this.spellToCast.isTargetedLocationSpell()) {
            return this.spellToCast.castAtLocation(caster, target.getLocation(), power);
        }
        return true;
    }

    private class ChainBouncer
    implements Runnable {
        private final LivingEntity caster;
        private final Location start;
        private final List<LivingEntity> targets;
        private final float power;
        private int current = 0;
        private final int taskId;

        private ChainBouncer(LivingEntity caster, Location start, List<LivingEntity> targets, float power) {
            this.caster = caster;
            this.start = start;
            this.targets = targets;
            this.power = power;
            this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, ChainSpell.this.interval);
        }

        @Override
        public void run() {
            Location from = this.current == 0 ? this.start : this.targets.get(this.current - 1).getLocation();
            ChainSpell.this.castSpellAt(this.caster, from, this.targets.get(this.current), this.power);
            if (this.current > 0) {
                ChainSpell.this.playSpellEffectsTrail(this.targets.get(this.current - 1).getLocation().add(0.0, 0.5, 0.0), this.targets.get(this.current).getLocation().add(0.0, 0.5, 0.0));
            } else if (this.current == 0 && this.caster != null) {
                ChainSpell.this.playSpellEffectsTrail(this.caster.getLocation().add(0.0, 0.5, 0.0), this.targets.get(this.current).getLocation().add(0.0, 0.5, 0.0));
            }
            ChainSpell.this.playSpellEffects(EffectPosition.TARGET, (Entity)this.targets.get(this.current));
            ++this.current;
            if (this.current >= this.targets.size()) {
                MagicSpells.cancelTask(this.taskId);
            }
        }
    }
}

