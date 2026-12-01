/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.block.BlockState
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.Event$Result
 *  org.bukkit.event.block.Action
 *  org.bukkit.material.Button
 *  org.bukkit.material.Lever
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsPlayerInteractEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.HashSet;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.material.Button;
import org.bukkit.material.Lever;

public class TelekinesisSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final boolean checkPlugins = this.getConfigBoolean("check-plugins", true);

    public TelekinesisSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.losTransparentBlocks = new HashSet(this.losTransparentBlocks);
        this.losTransparentBlocks.remove(Material.LEVER);
        this.losTransparentBlocks.remove(Material.STONE_PLATE);
        this.losTransparentBlocks.remove(Material.WOOD_PLATE);
        this.losTransparentBlocks.remove(Material.IRON_PLATE);
        this.losTransparentBlocks.remove(Material.GOLD_PLATE);
        this.losTransparentBlocks.remove(Material.STONE_BUTTON);
        this.losTransparentBlocks.remove(Material.WOOD_BUTTON);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity caster, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && caster instanceof Player) {
            Block target = this.getTargetedBlock(caster, power);
            if (target == null) {
                return this.noTarget(caster);
            }
            SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, caster, target.getLocation(), power);
            EventUtil.call(event);
            if (event.isCancelled()) {
                return this.noTarget(caster);
            }
            target = event.getTargetLocation().getBlock();
            boolean activated = this.activate((Player)caster, target);
            if (!activated) {
                return this.noTarget(caster);
            }
            this.playSpellEffects((Entity)caster, target.getLocation());
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        if (!(caster instanceof Player)) {
            return false;
        }
        boolean activated = this.activate((Player)caster, target.getBlock());
        if (activated) {
            this.playSpellEffects((Entity)caster, target);
        }
        return activated;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    private boolean checkPlugins(Player caster, Block target) {
        if (!this.checkPlugins) {
            return true;
        }
        MagicSpellsPlayerInteractEvent event = new MagicSpellsPlayerInteractEvent(caster, Action.RIGHT_CLICK_BLOCK, caster.getEquipment().getItemInMainHand(), target, BlockFace.SELF);
        EventUtil.call((Event)event);
        return event.useInteractedBlock() != Event.Result.DENY;
    }

    private boolean activate(Player caster, Block target) {
        Material targetType = target.getType();
        if (targetType == Material.LEVER || targetType == Material.STONE_BUTTON || targetType == Material.WOOD_BUTTON) {
            if (this.checkPlugins(caster, target)) {
                if (target.getType() != Material.STONE_BUTTON && target.getType() != Material.WOOD_BUTTON) {
                    if (target.getType() == Material.LEVER) {
                        Lever lever;
                        BlockState state = target.getState();
                        lever.setPowered(!(lever = (Lever)state.getData()).isPowered());
                        state.update();
                    }
                } else {
                    BlockState state = target.getState();
                    Button button = (Button)state.getData();
                    button.setPowered(true);
                    state.update();
                }
                return true;
            }
        } else if ((targetType == Material.WOOD_PLATE || targetType == Material.STONE_PLATE || targetType == Material.IRON_PLATE || targetType == Material.GOLD_PLATE) && this.checkPlugins(caster, target)) {
            target.setData((byte)(target.getData() ^ 1));
            return true;
        }
        return false;
    }
}

