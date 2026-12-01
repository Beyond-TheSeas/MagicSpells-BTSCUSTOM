/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.event.player.PlayerArmorStandManipulateEvent
 *  org.bukkit.inventory.EntityEquipment
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.LocationUtil;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

public class TotemSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final Set<Totem> totems;
    private final PulserTicker ticker;
    private final int yOffset;
    private final int interval;
    private final int totalPulses;
    private final int capPerPlayer;
    private double maxDistanceSquared;
    private final boolean marker;
    private final boolean gravity;
    private final boolean visibility;
    private final boolean targetable;
    private final boolean totemNameVisible;
    private final boolean onlyCountOnSuccess;
    private final boolean centerStand;
    private final boolean allowCasterTarget;
    private final boolean silenced;
    private final String strAtCap;
    private final String totemName;
    private ItemStack helmet;
    private ItemStack chestplate;
    private ItemStack leggings;
    private ItemStack boots;
    private ItemStack mainHand;
    private ItemStack offHand;
    private final List<String> spellNames;
    private List<TargetedLocationSpell> spells;
    private final String spellNameOnBreak;
    private TargetedLocationSpell spellOnBreak;

    public TotemSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        MagicItem magicBootsItem;
        MagicItem magicLeggingsItem;
        MagicItem magicChestplateItem;
        MagicItem magicHelmetItem;
        MagicItem magicOffHandItem;
        MagicItem magicMainHandItem = MagicItems.getMagicItemFromString(this.getConfigString("main-hand", ""));
        if (magicMainHandItem != null) {
            this.mainHand = magicMainHandItem.getItemStack();
            if (this.mainHand != null && BlockUtils.isAir(this.mainHand.getType())) {
                this.mainHand = null;
            }
        }
        if ((magicOffHandItem = MagicItems.getMagicItemFromString(this.getConfigString("off-hand", ""))) != null) {
            this.offHand = magicOffHandItem.getItemStack();
            if (this.offHand != null && BlockUtils.isAir(this.offHand.getType())) {
                this.offHand = null;
            }
        }
        if ((magicHelmetItem = MagicItems.getMagicItemFromString(this.getConfigString("helmet", ""))) != null) {
            this.helmet = magicHelmetItem.getItemStack();
            if (this.helmet != null && BlockUtils.isAir(this.helmet.getType())) {
                this.helmet = null;
            }
        }
        if ((magicChestplateItem = MagicItems.getMagicItemFromString(this.getConfigString("chestplate", ""))) != null) {
            this.chestplate = magicChestplateItem.getItemStack();
            if (this.chestplate != null && BlockUtils.isAir(this.chestplate.getType())) {
                this.chestplate = null;
            }
        }
        if ((magicLeggingsItem = MagicItems.getMagicItemFromString(this.getConfigString("leggings", ""))) != null) {
            this.leggings = magicLeggingsItem.getItemStack();
            if (this.leggings != null && BlockUtils.isAir(this.leggings.getType())) {
                this.leggings = null;
            }
        }
        if ((magicBootsItem = MagicItems.getMagicItemFromString(this.getConfigString("boots", ""))) != null) {
            this.boots = magicBootsItem.getItemStack();
            if (this.boots != null && BlockUtils.isAir(this.boots.getType())) {
                this.boots = null;
            }
        }
        if (this.mainHand != null) {
            this.mainHand.setAmount(1);
        }
        if (this.offHand != null) {
            this.offHand.setAmount(1);
        }
        if (this.helmet != null) {
            this.helmet.setAmount(1);
        }
        if (this.chestplate != null) {
            this.chestplate.setAmount(1);
        }
        if (this.leggings != null) {
            this.leggings.setAmount(1);
        }
        if (this.boots != null) {
            this.boots.setAmount(1);
        }
        this.yOffset = this.getConfigInt("y-offset", 0);
        this.interval = this.getConfigInt("interval", 30);
        this.totalPulses = this.getConfigInt("total-pulses", 5);
        this.capPerPlayer = this.getConfigInt("cap-per-player", 10);
        this.maxDistanceSquared = this.getConfigDouble("max-distance", 30.0);
        this.maxDistanceSquared *= this.maxDistanceSquared;
        this.marker = this.getConfigBoolean("marker", false);
        this.gravity = this.getConfigBoolean("gravity", false);
        this.visibility = this.getConfigBoolean("visible", true);
        this.targetable = this.getConfigBoolean("targetable", true);
        this.totemNameVisible = this.getConfigBoolean("totem-name-visible", true);
        this.onlyCountOnSuccess = this.getConfigBoolean("only-count-on-success", false);
        this.centerStand = this.getConfigBoolean("center-stand", true);
        this.allowCasterTarget = this.getConfigBoolean("allow-caster-target", false);
        this.silenced = this.getConfigBoolean("silenced", false);
        this.strAtCap = this.getConfigString("str-at-cap", "You have too many effects at once.");
        this.totemName = this.getConfigString("totem-name", "");
        this.spellNames = this.getConfigStringList("spells", null);
        this.spellNameOnBreak = this.getConfigString("spell-on-break", "");
        this.totems = new HashSet<Totem>();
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
                MagicSpells.error("TotemSpell '" + this.internalName + "' has an invalid spell-on-break defined");
            }
        }
        if (this.spells.isEmpty()) {
            MagicSpells.error("TotemSpell '" + this.internalName + "' has no spells defined!");
        }
    }

    @Override
    public void turnOff() {
        for (Totem t : this.totems) {
            t.stop();
        }
        this.totems.clear();
        this.ticker.stop();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity caster, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            if (this.capPerPlayer > 0) {
                int count = 0;
                for (Totem pulser : this.totems) {
                    if (!pulser.caster.equals(caster) || ++count < this.capPerPlayer) continue;
                    this.sendMessage(this.strAtCap, caster, args2);
                    return Spell.PostCastAction.ALREADY_HANDLED;
                }
            }
            List<Block> lastTwo = this.getLastTwoTargetedBlocks(caster, power);
            Block target = null;
            if (lastTwo != null && lastTwo.size() == 2) {
                target = lastTwo.get(0);
            }
            if (target == null) {
                return this.noTarget(caster);
            }
            if (this.yOffset > 0) {
                target = target.getRelative(BlockFace.UP, this.yOffset);
            } else if (this.yOffset < 0) {
                target = target.getRelative(BlockFace.DOWN, this.yOffset);
            }
            if (!BlockUtils.isAir(target.getType()) && target.getType() != Material.SNOW && target.getType() != Material.LONG_GRASS) {
                return this.noTarget(caster);
            }
            if (target != null) {
                SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, caster, target.getLocation(), power);
                EventUtil.call(event);
                if (event.isCancelled()) {
                    return this.noTarget(caster);
                }
                target = event.getTargetLocation().getBlock();
                power = event.getPower();
            }
            this.createTotem(caster, target.getLocation(), power);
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
        if (BlockUtils.isAir(block.getType()) || block.getType() == Material.SNOW || block.getType() == Material.LONG_GRASS) {
            if (!this.centerStand) {
                Location loc = target.clone();
                this.createTotem(caster, loc, power);
            } else {
                this.createTotem(caster, block.getLocation(), power);
            }
            return true;
        }
        if (BlockUtils.isAir((block = block.getRelative(BlockFace.UP)).getType()) || block.getType() == Material.SNOW || block.getType() == Material.LONG_GRASS) {
            if (!this.centerStand) {
                Location loc = target.clone();
                this.createTotem(caster, loc, power);
            } else {
                this.createTotem(caster, block.getLocation(), power);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return this.castAtLocation(null, target, power);
    }

    private void createTotem(LivingEntity caster, Location loc, float power) {
        Location loc2 = loc.clone();
        if (this.centerStand) {
            loc2 = loc.clone().add(0.5, 0.0, 0.5);
        }
        this.totems.add(new Totem(caster, loc2, power));
        this.ticker.start();
        if (caster != null) {
            this.playSpellEffects((Entity)caster, loc2);
        } else {
            this.playSpellEffects(EffectPosition.TARGET, loc2);
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (this.totems.isEmpty()) {
            return;
        }
        Player player = event.getEntity();
        Iterator<Totem> iter = this.totems.iterator();
        while (iter.hasNext()) {
            Totem pulser = iter.next();
            if (pulser.caster == null || !pulser.caster.equals(player)) continue;
            pulser.stop();
            iter.remove();
        }
    }

    @EventHandler
    public void onSpellTarget(SpellTargetEvent e) {
        LivingEntity target = e.getTarget();
        if (this.totems.isEmpty()) {
            return;
        }
        for (Totem t : this.totems) {
            if (target.equals(t.armorStand) && !this.targetable) {
                e.setCancelled(true);
                continue;
            }
            if (!e.getCaster().equals(t.caster) || !target.equals(t.armorStand) || this.allowCasterTarget) continue;
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onArmorStandManipulate(PlayerArmorStandManipulateEvent e) {
        if (this.totems.isEmpty()) {
            return;
        }
        for (Totem t : this.totems) {
            if (!t.armorStand.equals(e.getRightClicked())) continue;
            e.setCancelled(true);
        }
    }

    private class PulserTicker
    implements Runnable {
        private int taskId = -1;

        private PulserTicker() {
        }

        private void start() {
            if (this.taskId < 0) {
                this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, TotemSpell.this.interval);
            }
        }

        @Override
        public void run() {
            for (Totem p : new HashSet(TotemSpell.this.totems)) {
                boolean remove = p.pulse();
                if (!remove) continue;
                TotemSpell.this.totems.remove(p);
            }
            if (TotemSpell.this.totems.isEmpty()) {
                this.stop();
            }
        }

        private void stop() {
            if (this.taskId > 0) {
                MagicSpells.cancelTask(this.taskId);
                this.taskId = -1;
            }
        }
    }

    private class Totem {
        private final LivingEntity caster;
        private final LivingEntity armorStand;
        private Location totemLocation;
        private final EntityEquipment totemEquipment;
        private final float power;
        private int pulseCount;

        private Totem(LivingEntity caster, Location loc, float power) {
            this.caster = caster;
            this.power = power;
            this.pulseCount = 0;
            loc.setYaw(caster.getLocation().getYaw());
            this.armorStand = (LivingEntity)loc.getWorld().spawnEntity(loc, EntityType.ARMOR_STAND);
            if (!TotemSpell.this.totemName.isEmpty()) {
                if (caster instanceof Player) {
                    this.armorStand.setCustomName(MagicSpells.doArgumentAndVariableSubstitution(Util.colorize(TotemSpell.this.totemName), (Player)caster, null));
                } else {
                    this.armorStand.setCustomName(Util.colorize(TotemSpell.this.totemName));
                }
                this.armorStand.setCustomNameVisible(TotemSpell.this.totemNameVisible);
            }
            this.totemEquipment = this.armorStand.getEquipment();
            this.armorStand.setGravity(TotemSpell.this.gravity);
            this.armorStand.addScoreboardTag("MS_Totem");
            if (TotemSpell.this.mainHand != null) {
                this.totemEquipment.setItemInMainHand(TotemSpell.this.mainHand);
            }
            if (TotemSpell.this.offHand != null) {
                this.totemEquipment.setItemInOffHand(TotemSpell.this.offHand);
            }
            if (TotemSpell.this.helmet != null) {
                this.totemEquipment.setHelmet(TotemSpell.this.helmet);
            }
            if (TotemSpell.this.chestplate != null) {
                this.totemEquipment.setChestplate(TotemSpell.this.chestplate);
            }
            if (TotemSpell.this.leggings != null) {
                this.totemEquipment.setLeggings(TotemSpell.this.leggings);
            }
            if (TotemSpell.this.boots != null) {
                this.totemEquipment.setBoots(TotemSpell.this.boots);
            }
            ((ArmorStand)this.armorStand).setVisible(TotemSpell.this.visibility);
            ((ArmorStand)this.armorStand).setMarker(TotemSpell.this.marker);
            this.armorStand.setSilent(TotemSpell.this.silenced);
            this.armorStand.setInvulnerable(true);
            this.totemLocation = this.armorStand.getLocation();
        }

        private boolean pulse() {
            this.totemLocation = this.armorStand.getLocation();
            if (this.caster == null) {
                if (!this.armorStand.isDead()) {
                    return this.activate();
                }
                this.stop();
                return true;
            }
            if (this.caster.isValid() && !this.armorStand.isDead() && this.totemLocation.getChunk().isLoaded()) {
                if (TotemSpell.this.maxDistanceSquared > 0.0 && (!LocationUtil.isSameWorld(this.totemLocation, this.caster) || this.totemLocation.distanceSquared(this.caster.getLocation()) > TotemSpell.this.maxDistanceSquared)) {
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
            for (TargetedLocationSpell spell : TotemSpell.this.spells) {
                if (this.caster != null) {
                    activated = spell.castAtLocation(this.caster, this.totemLocation, this.power) || activated;
                    continue;
                }
                activated = spell.castAtLocation(this.totemLocation, this.power) || activated;
            }
            TotemSpell.this.playSpellEffects(EffectPosition.SPECIAL, this.totemLocation);
            if (TotemSpell.this.totalPulses > 0 && (activated || !TotemSpell.this.onlyCountOnSuccess)) {
                ++this.pulseCount;
                if (this.pulseCount >= TotemSpell.this.totalPulses) {
                    this.stop();
                    return true;
                }
            }
            return false;
        }

        private void stop() {
            if (!this.totemLocation.getChunk().isLoaded()) {
                this.totemLocation.getChunk().load();
            }
            this.armorStand.remove();
            TotemSpell.this.playSpellEffects(EffectPosition.DISABLED, this.totemLocation);
            if (TotemSpell.this.spellOnBreak != null) {
                if (this.caster == null) {
                    TotemSpell.this.spellOnBreak.castAtLocation(this.totemLocation, this.power);
                } else if (this.caster.isValid()) {
                    TotemSpell.this.spellOnBreak.castAtLocation(this.caster, this.totemLocation, this.power);
                }
            }
        }
    }
}

