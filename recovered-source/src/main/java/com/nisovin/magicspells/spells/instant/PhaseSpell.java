/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.util.BlockIterator
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.BlockIterator;

public class PhaseSpell
extends InstantSpell {
    private final int maxDistance = this.getConfigInt("max-distance", 15);
    private final String strCantPhase = this.getConfigString("str-cant-phase", "Unable to find place to phase to.");
    private final List<Material> nonPhasableBlocks;
    private final List<Material> phasableBlocks = new ArrayList<Material>();

    public PhaseSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.nonPhasableBlocks = new ArrayList<Material>();
        this.processMaterials(this.phasableBlocks, "phasable-blocks");
        this.processMaterials(this.nonPhasableBlocks, "non-phasable-blocks");
    }

    private void processMaterials(List<Material> materials, String path) {
        List<String> matList = this.getConfigStringList(path, null);
        if (matList == null || matList.isEmpty()) {
            return;
        }
        for (String mat : matList) {
            Material material = Util.getMaterial(mat);
            if (material == null) {
                MagicSpells.error("PhaseSpell has an invalid material specified on '" + path + "': " + mat);
                continue;
            }
            materials.add(material);
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            BlockIterator iter;
            int r = Math.round((float)this.range * power);
            int distance = Math.round((float)this.maxDistance * power);
            try {
                iter = new BlockIterator(livingEntity, distance << 1);
            }
            catch (IllegalStateException e) {
                this.sendMessage(this.strCantPhase, livingEntity, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            int i = 0;
            Block start = null;
            Location location = null;
            while (i++ < r << 1 && iter.hasNext()) {
                Block b = iter.next();
                if (BlockUtils.isAir(b.getType()) || livingEntity.getLocation().distanceSquared(b.getLocation()) >= (double)(r * r)) continue;
                start = b;
                break;
            }
            if (start != null && this.canPassThrough(start)) {
                while (i++ < distance << 1 && iter.hasNext()) {
                    Block block = iter.next();
                    if (BlockUtils.isAir(block.getType()) && BlockUtils.isAir(block.getRelative(0, 1, 0).getType()) && livingEntity.getLocation().distanceSquared(block.getLocation()) < (double)(distance * distance)) {
                        location = block.getLocation();
                        break;
                    }
                    if (this.canPassThrough(block)) continue;
                    break;
                }
            }
            if (location == null) {
                this.sendMessage(this.strCantPhase, livingEntity, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            location.setX(location.getX() + 0.5);
            location.setZ(location.getZ() + 0.5);
            location.setPitch(livingEntity.getLocation().getPitch());
            location.setYaw(livingEntity.getLocation().getYaw());
            this.playSpellEffects(EffectPosition.CASTER, livingEntity.getLocation());
            this.playSpellEffects(EffectPosition.TARGET, location);
            livingEntity.teleport(location);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private boolean canPassThrough(Block block) {
        if (this.phasableBlocks.isEmpty()) {
            return !this.nonPhasableBlocks.contains(block.getType());
        }
        return this.phasableBlocks.contains(block.getType()) && !this.nonPhasableBlocks.contains(block.getType());
    }
}

