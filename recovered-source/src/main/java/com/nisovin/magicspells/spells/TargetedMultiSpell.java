/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.RegexUtil;
import com.nisovin.magicspells.util.TargetInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public final class TargetedMultiSpell
extends TargetedSpell
implements TargetedEntitySpell,
TargetedLocationSpell {
    private static final Pattern DELAY_PATTERN = Pattern.compile("DELAY [0-9]+");
    private final Random random = new Random();
    private final List<Action> actions = new ArrayList<Action>();
    private List<String> spellList = this.getConfigStringList("spells", null);
    private final float yOffset = this.getConfigFloat("y-offset", 0.0f);
    private final boolean pointBlank = this.getConfigBoolean("point-blank", false);
    private final boolean stopOnFail = this.getConfigBoolean("stop-on-fail", true);
    private final boolean requireEntityTarget = this.getConfigBoolean("require-entity-target", false);
    private final boolean castRandomSpellInstead = this.getConfigBoolean("cast-random-spell-instead", false);

    public TargetedMultiSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (this.spellList == null) {
            return;
        }
        for (String s : this.spellList) {
            if (RegexUtil.matches(DELAY_PATTERN, s)) {
                int delay = Integer.parseInt(s.split(" ")[1]);
                this.actions.add(new Action(delay));
                continue;
            }
            Subspell spell = new Subspell(s);
            if (spell.process()) {
                this.actions.add(new Action(spell));
                continue;
            }
            MagicSpells.error("TargetedMultiSpell '" + this.internalName + "' has an invalid spell '" + s + "' defined!");
        }
        this.spellList = null;
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            boolean somethingWasDone;
            Location locTarget = null;
            LivingEntity entTarget = null;
            if (this.requireEntityTarget) {
                TargetInfo<LivingEntity> info = this.getTargetedEntity(livingEntity, power);
                if (info != null) {
                    entTarget = info.getTarget();
                    power = info.getPower();
                }
            } else if (this.pointBlank) {
                locTarget = livingEntity.getLocation();
            } else {
                try {
                    Block b = this.getTargetedBlock(livingEntity, power);
                    if (b != null && !BlockUtils.isAir(b.getType())) {
                        locTarget = b.getLocation();
                        locTarget.add(0.0, 0.0, 0.0);
                    }
                }
                catch (IllegalStateException e) {
                    DebugHandler.debugIllegalState(e);
                }
            }
            if (locTarget == null && entTarget == null) {
                return this.noTarget(livingEntity);
            }
            if (locTarget != null) {
                locTarget.setY(locTarget.getY() + (double)this.yOffset);
                locTarget.setDirection(livingEntity.getLocation().getDirection());
            }
            if (!(somethingWasDone = this.runSpells(livingEntity, entTarget, locTarget, power))) {
                return this.noTarget(livingEntity);
            }
            if (entTarget != null) {
                this.sendMessages(livingEntity, entTarget, args2);
                return Spell.PostCastAction.NO_MESSAGES;
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        return this.runSpells(caster, null, target.clone().add(0.0, (double)this.yOffset, 0.0), power);
    }

    @Override
    public boolean castAtLocation(Location location, float power) {
        return this.runSpells(null, null, location.clone().add(0.0, (double)this.yOffset, 0.0), power);
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        return this.runSpells(caster, target, null, power);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return this.runSpells(null, target, null, power);
    }

    private boolean runSpells(LivingEntity livingEntity, LivingEntity entTarget, Location locTarget, float power) {
        boolean somethingWasDone = false;
        if (!this.castRandomSpellInstead) {
            int delay = 0;
            ArrayList<DelayedSpell> delayedSpells = null;
            for (Action action : this.actions) {
                if (action.isDelay()) {
                    delay += action.getDelay();
                    continue;
                }
                if (!action.isSpell()) continue;
                Subspell spell = action.getSpell();
                if (delay == 0) {
                    boolean ok = this.castTargetedSpell(spell, livingEntity, entTarget, locTarget, power);
                    if (ok) {
                        somethingWasDone = true;
                        continue;
                    }
                    if (!this.stopOnFail) continue;
                    break;
                }
                if (delayedSpells == null) {
                    delayedSpells = new ArrayList<DelayedSpell>();
                }
                DelayedSpell ds = new DelayedSpell(spell, livingEntity, entTarget, locTarget, power, delayedSpells);
                delayedSpells.add(ds);
                MagicSpells.scheduleDelayedTask(ds, delay);
                somethingWasDone = true;
            }
        } else {
            Action action = this.actions.get(this.random.nextInt(this.actions.size()));
            somethingWasDone = action.isSpell() ? this.castTargetedSpell(action.getSpell(), livingEntity, entTarget, locTarget, power) : false;
        }
        if (somethingWasDone) {
            if (livingEntity != null) {
                if (entTarget != null) {
                    this.playSpellEffects((Entity)livingEntity, (Entity)entTarget);
                } else if (locTarget != null) {
                    this.playSpellEffects((Entity)livingEntity, locTarget);
                }
            } else if (entTarget != null) {
                this.playSpellEffects(EffectPosition.TARGET, (Entity)entTarget);
            } else if (locTarget != null) {
                this.playSpellEffects(EffectPosition.TARGET, locTarget);
            }
        }
        return somethingWasDone;
    }

    private boolean castTargetedSpell(Subspell spell, LivingEntity caster, LivingEntity entTarget, Location locTarget, float power) {
        if (spell.isTargetedEntitySpell() && entTarget != null) {
            return spell.castAtEntity(caster, entTarget, power);
        }
        if (spell.isTargetedLocationSpell()) {
            if (entTarget != null) {
                return spell.castAtLocation(caster, entTarget.getLocation(), power);
            }
            if (locTarget != null) {
                return spell.castAtLocation(caster, locTarget, power);
            }
        }
        return spell.cast(caster, power) == Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private class DelayedSpell
    implements Runnable {
        private final Subspell spell;
        private final LivingEntity caster;
        private final LivingEntity entTarget;
        private final Location locTarget;
        private final float power;
        private List<DelayedSpell> delayedSpells;
        private boolean cancelled;

        private DelayedSpell(Subspell spell, LivingEntity caster, LivingEntity entTarget, Location locTarget, float power, List<DelayedSpell> delayedSpells) {
            this.spell = spell;
            this.caster = caster;
            this.entTarget = entTarget;
            this.locTarget = locTarget;
            this.power = power;
            this.delayedSpells = delayedSpells;
            this.cancelled = false;
        }

        public void cancel() {
            this.cancelled = true;
            this.delayedSpells = null;
        }

        public void cancelAll() {
            for (DelayedSpell ds : this.delayedSpells) {
                if (ds == this) continue;
                ds.cancel();
            }
            this.delayedSpells.clear();
            this.cancel();
        }

        @Override
        public void run() {
            if (this.cancelled) {
                this.delayedSpells = null;
                return;
            }
            if (this.caster == null || this.caster.isValid()) {
                boolean ok = TargetedMultiSpell.this.castTargetedSpell(this.spell, this.caster, this.entTarget, this.locTarget, this.power);
                this.delayedSpells.remove(this);
                if (!ok && TargetedMultiSpell.this.stopOnFail) {
                    this.cancelAll();
                }
            } else {
                this.cancelAll();
            }
            this.delayedSpells = null;
        }
    }

    private static class Action {
        private final Subspell spell;
        private final int delay;

        private Action(Subspell spell) {
            this.spell = spell;
            this.delay = 0;
        }

        private Action(int delay) {
            this.delay = delay;
            this.spell = null;
        }

        public boolean isSpell() {
            return this.spell != null;
        }

        public Subspell getSpell() {
            return this.spell;
        }

        public boolean isDelay() {
            return this.delay > 0;
        }

        public int getDelay() {
            return this.delay;
        }
    }
}
