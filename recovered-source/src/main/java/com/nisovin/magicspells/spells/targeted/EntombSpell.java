/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.block.BlockBreakEvent
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;

public class EntombSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final Set<Block> blocks;
    private Material material;
    private final String materialName = this.getConfigString("block-type", "glass");
    private final int duration;
    private final boolean allowBreaking;
    private final boolean closeTopAndBottom;
    private final String blockDestroyMessage;

    public EntombSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.material = Util.getMaterial(this.materialName);
        if (this.material == null || !this.material.isBlock()) {
            MagicSpells.error("EntombSpell '" + this.internalName + "' has an invalid block defined!");
            this.material = null;
        }
        this.duration = this.getConfigInt("duration", 20);
        this.allowBreaking = this.getConfigBoolean("allow-breaking", true);
        this.closeTopAndBottom = this.getConfigBoolean("close-top-and-bottom", true);
        this.blockDestroyMessage = this.getConfigString("block-destroy-message", "");
        this.blocks = new HashSet<Block>();
    }

    @Override
    public void turnOff() {
        super.turnOff();
        for (Block block : this.blocks) {
            block.setType(Material.AIR);
            this.playSpellEffects(EffectPosition.BLOCK_DESTRUCTION, block.getLocation());
        }
        this.blocks.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            LivingEntity target = targetInfo.getTarget();
            power = targetInfo.getPower();
            this.createTomb(target, power);
            this.sendMessages(livingEntity, target, args2);
            this.playSpellEffects((Entity)livingEntity, (Entity)target);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        this.playSpellEffects((Entity)caster, (Entity)target);
        this.createTomb(target, power);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.createTomb(target, power);
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        return true;
    }

    private void createTomb(LivingEntity target, float power) {
        ArrayList<Block> tempBlocks = new ArrayList<Block>();
        ArrayList<Block> tombBlocks = new ArrayList<Block>();
        Block feet = target.getLocation().getBlock();
        float pitch = target.getLocation().getPitch();
        float yaw = target.getLocation().getYaw();
        Location tpLoc = feet.getLocation().add(0.5, 0.0, 0.5);
        tpLoc.setYaw(yaw);
        tpLoc.setPitch(pitch);
        target.teleport(tpLoc);
        tempBlocks.add(feet.getRelative(1, 0, 0));
        tempBlocks.add(feet.getRelative(1, 1, 0));
        tempBlocks.add(feet.getRelative(-1, 0, 0));
        tempBlocks.add(feet.getRelative(-1, 1, 0));
        tempBlocks.add(feet.getRelative(0, 0, 1));
        tempBlocks.add(feet.getRelative(0, 1, 1));
        tempBlocks.add(feet.getRelative(0, 0, -1));
        tempBlocks.add(feet.getRelative(0, 1, -1));
        if (this.closeTopAndBottom) {
            tempBlocks.add(feet.getRelative(0, -1, 0));
            tempBlocks.add(feet.getRelative(0, 2, 0));
        }
        for (Block b : tempBlocks) {
            if (!BlockUtils.isAir(b.getType())) continue;
            tombBlocks.add(b);
            b.setType(this.material);
            this.playSpellEffects(EffectPosition.SPECIAL, b.getLocation().add(0.5, 0.5, 0.5));
        }
        this.blocks.addAll(tombBlocks);
        if (this.duration > 0 && !tombBlocks.isEmpty()) {
            MagicSpells.scheduleDelayedTask(() -> this.removeTomb(tombBlocks), Math.round((float)this.duration * power));
        }
    }

    private void removeTomb(List<Block> entomb) {
        for (Block block : entomb) {
            block.setType(Material.AIR);
            this.playSpellEffects(EffectPosition.BLOCK_DESTRUCTION, block.getLocation().add(0.5, 0.5, 0.5));
        }
        this.blocks.removeAll(entomb);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (!this.blocks.contains(event.getBlock())) {
            return;
        }
        event.setCancelled(true);
        if (this.allowBreaking) {
            event.getBlock().setType(Material.AIR);
        }
        if (!this.blockDestroyMessage.isEmpty()) {
            MagicSpells.sendMessage(event.getPlayer(), this.blockDestroyMessage);
        }
    }
}

