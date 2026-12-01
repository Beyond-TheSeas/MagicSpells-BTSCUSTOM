/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockState
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.MagicSpellsBlockPlaceEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TemporaryBlockSet;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.util.Vector;

public class WallSpell
extends InstantSpell
implements TargetedLocationSpell {
    private final Map<UUID, TemporaryBlockSet> blockSets = new HashMap<UUID, TemporaryBlockSet>();
    private final List<Material> materials = new ArrayList<Material>();
    private final String strNoTarget = this.getConfigString("str-no-target", "Unable to create a wall.");
    private Subspell spellOnBreak;
    private final String spellOnBreakName;
    private int yOffset;
    private final int distance;
    private final int wallWidth;
    private final int wallDepth;
    private final int wallHeight;
    private final int wallDuration;
    private final boolean checkPlugins;
    private final boolean preventDrops;
    private final boolean alwaysOnGround;
    private final boolean preventBreaking;
    private final boolean checkPluginsPerBlock;

    public WallSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> blocks = this.getConfigStringList("wall-types", null);
        if (blocks != null && !blocks.isEmpty()) {
            for (String s : blocks) {
                Material material = Util.getMaterial(s);
                if (material == null || !material.isBlock()) continue;
                this.materials.add(material);
            }
        }
        this.spellOnBreakName = this.getConfigString("spell-on-break", "");
        this.yOffset = this.getConfigInt("y-offset", -1);
        this.distance = this.getConfigInt("distance", 3);
        this.wallWidth = this.getConfigInt("wall-width", 5);
        this.wallDepth = this.getConfigInt("wall-depth", 1);
        this.wallHeight = this.getConfigInt("wall-height", 3);
        this.wallDuration = this.getConfigInt("wall-duration", 15);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.preventDrops = this.getConfigBoolean("prevent-drops", true);
        this.alwaysOnGround = this.getConfigBoolean("always-on-ground", false);
        this.preventBreaking = this.getConfigBoolean("prevent-breaking", false);
        this.checkPluginsPerBlock = this.getConfigBoolean("check-plugins-per-block", this.checkPlugins);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellOnBreak = new Subspell(this.spellOnBreakName);
        if (!this.spellOnBreak.process()) {
            if (!this.spellOnBreakName.isEmpty()) {
                MagicSpells.error("WallSpell '" + this.internalName + "' has an invalid spell-on-break defined!");
            }
            this.spellOnBreak = null;
        }
        if ((this.preventBreaking || this.preventDrops || this.spellOnBreak != null) && this.wallDuration > 0) {
            this.registerEvents(new BreakListener());
        }
    }

    @Override
    public void turnOff() {
        for (TemporaryBlockSet set : this.blockSets.values()) {
            set.remove();
        }
        this.blockSets.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            if (this.materials == null || this.materials.isEmpty()) {
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Block target = this.getTargetedBlock(livingEntity, this.distance > 0 && this.distance < 15 ? (float)this.distance : 3.0f);
            if (target == null || !BlockUtils.isAir(target.getType())) {
                this.sendMessage(this.strNoTarget, livingEntity, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            this.makeWall(livingEntity, target.getLocation(), livingEntity.getLocation().getDirection(), power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        this.makeWall(caster, target, target.getDirection(), power);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    private void makeWall(LivingEntity livingEntity, Location location, Vector direction, float power) {
        if (this.blockSets.containsKey(livingEntity.getUniqueId())) {
            return;
        }
        if (this.materials == null || this.materials.isEmpty()) {
            return;
        }
        if (location == null || direction == null) {
            return;
        }
        Block target = location.getBlock();
        if (this.checkPlugins && livingEntity instanceof Player) {
            BlockState eventBlockState = target.getState();
            target.setType(this.materials.get(0), false);
            MagicSpellsBlockPlaceEvent event = new MagicSpellsBlockPlaceEvent(target, eventBlockState, target, livingEntity.getEquipment().getItemInMainHand(), (Player)livingEntity, true);
            EventUtil.call((Event)event);
            BlockUtils.setTypeAndData(target, Material.AIR, (byte)0, false);
            if (event.isCancelled()) {
                this.sendMessage(livingEntity, this.strNoTarget);
                return;
            }
        }
        if (this.alwaysOnGround) {
            this.yOffset = 0;
            Block b = target.getRelative(0, -1, 0);
            while (BlockUtils.isAir(b.getType()) && this.yOffset > -5) {
                --this.yOffset;
                b = b.getRelative(0, -1, 0);
            }
        }
        TemporaryBlockSet blockSet = new TemporaryBlockSet(Material.AIR, this.materials, this.checkPluginsPerBlock, livingEntity);
        Location loc = target.getLocation();
        Vector dir = direction.clone();
        int wallWidth = Math.round((float)this.wallWidth * power);
        int wallHeight = Math.round((float)this.wallHeight * power);
        if (Math.abs(dir.getX()) > Math.abs(dir.getZ())) {
            int depthDir = dir.getX() > 0.0 ? 1 : -1;
            for (int z = loc.getBlockZ() - wallWidth / 2; z <= loc.getBlockZ() + wallWidth / 2; ++z) {
                for (int y = loc.getBlockY() + this.yOffset; y < loc.getBlockY() + wallHeight + this.yOffset; ++y) {
                    for (int x = target.getX(); x < target.getX() + this.wallDepth && x > target.getX() - this.wallDepth; x += depthDir) {
                        blockSet.add(livingEntity.getWorld().getBlockAt(x, y, z));
                    }
                }
            }
        } else {
            int depthDir = dir.getZ() > 0.0 ? 1 : -1;
            for (int x = loc.getBlockX() - wallWidth / 2; x <= loc.getBlockX() + wallWidth / 2; ++x) {
                for (int y = loc.getBlockY() + this.yOffset; y < loc.getBlockY() + wallHeight + this.yOffset; ++y) {
                    for (int z = target.getZ(); z < target.getZ() + this.wallDepth && z > target.getZ() - this.wallDepth; z += depthDir) {
                        blockSet.add(livingEntity.getWorld().getBlockAt(x, y, z));
                    }
                }
            }
        }
        if (this.wallDuration > 0) {
            this.blockSets.put(livingEntity.getUniqueId(), blockSet);
            blockSet.removeAfter(Math.round((float)this.wallDuration * power), set -> this.blockSets.remove(livingEntity.getUniqueId()));
        }
        this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
    }

    private class BreakListener
    implements Listener {
        private BreakListener() {
        }

        @EventHandler(ignoreCancelled=true)
        private void onBlockBreak(BlockBreakEvent event) {
            if (WallSpell.this.blockSets.isEmpty()) {
                return;
            }
            Block block = event.getBlock();
            Player player = event.getPlayer();
            Player caster = null;
            TemporaryBlockSet set = null;
            for (TemporaryBlockSet blockSet : WallSpell.this.blockSets.values()) {
                if (!blockSet.contains(block)) continue;
                set = blockSet;
                event.setCancelled(true);
                if (WallSpell.this.preventBreaking) continue;
                block.setType(Material.AIR);
            }
            for (UUID id : WallSpell.this.blockSets.keySet()) {
                if (!((TemporaryBlockSet)WallSpell.this.blockSets.get(id)).equals(set)) continue;
                caster = Bukkit.getPlayer((UUID)id);
                if (caster == null) {
                    return;
                }
                if (caster.isOnline()) continue;
                return;
            }
            if (WallSpell.this.spellOnBreak == null) {
                return;
            }
            if (WallSpell.this.spellOnBreak.isTargetedEntityFromLocationSpell()) {
                WallSpell.this.spellOnBreak.castAtEntityFromLocation((LivingEntity)caster, block.getLocation().add(0.5, 0.0, 0.5), (LivingEntity)player, 1.0f);
            } else if (WallSpell.this.spellOnBreak.isTargetedEntitySpell()) {
                WallSpell.this.spellOnBreak.castAtEntity((LivingEntity)caster, (LivingEntity)player, 1.0f);
            } else if (WallSpell.this.spellOnBreak.isTargetedLocationSpell()) {
                WallSpell.this.spellOnBreak.castAtLocation((LivingEntity)caster, block.getLocation().add(0.5, 0.0, 0.5), 1.0f);
            } else {
                WallSpell.this.spellOnBreak.cast((LivingEntity)caster, 1.0f);
            }
        }
    }
}

