/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockState
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.events.MagicSpellsBlockPlaceEvent;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class TemporaryBlockSet
implements Runnable {
    private final Random random;
    private LivingEntity livingEntity;
    private final Material original;
    private final boolean callPlaceEvent;
    private final List<Block> blocks;
    private final List<Material> replaceMaterials;
    private BlockSetRemovalCallback callback;

    public TemporaryBlockSet(Material original, Material replaceWith, boolean callPlaceEvent, LivingEntity livingEntity) {
        this.original = original;
        this.callPlaceEvent = callPlaceEvent;
        this.livingEntity = livingEntity;
        this.random = new Random();
        this.blocks = new ArrayList<Block>();
        this.replaceMaterials = new ArrayList<Material>();
        this.replaceMaterials.add(replaceWith);
    }

    public TemporaryBlockSet(Material original, List<Material> replaceMaterials, boolean callPlaceEvent, LivingEntity livingEntity) {
        this.original = original;
        this.replaceMaterials = replaceMaterials;
        this.callPlaceEvent = callPlaceEvent;
        this.livingEntity = livingEntity;
        this.random = new Random();
        this.blocks = new ArrayList<Block>();
    }

    public void add(Block block) {
        if (block.getType() != this.original) {
            return;
        }
        int r = this.random.nextInt(this.replaceMaterials.size());
        if (!this.callPlaceEvent) {
            block.setType(this.replaceMaterials.get(r));
            this.blocks.add(block);
            return;
        }
        BlockState state = block.getState();
        block.setType(this.replaceMaterials.get(r), false);
        MagicSpellsBlockPlaceEvent event = null;
        if (this.livingEntity instanceof Player) {
            event = new MagicSpellsBlockPlaceEvent(block, state, block, this.livingEntity.getEquipment().getItemInMainHand(), (Player)this.livingEntity, true);
        }
        if (event != null) {
            EventUtil.call(event);
        }
        if (event != null && event.isCancelled()) {
            BlockUtils.setTypeAndData(block, this.original, (byte)0, false);
        } else {
            this.blocks.add(block);
        }
    }

    public boolean contains(Block block) {
        return this.blocks.contains(block);
    }

    public void removeAfter(int ticks) {
        this.removeAfter(ticks, null);
    }

    public void removeAfter(int ticks, BlockSetRemovalCallback callback) {
        if (this.blocks.isEmpty()) {
            return;
        }
        this.callback = callback;
        MagicSpells.scheduleDelayedTask(this, ticks);
    }

    @Override
    public void run() {
        if (this.callback != null) {
            this.callback.run(this);
        }
        this.remove();
    }

    public void remove() {
        for (Block block : this.blocks) {
            if (!this.replaceMaterials.contains(block.getType())) continue;
            block.setType(this.original);
        }
        this.livingEntity = null;
    }

    public static interface BlockSetRemovalCallback {
        public void run(TemporaryBlockSet var1);
    }
}

