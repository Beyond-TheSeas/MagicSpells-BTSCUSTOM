/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.EntityEffect
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.RegexUtil;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.EntityEffect;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;

public final class MultiSpell
extends InstantSpell {
    private static final Pattern RANGED_DELAY_PATTERN = Pattern.compile("DELAY [0-9]+ [0-9]+");
    private static final Pattern BASIC_DELAY_PATTERN = Pattern.compile("DELAY [0-9]+");
    private final Random random = new Random();
    private List<String> spellList;
    private final List<ActionChance> actions = new ArrayList<ActionChance>();
    private final boolean castWithItem;
    private final boolean castByCommand;
    private final boolean customSpellCastChance;
    private final boolean castRandomSpellInstead;
    private final boolean enableIndividualChances;
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor;
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;

    public MultiSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.spellList = this.getConfigStringList("spells", null);
        this.castWithItem = this.getConfigBoolean("can-cast-with-item", true);
        this.castByCommand = this.getConfigBoolean("can-cast-by-command", true);
        this.customSpellCastChance = this.getConfigBoolean("enable-custom-spell-cast-chance", false);
        this.castRandomSpellInstead = this.getConfigBoolean("cast-random-spell-instead", false);
        this.enableIndividualChances = this.getConfigBoolean("enable-individual-chances", false);
        this.ignoreArmor = this.getConfigBoolean("ignore-armor", false);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (this.spellList != null) {
            for (String s : this.spellList) {
                String[] parts = s.split(":");
                double chance = parts.length == 2 ? Double.parseDouble(parts[1]) : 0.0;
                s = parts[0];
                if (RegexUtil.matches(RANGED_DELAY_PATTERN, s)) {
                    String[] splits = s.split(" ");
                    int minDelay = Integer.parseInt(splits[1]);
                    int maxDelay = Integer.parseInt(splits[2]);
                    this.actions.add(new ActionChance(new Action(minDelay, maxDelay), chance));
                    continue;
                }
                if (RegexUtil.matches(BASIC_DELAY_PATTERN, s)) {
                    int delay = Integer.parseInt(s.split(" ")[1]);
                    this.actions.add(new ActionChance(new Action(delay), chance));
                    continue;
                }
                Subspell spell = new Subspell(s);
                if (spell.process()) {
                    this.actions.add(new ActionChance(new Action(spell), chance));
                    continue;
                }
                MagicSpells.error("MultiSpell '" + this.internalName + "' has an invalid spell '" + s + "' defined!");
            }
        }
        this.spellList = null;
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            if (!this.castRandomSpellInstead) {
                int delay = 0;
                for (ActionChance actionChance : this.actions) {
                    Action action = actionChance.getAction();
                    if (action.isDelay()) {
                        delay += action.getDelay();
                        continue;
                    }
                    if (!action.isSpell()) continue;
                    Subspell spell = action.getSpell();
                    if (delay == 0) {
                        spell.cast(livingEntity, power);
                        continue;
                    }
                    MagicSpells.scheduleDelayedTask(new DelayedSpell(spell, livingEntity, power), delay);
                }
            } else if (this.customSpellCastChance) {
                int total = 0;
                for (ActionChance actionChance : this.actions) {
                    total = (int)Math.round((double)total + actionChance.getChance());
                }
                int index = this.random.nextInt(total);
                int s = 0;
                int i = 0;
                while (s < index) {
                    s = (int)Math.round((double)s + this.actions.get(i++).getChance());
                }
                Action action = this.actions.get(Math.max(0, i - 1)).getAction();
                if (action.isSpell()) {
                    action.getSpell().cast(livingEntity, power);
                }
            } else if (this.enableIndividualChances) {
                for (ActionChance actionChance : this.actions) {
                    double chance = Math.random();
                    if (!(actionChance.getChance() / 100.0 > chance) || !actionChance.getAction().isSpell()) continue;
                    Action action = actionChance.getAction();
                    action.getSpell().cast(livingEntity, power);
                }
            } else {
                Action action = this.actions.get(this.random.nextInt(this.actions.size())).getAction();
                action.getSpell().cast(livingEntity, power);
            }
            this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        if (!this.castRandomSpellInstead) {
            int delay = 0;
            for (ActionChance actionChance : this.actions) {
                Action action = actionChance.getAction();
                if (action.isSpell()) {
                    if (delay == 0) {
                        action.getSpell().getSpell().castFromConsole(sender, args2);
                        continue;
                    }
                    Spell spell = action.getSpell().getSpell();
                    MagicSpells.scheduleDelayedTask(() -> spell.castFromConsole(sender, args2), delay);
                    continue;
                }
                if (!action.isDelay()) continue;
                delay += action.getDelay();
            }
        } else if (this.customSpellCastChance) {
            int total = 0;
            for (ActionChance actionChance : this.actions) {
                total = (int)Math.round((double)total + actionChance.getChance());
            }
            int index = this.random.nextInt(total);
            int s = 0;
            int i = 0;
            while (s < index) {
                s = (int)Math.round((double)s + this.actions.get(i++).getChance());
            }
            Action action = this.actions.get(Math.max(0, i - 1)).getAction();
            if (action.isSpell()) {
                action.getSpell().getSpell().castFromConsole(sender, args2);
            }
        } else if (this.enableIndividualChances) {
            for (ActionChance actionChance : this.actions) {
                double chance = Math.random();
                if (!(actionChance.getChance() / 100.0 > chance) || !actionChance.getAction().isSpell()) continue;
                actionChance.getAction().getSpell().getSpell().castFromConsole(sender, args2);
            }
        } else {
            Action action = this.actions.get(this.random.nextInt(this.actions.size())).getAction();
            if (action.isSpell()) {
                action.getSpell().getSpell().castFromConsole(sender, args2);
            }
        }
        return true;
    }

    @Override
    public boolean canCastWithItem() {
        return this.castWithItem;
    }

    @Override
    public boolean canCastByCommand() {
        return !this.castByCommand;
    }

    private boolean multispellutil(LivingEntity caster, LivingEntity target, float power) {
        double dam = this.calcDamage((Player)caster, this.damage, power);
        if (caster != null && this.checkPlugins && dam > 0.0) {
            MagicSpellsEntityDamageByEntityEvent event = new MagicSpellsEntityDamageByEntityEvent((Entity)caster, (Entity)target, EntityDamageEvent.DamageCause.ENTITY_ATTACK, dam);
            EventUtil.call((Event)event);
            if (event.isCancelled()) {
                return false;
            }
            if (!this.avoidDamageModification) {
                dam = event.getDamage();
            }
        }
        if (dam > 0.0) {
            if (this.ignoreArmor) {
                double health = target.getHealth() - dam;
                if (health < 0.0) {
                    health = 0.0;
                }
                target.setHealth(health);
                target.playEffect(EntityEffect.HURT);
            } else if (caster != null) {
                target.damage(dam, (Entity)caster);
            } else {
                target.damage(dam);
            }
        }
        return true;
    }

    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        this.multispellutil(caster, target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.multispellutil(null, target, power);
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        return true;
    }

    private double calcDamage(Player caster, double damage, float power) {
        if (this.eqDamage == null) {
            return damage * (double)power;
        }
        Expression exp = new Expression(MagicSpells.doSubjectVariableReplacements(caster, this.eqDamage));
        BigDecimal result = exp.eval().setScale(3, RoundingMode.HALF_UP);
        return result.doubleValue() * (double)power;
    }

    private static class ActionChance {
        private final Action action;
        private final double chance;

        ActionChance(Action action, double chance) {
            this.action = action;
            this.chance = chance;
        }

        public Action getAction() {
            return this.action;
        }

        public double getChance() {
            return this.chance;
        }
    }

    private static class DelayedSpell
    implements Runnable {
        private final Subspell spell;
        private final UUID casterUUID;
        private final float power;

        DelayedSpell(Subspell spell, LivingEntity livingEntity, float power) {
            this.spell = spell;
            this.casterUUID = livingEntity.getUniqueId();
            this.power = power;
        }

        @Override
        public void run() {
            Entity entity = Bukkit.getEntity((UUID)this.casterUUID);
            if (entity != null && entity.isValid() && entity instanceof LivingEntity) {
                this.spell.cast((LivingEntity)entity, this.power);
            }
        }
    }

    private class Action {
        private final Subspell spell;
        private final int delay;
        private boolean isRangedDelay = false;
        private int maxDelay;

        Action(Subspell spell) {
            this.spell = spell;
            this.delay = 0;
        }

        Action(int delay) {
            this.delay = delay;
            this.spell = null;
        }

        Action(int minDelay, int maxDelay) {
            this.delay = minDelay;
            this.maxDelay = maxDelay;
            this.spell = null;
            this.isRangedDelay = true;
        }

        public boolean isSpell() {
            return this.spell != null;
        }

        public Subspell getSpell() {
            return this.spell;
        }

        public boolean isDelay() {
            return this.delay > 0 || this.isRangedDelay;
        }

        private int getRandomDelay() {
            return MultiSpell.this.random.nextInt(this.maxDelay - this.delay) + this.delay;
        }

        public int getDelay() {
            return this.isRangedDelay ? this.getRandomDelay() : this.delay;
        }
    }
}
