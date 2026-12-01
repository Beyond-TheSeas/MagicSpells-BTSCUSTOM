/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import catt.snoop.magicspell112.events.SpellApplyDamageEvent;
import catt.snoop.magicspell112.mana.ManaChangeReason;
import catt.snoop.magicspell112.spells.SpellDamageSpell;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.IMagicSpellsCompatEvent;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.ExperienceUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellAnimation;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

public class DrainlifeSpell
extends TargetedSpell
implements TargetedEntitySpell,
SpellDamageSpell {
    private static final String STR_MANA = "mana";
    private static final String STR_HEALTH = "health";
    private static final String STR_HUNGER = "hunger";
    private static final String STR_EXPERIENCE = "experience";
    private static final int MAX_FOOD_LEVEL = 20;
    private static final int MIN_FOOD_LEVEL = 0;
    private static final double MIN_HEALTH = 0.0;
    private final String takeType = this.getConfigString("take-type", "health");
    private final String giveType = this.getConfigString("give-type", "health");
    private final String spellDamageType = this.getConfigString("spell-damage-type", "");
    private final double takeAmt = this.getConfigFloat("take-amt", 2.0f);
    private final double giveAmt = this.getConfigFloat("give-amt", 2.0f);
    private final int animationSpeed = this.getConfigInt("animation-speed", 2);
    private final boolean instant = this.getConfigBoolean("instant", true);
    private final boolean ignoreArmor = this.getConfigBoolean("ignore-armor", false);
    private final boolean checkPlugins = this.getConfigBoolean("check-plugins", true);
    private final boolean showSpellEffect = this.getConfigBoolean("show-spell-effect", true);
    private final boolean avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", true);
    private final String spellOnAnimationName = this.getConfigString("spell-on-animation", "");
    private Subspell spellOnAnimation;
    private EntityDamageEvent.DamageCause damageType;

    public DrainlifeSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        String damageTypeName = this.getConfigString("damage-type", "ENTITY_ATTACK");
        try {
            this.damageType = EntityDamageEvent.DamageCause.valueOf((String)damageTypeName.toUpperCase());
        }
        catch (IllegalArgumentException ignored) {
            DebugHandler.debugBadEnumValue(EntityDamageEvent.DamageCause.class, damageTypeName);
            this.damageType = EntityDamageEvent.DamageCause.ENTITY_ATTACK;
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellOnAnimation = new Subspell(this.spellOnAnimationName);
        if (!this.spellOnAnimation.process()) {
            this.spellOnAnimation = null;
            if (!this.spellOnAnimationName.isEmpty()) {
                MagicSpells.error("DrainlifeSpell '" + this.internalName + "' has an invalid spell-on-animation defined!");
            }
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            boolean drained = this.drain(livingEntity, target.getTarget(), target.getPower());
            if (!drained) {
                return this.noTarget(livingEntity);
            }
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
        return this.drain(caster, target, power);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    @Override
    public String getSpellDamageType() {
        return this.spellDamageType;
    }

    private boolean drain(LivingEntity livingEntity, LivingEntity target, float power) {
        if (livingEntity == null) {
            return false;
        }
        if (target == null) {
            return false;
        }
        double take = this.takeAmt * (double)power;
        double give = this.giveAmt * (double)power;
        Player pl = null;
        if (target instanceof Player) {
            pl = (Player)target;
        }
        switch (this.takeType) {
            case "health": {
                if (pl != null && this.checkPlugins) {
                    MagicSpellsEntityDamageByEntityEvent damageEvent = new MagicSpellsEntityDamageByEntityEvent((Entity)livingEntity, (Entity)pl, this.damageType, take);
                    EventUtil.call((Event)damageEvent);
                    if (damageEvent.isCancelled()) {
                        return false;
                    }
                    if (!this.avoidDamageModification) {
                        take = damageEvent.getDamage();
                    }
                    livingEntity.setLastDamageCause((EntityDamageEvent)damageEvent);
                }
                SpellApplyDamageEvent event = new SpellApplyDamageEvent(this, livingEntity, target, take, this.damageType, this.spellDamageType);
                EventUtil.call((Event)event);
                take = ((SpellApplyDamageEvent)event).getFinalDamage();
                if (this.ignoreArmor) {
                    double health = target.getHealth();
                    if (health > Util.getMaxHealth(target)) {
                        health = Util.getMaxHealth(target);
                    }
                    if ((health -= take) < 0.0) {
                        health = 0.0;
                    }
                    if (health > Util.getMaxHealth(target)) {
                        health = Util.getMaxHealth(target);
                    }
                    if (health == 0.0 && livingEntity instanceof Player) {
                        MagicSpells.getVolatileCodeHandler().setKiller(target, (Player)livingEntity);
                    }
                    target.setHealth(health);
                    target.playEffect(EntityEffect.HURT);
                    break;
                }
                double damageToApply = take;
                MagicSpells.runWithMmoItemsDamageBypass(target, () -> target.damage(damageToApply, (Entity)livingEntity));
                break;
            }
            case "mana": {
                boolean removed;
                if (pl == null || (removed = MagicSpells.getManaHandler().removeMana(pl, (int)Math.round(take), ManaChangeReason.OTHER))) break;
                give = 0.0;
                break;
            }
            case "hunger": {
                if (pl == null) break;
                int food = pl.getFoodLevel();
                if (give > (double)food) {
                    give = food;
                }
                if ((food = (int)((double)food - take)) < 0) {
                    food = 0;
                }
                pl.setFoodLevel(food);
                break;
            }
            case "experience": {
                if (pl == null) break;
                int exp = ExperienceUtils.getCurrentExp(pl);
                if (give > (double)exp) {
                    give = exp;
                }
                ExperienceUtils.changeExp(pl, (int)Math.round(-take));
            }
        }
        if (this.instant) {
            this.giveToCaster(livingEntity, give);
            this.playSpellEffects((Entity)livingEntity, (Entity)target);
        } else {
            this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        }
        if (this.showSpellEffect) {
            new DrainAnimation(target.getLocation(), livingEntity, give, power);
        }
        return true;
    }

    private void giveToCaster(LivingEntity caster, double give) {
        switch (this.giveType) {
            case "health": {
                double h = caster.getHealth() + give;
                if (h > Util.getMaxHealth(caster)) {
                    h = Util.getMaxHealth(caster);
                }
                caster.setHealth(h);
                break;
            }
            case "mana": {
                if (!(caster instanceof Player)) break;
                MagicSpells.getManaHandler().addMana((Player)caster, (int)give, ManaChangeReason.OTHER);
                break;
            }
            case "hunger": {
                if (!(caster instanceof Player)) break;
                int food = ((Player)caster).getFoodLevel();
                if ((food = (int)((double)food + give)) > 20) {
                    food = 20;
                }
                ((Player)caster).setFoodLevel(food);
                break;
            }
            case "experience": {
                if (!(caster instanceof Player)) break;
                ExperienceUtils.changeExp((Player)caster, (int)give);
            }
        }
    }

    private class DrainAnimation
    extends SpellAnimation {
        private final World world;
        private final LivingEntity caster;
        private final Vector current;
        private final int range;
        private final double giveAmt;

        private DrainAnimation(Location start, LivingEntity caster, double giveAmt, float power) {
            super(DrainlifeSpell.this.animationSpeed, true);
            this.caster = caster;
            this.giveAmt = giveAmt;
            this.current = start.toVector();
            this.world = caster.getWorld();
            this.range = DrainlifeSpell.this.getRange(power);
        }

        @Override
        protected void onTick(int tick) {
            Vector v = this.current.clone().subtract(this.caster.getLocation().toVector()).normalize();
            this.current.subtract(v);
            Location playAt = this.current.toLocation(this.world).setDirection(v);
            DrainlifeSpell.this.playSpellEffects(EffectPosition.SPECIAL, playAt);
            if (this.current.distanceSquared(this.caster.getLocation().toVector()) < 4.0 || (double)tick > (double)this.range * 1.5) {
                this.stop(true);
                DrainlifeSpell.this.playSpellEffects(EffectPosition.DELAYED, (Entity)this.caster);
                if (DrainlifeSpell.this.spellOnAnimation != null) {
                    DrainlifeSpell.this.spellOnAnimation.cast(this.caster, 1.0f);
                }
                if (!DrainlifeSpell.this.instant) {
                    DrainlifeSpell.this.giveToCaster(this.caster, this.giveAmt);
                }
            }
        }
    }
}
