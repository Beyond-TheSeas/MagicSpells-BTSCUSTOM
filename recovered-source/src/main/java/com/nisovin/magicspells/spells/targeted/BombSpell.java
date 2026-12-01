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
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellAnimation;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;

public class BombSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final Set<Block> blocks;
    private Material material;
    private final String materialName = this.getConfigString("block", "stone");
    private final int fuse;
    private final int interval;
    private Subspell targetSpell;
    private final String targetSpellName;
    private double damage;
    private String eqDamage;
    private boolean ignoreArmor;
    private boolean checkPlugins;
    private boolean avoidDamageModification;

    public BombSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.material = Util.getMaterial(this.materialName);
        if (this.material == null || !this.material.isBlock()) {
            MagicSpells.error("BombSpell '" + this.internalName + "' has an invalid block defined!");
            this.material = null;
        }
        this.fuse = this.getConfigInt("fuse", 100);
        this.interval = this.getConfigInt("interval", 20);
        this.targetSpellName = this.getConfigString("spell", "");
        this.blocks = new HashSet<Block>();
    }

    @Override
    public void initialize() {
        super.initialize();
        this.targetSpell = new Subspell(this.targetSpellName);
        if (!this.targetSpell.process() || !this.targetSpell.isTargetedLocationSpell()) {
            if (!this.targetSpellName.isEmpty()) {
                MagicSpells.error("BombSpell '" + this.internalName + "' has an invalid spell defined!");
            }
            this.targetSpell = null;
        }
    }

    @Override
    public void turnOff() {
        super.turnOff();
        for (Block b : this.blocks) {
            b.setType(Material.AIR);
        }
        this.blocks.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            List<Block> blocks = this.getLastTwoTargetedBlocks(livingEntity, power);
            if (blocks.size() != 2) {
                return this.noTarget(livingEntity);
            }
            if (!blocks.get(1).getType().isSolid()) {
                return this.noTarget(livingEntity);
            }
            Block target = blocks.get(0);
            boolean ok = this.bomb(livingEntity, target.getLocation(), power);
            if (!ok) {
                return this.noTarget(livingEntity);
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        return this.bomb(caster, target, power);
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return this.bomb(null, target, power);
    }

    private boolean bomb(final LivingEntity livingEntity, Location loc, final float power) {
        if (this.material == null) {
            return false;
        }
        final Block block = loc.getBlock();
        if (!BlockUtils.isAir(block.getType())) {
            return false;
        }
        this.blocks.add(block);
        block.setType(this.material);
        if (livingEntity != null) {
            this.playSpellEffects((Entity)livingEntity, loc.add(0.5, 0.0, 0.5));
        } else {
            this.playSpellEffects(EffectPosition.TARGET, loc.add(0.5, 0.0, 0.5));
        }
        new SpellAnimation(this.interval, this.interval, true){
            int time;
            final Location l;
            {
                super(delay, interval, autoStart);
                this.time = 0;
                this.l = block.getLocation().add(0.5, 0.0, 0.5);
            }

            @Override
            protected void onTick(int tick) {
                this.time += BombSpell.this.interval;
                if (this.time >= BombSpell.this.fuse) {
                    this.stop(true);
                    if (BombSpell.this.material.equals((Object)block.getType())) {
                        BombSpell.this.blocks.remove(block);
                        block.setType(Material.AIR);
                        BombSpell.this.playSpellEffects(EffectPosition.DELAYED, this.l);
                        if (BombSpell.this.targetSpell != null) {
                            BombSpell.this.targetSpell.castAtLocation(livingEntity, this.l, power);
                        }
                    }
                } else if (!BombSpell.this.material.equals((Object)block.getType())) {
                    this.stop(true);
                } else {
                    BombSpell.this.playSpellEffects(EffectPosition.SPECIAL, this.l);
                }
            }
        };
        return true;
    }

    private boolean bombutil(LivingEntity caster, LivingEntity target, float power) {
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
        this.bombutil(caster, target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.bombutil(null, target, power);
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
}
