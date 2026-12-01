/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public class TransmuteSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final List<Material> blockTypes;
    private Material transmuteType;

    public TransmuteSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> list = this.getConfigStringList("transmutable-types", null);
        this.blockTypes = new ArrayList<Material>();
        if (list != null && !list.isEmpty()) {
            for (String s : list) {
                Material material = Util.getMaterial(s);
                if (material == null || !material.isBlock()) continue;
                this.blockTypes.add(material);
            }
        } else {
            this.blockTypes.add(Material.IRON_BLOCK);
        }
        String materialName = this.getConfigString("transmute-type", "gold_block");
        this.transmuteType = Util.getMaterial(materialName);
        if (this.transmuteType == null || !this.transmuteType.isBlock()) {
            MagicSpells.error("TransmuteSpell '" + this.internalName + "' has an transmute-type defined!");
            this.transmuteType = null;
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity caster, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Block block = this.getTargetedBlock(caster, power);
            if (block == null) {
                return this.noTarget(caster);
            }
            SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, caster, block.getLocation(), power);
            EventUtil.call(event);
            if (event.isCancelled()) {
                return this.noTarget(caster);
            }
            block = event.getTargetLocation().getBlock();
            if (!this.canTransmute(block)) {
                return this.noTarget(caster);
            }
            block.setType(this.transmuteType);
            this.playSpellEffects((Entity)caster, block.getLocation().add(0.5, 0.5, 0.5));
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        Block block = target.getBlock();
        if (this.canTransmute(block)) {
            block.setType(this.transmuteType);
            this.playSpellEffects((Entity)caster, block.getLocation().add(0.5, 0.5, 0.5));
            return true;
        }
        Vector v = target.getDirection();
        block = target.clone().add(v).getBlock();
        if (this.canTransmute(block)) {
            block.setType(this.transmuteType);
            this.playSpellEffects((Entity)caster, block.getLocation().add(0.5, 0.5, 0.5));
            return true;
        }
        return false;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        Block block = target.getBlock();
        if (this.canTransmute(block)) {
            block.setType(this.transmuteType);
            this.playSpellEffects(EffectPosition.TARGET, block.getLocation().add(0.5, 0.5, 0.5));
            return true;
        }
        return false;
    }

    private boolean canTransmute(Block block) {
        for (Material m : this.blockTypes) {
            if (!m.equals((Object)block.getType())) continue;
            return true;
        }
        return false;
    }
}

