/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.SpellAnimation;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import party.folf.magicspells1_12.CustomMaterial;

public class NovaEffect
extends SpellEffect {
    private Random random;
    private List<CustomMaterial> materials;
    private CustomMaterial material;
    private String materialName;
    private double range;
    private int radius;
    private int startRadius;
    private int heightPerTick;
    private int expandInterval;
    private int expandingRadiusChange;
    private boolean circleShape;
    private boolean removePreviousBlocks;

    @Override
    public void loadFromString(String string) {
        super.loadFromString(string);
    }

    @Override
    public void loadFromConfig(ConfigurationSection config) {
        List materialList = config.getStringList("types");
        if (!materialList.isEmpty()) {
            this.materials = new ArrayList<CustomMaterial>();
            for (String str : materialList) {
                Material material;
                byte data = 0;
                if (str.contains(":")) {
                    String[] split_ = str.split(":");
                    str = split_[0];
                    data = Byte.parseByte(split_[1]);
                }
                if ((material = Util.getMaterial(str)) == null || !material.isBlock()) {
                    MagicSpells.error("Wrong nova type defined! '" + str + "'");
                    continue;
                }
                this.materials.add(new CustomMaterial(material, data));
            }
        }
        this.materialName = config.getString("type", "fire");
        byte data = 0;
        if (this.materialName.contains(":")) {
            String[] split_ = this.materialName.split(":");
            this.materialName = split_[0];
            data = Byte.parseByte(split_[1]);
        }
        this.material = new CustomMaterial(Util.getMaterial(this.materialName), data);
        if (this.material.getMaterial() == null || !this.material.getMaterial().isBlock()) {
            this.material = null;
            MagicSpells.error("Wrong nova type defined! '" + this.materialName + "'");
        }
        this.range = Math.max(config.getDouble("range", 20.0), 1.0);
        if (this.range > (double)MagicSpells.getGlobalRadius()) {
            this.range = MagicSpells.getGlobalRadius();
        }
        this.radius = config.getInt("radius", 3);
        this.startRadius = config.getInt("start-radius", 0);
        this.heightPerTick = config.getInt("height-per-tick", 0);
        this.expandInterval = config.getInt("expand-interval", 5);
        this.expandingRadiusChange = config.getInt("expanding-radius-change", 1);
        if (this.expandingRadiusChange < 1) {
            this.expandingRadiusChange = 1;
        }
        this.circleShape = config.getBoolean("circle-shape", false);
        this.removePreviousBlocks = config.getBoolean("remove-previous-blocks", true);
        this.random = new Random();
    }

    @Override
    public Runnable playEffectLocation(Location location) {
        if (this.material == null) {
            return null;
        }
        Collection nearbyEntities = location.getWorld().getNearbyEntities(location, this.range, this.range, this.range);
        ArrayList<Player> nearby = new ArrayList<Player>();
        for (Entity e : nearbyEntities) {
            if (!(e instanceof Player)) continue;
            nearby.add((Player)e);
        }
        if (this.circleShape) {
            if (this.materials != null && !this.materials.isEmpty()) {
                new NovaAnimationCircle(nearby, location.getBlock(), this.materials, this.radius, this.expandInterval, this.expandingRadiusChange);
            } else {
                new NovaAnimationCircle(nearby, location.getBlock(), this.material, this.radius, this.expandInterval, this.expandingRadiusChange);
            }
        } else if (this.materials != null && !this.materials.isEmpty()) {
            new NovaAnimationSquare(nearby, location.getBlock(), this.materials, this.radius, this.expandInterval, this.expandingRadiusChange);
        } else {
            new NovaAnimationSquare(nearby, location.getBlock(), this.material, this.radius, this.expandInterval, this.expandingRadiusChange);
        }
        return null;
    }

    private class NovaAnimationCircle
    extends SpellAnimation {
        List<Player> nearby;
        Set<Block> blocks;
        Block center;
        CustomMaterial matNova;
        List<CustomMaterial> materialList;
        int radiusNova;
        int radiusChange;

        public NovaAnimationCircle(List<Player> nearby, Block center, CustomMaterial mat, int radius, int tickInterval, int activeRadiusChange) {
            super(tickInterval, true);
            this.nearby = nearby;
            this.center = center;
            this.matNova = mat;
            this.radiusNova = radius;
            this.blocks = new HashSet<Block>();
            this.radiusChange = activeRadiusChange;
        }

        public NovaAnimationCircle(List<Player> nearby, Block center, List<CustomMaterial> materialList, int radius, int tickInterval, int activeRadiusChange) {
            super(tickInterval, true);
            this.nearby = nearby;
            this.center = center;
            this.materialList = materialList;
            this.radiusNova = radius;
            this.blocks = new HashSet<Block>();
            this.radiusChange = activeRadiusChange;
        }

        @Override
        protected void onTick(int tick) {
            Block b2;
            tick += NovaEffect.this.startRadius;
            tick *= this.radiusChange;
            if (NovaEffect.this.removePreviousBlocks) {
                for (Block b2 : this.blocks) {
                    for (Player p : this.nearby) {
                        p.sendBlockChange(b2.getLocation(), b2.getType(), b2.getData());
                    }
                }
                this.blocks.clear();
            }
            if (tick > this.radiusNova + 1) {
                this.stop(true);
                return;
            }
            if (tick > this.radiusNova) {
                return;
            }
            Location centerLocation = this.center.getLocation().clone();
            centerLocation.add(0.5, (double)(tick * NovaEffect.this.heightPerTick), 0.5);
            if (NovaEffect.this.startRadius == 0 && tick == 0) {
                b2 = centerLocation.getWorld().getBlockAt(centerLocation);
                if (BlockUtils.isAir(b2.getType()) || b2.getType() == Material.LONG_GRASS) {
                    Block under = b2.getRelative(BlockFace.DOWN);
                    if (BlockUtils.isAir(under.getType()) || under.getType() == Material.LONG_GRASS) {
                        b2 = under;
                    }
                } else if (BlockUtils.isAir(b2.getRelative(BlockFace.UP).getType()) || b2.getRelative(BlockFace.UP).getType() == Material.LONG_GRASS) {
                    b2 = b2.getRelative(BlockFace.UP);
                }
                if (!BlockUtils.isAir(b2.getType()) && b2.getType() != Material.LONG_GRASS) {
                    return;
                }
                if (this.blocks.contains(b2)) {
                    return;
                }
                for (Player p : this.nearby) {
                    if (this.materialList != null && !this.materialList.isEmpty()) {
                        CustomMaterial mat = this.materialList.get(NovaEffect.this.random.nextInt(this.materialList.size()));
                        p.sendBlockChange(b2.getLocation(), mat.getMaterial(), mat.getData());
                        continue;
                    }
                    if (this.matNova == null) continue;
                    p.sendBlockChange(b2.getLocation(), this.matNova.getMaterial(), this.matNova.getData());
                }
                this.blocks.add(b2);
            }
            double amount = tick * 64;
            double inc = Math.PI * 2 / amount;
            int i = 0;
            while ((double)i < amount) {
                double angle = (double)i * inc;
                double x = (double)tick * Math.cos(angle);
                double z = (double)tick * Math.sin(angle);
                Vector v = new Vector(x, 0.0, z);
                b2 = this.center.getWorld().getBlockAt(centerLocation.add(v));
                centerLocation.subtract(v);
                if (BlockUtils.isAir(b2.getType()) || b2.getType() == Material.LONG_GRASS) {
                    Block under = b2.getRelative(BlockFace.DOWN);
                    if (BlockUtils.isAir(under.getType()) || under.getType() == Material.LONG_GRASS) {
                        b2 = under;
                    }
                } else if (BlockUtils.isAir(b2.getRelative(BlockFace.UP).getType()) || b2.getRelative(BlockFace.UP).getType() == Material.LONG_GRASS) {
                    b2 = b2.getRelative(BlockFace.UP);
                }
                if ((BlockUtils.isAir(b2.getType()) || b2.getType() == Material.LONG_GRASS) && !this.blocks.contains(b2)) {
                    for (Player p : this.nearby) {
                        if (this.materialList != null && !this.materialList.isEmpty()) {
                            CustomMaterial mat = this.materialList.get(NovaEffect.this.random.nextInt(this.materialList.size()));
                            p.sendBlockChange(b2.getLocation(), mat.getMaterial(), mat.getData());
                            continue;
                        }
                        if (this.matNova == null) continue;
                        p.sendBlockChange(b2.getLocation(), this.matNova.getMaterial(), this.matNova.getData());
                    }
                    this.blocks.add(b2);
                }
                ++i;
            }
        }

        @Override
        public void stop(boolean removeEntry) {
            super.stop(removeEntry);
            for (Block b : this.blocks) {
                for (Player p : this.nearby) {
                    p.sendBlockChange(b.getLocation(), b.getType(), b.getData());
                }
            }
            this.blocks.clear();
        }
    }

    private class NovaAnimationSquare
    extends SpellAnimation {
        List<Player> nearby;
        Set<Block> blocks;
        Block center;
        CustomMaterial matNova;
        List<CustomMaterial> materialList;
        int radiusNova;
        int radiusChange;

        public NovaAnimationSquare(List<Player> nearby, Block center, CustomMaterial mat, int radius, int tickInterval, int activeRadiusChange) {
            super(tickInterval, true);
            this.nearby = nearby;
            this.center = center;
            this.matNova = mat;
            this.radiusNova = radius;
            this.blocks = new HashSet<Block>();
            this.radiusChange = activeRadiusChange;
        }

        public NovaAnimationSquare(List<Player> nearby, Block center, List<CustomMaterial> materialList, int radius, int tickInterval, int activeRadiusChange) {
            super(tickInterval, true);
            this.nearby = nearby;
            this.center = center;
            this.materialList = materialList;
            this.radiusNova = radius;
            this.blocks = new HashSet<Block>();
            this.radiusChange = activeRadiusChange;
        }

        @Override
        protected void onTick(int tick) {
            tick += NovaEffect.this.startRadius;
            tick *= this.radiusChange;
            if (NovaEffect.this.removePreviousBlocks) {
                for (Block b : this.blocks) {
                    for (Player p : this.nearby) {
                        p.sendBlockChange(b.getLocation(), b.getType(), b.getData());
                    }
                }
                this.blocks.clear();
            }
            if (tick > this.radiusNova + 1) {
                this.stop(true);
                return;
            }
            if (tick > this.radiusNova) {
                return;
            }
            int bx = this.center.getX();
            int y = this.center.getY();
            int bz = this.center.getZ();
            y += tick * NovaEffect.this.heightPerTick;
            for (int x = bx - tick; x <= bx + tick; ++x) {
                for (int z = bz - tick; z <= bz + tick; ++z) {
                    if (Math.abs(x - bx) != tick && Math.abs(z - bz) != tick) continue;
                    Block b = this.center.getWorld().getBlockAt(x, y, z);
                    if (BlockUtils.isAir(b.getType()) || b.getType() == Material.LONG_GRASS) {
                        Block under = b.getRelative(BlockFace.DOWN);
                        if (BlockUtils.isAir(under.getType()) || under.getType() == Material.LONG_GRASS) {
                            b = under;
                        }
                    } else if (BlockUtils.isAir(b.getRelative(BlockFace.UP).getType()) || b.getRelative(BlockFace.UP).getType() == Material.LONG_GRASS) {
                        b = b.getRelative(BlockFace.UP);
                    }
                    if (!BlockUtils.isAir(b.getType()) && b.getType() != Material.LONG_GRASS || this.blocks.contains(b)) continue;
                    for (Player p : this.nearby) {
                        if (this.materialList != null && !this.materialList.isEmpty()) {
                            CustomMaterial mat = this.materialList.get(NovaEffect.this.random.nextInt(this.materialList.size()));
                            p.sendBlockChange(b.getLocation(), mat.getMaterial(), mat.getData());
                            continue;
                        }
                        if (this.matNova == null) continue;
                        p.sendBlockChange(b.getLocation(), this.matNova.getMaterial(), this.matNova.getData());
                    }
                    this.blocks.add(b);
                }
            }
        }

        @Override
        public void stop(boolean removeEntry) {
            super.stop(removeEntry);
            for (Block b : this.blocks) {
                for (Player p : this.nearby) {
                    p.sendBlockChange(b.getLocation(), b.getType(), b.getData());
                }
            }
            this.blocks.clear();
        }
    }
}

