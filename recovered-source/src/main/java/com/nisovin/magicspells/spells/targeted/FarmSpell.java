/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class FarmSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final Material cropType;
    private final String materialName = this.getConfigString("crop-type", "wheat");
    private final int radius;
    private final int growth;
    private final boolean targeted;
    private final boolean growWart;
    private final boolean growWheat;
    private final boolean growCarrots;
    private final boolean growPotatoes;
    private final boolean growBeetroot;

    public FarmSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.cropType = Util.getMaterial(this.materialName);
        if (this.cropType == null) {
            MagicSpells.error("FarmSpell '" + this.internalName + "' has an invalid crop-type defined!");
        }
        this.radius = this.getConfigInt("radius", 3);
        this.growth = this.getConfigInt("growth", 1);
        this.targeted = this.getConfigBoolean("targeted", false);
        this.growWart = this.getConfigBoolean("grow-wart", false);
        this.growWheat = this.getConfigBoolean("grow-wheat", true);
        this.growCarrots = this.getConfigBoolean("grow-carrots", true);
        this.growPotatoes = this.getConfigBoolean("grow-potatoes", true);
        this.growBeetroot = this.getConfigBoolean("grow-beetroot", false);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Block block = this.targeted ? this.getTargetedBlock(livingEntity, power) : livingEntity.getLocation().subtract(0.0, 1.0, 0.0).getBlock();
            if (block != null) {
                SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, livingEntity, block.getLocation(), power);
                EventUtil.call(event);
                if (event.isCancelled()) {
                    block = null;
                } else {
                    block = event.getTargetLocation().getBlock();
                    power = event.getPower();
                }
            }
            if (block != null) {
                boolean farmed = this.farm(block, Math.round((float)this.radius * power));
                if (!farmed) {
                    return this.noTarget(livingEntity);
                }
                this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
                if (this.targeted) {
                    this.playSpellEffects(EffectPosition.TARGET, block.getLocation());
                }
            } else {
                return this.noTarget(livingEntity);
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        return this.farm(target.subtract(0.0, 1.0, 0.0).getBlock(), Math.round((float)this.radius * power));
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return this.farm(target.getBlock(), Math.round((float)this.radius * power));
    }

    private boolean farm(Block center, int radius) {
        int cx = center.getX();
        int y = center.getY();
        int cz = center.getZ();
        int count = 0;
        for (int x = cx - radius; x <= cx + radius; ++x) {
            for (int z = cz - radius; z <= cz + radius; ++z) {
                int newGrowth;
                Block b = center.getWorld().getBlockAt(x, y, z);
                if (b.getType() != Material.SOIL && b.getType() != Material.SOUL_SAND && (b = b.getRelative(BlockFace.DOWN)).getType() != Material.SOIL && b.getType() != Material.SOUL_SAND) continue;
                if (BlockUtils.isAir((b = b.getRelative(BlockFace.UP)).getType())) {
                    if (this.cropType == null) continue;
                    b.setType(this.cropType);
                    if (this.growth > 1) {
                        BlockUtils.setGrowthLevel(b, this.growth - 1);
                    }
                    ++count;
                    continue;
                }
                if ((this.isWheat(b) || this.isCarrot(b) || this.isPotato(b)) && BlockUtils.getGrowthLevel(b) < 7) {
                    newGrowth = BlockUtils.getGrowthLevel(b) + this.growth;
                    if (newGrowth > 7) {
                        newGrowth = 7;
                    }
                    BlockUtils.setGrowthLevel(b, newGrowth);
                    ++count;
                    continue;
                }
                if (!this.isBeetroot(b) && !this.isWart(b) || BlockUtils.getGrowthLevel(b) >= 3) continue;
                newGrowth = BlockUtils.getGrowthLevel(b) + this.growth;
                if (newGrowth > 3) {
                    newGrowth = 3;
                }
                BlockUtils.setGrowthLevel(b, newGrowth);
                ++count;
            }
        }
        return count > 0;
    }

    private boolean isWheat(Block b) {
        return this.growWheat && b.getType() == Material.CROPS;
    }

    private boolean isBeetroot(Block b) {
        return this.growBeetroot && b.getType() == Material.BEETROOT_BLOCK;
    }

    private boolean isCarrot(Block b) {
        return this.growCarrots && b.getType() == Material.CARROT;
    }

    private boolean isPotato(Block b) {
        return this.growPotatoes && b.getType() == Material.POTATO;
    }

    private boolean isWart(Block b) {
        return this.growWart && b.getType() == Material.NETHER_WART_BLOCK;
    }
}

