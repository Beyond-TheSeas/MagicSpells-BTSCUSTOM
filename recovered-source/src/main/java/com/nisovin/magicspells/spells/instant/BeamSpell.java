/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.instant;

import catt.snoop.magicspell112.worldguard.NoMagicZoneManager;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.BoundingBox;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

public class BeamSpell
extends InstantSpell
implements TargetedLocationSpell,
TargetedEntitySpell,
TargetedEntityFromLocationSpell {
    private final Vector relativeOffset = this.getConfigVector("relative-offset", "0,0.5,0");
    private final Vector targetRelativeOffset = this.getConfigVector("target-relative-offset", "0,0.5,0");
    private final double hitRadius = this.getConfigDouble("hit-radius", 2.0);
    private final double maxDistance = this.getConfigDouble("max-distance", 30.0);
    private final double verticalHitRadius = this.getConfigDouble("vertical-hit-radius", 2.0);
    private float gravity;
    private float interval;
    private final float rotation;
    private final float beamVertOffset;
    private final float beamHorizOffset;
    private final float beamSpread;
    private final float beamVerticalSpread;
    private final float beamHorizontalSpread;
    private final boolean changePitch;
    private final boolean stopOnHitEntity;
    private final boolean stopOnHitGround;
    private Subspell hitSpell;
    private Subspell endSpell;
    private Subspell travelSpell;
    private Subspell groundSpell;
    private final String hitSpellName;
    private final String endSpellName;
    private final String travelSpellName;
    private final String groundSpellName;
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor;
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;
    private NoMagicZoneManager zoneManager;

    public BeamSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        float yOffset = this.getConfigFloat("y-offset", 0.0f);
        this.gravity = this.getConfigFloat("gravity", 0.0f);
        this.interval = this.getConfigFloat("interval", 1.0f);
        this.rotation = this.getConfigFloat("rotation", 0.0f);
        this.beamVertOffset = this.getConfigFloat("beam-vert-offset", 0.0f);
        this.beamHorizOffset = this.getConfigFloat("beam-horiz-offset", 0.0f);
        this.beamSpread = this.getConfigFloat("beam-spread", 0.0f);
        this.beamVerticalSpread = this.getConfigFloat("beam-vertical-spread", this.beamSpread);
        this.beamHorizontalSpread = this.getConfigFloat("beam-horizontal-spread", this.beamSpread);
        this.changePitch = this.getConfigBoolean("change-pitch", true);
        this.stopOnHitEntity = this.getConfigBoolean("stop-on-hit-entity", false);
        this.stopOnHitGround = this.getConfigBoolean("stop-on-hit-ground", false);
        this.hitSpellName = this.getConfigString("spell", "");
        this.endSpellName = this.getConfigString("spell-on-end", "");
        this.travelSpellName = this.getConfigString("spell-on-travel", "");
        this.groundSpellName = this.getConfigString("spell-on-hit-ground", "");
        this.ignoreArmor = this.getConfigBoolean("ignore-armor", false);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
        this.gravity *= -1.0f;
        if ((double)this.interval < 0.01) {
            this.interval = 0.01f;
        }
        if (yOffset != 0.0f) {
            this.relativeOffset.setY(yOffset);
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        this.hitSpell = new Subspell(this.hitSpellName);
        if (!this.hitSpell.process()) {
            if (!this.hitSpellName.isEmpty()) {
                MagicSpells.error("BeamSpell '" + this.internalName + "' has an invalid spell defined!");
            }
            this.hitSpell = null;
        }
        this.endSpell = new Subspell(this.endSpellName);
        if (!this.endSpell.process() || !this.endSpell.isTargetedLocationSpell()) {
            if (!this.endSpellName.isEmpty()) {
                MagicSpells.error("BeamSpell '" + this.internalName + "' has an invalid spell-on-end defined!");
            }
            this.endSpell = null;
        }
        this.travelSpell = new Subspell(this.travelSpellName);
        if (!this.travelSpell.process() || !this.travelSpell.isTargetedLocationSpell()) {
            if (!this.travelSpellName.isEmpty()) {
                MagicSpells.error("BeamSpell '" + this.internalName + "' has an invalid spell-on-travel defined!");
            }
            this.travelSpell = null;
        }
        this.groundSpell = new Subspell(this.groundSpellName);
        if (!this.groundSpell.process() || !this.groundSpell.isTargetedLocationSpell()) {
            if (!this.groundSpellName.isEmpty()) {
                MagicSpells.error("BeamSpell '" + this.internalName + "' has an invalid spell-on-hit-ground defined!");
            }
            this.groundSpell = null;
        }
        this.zoneManager = MagicSpells.getNoMagicZoneManager();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            new Beam(livingEntity, livingEntity.getLocation(), power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity livingEntity, LivingEntity target, float power) {
        new Beam(livingEntity, livingEntity.getLocation(), target, power);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    @Override
    public boolean castAtLocation(LivingEntity livingEntity, Location location, float v) {
        new Beam(livingEntity, location, v);
        return true;
    }

    @Override
    public boolean castAtLocation(Location location, float v) {
        return false;
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        new Beam(caster, from, target, power);
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        return false;
    }

    private class Beam {
        private final Set<Entity> immune;
        private final LivingEntity caster;
        private LivingEntity target;
        private final Location startLoc;
        private Location currentLoc;
        private final float power;

        private Beam(LivingEntity caster, Location from, float power) {
            this.caster = caster;
            this.power = power;
            this.startLoc = from.clone();
            if (!BeamSpell.this.changePitch) {
                this.startLoc.setPitch(0.0f);
            }
            this.immune = new HashSet<Entity>();
            this.shootBeam();
        }

        private Beam(LivingEntity caster, Location from, LivingEntity target, float power) {
            this.caster = caster;
            this.target = target;
            this.power = power;
            this.startLoc = from.clone();
            if (!BeamSpell.this.changePitch) {
                this.startLoc.setPitch(0.0f);
            }
            this.immune = new HashSet<Entity>();
            this.shootBeam();
        }

        private void shootBeam() {
            BeamSpell.this.playSpellEffects(EffectPosition.CASTER, (Entity)this.caster);
            if (BeamSpell.this.beamVertOffset != 0.0f) {
                this.startLoc.setPitch(this.startLoc.getPitch() - BeamSpell.this.beamVertOffset);
            }
            if (BeamSpell.this.beamHorizOffset != 0.0f) {
                this.startLoc.setYaw(this.startLoc.getYaw() + BeamSpell.this.beamHorizOffset);
            }
            Vector startDir = this.target == null ? this.startLoc.getDirection().normalize() : this.target.getLocation().toVector().subtract(this.startLoc.clone().toVector()).normalize();
            Vector horizOffset = new Vector(-startDir.getZ(), 0.0, startDir.getX()).normalize();
            this.startLoc.add(horizOffset.multiply(BeamSpell.this.relativeOffset.getZ())).getBlock().getLocation();
            this.startLoc.add(this.startLoc.getDirection().clone().multiply(BeamSpell.this.relativeOffset.getX()));
            this.startLoc.setY(this.startLoc.getY() + BeamSpell.this.relativeOffset.getY());
            this.currentLoc = this.startLoc.clone();
            Location targetLoc = null;
            if (this.target != null) {
                targetLoc = this.target.getLocation().clone();
                startDir = targetLoc.clone().getDirection().normalize();
                horizOffset = new Vector(-startDir.getZ(), 0.0, startDir.getX()).normalize();
                targetLoc.add(horizOffset.multiply(BeamSpell.this.targetRelativeOffset.getZ())).getBlock().getLocation();
                targetLoc.add(targetLoc.getDirection().multiply(BeamSpell.this.targetRelativeOffset.getX()));
                targetLoc.setY(this.target.getLocation().getY() + BeamSpell.this.targetRelativeOffset.getY());
            }
            Vector dir = this.target == null ? this.startLoc.getDirection().multiply(BeamSpell.this.interval) : targetLoc.toVector().subtract(this.startLoc.clone().toVector()).normalize().multiply(BeamSpell.this.interval);
            if (BeamSpell.this.beamVerticalSpread > 0.0f || BeamSpell.this.beamHorizontalSpread > 0.0f) {
                float rx = -1.0f + BeamSpell.this.random.nextFloat() * 2.0f;
                float ry = -1.0f + BeamSpell.this.random.nextFloat() * 2.0f;
                float rz = -1.0f + BeamSpell.this.random.nextFloat() * 2.0f;
                dir.add(new Vector(rx * BeamSpell.this.beamHorizontalSpread, ry * BeamSpell.this.beamVerticalSpread, rz * BeamSpell.this.beamHorizontalSpread));
            }
            BoundingBox box = new BoundingBox(this.currentLoc, BeamSpell.this.hitRadius, BeamSpell.this.verticalHitRadius);
            float d = 0.0f;
            block0: while ((double)d < BeamSpell.this.maxDistance) {
                d += BeamSpell.this.interval;
                this.currentLoc.add(dir);
                if (BeamSpell.this.rotation != 0.0f) {
                    Util.rotateVector(dir, BeamSpell.this.rotation);
                }
                if (BeamSpell.this.gravity != 0.0f) {
                    dir.add(new Vector(0.0f, BeamSpell.this.gravity, 0.0f));
                }
                if (BeamSpell.this.rotation != 0.0f || BeamSpell.this.gravity != 0.0f) {
                    this.currentLoc.setDirection(dir);
                }
                if (BeamSpell.this.zoneManager.willFizzle(this.currentLoc, (Spell)BeamSpell.this)) break;
                if (BeamSpell.this.isTransparent(this.currentLoc.getBlock())) {
                    BeamSpell.this.playSpellEffects(EffectPosition.DISABLED, this.currentLoc);
                    if (BeamSpell.this.groundSpell != null) {
                        BeamSpell.this.groundSpell.castAtLocation(this.caster, this.currentLoc, this.power);
                    }
                    if (BeamSpell.this.stopOnHitGround) break;
                }
                BeamSpell.this.playSpellEffects(EffectPosition.SPECIAL, this.currentLoc);
                if (BeamSpell.this.travelSpell != null) {
                    BeamSpell.this.travelSpell.castAtLocation(this.caster, this.currentLoc, this.power);
                }
                box.setCenter(this.currentLoc);
                for (LivingEntity e : this.startLoc.getWorld().getLivingEntities()) {
                    if (e.equals(this.caster) || e.isDead() || this.immune.contains(e) || !box.contains((Entity)e) || BeamSpell.this.validTargetList != null && !BeamSpell.this.validTargetList.canTarget((Entity)e)) continue;
                    SpellTargetEvent event = new SpellTargetEvent(BeamSpell.this, this.caster, e, this.power);
                    EventUtil.call(event);
                    if (event.isCancelled()) continue;
                    LivingEntity entity = event.getTarget();
                    if (BeamSpell.this.hitSpell != null) {
                        if (BeamSpell.this.hitSpell.isTargetedEntitySpell()) {
                            BeamSpell.this.hitSpell.castAtEntity(this.caster, entity, event.getPower());
                        } else if (BeamSpell.this.hitSpell.isTargetedLocationSpell()) {
                            BeamSpell.this.hitSpell.castAtLocation(this.caster, entity.getLocation(), event.getPower());
                        }
                    }
                    BeamSpell.this.playSpellEffects(EffectPosition.TARGET, (Entity)entity);
                    BeamSpell.this.playSpellEffectsTrail(this.caster.getLocation(), entity.getLocation());
                    this.immune.add((Entity)e);
                    if (!BeamSpell.this.stopOnHitEntity) continue;
                    break block0;
                }
            }
            if (!BeamSpell.this.zoneManager.willFizzle(this.currentLoc, (Spell)BeamSpell.this) && (double)d >= BeamSpell.this.maxDistance) {
                BeamSpell.this.playSpellEffects(EffectPosition.DELAYED, this.currentLoc);
                if (BeamSpell.this.endSpell != null) {
                    BeamSpell.this.endSpell.castAtLocation(this.caster, this.currentLoc, this.power);
                }
            }
        }

        private boolean beamspellutil(LivingEntity caster, LivingEntity target, float power) {
            double dam = this.calcDamage((Player)caster, BeamSpell.this.damage, power);
            if (caster != null && BeamSpell.this.checkPlugins && dam > 0.0) {
                MagicSpellsEntityDamageByEntityEvent event = new MagicSpellsEntityDamageByEntityEvent((Entity)caster, (Entity)target, EntityDamageEvent.DamageCause.ENTITY_ATTACK, dam);
                EventUtil.call((Event)event);
                if (event.isCancelled()) {
                    return false;
                }
                if (!BeamSpell.this.avoidDamageModification) {
                    dam = event.getDamage();
                }
            }
            if (dam > 0.0) {
                if (BeamSpell.this.ignoreArmor) {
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
            if (!BeamSpell.this.validTargetList.canTarget(caster, (Entity)target)) {
                return false;
            }
            this.beamspellutil(caster, target, power);
            BeamSpell.this.playSpellEffects((Entity)caster, (Entity)target);
            return true;
        }

        public boolean castAtEntity(LivingEntity target, float power) {
            if (!BeamSpell.this.validTargetList.canTarget((Entity)target)) {
                return false;
            }
            this.beamspellutil(null, target, power);
            BeamSpell.this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
            return true;
        }

        private double calcDamage(Player caster, double damage, float power) {
            if (BeamSpell.this.eqDamage == null) {
                return damage * (double)power;
            }
            Expression exp = new Expression(MagicSpells.doSubjectVariableReplacements(caster, BeamSpell.this.eqDamage));
            BigDecimal result = exp.eval().setScale(3, RoundingMode.HALF_UP);
            return result.doubleValue() * (double)power;
        }
    }
}
