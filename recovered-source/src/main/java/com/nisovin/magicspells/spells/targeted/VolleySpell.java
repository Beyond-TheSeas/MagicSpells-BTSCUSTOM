/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Arrow
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.metadata.FixedMetadataValue
 *  org.bukkit.metadata.MetadataValue
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.projectiles.ProjectileSource
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellPreImpactEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public class VolleySpell
extends TargetedSpell
implements TargetedLocationSpell,
TargetedEntityFromLocationSpell {
    private static final String METADATA_KEY = "MagicSpellsSource";
    private final VolleySpell thisSpell = this;
    private final int fire = this.getConfigInt("fire", 0);
    private final int speed = this.getConfigInt("speed", 20);
    private final int arrows = this.getConfigInt("arrows", 10);
    private final int spread = this.getConfigInt("spread", 150);
    private final int removeDelay = this.getConfigInt("remove-delay", 0);
    private final int shootInterval = this.getConfigInt("shoot-interval", 0);
    private final int knockbackStrength = this.getConfigInt("knockback-strength", 0);
    private double damage;
    private final float yOffset = this.getConfigFloat("y-offset", 3.0f);
    private final boolean gravity = this.getConfigBoolean("gravity", true);
    private final boolean critical = this.getConfigBoolean("critical", false);
    private final boolean noTarget = this.getConfigBoolean("no-target", false);
    private final boolean powerAffectsSpeed = this.getConfigBoolean("power-affects-speed", false);
    private final boolean powerAffectsArrowCount = this.getConfigBoolean("power-affects-arrow-count", true);

    public VolleySpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity caster, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Block target;
            if (this.noTarget) {
                this.volley(caster, caster.getLocation(), null, power);
                return Spell.PostCastAction.HANDLE_NORMALLY;
            }
            try {
                target = this.getTargetedBlock(caster, power);
            }
            catch (IllegalStateException e) {
                target = null;
            }
            if (target == null || BlockUtils.isAir(target.getType())) {
                return this.noTarget(caster);
            }
            this.volley(caster, caster.getLocation(), target.getLocation(), power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        if (this.noTarget) {
            return false;
        }
        this.volley(caster, caster.getLocation(), target, power);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        if (this.noTarget) {
            return false;
        }
        this.volley(caster, from, target.getLocation(), power);
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        if (this.noTarget) {
            return false;
        }
        this.volley(null, from, target.getLocation(), power);
        return true;
    }

    private void volley(LivingEntity caster, Location from, Location target, float power) {
        Location spawn = from.clone().add(0.0, (double)this.yOffset, 0.0);
        Vector v = this.noTarget || target == null ? from.getDirection() : target.toVector().subtract(spawn.toVector()).normalize();
        if (this.shootInterval <= 0) {
            ArrayList<Arrow> arrowList = new ArrayList<Arrow>();
            int castingArrows = this.powerAffectsArrowCount ? Math.round((float)this.arrows * power) : this.arrows;
            for (int i = 0; i < castingArrows; ++i) {
                float speed = (float)this.speed / 10.0f;
                if (this.powerAffectsSpeed) {
                    speed *= power;
                }
                Arrow a = from.getWorld().spawnArrow(spawn, v, speed, (float)this.spread / 10.0f);
                a.setVelocity(a.getVelocity());
                a.setKnockbackStrength(this.knockbackStrength);
                a.setCritical(this.critical);
                a.setGravity(this.gravity);
                if (caster != null) {
                    a.setShooter((ProjectileSource)caster);
                }
                if (this.fire > 0) {
                    a.setFireTicks(this.fire);
                }
                a.setMetadata(METADATA_KEY, (MetadataValue)new FixedMetadataValue((Plugin)MagicSpells.plugin, (Object)("VolleySpell" + this.internalName)));
                if (this.removeDelay > 0) {
                    arrowList.add(a);
                }
                this.playSpellEffects(EffectPosition.PROJECTILE, (Entity)a);
                this.playTrackingLinePatterns(EffectPosition.DYNAMIC_CASTER_PROJECTILE_LINE, spawn, a.getLocation(), (Entity)caster, (Entity)a);
            }
            if (this.removeDelay > 0) {
                MagicSpells.scheduleDelayedTask(() -> {
                    for (Arrow a : arrowList) {
                        a.remove();
                    }
                    arrowList.clear();
                }, this.removeDelay);
            }
        } else {
            new ArrowShooter(caster, spawn, v, power);
        }
        if (caster != null) {
            if (target != null) {
                this.playSpellEffects((Entity)caster, target);
            } else {
                this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
            }
        } else {
            this.playSpellEffects(EffectPosition.CASTER, from);
            if (target != null) {
                this.playSpellEffects(EffectPosition.TARGET, target);
            }
        }
    }

    @EventHandler
    public void onArrowHit(EntityDamageByEntityEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.PROJECTILE) {
            return;
        }
        if (!(event.getEntity() instanceof LivingEntity)) {
            return;
        }
        Entity damagerEntity = event.getDamager();
        if (!(damagerEntity instanceof Arrow) || !damagerEntity.hasMetadata(METADATA_KEY)) {
            return;
        }
        MetadataValue meta = (MetadataValue)damagerEntity.getMetadata(METADATA_KEY).iterator().next();
        if (!meta.value().equals("VolleySpell" + this.internalName)) {
            return;
        }
        Arrow a = (Arrow)damagerEntity;
        event.setDamage(this.damage);
        SpellPreImpactEvent preImpactEvent = new SpellPreImpactEvent(this.thisSpell, this.thisSpell, (LivingEntity)a.getShooter(), (LivingEntity)event.getEntity(), 1.0f);
        EventUtil.call(preImpactEvent);
        if (!preImpactEvent.getRedirected()) {
            return;
        }
        event.setCancelled(true);
        a.setVelocity(a.getVelocity().multiply(-1));
        a.teleport(a.getLocation().add(a.getVelocity()));
    }

    private class ArrowShooter
    implements Runnable {
        private final LivingEntity caster;
        private final Location spawn;
        private final Vector dir;
        private float speedShooter;
        private final int arrowsShooter;
        private final int taskId;
        private int count;
        private Map<Integer, Arrow> arrowMap;

        private ArrowShooter(LivingEntity caster, Location spawn, Vector dir, float power) {
            this.caster = caster;
            this.spawn = spawn;
            this.dir = dir;
            this.speedShooter = (float)VolleySpell.this.thisSpell.speed / 10.0f;
            int n = this.arrowsShooter = VolleySpell.this.powerAffectsArrowCount ? Math.round((float)VolleySpell.this.thisSpell.arrows * power) : VolleySpell.this.thisSpell.arrows;
            if (VolleySpell.this.powerAffectsSpeed) {
                this.speedShooter *= power;
            }
            this.count = 0;
            if (VolleySpell.this.removeDelay > 0) {
                this.arrowMap = new HashMap<Integer, Arrow>();
            }
            this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, VolleySpell.this.shootInterval);
        }

        @Override
        public void run() {
            Arrow a;
            int old;
            if (this.count < this.arrowsShooter) {
                Arrow a2 = this.spawn.getWorld().spawnArrow(this.spawn, this.dir, this.speedShooter, (float)VolleySpell.this.spread / 10.0f);
                a2.setKnockbackStrength(VolleySpell.this.knockbackStrength);
                a2.setCritical(VolleySpell.this.critical);
                a2.setGravity(VolleySpell.this.gravity);
                VolleySpell.this.playSpellEffects(EffectPosition.PROJECTILE, (Entity)a2);
                VolleySpell.this.playTrackingLinePatterns(EffectPosition.DYNAMIC_CASTER_PROJECTILE_LINE, this.caster.getLocation(), a2.getLocation(), (Entity)this.caster, (Entity)a2);
                a2.setVelocity(a2.getVelocity());
                if (this.caster != null) {
                    a2.setShooter((ProjectileSource)this.caster);
                }
                if (VolleySpell.this.fire > 0) {
                    a2.setFireTicks(VolleySpell.this.fire);
                }
                a2.setMetadata(VolleySpell.METADATA_KEY, (MetadataValue)new FixedMetadataValue((Plugin)MagicSpells.plugin, (Object)("VolleySpell" + VolleySpell.this.internalName)));
                if (VolleySpell.this.removeDelay > 0) {
                    this.arrowMap.put(this.count, a2);
                }
            }
            if (VolleySpell.this.removeDelay > 0 && (old = this.count - VolleySpell.this.removeDelay) > 0 && (a = this.arrowMap.remove(old)) != null) {
                a.remove();
            }
            if (this.count >= this.arrowsShooter + VolleySpell.this.removeDelay) {
                MagicSpells.cancelTask(this.taskId);
            }
            ++this.count;
        }
    }
}

