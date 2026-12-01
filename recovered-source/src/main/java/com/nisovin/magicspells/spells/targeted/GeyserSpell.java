/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellAnimation;
import com.nisovin.magicspells.util.SpellUtil;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

public class GeyserSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private Material blockType;
    private final String blockTypeName = this.getConfigString("geyser-type", "water");
    private final double damage;
    private final String eqDamage;
    private final double velocity;
    private final int geyserHeight;
    private final int animationSpeed;
    private final boolean ignoreArmor;
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;

    public GeyserSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.blockType = Util.getMaterial(this.blockTypeName);
        if (this.blockType == null || !this.blockType.isBlock()) {
            MagicSpells.error("GeyserSpell '" + this.internalName + "' has an invalid geyser-type defined!");
            this.blockType = null;
        }
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.velocity = (float)this.getConfigInt("velocity", 10) / 10.0f;
        this.geyserHeight = this.getConfigInt("geyser-height", 4);
        this.animationSpeed = this.getConfigInt("animation-speed", 2);
        this.ignoreArmor = this.getConfigBoolean("ignore-armor", false);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            boolean ok = this.geyser(livingEntity, target.getTarget(), target.getPower());
            if (!ok) {
                return this.noTarget(livingEntity);
            }
            this.playSpellEffects((Entity)livingEntity, (Entity)target.getTarget());
            this.sendMessages(livingEntity, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private boolean geyser(LivingEntity caster, LivingEntity target, float power) {
        double dam = SpellUtil.calcDamage((Player)caster, this.eqDamage, this.damage, power);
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
                double damageToApply = dam;
                MagicSpells.runWithMmoItemsDamageBypass(target, () -> target.damage(damageToApply, (Entity)caster));
            } else {
                double damageToApply = dam;
                MagicSpells.runWithMmoItemsDamageBypass(target, () -> target.damage(damageToApply));
            }
        }
        if (this.velocity > 0.0) {
            target.setVelocity(new Vector(0.0, this.velocity * (double)power, 0.0));
        }
        if (this.geyserHeight > 0) {
            List allNearby = target.getNearbyEntities(50.0, 50.0, 50.0);
            allNearby.add(target);
            ArrayList<Player> playersNearby = new ArrayList<Player>();
            for (Object rawEntity : allNearby) {
                Entity e = (Entity)rawEntity;
                if (!(e instanceof Player)) continue;
                playersNearby.add((Player)e);
            }
            new GeyserAnimation(target.getLocation(), playersNearby);
        }
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        this.geyser(caster, target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.geyser(null, target, power);
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        return true;
    }

    private class GeyserAnimation
    extends SpellAnimation {
        private final Location start;
        private final List<Player> nearby;

        private GeyserAnimation(Location start, List<Player> nearby) {
            super(0, GeyserSpell.this.animationSpeed, true);
            this.start = start;
            this.nearby = nearby;
        }

        @Override
        protected void onTick(int tick) {
            if (tick > GeyserSpell.this.geyserHeight << 1) {
                this.stop(true);
                return;
            }
            if (tick < GeyserSpell.this.geyserHeight) {
                Block block = this.start.clone().add(0.0, (double)tick, 0.0).getBlock();
                if (!BlockUtils.isAir(block.getType())) {
                    return;
                }
                for (Player p : this.nearby) {
                    p.sendBlockChange(block.getLocation(), GeyserSpell.this.blockType, (byte)0);
                }
                return;
            }
            int n = GeyserSpell.this.geyserHeight - (tick - GeyserSpell.this.geyserHeight) - 1;
            Block block = this.start.clone().add(0.0, (double)n, 0.0).getBlock();
            for (Player p : this.nearby) {
                p.sendBlockChange(block.getLocation(), block.getType(), block.getData());
            }
        }
    }
}
