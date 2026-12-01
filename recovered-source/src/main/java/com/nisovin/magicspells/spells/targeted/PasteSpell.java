/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.sk89q.worldedit.CuboidClipboard
 *  com.sk89q.worldedit.EditSession
 *  com.sk89q.worldedit.LocalWorld
 *  com.sk89q.worldedit.Vector
 *  com.sk89q.worldedit.blocks.BaseBlock
 *  com.sk89q.worldedit.bukkit.BukkitWorld
 *  com.sk89q.worldedit.data.DataException
 *  com.sk89q.worldedit.extent.Extent
 *  com.sk89q.worldedit.function.mask.BlockMask
 *  com.sk89q.worldedit.function.mask.Mask
 *  com.sk89q.worldedit.schematic.SchematicFormat
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.sk89q.worldedit.CuboidClipboard;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.LocalWorld;
import com.sk89q.worldedit.Vector;
import com.sk89q.worldedit.blocks.BaseBlock;
import com.sk89q.worldedit.bukkit.BukkitWorld;
import com.sk89q.worldedit.data.DataException;
import com.sk89q.worldedit.extent.Extent;
import com.sk89q.worldedit.function.mask.BlockMask;
import com.sk89q.worldedit.function.mask.Mask;
import com.sk89q.worldedit.schematic.SchematicFormat;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.plugin.Plugin;

public class PasteSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final List<EditSession> sessions;
    private final File file;
    private CuboidClipboard clipboard;
    private final int yOffset;
    private int undoDelay;
    private final int maxBlocks;
    private final boolean pasteAir;
    private final boolean pasteEntities;
    private final boolean pasteAtCaster;

    public PasteSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        File folder = new File(MagicSpells.plugin.getDataFolder(), "schematics");
        if (!folder.exists()) {
            folder.mkdir();
        }
        String schematic = this.getConfigString("schematic", "none");
        this.file = new File(folder, schematic);
        if (!this.file.exists()) {
            MagicSpells.error("PasteSpell " + spellName + " has non-existant schematic: " + schematic);
        }
        this.yOffset = this.getConfigInt("y-offset", 0);
        this.undoDelay = this.getConfigInt("undo-delay", 0);
        if (this.undoDelay < 0) {
            this.undoDelay = 0;
        }
        this.pasteAir = this.getConfigBoolean("paste-air", false);
        this.pasteEntities = this.getConfigBoolean("paste-entities", true);
        this.pasteAtCaster = this.getConfigBoolean("paste-at-caster", false);
        this.maxBlocks = this.getConfigInt("max-blocks", 10000);
        this.sessions = new ArrayList<EditSession>();
    }

    @Override
    public void initialize() {
        super.initialize();
        try {
            this.clipboard = SchematicFormat.MCEDIT.load(this.file);
        }
        catch (DataException | IOException e) {
            e.printStackTrace();
        }
        if (this.clipboard == null) {
            MagicSpells.error("PasteSpell " + this.internalName + " has a wrong schematic!");
        }
    }

    @Override
    public void turnOff() {
        for (EditSession session : this.sessions) {
            session.undo(session);
        }
        this.sessions.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Block target;
            Block block = target = this.pasteAtCaster ? livingEntity.getLocation().getBlock() : this.getTargetedBlock(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            Location loc = target.getLocation();
            loc.add(0.0, (double)this.yOffset, 0.0);
            boolean ok = this.castAtLocation(loc, power);
            if (!ok) {
                return this.noTarget(livingEntity);
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        boolean ok = this.pasteInstant(target);
        if (!ok) {
            return false;
        }
        if (caster != null) {
            this.playSpellEffects((Entity)caster, target);
        } else {
            this.playSpellEffects(EffectPosition.TARGET, target);
        }
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return this.castAtLocation(null, target, power);
    }

    private boolean pasteInstant(Location target) {
        if (this.clipboard == null) {
            return false;
        }
        try {
            EditSession session = new EditSession((LocalWorld)new BukkitWorld(target.getWorld()), this.maxBlocks);
            session.setMask((Mask)new BlockMask((Extent)session, new BaseBlock[]{new BaseBlock(0)}));
            this.clipboard.paste(session, new Vector(target.getX(), target.getY(), target.getZ()), !this.pasteAir, this.pasteEntities);
            this.sessions.add(session);
            if (this.undoDelay > 0) {
                EditSession sess = new EditSession((LocalWorld)new BukkitWorld(target.getWorld()), this.maxBlocks);
                MagicSpells.plugin.getServer().getScheduler().scheduleSyncDelayedTask((Plugin)MagicSpells.plugin, () -> session.undo(sess), (long)this.undoDelay);
                this.sessions.remove(session);
            }
            return true;
        }
        catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

