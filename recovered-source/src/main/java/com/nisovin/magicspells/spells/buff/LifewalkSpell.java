/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class LifewalkSpell
extends BuffSpell {
    private final Set<UUID> lifewalkers;
    private final Map<Material, Integer> blocks;
    private Grower grower;
    private final Random random;
    private final int tickInterval = this.getConfigInt("tick-interval", 15);

    public LifewalkSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.random = new Random();
        this.blocks = new HashMap<Material, Integer>();
        this.lifewalkers = new HashSet<UUID>();
        List<String> blockList = this.getConfigStringList("blocks", null);
        if (blockList != null) {
            for (String str : blockList) {
                Material material;
                String[] string = str.split(" ");
                int chance = 0;
                if (string.length < 2) {
                    MagicSpells.error("LifewalkSpell " + this.internalName + " has an invalid block defined");
                }
                if ((material = Util.getMaterial(string[0])) == null) {
                    MagicSpells.error("LifewalkSpell " + this.internalName + " has an invalid block defined " + string[0]);
                }
                if (string.length >= 2 && string[1] == null) {
                    MagicSpells.error("LifewalkSpell " + this.internalName + " has an invalid chance defined for block " + string[0]);
                } else if (string.length >= 2) {
                    chance = Integer.parseInt(string[1]);
                }
                if (material == null || chance <= 0) continue;
                this.blocks.put(material, chance);
            }
        } else {
            this.blocks.put(Material.LONG_GRASS, 20);
            this.blocks.put(Material.RED_ROSE, 15);
            this.blocks.put(Material.YELLOW_FLOWER, 10);
            this.blocks.put(Material.SAPLING, 5);
        }
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.lifewalkers.add(entity.getUniqueId());
        if (this.grower == null) {
            this.grower = new Grower();
        }
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.lifewalkers.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.lifewalkers.remove(entity.getUniqueId());
        if (!this.lifewalkers.isEmpty()) {
            return;
        }
        if (this.grower == null) {
            return;
        }
        this.grower.stop();
        this.grower = null;
    }

    @Override
    protected void turnOff() {
        this.lifewalkers.clear();
        if (this.grower == null) {
            return;
        }
        this.grower.stop();
        this.grower = null;
    }

    private class Grower
    implements Runnable {
        private final int taskId;

        private Grower() {
            this.taskId = MagicSpells.scheduleRepeatingTask(this, LifewalkSpell.this.tickInterval, LifewalkSpell.this.tickInterval);
        }

        public void stop() {
            MagicSpells.cancelTask(this.taskId);
        }

        @Override
        public void run() {
            for (UUID id : LifewalkSpell.this.lifewalkers) {
                Entity entity = Bukkit.getEntity((UUID)id);
                if (entity == null || !entity.isValid() || !(entity instanceof LivingEntity)) continue;
                LivingEntity livingEntity = (LivingEntity)entity;
                if (LifewalkSpell.this.isExpired(livingEntity)) {
                    LifewalkSpell.this.turnOff(livingEntity);
                    continue;
                }
                Block feet = livingEntity.getLocation().getBlock();
                Block ground = feet.getRelative(BlockFace.DOWN);
                if (!BlockUtils.isAir(feet.getType()) || ground.getType() != Material.DIRT && ground.getType() != Material.GRASS) continue;
                if (ground.getType() == Material.DIRT) {
                    ground.setType(Material.GRASS);
                }
                int rand = LifewalkSpell.this.random.nextInt(100);
                for (Material m : LifewalkSpell.this.blocks.keySet()) {
                    int chance = (Integer)LifewalkSpell.this.blocks.get(m);
                    if (rand > chance) continue;
                    feet.setType(m);
                    LifewalkSpell.this.addUseAndChargeCost(livingEntity);
                    rand = LifewalkSpell.this.random.nextInt(100);
                }
            }
        }
    }
}

