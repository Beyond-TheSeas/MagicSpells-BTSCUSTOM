/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 */
package com.nisovin.magicspells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellCastedEvent;
import com.nisovin.magicspells.events.SpellForgetEvent;
import com.nisovin.magicspells.events.SpellLearnEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class MagicLogger
implements Listener {
    private final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private FileWriter writer;

    MagicLogger(MagicSpells plugin) {
        File file = new File(plugin.getDataFolder(), "log-" + System.currentTimeMillis() + ".txt");
        try {
            this.writer = new FileWriter(file, true);
            MagicSpells.registerEvents(this);
        }
        catch (IOException e) {
            MagicSpells.handleException(e);
        }
    }

    void disable() {
        if (this.writer != null) {
            try {
                this.writer.flush();
                this.writer.close();
            }
            catch (IOException e) {
                MagicSpells.handleException(e);
            }
        }
        this.writer = null;
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onSpellLearn(SpellLearnEvent event) {
        this.log("LEARN; spell=" + event.getSpell().getInternalName() + "; player=" + event.getLearner().getName() + "; loc=" + this.formatLoc(event.getLearner().getLocation()) + "; source=" + event.getSource().name() + "; teacher=" + this.getTeacherName(event.getTeacher()) + "; cancelled=" + event.isCancelled());
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onSpellForget(SpellForgetEvent event) {
        this.log("FORGET; spell=" + event.getSpell().getInternalName() + "; player=" + event.getForgetter().getName() + "; loc=" + this.formatLoc(event.getForgetter().getLocation()) + "; cancelled=" + event.isCancelled());
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onSpellCast(SpellCastEvent event) {
        this.log("BEGIN CAST; spell=" + event.getSpell().getInternalName() + "; caster=" + event.getCaster().getName() + "; loc=" + this.formatLoc(event.getCaster().getLocation()) + "; state=" + event.getSpellCastState().name() + "; power=" + event.getPower() + "; cancelled=" + event.isCancelled());
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onSpellTarget(SpellTargetEvent event) {
        LivingEntity caster = event.getCaster();
        this.log("TARGET ENTITY; spell=" + event.getSpell().getInternalName() + "; caster=" + (caster != null ? caster.getName() : "null") + "; casterLoc=" + (caster != null ? this.formatLoc(caster.getLocation()) : "null") + ": target=" + this.getTargetName(event.getTarget()) + "; targetLoc=" + this.formatLoc(event.getTarget().getLocation()) + "; cancelled=" + event.isCancelled());
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onSpellTargetLocation(SpellTargetLocationEvent event) {
        this.log("TARGET LOCATION; spell=" + event.getSpell().getInternalName() + "; caster=" + event.getCaster().getName() + "; casterLoc=" + this.formatLoc(event.getCaster().getLocation()) + "; targetLoc=" + this.formatLoc(event.getTargetLocation()) + "; cancelled=" + event.isCancelled());
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onSpellCasted(SpellCastedEvent event) {
        this.log("END CAST; spell=" + event.getSpell().getInternalName() + "; caster=" + event.getCaster().getName() + "; loc=" + this.formatLoc(event.getCaster().getLocation()) + "; state=" + event.getSpellCastState().name() + "; power=" + event.getPower() + "; result=" + event.getPostCastAction().name());
    }

    private String formatLoc(Location location) {
        return location.getWorld().getName() + ',' + location.getBlockX() + ',' + location.getBlockY() + ',' + location.getBlockZ();
    }

    private String getTargetName(LivingEntity target) {
        if (target instanceof Player) {
            return target.getName();
        }
        return target.getType().name();
    }

    private String getTeacherName(Object o) {
        if (o == null) {
            return "none";
        }
        if (o instanceof Player) {
            return "player-" + ((Player)o).getName();
        }
        if (o instanceof Spell) {
            return "spell-" + ((Spell)o).getInternalName();
        }
        if (o instanceof Block) {
            return "block-" + this.formatLoc(((Block)o).getLocation());
        }
        return o.toString();
    }

    private void log(String string) {
        if (this.writer == null) {
            return;
        }
        try {
            this.writer.write('[' + this.dateFormat.format(new Date()) + "] " + string + '\n');
        }
        catch (IOException e) {
            DebugHandler.debugIOException(e);
        }
    }
}

