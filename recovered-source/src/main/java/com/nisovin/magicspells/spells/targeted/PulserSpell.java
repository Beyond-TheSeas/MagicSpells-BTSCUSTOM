/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.block.BlockPistonExtendEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.event.entity.EntityExplodeEvent
 *  org.bukkit.event.entity.PlayerDeathEvent
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.LocationUtil;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public class PulserSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final Map<Block, Pulser> pulsers;
    private Material material;
    private final String materialName = this.getConfigString("block-type", "DIAMOND_BLOCK");
    private final int yOffset;
    private final int interval;
    private final int totalPulses;
    private final int capPerPlayer;
    private double maxDistanceSquared;
    private final boolean checkFace;
    private final boolean unbreakable;
    private final boolean onlyCountOnSuccess;
    private final List<String> spellNames;
    private List<TargetedLocationSpell> spells;
    private final String spellNameOnBreak;
    private TargetedLocationSpell spellOnBreak;
    private final String strAtCap;
    private final PulserTicker ticker;
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor;
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;

    public PulserSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.material = Util.getMaterial(this.materialName);
        if (this.material == null || !this.material.isBlock()) {
            MagicSpells.error("PulserSpell '" + this.internalName + "' has an invalid block-type defined");
            this.material = null;
        }
        this.yOffset = this.getConfigInt("y-offset", 0);
        this.interval = this.getConfigInt("interval", 30);
        this.totalPulses = this.getConfigInt("total-pulses", 5);
        this.capPerPlayer = this.getConfigInt("cap-per-player", 10);
        this.maxDistanceSquared = this.getConfigDouble("max-distance", 30.0);
        this.maxDistanceSquared *= this.maxDistanceSquared;
        this.checkFace = this.getConfigBoolean("check-face", true);
        this.unbreakable = this.getConfigBoolean("unbreakable", false);
        this.onlyCountOnSuccess = this.getConfigBoolean("only-count-on-success", false);
        this.spellNames = this.getConfigStringList("spells", null);
        this.spellNameOnBreak = this.getConfigString("spell-on-break", "");
        this.strAtCap = this.getConfigString("str-at-cap", "You have too many effects at once.");
        this.ignoreArmor = this.getConfigBoolean("ignore-armor", false);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
        this.pulsers = new HashMap<Block, Pulser>();
        this.ticker = new PulserTicker();
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spells = new ArrayList<TargetedLocationSpell>();
        if (this.spellNames != null && !this.spellNames.isEmpty()) {
            for (String spellName : this.spellNames) {
                Spell spell = MagicSpells.getSpellByInternalName(spellName);
                if (!(spell instanceof TargetedLocationSpell)) continue;
                this.spells.add((TargetedLocationSpell)((Object)spell));
            }
        }
        if (!this.spellNameOnBreak.isEmpty()) {
            Spell spell = MagicSpells.getSpellByInternalName(this.spellNameOnBreak);
            if (spell instanceof TargetedLocationSpell) {
                this.spellOnBreak = (TargetedLocationSpell)((Object)spell);
            } else {
                MagicSpells.error("PulserSpell '" + this.internalName + "' has an invalid spell-on-break defined");
            }
        }
        if (this.spells.isEmpty()) {
            MagicSpells.error("PulserSpell '" + this.internalName + "' has no spells defined!");
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            if (this.capPerPlayer > 0) {
                int count = 0;
                for (Pulser pulser : this.pulsers.values()) {
                    if (!pulser.caster.equals(livingEntity) || ++count < this.capPerPlayer) continue;
                    this.sendMessage(this.strAtCap, livingEntity, args2);
                    return Spell.PostCastAction.ALREADY_HANDLED;
                }
            }
            List<Block> lastTwo = this.getLastTwoTargetedBlocks(livingEntity, power);
            Block target = null;
            if (lastTwo != null && lastTwo.size() == 2) {
                target = lastTwo.get(0);
            }
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            if (this.yOffset > 0) {
                target = target.getRelative(BlockFace.UP, this.yOffset);
            } else if (this.yOffset < 0) {
                target = target.getRelative(BlockFace.DOWN, this.yOffset);
            }
            if (!BlockUtils.isPathable(target)) {
                return this.noTarget(livingEntity);
            }
            if (target != null) {
                SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, livingEntity, target.getLocation(), power);
                EventUtil.call(event);
                if (event.isCancelled()) {
                    return this.noTarget(livingEntity);
                }
                target = event.getTargetLocation().getBlock();
                power = event.getPower();
            }
            this.createPulser(livingEntity, target, power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        Block block = target.getBlock();
        if (this.yOffset > 0) {
            block = block.getRelative(BlockFace.UP, this.yOffset);
        } else if (this.yOffset < 0) {
            block = block.getRelative(BlockFace.DOWN, this.yOffset);
        }
        if (BlockUtils.isPathable(block)) {
            this.createPulser(caster, block, power);
            return true;
        }
        if (this.checkFace && BlockUtils.isPathable(block = block.getRelative(BlockFace.UP))) {
            this.createPulser(caster, block, power);
            return true;
        }
        return false;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return this.castAtLocation(null, target, power);
    }

    private void createPulser(LivingEntity caster, Block block, float power) {
        if (this.material == null) {
            return;
        }
        block.setType(this.material);
        this.pulsers.put(block, new Pulser(caster, block, power));
        this.ticker.start();
        if (caster != null) {
            this.playSpellEffects((Entity)caster, block.getLocation().add(0.5, 0.5, 0.5));
        } else {
            this.playSpellEffects(EffectPosition.TARGET, block.getLocation().add(0.5, 0.5, 0.5));
        }
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onBlockBreak(BlockBreakEvent event) {
        Pulser pulser = this.pulsers.get(event.getBlock());
        if (pulser == null) {
            return;
        }
        event.setCancelled(true);
        if (this.unbreakable) {
            return;
        }
        pulser.stop();
        event.getBlock().setType(Material.AIR);
        this.pulsers.remove(event.getBlock());
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (this.pulsers.isEmpty()) {
            return;
        }
        Iterator iter = event.blockList().iterator();
        while (iter.hasNext()) {
            Block b = (Block)iter.next();
            Pulser pulser = this.pulsers.get(b);
            if (pulser == null) continue;
            iter.remove();
            if (this.unbreakable) continue;
            pulser.stop();
            this.pulsers.remove(b);
        }
    }

    @EventHandler(priority=EventPriority.NORMAL, ignoreCancelled=true)
    public void onPiston(BlockPistonExtendEvent event) {
        if (this.pulsers.isEmpty()) {
            return;
        }
        for (Block b : event.getBlocks()) {
            Pulser pulser = this.pulsers.get(b);
            if (pulser == null) continue;
            event.setCancelled(true);
            if (this.unbreakable) continue;
            pulser.stop();
            this.pulsers.remove(b);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        if (this.pulsers.isEmpty()) {
            return;
        }
        Player player = event.getEntity();
        Iterator<Pulser> iter = this.pulsers.values().iterator();
        while (iter.hasNext()) {
            Pulser pulser = iter.next();
            if (pulser.caster == null || !pulser.caster.equals(player)) continue;
            pulser.stop();
            iter.remove();
        }
    }

    @Override
    public void turnOff() {
        for (Pulser p : new ArrayList<Pulser>(this.pulsers.values())) {
            p.stop();
        }
        this.pulsers.clear();
        this.ticker.stop();
    }

    private class PulserTicker
    implements Runnable {
        private int taskId = -1;

        private PulserTicker() {
        }

        private void start() {
            if (this.taskId < 0) {
                this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, PulserSpell.this.interval);
            }
        }

        private void stop() {
            if (this.taskId > 0) {
                MagicSpells.cancelTask(this.taskId);
                this.taskId = -1;
            }
        }

        @Override
        public void run() {
            for (Map.Entry entry : new HashMap(PulserSpell.this.pulsers).entrySet()) {
                boolean remove = ((Pulser)entry.getValue()).pulse();
                if (!remove) continue;
                PulserSpell.this.pulsers.remove(entry.getKey());
            }
            if (PulserSpell.this.pulsers.isEmpty()) {
                this.stop();
            }
        }

        private boolean pulserspellutil(LivingEntity caster, LivingEntity target, float power) {
            double dam = this.calcDamage((Player)caster, PulserSpell.this.damage, power);
            if (caster != null && PulserSpell.this.checkPlugins && dam > 0.0) {
                MagicSpellsEntityDamageByEntityEvent event = new MagicSpellsEntityDamageByEntityEvent((Entity)caster, (Entity)target, EntityDamageEvent.DamageCause.ENTITY_ATTACK, dam);
                EventUtil.call((Event)event);
                if (event.isCancelled()) {
                    return false;
                }
                if (!PulserSpell.this.avoidDamageModification) {
                    dam = event.getDamage();
                }
            }
            if (dam > 0.0) {
                if (PulserSpell.this.ignoreArmor) {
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
            if (!PulserSpell.this.validTargetList.canTarget(caster, (Entity)target)) {
                return false;
            }
            this.pulserspellutil(caster, target, power);
            PulserSpell.this.playSpellEffects((Entity)caster, (Entity)target);
            return true;
        }

        public boolean castAtEntity(LivingEntity target, float power) {
            if (!PulserSpell.this.validTargetList.canTarget((Entity)target)) {
                return false;
            }
            this.pulserspellutil(null, target, power);
            PulserSpell.this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
            return true;
        }

        private double calcDamage(Player caster, double damage, float power) {
            if (PulserSpell.this.eqDamage == null) {
                return damage * (double)power;
            }
            Expression exp = new Expression(MagicSpells.doSubjectVariableReplacements(caster, PulserSpell.this.eqDamage));
            BigDecimal result = exp.eval().setScale(3, RoundingMode.HALF_UP);
            return result.doubleValue() * (double)power;
        }
    }

    private class Pulser {
        private final LivingEntity caster;
        private final Block block;
        private final Location location;
        private final float power;
        private int pulseCount;

        private Pulser(LivingEntity caster, Block block, float power) {
            this.caster = caster;
            this.block = block;
            this.location = block.getLocation().add(0.5, 0.5, 0.5);
            this.power = power;
            this.pulseCount = 0;
        }

        private boolean pulse() {
            if (this.caster == null) {
                if (PulserSpell.this.material.equals((Object)this.block.getType()) && this.block.getWorld().isChunkLoaded(this.block.getX() >> 4, this.block.getZ() >> 4)) {
                    return this.activate();
                }
                this.stop();
                return true;
            }
            if (this.caster.isValid() && PulserSpell.this.material.equals((Object)this.block.getType()) && this.block.getWorld().isChunkLoaded(this.block.getX() >> 4, this.block.getZ() >> 4)) {
                if (PulserSpell.this.maxDistanceSquared > 0.0 && (!LocationUtil.isSameWorld(this.location, this.caster) || this.location.distanceSquared(this.caster.getLocation()) > PulserSpell.this.maxDistanceSquared)) {
                    this.stop();
                    return true;
                }
                return this.activate();
            }
            this.stop();
            return true;
        }

        private boolean activate() {
            boolean activated = false;
            for (TargetedLocationSpell spell : PulserSpell.this.spells) {
                if (this.caster != null) {
                    activated = spell.castAtLocation(this.caster, this.location, this.power) || activated;
                    continue;
                }
                activated = spell.castAtLocation(this.location, this.power) || activated;
            }
            PulserSpell.this.playSpellEffects(EffectPosition.DELAYED, this.location);
            if (PulserSpell.this.totalPulses > 0 && (activated || !PulserSpell.this.onlyCountOnSuccess)) {
                ++this.pulseCount;
                if (this.pulseCount >= PulserSpell.this.totalPulses) {
                    this.stop();
                    return true;
                }
            }
            return false;
        }

        private void stop() {
            if (!this.block.getWorld().isChunkLoaded(this.block.getX() >> 4, this.block.getZ() >> 4)) {
                this.block.getChunk().load();
            }
            this.block.setType(Material.AIR);
            PulserSpell.this.playSpellEffects(EffectPosition.BLOCK_DESTRUCTION, this.block.getLocation());
            if (PulserSpell.this.spellOnBreak == null) {
                return;
            }
            if (this.caster == null) {
                PulserSpell.this.spellOnBreak.castAtLocation(this.location, this.power);
            } else if (this.caster.isValid()) {
                PulserSpell.this.spellOnBreak.castAtLocation(this.caster, this.location, this.power);
            }
        }
    }
}
