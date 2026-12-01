/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.FallingBlock
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityChangeBlockEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

public class DestroySpell
extends TargetedSpell
implements TargetedLocationSpell,
TargetedEntityFromLocationSpell {
    private Set<Material> blockTypesToThrow;
    private Set<Material> blockTypesToRemove;
    private final Set<FallingBlock> fallingBlocks;
    private final int vertRadius = this.getConfigInt("vert-radius", 3);
    private final int horizRadius = this.getConfigInt("horiz-radius", 3);
    private final int fallingBlockDamage = this.getConfigInt("falling-block-damage", 0);
    private final float velocity;
    private final boolean preventLandingBlocks;
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor = this.getConfigBoolean("ignore-armor", false);
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;
    private final VelocityType velocityType;

    public DestroySpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> toRemove;
        String vType;
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
        this.velocity = this.getConfigFloat("velocity", 0.0f);
        this.preventLandingBlocks = this.getConfigBoolean("prevent-landing-blocks", false);
        switch (vType = this.getConfigString("velocity-type", "none")) {
            case "up": {
                this.velocityType = VelocityType.UP;
                break;
            }
            case "random": {
                this.velocityType = VelocityType.RANDOM;
                break;
            }
            case "randomup": {
                this.velocityType = VelocityType.RANDOMUP;
                break;
            }
            case "down": {
                this.velocityType = VelocityType.DOWN;
                break;
            }
            case "toward": {
                this.velocityType = VelocityType.TOWARD;
                break;
            }
            case "away": {
                this.velocityType = VelocityType.AWAY;
                break;
            }
            default: {
                this.velocityType = VelocityType.NONE;
            }
        }
        this.fallingBlocks = new HashSet<FallingBlock>();
        List<String> toThrow = this.getConfigStringList("block-types-to-throw", null);
        if (toThrow != null && !toThrow.isEmpty()) {
            this.blockTypesToThrow = EnumSet.noneOf(Material.class);
            for (String s : toThrow) {
                Material m = Util.getMaterial(s);
                if (m == null) continue;
                this.blockTypesToThrow.add(m);
            }
        }
        if ((toRemove = this.getConfigStringList("block-types-to-remove", null)) != null && !toRemove.isEmpty()) {
            this.blockTypesToRemove = EnumSet.noneOf(Material.class);
            for (String s : toRemove) {
                Material m = Util.getMaterial(s);
                if (m == null) continue;
                this.blockTypesToRemove.add(m);
            }
        }
        if (this.preventLandingBlocks) {
            this.registerEvents(new FallingBlockListener());
            MagicSpells.scheduleRepeatingTask(() -> {
                if (this.fallingBlocks.isEmpty()) {
                    return;
                }
                this.fallingBlocks.removeIf(fallingBlock -> !fallingBlock.isValid());
            }, 600, 600);
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Object b = this.getTargetedBlock(livingEntity, power);
            if (b != null && !BlockUtils.isAir(b.getType())) {
                SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, livingEntity, b.getLocation(), power);
                EventUtil.call(event);
                b = event.isCancelled() ? null : event.getTargetLocation().getBlock();
            }
            if (b != null && !BlockUtils.isAir(b.getType())) {
                Location loc = b.getLocation().add(0.5, 0.5, 0.5);
                this.doIt(livingEntity.getLocation(), loc);
                this.playSpellEffects((Entity)livingEntity, loc);
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        this.doIt(caster.getLocation(), target);
        this.playSpellEffects((Entity)caster, target);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        this.doIt(from, target.getLocation());
        this.playSpellEffects(from, (Entity)target);
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        this.doIt(from, target.getLocation());
        this.playSpellEffects(from, (Entity)target);
        return true;
    }

    private void doIt(Location source, Location target) {
        int centerX = target.getBlockX();
        int centerY = target.getBlockY();
        int centerZ = target.getBlockZ();
        ArrayList<Block> blocksToThrow = new ArrayList<Block>();
        ArrayList<Block> blocksToRemove = new ArrayList<Block>();
        for (int y = centerY - this.vertRadius; y <= centerY + this.vertRadius; ++y) {
            for (int x = centerX - this.horizRadius; x <= centerX + this.horizRadius; ++x) {
                for (int z = centerZ - this.horizRadius; z <= centerZ + this.horizRadius; ++z) {
                    Block b = target.getWorld().getBlockAt(x, y, z);
                    if (b.getType() == Material.BEDROCK || BlockUtils.isAir(b.getType())) continue;
                    if (this.blockTypesToThrow != null) {
                        if (this.blockTypesToThrow.contains(b.getType())) {
                            blocksToThrow.add(b);
                            continue;
                        }
                        if (this.blockTypesToRemove != null && this.blockTypesToRemove.contains(b.getType())) {
                            blocksToRemove.add(b);
                            continue;
                        }
                        if (b.getType().isSolid()) continue;
                        blocksToRemove.add(b);
                        continue;
                    }
                    if (b.getType().isSolid()) {
                        blocksToThrow.add(b);
                        continue;
                    }
                    blocksToRemove.add(b);
                }
            }
        }
        for (Block b : blocksToRemove) {
            b.setType(Material.AIR);
        }
        for (Block b : blocksToThrow) {
            Vector v;
            Material material = b.getType();
            Location l = b.getLocation().clone().add(0.5, 0.5, 0.5);
            FallingBlock fb = b.getWorld().spawnFallingBlock(l, material, b.getData());
            fb.setDropItem(false);
            this.playSpellEffects(EffectPosition.PROJECTILE, (Entity)fb);
            this.playTrackingLinePatterns(EffectPosition.DYNAMIC_CASTER_PROJECTILE_LINE, source, fb.getLocation(), null, (Entity)fb);
            if (this.velocityType == VelocityType.UP) {
                v = new Vector(0.0f, this.velocity, 0.0f);
                v.setY(v.getY() + (Math.random() - 0.5) / 4.0);
            } else if (this.velocityType == VelocityType.RANDOM) {
                v = new Vector(Math.random() - 0.5, Math.random() - 0.5, Math.random() - 0.5);
                v.normalize().multiply(this.velocity);
            } else if (this.velocityType == VelocityType.RANDOMUP) {
                v = new Vector(Math.random() - 0.5, Math.random() / 2.0, Math.random() - 0.5);
                v.normalize().multiply(this.velocity);
                fb.setVelocity(v);
            } else {
                v = this.velocityType == VelocityType.DOWN ? new Vector(0.0f, -this.velocity, 0.0f) : (this.velocityType == VelocityType.TOWARD ? source.toVector().subtract(l.toVector()).normalize().multiply(this.velocity) : (this.velocityType == VelocityType.AWAY ? l.toVector().subtract(source.toVector()).normalize().multiply(this.velocity) : new Vector(0.0, (Math.random() - 0.5) / 4.0, 0.0)));
            }
            if (v != null) {
                fb.setVelocity(v);
            }
            if (this.fallingBlockDamage > 0) {
                MagicSpells.getVolatileCodeHandler().setFallingBlockHurtEntities(fb, this.fallingBlockDamage, this.fallingBlockDamage);
            }
            if (this.preventLandingBlocks) {
                this.fallingBlocks.add(fb);
            }
            b.setType(Material.AIR);
        }
    }

    private boolean destroyutil(LivingEntity caster, LivingEntity target, float power) {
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
        this.destroyutil(caster, target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.destroyutil(null, target, power);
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

    public static enum VelocityType {
        NONE,
        UP,
        RANDOM,
        RANDOMUP,
        DOWN,
        TOWARD,
        AWAY;

    }

    class FallingBlockListener
    implements Listener {
        FallingBlockListener() {
        }

        @EventHandler
        public void onBlockLand(EntityChangeBlockEvent event) {
            boolean removed = DestroySpell.this.fallingBlocks.remove(event.getEntity());
            if (removed) {
                event.setCancelled(true);
            }
        }
    }
}
