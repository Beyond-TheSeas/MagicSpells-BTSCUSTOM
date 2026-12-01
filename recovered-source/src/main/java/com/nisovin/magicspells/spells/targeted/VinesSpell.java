/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.block.BlockState
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.material.MaterialData
 *  org.bukkit.material.Vine
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellAnimation;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.LivingEntity;
import org.bukkit.material.MaterialData;
import org.bukkit.material.Vine;

public class VinesSpell
extends TargetedSpell {
    private final int up = this.getConfigInt("up", 3);
    private final int down = this.getConfigInt("down", 1);
    private final int width = this.getConfigInt("width", 1);
    private final int animateInterval = this.getConfigInt("animate-interval", 0);

    public VinesSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity caster, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            List<Block> target = this.getLastTwoTargetedBlocks(caster, power);
            if (target == null || target.size() != 2) {
                return this.noTarget(caster);
            }
            if (target.get(0).getType() != Material.AIR || !target.get(1).getType().isSolid()) {
                return this.noTarget(caster);
            }
            boolean success = this.growVines(caster, target.get(0), target.get(1));
            if (!success) {
                return this.noTarget(caster);
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private boolean growVines(LivingEntity caster, Block air, Block solid) {
        BlockFace face = air.getFace(solid);
        int x = 0;
        int z = 0;
        if (face == BlockFace.NORTH || face == BlockFace.SOUTH) {
            x = 1;
        } else if (face == BlockFace.EAST || face == BlockFace.WEST) {
            z = 1;
        } else {
            return false;
        }
        TreeSet<VineBlock> blocks = new TreeSet<VineBlock>();
        blocks.add(new VineBlock(air, air));
        this.growVinesVert(blocks, air, solid, air);
        if (this.width > 1) {
            Block s;
            Block a;
            int i;
            for (i = 1; i <= this.width / 2; ++i) {
                a = air.getRelative(x * i, 0, z * i);
                s = solid.getRelative(x * i, 0, z * i);
                if (a.getType() != Material.AIR || !s.getType().isSolid()) break;
                blocks.add(new VineBlock(a, air));
                this.growVinesVert(blocks, a, s, air);
            }
            for (i = 1; i <= this.width / 2; ++i) {
                a = air.getRelative(x * -i, 0, z * -i);
                s = solid.getRelative(x * -i, 0, z * -i);
                if (a.getType() != Material.AIR || !s.getType().isSolid()) break;
                blocks.add(new VineBlock(a, air));
                this.growVinesVert(blocks, a, s, air);
            }
        }
        if (blocks.isEmpty()) {
            return false;
        }
        if (this.animateInterval <= 0) {
            for (VineBlock vine : blocks) {
                this.setBlockToVine(vine.block, face);
            }
        } else {
            new VineAnimation(face, blocks);
        }
        return true;
    }

    private void setBlockToVine(Block block, BlockFace face) {
        if (block.getType() == Material.AIR) {
            BlockState state = block.getState();
            state.setType(Material.VINE);
            if (state.getData() instanceof Vine) {
                Vine data = (Vine)state.getData();
                data.putOnFace(face);
                state.setData((MaterialData)data);
            }
            state.update(true, false);
        }
    }

    private void growVinesVert(Set<VineBlock> blocks, Block air, Block solid, Block center) {
        Block b;
        int i;
        for (i = 1; i <= this.up && (b = air.getRelative(0, i, 0)).getType() == Material.AIR && solid.getRelative(0, i, 0).getType().isSolid(); ++i) {
            blocks.add(new VineBlock(b, center));
        }
        for (i = 1; i <= this.down && (b = air.getRelative(0, -i, 0)).getType() == Material.AIR && solid.getRelative(0, -i, 0).getType().isSolid(); ++i) {
            blocks.add(new VineBlock(b, center));
        }
    }

    private class VineAnimation
    extends SpellAnimation {
        private final BlockFace face;
        private final TreeSet<VineBlock> blocks;

        private VineAnimation(BlockFace face, TreeSet<VineBlock> blocks) {
            super(VinesSpell.this.animateInterval, true);
            this.face = face;
            this.blocks = blocks;
        }

        @Override
        protected void onTick(int tick) {
            VineBlock block = this.blocks.pollFirst();
            if (block != null) {
                VinesSpell.this.setBlockToVine(block.block, this.face);
            } else {
                this.stop(true);
            }
        }
    }

    private static class VineBlock
    implements Comparable<VineBlock> {
        private final Block block;
        private final double distanceSquared;

        private VineBlock(Block block, Block center) {
            this.block = block;
            this.distanceSquared = block.getLocation().distanceSquared(center.getLocation());
        }

        @Override
        public int compareTo(VineBlock o) {
            if (o.distanceSquared < this.distanceSquared) {
                return 1;
            }
            if (o.distanceSquared > this.distanceSquared) {
                return -1;
            }
            return o.block.getLocation().toString().compareTo(this.block.getLocation().toString());
        }
    }
}

