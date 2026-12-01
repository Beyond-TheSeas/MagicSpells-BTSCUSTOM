/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class CarpetSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final Map<Block, Player> blocks;
    private Material material;
    private final String materialName = this.getConfigString("block", "white_carpet");
    private final int radius;
    private final int duration;
    private final int touchCheckInterval;
    private final boolean circle;
    private final boolean removeOnTouch;
    private final String spellOnTouchName;
    private Subspell spellOnTouch;
    private TouchChecker checker;

    public CarpetSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.material = Util.getMaterial(this.materialName);
        if (this.material == null || !this.material.isBlock()) {
            MagicSpells.error("CarpetSpell '" + this.internalName + "' has an invalid block defined!");
            this.material = null;
        }
        this.radius = this.getConfigInt("radius", 1);
        this.duration = this.getConfigInt("duration", 0);
        this.touchCheckInterval = this.getConfigInt("touch-check-interval", 3);
        this.circle = this.getConfigBoolean("circle", false);
        this.removeOnTouch = this.getConfigBoolean("remove-on-touch", true);
        this.spellOnTouchName = this.getConfigString("spell-on-touch", "");
        this.blocks = new HashMap<Block, Player>();
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellOnTouch = new Subspell(this.spellOnTouchName);
        if (!this.spellOnTouch.process() || !this.spellOnTouch.isTargetedEntitySpell()) {
            if (!this.spellOnTouchName.isEmpty()) {
                MagicSpells.error("CarpetSpell '" + this.internalName + "' has an invalid spell-on-touch defined!");
            }
            this.spellOnTouch = null;
        }
        if (this.spellOnTouch != null) {
            this.checker = new TouchChecker();
        }
    }

    @Override
    public void turnOff() {
        super.turnOff();
        for (Block block : this.blocks.keySet()) {
            block.setType(Material.AIR);
        }
        this.blocks.clear();
        if (this.checker != null) {
            this.checker.stop();
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            Location loc = null;
            if (this.targetSelf) {
                loc = player.getLocation();
            } else {
                Block b = this.getTargetedBlock((LivingEntity)player, power);
                if (b != null && b.getType() != Material.AIR) {
                    loc = b.getLocation();
                }
            }
            if (loc == null) {
                return this.noTarget((LivingEntity)player);
            }
            this.layCarpet(player, loc, power);
        }
        return Spell.PostCastAction.ALREADY_HANDLED;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        if (!(caster instanceof Player)) {
            return false;
        }
        if (this.targetSelf) {
            this.layCarpet((Player)caster, caster.getLocation(), power);
        } else {
            this.layCarpet((Player)caster, target, power);
        }
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        this.layCarpet(null, target, power);
        return true;
    }

    private void layCarpet(Player player, Location loc, float power) {
        int c;
        if (!loc.getBlock().getType().isOccluding()) {
            for (c = 0; !loc.getBlock().getRelative(0, -1, 0).getType().isOccluding() && c <= 2; ++c) {
                loc.subtract(0.0, 1.0, 0.0);
            }
        } else {
            for (c = 0; loc.getBlock().getType().isOccluding() && c <= 2; ++c) {
                loc.add(0.0, 1.0, 0.0);
            }
        }
        int y = loc.getBlockY();
        int rad = Math.round((float)this.radius * power);
        ArrayList<Block> blockList = new ArrayList<Block>();
        for (int x = loc.getBlockX() - rad; x <= loc.getBlockX() + rad; ++x) {
            for (int z = loc.getBlockZ() - rad; z <= loc.getBlockZ() + rad; ++z) {
                Block b = loc.getWorld().getBlockAt(x, y, z);
                if (this.circle && loc.getBlock().getLocation().distanceSquared(b.getLocation()) > (double)(this.radius * this.radius)) continue;
                if (b.getType().isOccluding()) {
                    b = b.getRelative(0, 1, 0);
                } else if (!b.getRelative(0, -1, 0).getType().isOccluding()) {
                    b = b.getRelative(0, -1, 0);
                }
                if (!BlockUtils.isAir(b.getType()) && !b.getRelative(0, -1, 0).getType().isSolid()) continue;
                b.setType(this.material, false);
                blockList.add(b);
                this.blocks.put(b, player);
                this.playSpellEffects(EffectPosition.TARGET, b.getLocation().add(0.5, 0.0, 0.5));
            }
        }
        if (this.duration > 0 && !blockList.isEmpty()) {
            MagicSpells.scheduleDelayedTask(() -> {
                for (Block b1 : blockList) {
                    if (!this.material.equals((Object)b1.getType())) continue;
                    b1.setType(Material.AIR);
                    if (this.blocks == null) continue;
                    this.blocks.remove(b1);
                }
            }, this.duration);
        }
        if (player != null) {
            this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
        }
    }

    private class TouchChecker
    implements Runnable {
        private final int taskId;

        private TouchChecker() {
            this.taskId = MagicSpells.scheduleRepeatingTask(this, CarpetSpell.this.touchCheckInterval, CarpetSpell.this.touchCheckInterval);
        }

        @Override
        public void run() {
            if (CarpetSpell.this.blocks.isEmpty()) {
                return;
            }
            for (Player player : Bukkit.getOnlinePlayers()) {
                Block b = player.getLocation().getBlock();
                Player caster = (Player)CarpetSpell.this.blocks.get(b);
                if (caster == null || player.equals(caster) || !CarpetSpell.this.material.equals((Object)b.getType())) continue;
                SpellTargetEvent event = new SpellTargetEvent(CarpetSpell.this.spellOnTouch.getSpell(), (LivingEntity)caster, (LivingEntity)player, 1.0f);
                EventUtil.call(event);
                if (event.isCancelled()) continue;
                if (CarpetSpell.this.spellOnTouch != null) {
                    CarpetSpell.this.spellOnTouch.castAtEntity((LivingEntity)caster, (LivingEntity)player, event.getPower());
                }
                if (!CarpetSpell.this.removeOnTouch) continue;
                b.setType(Material.AIR);
                CarpetSpell.this.blocks.remove(b);
            }
        }

        private void stop() {
            MagicSpells.cancelTask(this.taskId);
        }
    }
}

