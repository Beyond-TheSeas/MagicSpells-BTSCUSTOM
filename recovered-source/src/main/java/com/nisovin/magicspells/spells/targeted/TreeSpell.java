/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.BlockChangeDelegate
 *  org.bukkit.Location
 *  org.bukkit.TreeType
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.block.BlockState
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellAnimation;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.BlockChangeDelegate;
import org.bukkit.Location;
import org.bukkit.TreeType;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class TreeSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private TreeType treeType = TreeType.valueOf((String)this.getConfigString("tree-type", "tree").toUpperCase().replace(" ", "_"));
    private final int speed;

    public TreeSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.treeType == null) {
            this.treeType = TreeType.TREE;
        }
        this.speed = this.getConfigInt("animation-speed", 20);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity caster, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Object target = this.getTargetedBlock(caster, power);
            if (target != null && !BlockUtils.isAir(target.getType())) {
                SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, caster, target.getLocation(), power);
                EventUtil.call(event);
                target = event.isCancelled() ? null : event.getTargetLocation().getBlock();
            }
            if (target == null || BlockUtils.isAir(target.getType())) {
                return this.noTarget(caster);
            }
            boolean grown = this.growTree((Block)target);
            if (!grown) {
                return this.noTarget(caster);
            }
            this.playSpellEffects((Entity)caster, target.getLocation());
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private boolean growTree(Block target) {
        if (!BlockUtils.isAir((target = target.getRelative(BlockFace.UP)).getType())) {
            return false;
        }
        Location loc = target.getLocation();
        if (this.speed > 0) {
            ArrayList blockStates = new ArrayList();
            target.getWorld().generateTree(loc, this.treeType, (BlockChangeDelegate)new TreeWatch(loc, blockStates));
            if (!blockStates.isEmpty()) {
                new GrowAnimation(loc.getBlockX(), loc.getBlockZ(), blockStates, this.speed);
                return true;
            }
            return false;
        }
        return target.getWorld().generateTree(loc, this.treeType);
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        boolean ret = this.growTree(target.getBlock());
        if (ret) {
            this.playSpellEffects((Entity)caster, target);
        }
        return ret;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return this.growTree(target.getBlock());
    }

    private static class TreeWatch
    implements BlockChangeDelegate {
        private final Location loc;
        private final List<BlockState> blockStates;

        private TreeWatch(Location loc, List<BlockState> blockStates) {
            this.loc = loc;
            this.blockStates = blockStates;
        }

        public int getHeight() {
            return this.loc.getWorld().getMaxHeight();
        }

        public int getTypeId(int x, int y, int z) {
            return this.loc.getWorld().getBlockTypeIdAt(x, y, z);
        }

        public boolean isEmpty(int x, int y, int z) {
            return this.getTypeId(x, y, z) == 0;
        }

        public boolean setRawTypeId(int x, int y, int z, int id) {
            BlockState state = this.loc.getWorld().getBlockAt(x, y, z).getState();
            state.setTypeId(id);
            this.blockStates.add(state);
            return true;
        }

        public boolean setRawTypeIdAndData(int x, int y, int z, int id, int data) {
            BlockState state = this.loc.getWorld().getBlockAt(x, y, z).getState();
            state.setTypeId(id);
            state.setRawData((byte)data);
            this.blockStates.add(state);
            return true;
        }

        public boolean setTypeId(int x, int y, int z, int id) {
            return this.setRawTypeId(x, y, z, id);
        }

        public boolean setTypeIdAndData(int x, int y, int z, int id, int data) {
            return this.setRawTypeIdAndData(x, y, z, id, data);
        }
    }

    private static class GrowAnimation
    extends SpellAnimation {
        private final List<BlockState> blockStates;
        private final int blocksPerTick;

        private GrowAnimation(int centerX, int centerZ, List<BlockState> blocks, int speed) {
            super(speed < 20 ? 20 / speed : 1, true);
            this.blockStates = blocks;
            this.blocksPerTick = speed / 20 + 1;
            this.blockStates.sort((o1, o2) -> {
                if (o1.getY() < o2.getY()) {
                    return -1;
                }
                if (o1.getY() > o2.getY()) {
                    return 1;
                }
                int dist1 = Math.abs(o1.getX() - centerX) + Math.abs(o1.getZ() - centerZ);
                int dist2 = Math.abs(o2.getX() - centerX) + Math.abs(o2.getZ() - centerZ);
                return Integer.compare(dist1, dist2);
            });
        }

        @Override
        protected void onTick(int tick) {
            for (int i = 0; i < this.blocksPerTick; ++i) {
                BlockState state = this.blockStates.remove(0);
                state.update(true);
                if (!this.blockStates.isEmpty()) continue;
                this.stop(true);
                break;
            }
        }
    }
}

